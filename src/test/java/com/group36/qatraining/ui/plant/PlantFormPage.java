// Area: PLT - actions and locators, no assertions
package com.group36.qatraining.ui.plant;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;

public class PlantFormPage {
    private final Page page;

    public PlantFormPage(Page page) {
        this.page = page;
    }

    public void open(Integer id) {
        page.navigate(id == null ? "/admin/plants/add" : "/admin/plants/edit/" + id);
        page.getByTestId("plant-form").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
        );
    }

    public void openExpectingNotFound(int id) {
        page.navigate("/admin/plants/edit/" + id);
        page.getByTestId("plant-not-found").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE)
        );
    }

    public void fill(String name, String category, String price, String quantity) {
        page.getByTestId("plant-name").fill(name);
        if (category != null && !category.isEmpty()) {
            page.getByTestId("plant-category").selectOption(new SelectOption().setLabel(category));
        }
        page.getByTestId("plant-price").fill(price);
        page.getByTestId("plant-quantity").fill(quantity);
    }

    public void fillPrice(String price) {
        page.getByTestId("plant-price").fill(price);
    }

    public void fillQuantity(String quantity) {
        page.getByTestId("plant-quantity").fill(quantity);
    }

    public void save() {
        page.getByTestId("plant-save").click();
    }

    public void cancel() {
        page.getByTestId("plant-cancel").click();
    }

    public Locator form() {
        return page.getByTestId("plant-form");
    }

    public Locator priceInput() {
        return page.getByTestId("plant-price");
    }

    public Locator categorySelect() {
        return page.getByTestId("plant-category");
    }

    public Locator categoryFirstOption() {
        return categorySelect().locator("option").first();
    }

    public Locator categoryOptgroupOptions(String groupLabel) {
        return categorySelect().locator("optgroup[label=\"" + groupLabel.replace("\"", "\\\"") + "\"] > option");
    }

    public Locator categoryAllOptions() {
        return categorySelect().locator("option");
    }

    public Locator categoryOptgroup(String groupLabel) {
        return categorySelect().locator("optgroup[label=\"" + groupLabel.replace("\"", "\\\"") + "\"]");
    }

    public Locator error(String field) {
        return page.getByTestId("plant-" + field + "-error");
    }

    public Locator notFoundMessage() {
        return page.getByTestId("plant-not-found");
    }

    public Locator backToPlantsButton() {
        return page.getByTestId("back-to-plants");
    }
}
