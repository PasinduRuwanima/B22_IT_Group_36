// Area: PUR - Buy Plant page (/client/plants/{id}/buy): actions and locators, no assertions
package com.group36.qatraining.ui.purchasing_account;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

public class BuyPlantPage {
    private final Page page;

    public BuyPlantPage(Page page) {
        this.page = page;
    }

    public void open(int plantId) {
        page.navigate("/client/plants/" + plantId + "/buy");
        page.getByTestId("buy-card").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
        );
    }

    // Typing only: the page recalculates Total Price on input, without submitting.
    public void enterQuantity(String quantity) {
        page.getByTestId("buy-quantity").fill(quantity);
    }

    public void confirm() {
        page.getByTestId("confirm-purchase").click();
    }

    public Locator quantityError() {
        return page.getByTestId("buy-quantity-error");
    }

    public Locator totalPrice() {
        return page.getByTestId("buy-total-price");
    }

    public Locator availableStock() {
        return page.getByTestId("buy-available-stock");
    }
}
