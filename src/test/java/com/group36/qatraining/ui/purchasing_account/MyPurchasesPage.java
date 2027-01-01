// Area: PUR - My Purchases page (/client/purchases): actions and locators, no assertions
package com.group36.qatraining.ui.purchasing_account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class MyPurchasesPage {
    private final Page page;

    public MyPurchasesPage(Page page) {
        this.page = page;
    }

    // The table fills in after the purchases request: wait for a purchase or the empty message.
    public void open() {
        page.navigate("/client/purchases");
        page.locator("#purchases-body tr[data-id], [data-testid='purchases-empty']").first().waitFor();
    }

    public Locator alert() {
        return page.getByTestId("page-alert");
    }

    public Locator emptyMessage() {
        return page.getByTestId("purchases-empty");
    }

    public Locator browsePlants() {
        return page.getByTestId("browse-plants");
    }

    public Locator headers() {
        return page.getByTestId("purchases-table").locator("thead th");
    }

    public Locator rows() {
        return page.locator("#purchases-body tr[data-id]");
    }

    public Locator rowById(int purchaseId) {
        return page.locator("#purchases-body tr[data-id='" + purchaseId + "']");
    }

    public Locator rowActions() {
        return rows().locator("button, a:not(.plant-link)");
    }

    public Locator cell(Locator row, String column) {
        return row.locator("td.purchase-" + column);
    }

    public Locator row(String plantName) {
        return page.locator("#purchases-body tr[data-id]")
                .filter(new Locator.FilterOptions().setHasText(plantName));
    }

    public Locator purchaseDate(String plantName) {
        return row(plantName).first().locator("td.purchase-date");
    }
}
