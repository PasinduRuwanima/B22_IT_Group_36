// Area: PLT - list actions and element getters
package com.group36.qatraining.ui.plant;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.net.URI;
import java.util.regex.Pattern;

public class PlantListPage {
    private final Page page;

    public PlantListPage(Page page) {
        this.page = page;
    }

    private void waitList(Runnable action) {
        // Playwright registers the response listener before running the action.
        page.waitForResponse(
                r -> URI.create(r.url()).getPath().equals("/api/admin/plants")
                        && r.request().method().equals("GET"),
                action
        );
    }

    public void open() {
        waitList(() -> page.navigate("/admin/plants"));
    }

    public void search(String term) {
        page.getByTestId("plant-search").fill(term);
        waitList(() -> page.getByTestId("plant-search-button").click());
    }

    public void next() {
        waitList(() -> page.getByText("Next", new Page.GetByTextOptions().setExact(true)).click());
    }

    private static String escapeRegex(String text) {
        return text.replaceAll("([.*+?^${}()|\\[\\]\\\\])", "\\\\$1");
    }

    public Locator row(String name) {
        return page.locator("tr[data-id]").filter(new Locator.FilterOptions().setHas(
                page.locator(".plant-name").filter(new Locator.FilterOptions()
                        .setHasText(Pattern.compile("^" + escapeRegex(name) + "$")))
        ));
    }

    public Locator quantity(String name) {
        return row(name).locator(".plant-quantity");
    }

    public Locator badge(String name) {
        return quantity(name).locator(".badge");
    }

    public Locator names() {
        return page.locator("tr[data-id] .plant-name");
    }

    public Locator summary(String text) {
        return page.getByText(text, new Page.GetByTextOptions().setExact(true));
    }
}
