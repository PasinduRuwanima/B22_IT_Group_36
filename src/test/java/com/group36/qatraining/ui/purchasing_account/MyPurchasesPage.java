// Area: PUR - My Purchases page (/client/purchases): actions and locators, no assertions
package com.group36.qatraining.ui.purchasing_account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class MyPurchasesPage {
    private final Page page;

    public MyPurchasesPage(Page page) {
        this.page = page;
    }

    // The table fills in after the purchases request, so wait for the summary line to appear.
    public void open() {
        page.navigate("/client/purchases");
        page.getByTestId("list-summary").waitFor();
    }

    public Locator row(String plantName) {
        return page.locator("#purchases-body tr[data-id]")
                .filter(new Locator.FilterOptions().setHasText(plantName));
    }

    public Locator purchaseDate(String plantName) {
        return row(plantName).first().locator("td.purchase-date");
    }
}
