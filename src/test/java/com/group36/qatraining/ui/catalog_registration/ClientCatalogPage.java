// Area: CATALOG_REGISTRATION - Member 224166P client catalog page object
package com.group36.qatraining.ui.catalog_registration;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ClientCatalogPage {
    private final Page page;

    public ClientCatalogPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate("/client/plants");
    }

    public void open(String query) {
        page.navigate("/client/plants" + query);
    }

    public Locator cards() {
        Locator byTestId = page.getByTestId("plant-card");
        return byTestId.count() > 0 ? byTestId : page.locator("[class*='plant-card']");
    }

    public Locator summary() {
        return page.getByTestId("catalog-summary");
    }

    public Locator search() {
        Locator byTestId = page.getByTestId("catalog-search");
        return byTestId.count() > 0 ? byTestId : page.getByRole(com.microsoft.playwright.options.AriaRole.SEARCHBOX);
    }

    public Locator categoryFilter() {
        Locator byTestId = page.getByTestId("category-filter");
        return byTestId.count() > 0 ? byTestId : page.locator("select");
    }

    public Locator buyButton(String plantName) {
        return page.locator(".plant-card, [data-testid='plant-card']")
                .filter(new Locator.FilterOptions().setHasText(plantName))
                .getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                        new Locator.GetByRoleOptions().setName("Buy"));
    }

    public Locator outOfStockBadge(String plantName) {
        return page.locator(".plant-card, [data-testid='plant-card']")
                .filter(new Locator.FilterOptions().setHasText(plantName))
                .getByText("Out of Stock");
    }

    public Locator inStockBadge(String plantName) {
        return page.locator(".plant-card, [data-testid='plant-card']")
                .filter(new Locator.FilterOptions().setHasText(plantName))
                .getByText("In Stock");
    }
}
