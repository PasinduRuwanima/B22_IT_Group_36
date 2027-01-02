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

    // Navigation only, for plants or visitors that do not get the purchase card.
    public void visit(int plantId) {
        page.navigate("/client/plants/" + plantId + "/buy");
    }

    public void open(int plantId) {
        visit(plantId);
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

    public void cancel() {
        page.getByTestId("cancel-purchase").click();
    }

    public Locator card() {
        return page.getByTestId("buy-card");
    }

    public Locator plantName() {
        return page.getByTestId("buy-plant-name");
    }

    public Locator unitPrice() {
        return page.getByTestId("buy-unit-price");
    }

    public Locator quantity() {
        return page.getByTestId("buy-quantity");
    }

    public Locator confirmButton() {
        return page.getByTestId("confirm-purchase");
    }

    public Locator outOfStockMessage() {
        return page.getByTestId("out-of-stock-message");
    }

    public Locator notFoundCard() {
        return page.getByTestId("plant-not-found");
    }

    public Locator backToCatalog() {
        return page.getByTestId("back-to-catalog");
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
