// Area: PUR - purchase test case steps (TC_API_PUR_004 to 010)
package com.group36.qatraining.step_definitions.api.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.purchasing_account.PurchasingApi;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Instant;
import java.util.List;

import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantName;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.purchaseBody;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.salesOf;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PurchaseSteps {
    private final TestContext ctx;

    public PurchaseSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private JsonNode data() {
        ApiResult<JsonNode> r = ctx.response();
        return r.body().getData();
    }

    @When("the client purchases a decimal quantity {double} of the fixture plant {string}")
    public void purchaseDecimal(double quantity, String label) {
        ctx.setLastResponse(PurchasingApi.purchase(
                ctx.api(), ctx.client(), purchaseBody(ctx, label).put("quantity", quantity)));
    }

    @When("a guest without a token purchases {int} of the fixture plant {string}")
    public void purchaseAsGuest(int quantity, String label) {
        ctx.setLastResponse(PurchasingApi.purchase(
                ctx.api(), null, purchaseBody(ctx, label).put("quantity", quantity)));
    }

    @Then("the purchase response should show {int} of the fixture plant {string} at unit price {double} and total price {double}")
    public void showsPurchase(int quantity, String label, double unitPrice, double totalPrice) {
        assertEquals(plantName(ctx, label), data().path("plantName").asText(), "plantName");
        assertEquals(quantity, data().path("quantity").intValue(), "quantity");
        assertEquals(unitPrice, data().path("unitPrice").doubleValue(), 0.001, "unitPrice");
        assertEquals(totalPrice, data().path("totalPrice").doubleValue(), 0.001, "totalPrice");
    }

    @Then("the purchase response date should be in UTC")
    public void dateInUtc() {
        String date = data().path("purchaseDate").asText();
        assertTrue(date.endsWith("Z"), "purchaseDate should end with Z: " + date);
        assertDoesNotThrow(() -> Instant.parse(date), "purchaseDate should be ISO 8601: " + date);
    }

    @Then("the admin sales should show {int} of the fixture plant {string} sold to the client")
    public void saleRecorded(int quantity, String label) {
        List<JsonNode> sales = salesOf(ctx, plantName(ctx, label));
        assertEquals(1, sales.size(), "sales of the fixture plant");
        assertEquals(quantity, sales.get(0).path("quantity").intValue(), "sale quantity");
        assertEquals(Config.clientUsername(), sales.get(0).path("customer").asText(), "sale customer");
    }

    @Then("no purchase of the fixture plant {string} should be recorded")
    public void noSaleRecorded(String label) {
        assertEquals(List.of(), salesOf(ctx, plantName(ctx, label)), "sales of the fixture plant");
    }
}
