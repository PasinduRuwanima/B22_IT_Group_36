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
        return grid().locator(".card");
    }

    public Locator grid() {
        return page.getByTestId("plant-grid");
    }

    public Locator summary() {
        return page.getByTestId("list-summary");
    }

    public Locator search() {
        Locator byTestId = page.getByTestId("catalog-search");
        return byTestId.count() > 0 ? byTestId : page.getByRole(com.microsoft.playwright.options.AriaRole.SEARCHBOX);
    }

    public Locator categoryFilter() {
        return page.getByTestId("catalog-category-filter");
    }

    public Locator searchButton() {
        return page.getByTestId("catalog-search-button");
    }

    public Locator buyButton(String plantName) {
        return cards()
                .filter(new Locator.FilterOptions().setHasText(plantName))
                .getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                        new Locator.GetByRoleOptions().setName("Buy"));
    }

    public Locator outOfStockBadge(String plantName) {
        return cards()
                .filter(new Locator.FilterOptions().setHasText(plantName))
                .getByText("Out of Stock");
    }

    public Locator inStockBadge(String plantName) {
        return cards()
                .filter(new Locator.FilterOptions().setHasText(plantName))
                .getByText("In Stock");
    }

    public Locator card(String plantName) {
        return cards().filter(new Locator.FilterOptions().setHasText(plantName));
    }
}
