// Area: PUR - the two Admin App actions needed by the cross-application cases, no assertions
package com.group36.qatraining.ui.purchasing_account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class AdminStorePage {
    private final Page page;

    public AdminStorePage(Page page) {
        this.page = page;
    }

    public void changePlantPrice(int plantId, String price) {
        page.navigate("/admin/plants/edit/" + plantId);
        page.getByTestId("plant-form").waitFor();
        page.getByTestId("plant-price").fill(price);
        page.getByTestId("plant-save").click();
    }

    public void searchSales(String plantName) {
        page.navigate("/admin/sales");
        page.getByTestId("sale-search").fill(plantName);
        page.getByTestId("sale-search-button").click();
    }

    public Locator sales(String plantName) {
        return page.getByTestId("sales-table").locator("tbody tr")
                .filter(new Locator.FilterOptions().setHas(
                        page.locator("td.sale-plant").getByText(plantName, new Locator.GetByTextOptions().setExact(true))));
    }

    public void deleteSale(String plantName) {
        sales(plantName).locator(".btn-delete").click();
        page.getByTestId("confirm-ok").click();
    }

    public Locator alert() {
        return page.getByTestId("page-alert");
    }
}
