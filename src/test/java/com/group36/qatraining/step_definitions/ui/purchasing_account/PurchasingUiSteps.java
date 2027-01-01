// Area: PUR - Client UI actions and assertions (Member 6)
package com.group36.qatraining.step_definitions.ui.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.support.purchasing_account.ClientUiSession;
import com.group36.qatraining.ui.purchasing_account.BuyPlantPage;
import com.group36.qatraining.ui.purchasing_account.MyPurchasesPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static com.group36.qatraining.step_definitions.api.purchasing_account.PurchasingApiSteps.LAST_PURCHASE;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantId;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantName;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PurchasingUiSteps {
    // SRS 2.5: dates with a time are shown in Sri Lanka time as "26 Nov 2026, 09:42".
    private static final DateTimeFormatter SRI_LANKA_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.UK).withZone(ZoneId.of("Asia/Colombo"));

    private final TestContext ctx;

    public PurchasingUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the purchasing client is logged in to the Client App")
    public void clientLoggedIn() {
        ClientUiSession.start(ctx);
    }

    @When("the purchasing client opens the Buy Plant page of the fixture plant {string}")
    public void openBuyPage(String label) {
        new BuyPlantPage(ctx.ui()).open(plantId(ctx, label));
    }

    @When("the purchasing client enters quantity {string} on the Buy Plant page")
    public void enterQuantity(String quantity) {
        new BuyPlantPage(ctx.ui()).enterQuantity(quantity);
    }

    @When("the purchasing client submits quantity {string} on the Buy Plant page")
    public void submitQuantity(String quantity) {
        var buy = new BuyPlantPage(ctx.ui());
        buy.enterQuantity(quantity);
        buy.confirm();
    }

    @When("the purchasing client opens the My Purchases page")
    public void openPurchases() {
        new MyPurchasesPage(ctx.ui()).open();
    }

    @Then("the Buy Plant quantity error should read {string}")
    public void quantityError(String message) {
        assertThat(new BuyPlantPage(ctx.ui()).quantityError()).hasText(message);
    }

    @Then("the Buy Plant total price should read {string}")
    public void totalPrice(String text) {
        assertThat(new BuyPlantPage(ctx.ui()).totalPrice()).hasText(text);
    }

    @Then("the purchase date of the fixture plant {string} should be shown in Sri Lanka time")
    public void purchaseDateInSriLankaTime(String label) {
        JsonNode purchase = (JsonNode) ctx.state().get(LAST_PURCHASE);
        if (purchase == null) {
            throw new IllegalStateException("Make a purchase first: the expected time comes from its API response");
        }
        String expected = SRI_LANKA_FORMAT.format(Instant.parse(purchase.path("purchaseDate").asText()));
        assertThat(new MyPurchasesPage(ctx.ui()).purchaseDate(plantName(ctx, label))).hasText(expected);
    }
}
