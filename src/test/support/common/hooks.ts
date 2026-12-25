// Area: COMMON - lifecycle and evidence
import { Before, After, AfterAll, Status } from "@cucumber/cucumber";
import { Browser, chromium, request } from "@playwright/test";
import { config } from "./config";
import { TestWorld } from "./world";

let browser: Browser | undefined;

Before(async function (this: TestWorld) {
  this.api = await request.newContext({ baseURL: config.baseUrl });
});

Before({ tags: "@ui" }, async function (this: TestWorld) {
  browser ??= await chromium.launch({ headless: config.headless });
  this.context = await browser.newContext({
    baseURL: config.baseUrl,
    viewport: { width: 1280, height: 800 }
  });
  this.page = await this.context.newPage();
});

After(async function (this: TestWorld, { result }) {
  const problems: string[] = [];
  if (result?.status === Status.FAILED && this.page) {
    try {
      await this.attach(await this.page.screenshot({ fullPage: true }), "image/png");
    } catch (e) {
      problems.push(`Screenshot: ${e}`);
    }
  }
  for (const clean of [...this.cleanup].reverse()) {
    try {
      await clean();
    } catch (e) {
      problems.push(`Cleanup: ${e}`);
    }
  }
  try {
    await this.context?.close();
  } catch (e) {
    problems.push(String(e));
  }
  try {
    await this.api?.dispose();
  } catch (e) {
    problems.push(String(e));
  }
  if (problems.length) {
    await this.attach(problems.join("\n"), "text/plain");
    throw new Error(problems.join("; "));
  }
});

AfterAll(async () => {
  await browser?.close();
});
