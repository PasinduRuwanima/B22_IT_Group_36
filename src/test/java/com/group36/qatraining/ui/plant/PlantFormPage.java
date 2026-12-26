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

    public void fill(String name, String category, String price, String quantity) {
        page.getByTestId("plant-name").fill(name);
        page.getByTestId("plant-category").selectOption(new SelectOption().setLabel(category));
        page.getByTestId("plant-price").fill(price);
        page.getByTestId("plant-quantity").fill(quantity);
    }

    public void save() {
        page.getByTestId("plant-save").click();
    }

    public Locator error(String field) {
        return page.getByTestId("plant-" + field + "-error");
    }
}
