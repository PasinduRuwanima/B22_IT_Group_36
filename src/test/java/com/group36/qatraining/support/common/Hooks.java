// Area: COMMON - lifecycle and evidence
package com.group36.qatraining.support.common;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Hooks {
    private static Playwright playwright;
    private static Browser browser;

    private final TestContext ctx;

    public Hooks(TestContext ctx) {
        this.ctx = ctx;
    }

    private static Playwright createPlaywright() {
        return Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
    }

    @Before(order = 10)
    public void initApi() {
        if (playwright == null) {
            playwright = createPlaywright();
        }
        ctx.setApi(playwright.request().newContext(
                new APIRequest.NewContextOptions()
                        .setBaseURL(Config.baseUrl())
                        .setTimeout(120_000)
        ));
    }

    @Before(value = "@ui", order = 20)
    public void initBrowser() {
        if (playwright == null) {
            playwright = createPlaywright();
        }
        if (browser == null) {
            BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                    .setHeadless(Config.headless());
            double slowMoMs = Config.slowMoMs();
            if (slowMoMs > 0) {
                launchOptions.setSlowMo(slowMoMs);
            }
            browser = playwright.chromium().launch(launchOptions);
        }
        BrowserContext browserContext = browser.newContext(
                new Browser.NewContextOptions()
                        .setBaseURL(Config.baseUrl())
                        .setViewportSize(1280, 800)
        );
        ctx.setBrowserContext(browserContext);
        ctx.setPage(browserContext.newPage());
    }

    @After
    public void tearDown(Scenario scenario) {
        List<String> problems = new ArrayList<>();

        if (scenario.isFailed() && ctx.page() != null) {
            try {
                byte[] screenshot = ctx.page().screenshot(
                        new Page.ScreenshotOptions().setFullPage(true)
                );
                scenario.attach(screenshot, "image/png", "failure-screenshot");
            } catch (Exception e) {
                problems.add("Screenshot: " + e.getMessage());
            }
        }

        List<Runnable> reversedCleanup = new ArrayList<>(ctx.cleanup());
        Collections.reverse(reversedCleanup);
        for (Runnable clean : reversedCleanup) {
            try {
                clean.run();
            } catch (Exception e) {
                problems.add("Cleanup: " + e.getMessage());
            }
        }

        if (ctx.browserContext() != null) {
            try {
                ctx.browserContext().close();
            } catch (Exception e) {
                problems.add("BrowserContext close: " + e.getMessage());
            }
        }

        if (ctx.hasApi()) {
            try {
                ctx.api().dispose();
            } catch (Exception e) {
                problems.add("API dispose: " + e.getMessage());
            }
        }

        if (!problems.isEmpty()) {
            String summary = String.join("\n", problems);
            scenario.attach(summary.getBytes(StandardCharsets.UTF_8), "text/plain", "teardown-problems");
            throw new RuntimeException(String.join("; ", problems));
        }
    }

    @AfterAll
    public static void closePlaywright() {
        try {
            if (browser != null) {
                browser.close();
            }
        } finally {
            if (playwright != null) {
                playwright.close();
            }
            browser = null;
            playwright = null;
        }
    }
}
