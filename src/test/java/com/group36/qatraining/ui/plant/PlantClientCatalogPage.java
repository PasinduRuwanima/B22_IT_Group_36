// Area: PLT - guest client catalog page object for cross-app verification (no assertions)
package com.group36.qatraining.ui.plant;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.net.URI;
import java.util.regex.Pattern;

public class PlantClientCatalogPage {
    private final Page page;

    public PlantClientCatalogPage(Page page) {
        this.page = page;
    }

    private void waitCatalog(Runnable action) {
        page.waitForResponse(
                r -> URI.create(r.url()).getPath().equals("/api/client/public/plants")
                        && r.request().method().equals("GET"),
                action
        );
    }

    public void open() {
        waitCatalog(() -> page.navigate("/client/plants"));
        page.locator("#plant-grid").getByText("Loading…").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)
        );
    }

    public void search(String term) {
        page.getByTestId("catalog-search").fill(term);
        waitCatalog(() -> page.getByTestId("catalog-search-button").click());
    }

    private static String escapeRegex(String text) {
        return text.replaceAll("([.*+?^${}()|\\[\\]\\\\])", "\\\\$1");
    }

    public Locator card(String name) {
        return page.locator(".plant-card").filter(new Locator.FilterOptions().setHas(
                page.locator(".plant-name").filter(new Locator.FilterOptions()
                        .setHasText(Pattern.compile("^" + escapeRegex(name) + "$")))
        ));
    }

    public Locator category(String name) {
        return card(name).locator(".plant-category");
    }

    public Locator price(String name) {
        return card(name).locator(".plant-price");
    }

    public Locator stockBadge(String name) {
        return card(name).locator(".stock-badge");
    }

    public Locator buyButton(String name) {
        return card(name).locator(".btn-buy");
    }
}
