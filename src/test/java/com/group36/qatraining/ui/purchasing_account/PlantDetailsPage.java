// Area: PUR - Plant Details page (/client/plants/{id}): actions and locators, no assertions
package com.group36.qatraining.ui.purchasing_account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class PlantDetailsPage {
    private final Page page;

    public PlantDetailsPage(Page page) {
        this.page = page;
    }

    public void open(int plantId) {
        page.navigate("/client/plants/" + plantId);
        details().waitFor();
    }

    public Locator details() {
        return page.getByTestId("plant-details");
    }

    public Locator name() {
        return page.getByTestId("plant-name");
    }

    public Locator stockBadge() {
        return page.getByTestId("stock-badge");
    }
}
