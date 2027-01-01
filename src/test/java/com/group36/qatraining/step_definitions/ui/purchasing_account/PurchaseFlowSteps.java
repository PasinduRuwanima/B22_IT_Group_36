// Area: PUR - purchase flow steps (TC_UI_PUR_009 to 011)
package com.group36.qatraining.step_definitions.ui.purchasing_account;

import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.ui.purchasing_account.BuyPlantPage;
import com.group36.qatraining.ui.purchasing_account.MyPurchasesPage;
import com.group36.qatraining.ui.purchasing_account.PlantDetailsPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.regex.Pattern;

import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantId;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantName;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PurchaseFlowSteps {
    private final TestContext ctx;

    public PurchaseFlowSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("the purchasing client confirms the purchase")
    public void confirm() {
        new BuyPlantPage(ctx.ui()).confirm();
    }

    @When("the purchasing client cancels the purchase")
    public void cancel() {
        new BuyPlantPage(ctx.ui()).cancel();
    }

    @When("a guest visits the Buy Plant page of the fixture plant {string}")
    public void guestVisit(String label) {
        new BuyPlantPage(ctx.ui()).visit(plantId(ctx, label));
    }

    @When("the purchasing client opens the Plant Details page of the fixture plant {string}")
    public void openDetails(String label) {
        new PlantDetailsPage(ctx.ui()).open(plantId(ctx, label));
    }

    @Then("the purchasing client should be on My Purchases with the message {string}")
    public void onMyPurchases(String message) {
        assertThat(ctx.ui()).hasURL(Pattern.compile("/client/purchases$"));
        assertThat(new MyPurchasesPage(ctx.ui()).alert()).containsText(message);
    }

    @Then("the Plant Details stock badge should read {string}")
    public void stockBadge(String text) {
        assertThat(new PlantDetailsPage(ctx.ui()).stockBadge()).hasText(text);
    }

    @Then("the Plant Details page of the fixture plant {string} should be displayed")
    public void detailsDisplayed(String label) {
        assertThat(ctx.ui()).hasURL("/client/plants/" + plantId(ctx, label));
        assertThat(new PlantDetailsPage(ctx.ui()).name()).hasText(plantName(ctx, label));
    }

    @Then("the guest should be redirected to the Client login page")
    public void redirectedToLogin() {
        assertThat(ctx.ui()).hasURL(Pattern.compile("/client/login(\\?.*)?$"));
    }

    @Then("the Buy Plant card should not be displayed")
    public void cardHidden() {
        assertThat(new BuyPlantPage(ctx.ui()).card()).isHidden();
    }
}
