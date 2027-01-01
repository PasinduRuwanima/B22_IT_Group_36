// Area: PUR - Buy Plant page display steps (TC_UI_PUR_001 to 004)
package com.group36.qatraining.step_definitions.ui.purchasing_account;

import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.ui.purchasing_account.BuyPlantPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantId;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantName;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BuyPlantPageSteps {
    private final TestContext ctx;

    public BuyPlantPageSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private BuyPlantPage buy() {
        return new BuyPlantPage(ctx.ui());
    }

    @When("the purchasing client visits the Buy Plant page of the unknown plant {int}")
    public void visitUnknown(int id) {
        buy().visit(id);
    }

    @Then("the Buy Plant page should show the fixture plant {string} with unit price {string} and available stock {string}")
    public void showsPlant(String label, String price, String stock) {
        assertThat(buy().plantName()).hasText(plantName(ctx, label));
        unitPrice(price);
        assertThat(buy().availableStock()).hasText(stock);
    }

    @Then("the Buy Plant unit price should read {string}")
    public void unitPrice(String price) {
        assertThat(buy().unitPrice()).hasText(price);
    }

    @Then("the Buy Plant quantity should be {string}")
    public void quantity(String quantity) {
        assertThat(buy().quantity()).hasValue(quantity);
    }

    @Then("the browser should still be on the Buy Plant page of the fixture plant {string}")
    public void stillOnPage(String label) {
        assertThat(ctx.ui()).hasURL("/client/plants/" + plantId(ctx, label) + "/buy");
    }

    @Then("the Buy Plant page should show the message {string}")
    public void outOfStock(String message) {
        assertThat(buy().outOfStockMessage()).isVisible();
        assertThat(buy().outOfStockMessage()).hasText(message);
    }

    @Then("the Confirm Purchase button should be disabled")
    public void confirmDisabled() {
        assertThat(buy().confirmButton()).isDisabled();
    }

    @Then("the Buy Plant page should show {string} with a Back to Catalog button")
    public void notFound(String message) {
        assertThat(buy().notFoundCard()).isVisible();
        assertThat(buy().notFoundCard()).containsText(message);
        assertThat(buy().notFoundCard()).containsText("The plant may have been removed or the link is incorrect.");
        assertThat(buy().backToCatalog()).isVisible();
        assertThat(buy().card()).isHidden();
    }
}
