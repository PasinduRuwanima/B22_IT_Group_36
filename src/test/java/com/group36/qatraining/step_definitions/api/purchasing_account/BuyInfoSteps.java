// Area: PUR - buy-info test case steps (TC_API_PUR_001 to 003)
package com.group36.qatraining.step_definitions.api.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.purchasing_account.PurchasingApi;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantId;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantName;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

public class BuyInfoSteps {
    private final TestContext ctx;

    public BuyInfoSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private JsonNode data() {
        ApiResult<JsonNode> r = ctx.response();
        return r.body().getData();
    }

    @When("the admin token is used to request the buy info of the fixture plant {string}")
    public void adminBuyInfo(String label) {
        ctx.setLastResponse(PurchasingApi.buyInfo(ctx.api(), ctx.admin(), String.valueOf(plantId(ctx, label))));
    }

    @Then("the buy info response should show the fixture plant {string} with unit price {double} and available stock {int}")
    public void showsPlant(String label, double price, int stock) {
        assertEquals(plantName(ctx, label), data().path("plantName").asText(), "plantName");
        showsPrice(price);
        assertEquals(stock, data().path("availableStock").intValue(), "availableStock");
    }

    @Then("the buy info response should show unit price {double}")
    public void showsPrice(double price) {
        assertEquals(price, data().path("unitPrice").doubleValue(), 0.001, "unitPrice");
    }

    @Then("the buy info response should be marked in stock")
    public void inStock() {
        assertEquals("false", data().path("outOfStock").toString(), "outOfStock flag");
    }

    @Then("the purchasing response should contain no data")
    public void noData() {
        assertNull(data(), "data field");
        assertFalse(ctx.response().rawBody().contains("\"data\""), "data key in body: " + ctx.response().rawBody());
    }
}
