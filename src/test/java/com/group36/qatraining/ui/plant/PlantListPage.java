// Area: PLT - list actions and element getters
package com.group36.qatraining.ui.plant;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;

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
        waitUntilLoaded();
    }

    public void waitUntilLoaded() {
        page.locator("#plants-body").getByText("Loading…").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN)
        );
    }

    public void search(String term) {
        waitUntilLoaded();
        page.getByTestId("plant-search").fill(term);
        waitList(() -> page.getByTestId("plant-search-button").click());
    }

    public void filterByCategory(String label) {
        waitUntilLoaded();
        waitList(() -> page.getByTestId("plant-category-filter")
                .selectOption(new SelectOption().setLabel(label)));
    }

    public void next() {
        waitList(() -> page.getByText("Next", new Page.GetByTextOptions().setExact(true)).click());
    }

    public void clickDelete(String name) {
        deleteButton(name).click();
        confirmDialog().waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
        );
    }

    public void confirmDelete() {
        waitList(() -> confirmOkButton().click());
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

    public Locator categorySub(String name) {
        return row(name).locator(".category-sub");
    }

    public Locator categoryMain(String name) {
        return row(name).locator(".category-main");
    }

    public Locator price(String name) {
        return row(name).locator(".plant-price");
    }

    public Locator quantity(String name) {
        return row(name).locator(".plant-quantity");
    }

    public Locator quantityValue(String name) {
        return row(name).locator(".quantity-value");
    }

    public Locator badge(String name) {
        return quantity(name).locator(".badge");
    }

    public Locator deleteButton(String name) {
        return row(name).locator(".btn-delete");
    }

    public Locator names() {
        return page.locator("tr[data-id] .plant-name");
    }

    public Locator summary(String text) {
        return page.getByText(text, new Page.GetByTextOptions().setExact(true));
    }

    public Locator alertText(String type) {
        return page.getByTestId("page-alert").locator(".alert[data-type='" + type + "'] .alert-text");
    }

    public Locator confirmDialog() {
        return page.getByTestId("confirm-dialog");
    }

    public Locator confirmMessage() {
        return page.getByTestId("confirm-message");
    }

    public Locator confirmCancelButton() {
        return page.getByTestId("confirm-cancel");
    }

    public Locator confirmOkButton() {
        return page.getByTestId("confirm-ok");
    }
}
