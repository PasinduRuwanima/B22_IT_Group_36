// Area: PUR - fixture, API actions and assertions (Member 6)
package com.group36.qatraining.step_definitions.api.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.plant.PlantApi;
import com.group36.qatraining.api.purchasing_account.PurchasingApi;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static com.group36.qatraining.support.purchasing_account.PurchasingData.clientPurchases;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantId;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantName;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.purchaseBody;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.secondClientToken;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.seedPlant;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.setup;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PurchasingApiSteps {
    public static final String LAST_PURCHASE = "pur.lastPurchase";

    private final TestContext ctx;

    public PurchasingApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private ApiResult<JsonNode> last() {
        return ctx.response();
    }

    // ---- Given ----

    @Given("a purchasing fixture exists")
    public void fixtureExists() {
        setup(ctx);
    }

    @Given("the purchasing fixture plant {string} has price {double} and stock {int}")
    public void fixturePlant(String label, double price, int stock) {
        seedPlant(ctx, label, price, stock);
    }

    @Given("a second purchasing client with no purchases is authenticated")
    public void secondClient() {
        secondClientToken(ctx);
    }

    // ---- When ----

    @When("the client purchases {int} of the fixture plant {string}")
    public void purchase(int quantity, String label) {
        ObjectNode body = purchaseBody(ctx, label).put("quantity", quantity);
        ApiResult<JsonNode> r = PurchasingApi.purchase(ctx.api(), ctx.client(), body);
        ctx.setLastResponse(r);
        if (r.status() == 201) {
            ctx.state().put(LAST_PURCHASE, r.body().getData());
            clientPurchases(ctx).add(r.body().getData().path("id").intValue());
        }
    }

    @When("the client requests the buy info of the fixture plant {string}")
    public void buyInfo(String label) {
        ctx.setLastResponse(PurchasingApi.buyInfo(ctx.api(), ctx.client(), String.valueOf(plantId(ctx, label))));
    }

    // The segment is sent as written, e.g. %20 for a blank ID.
    @When("the client requests the buy info for the plant ID segment {string}")
    public void buyInfoRaw(String segment) {
        ctx.setLastResponse(PurchasingApi.buyInfo(ctx.api(), ctx.client(), segment));
    }

    @When("the client lists their purchases")
    public void clientList() {
        ctx.setLastResponse(PurchasingApi.purchases(ctx.api(), ctx.client(), Map.of("size", 100)));
    }

    @When("the second client lists their purchases")
    public void secondList() {
        ctx.setLastResponse(PurchasingApi.purchases(ctx.api(), secondClientToken(ctx), Map.of("size", 100)));
    }

    // ---- Then ----

    @Then("the buy info of the fixture plant {string} should show available stock {int}")
    public void availableStock(String label, int expected) {
        ApiResult<JsonNode> r = PurchasingApi.buyInfo(ctx.api(), ctx.client(), String.valueOf(plantId(ctx, label)));
        assertEquals(200, r.status(), "buy-info status; body: " + r.rawBody());
        assertEquals(expected, r.body().getData().path("availableStock").intValue(), "availableStock");
    }

    @Then("the buy info of the fixture plant {string} should be marked out of stock")
    public void outOfStock(String label) {
        ApiResult<JsonNode> r = PurchasingApi.buyInfo(ctx.api(), ctx.client(), String.valueOf(plantId(ctx, label)));
        assertEquals(200, r.status(), "buy-info status; body: " + r.rawBody());
        assertTrue(r.body().getData().path("outOfStock").booleanValue(), "outOfStock flag; body: " + r.rawBody());
    }

    @Then("the admin plant record of the fixture plant {string} should show quantity {int}")
    public void adminQuantity(String label, int expected) {
        ApiResult<JsonNode> r = PlantApi.getById(ctx.api(), ctx.admin(), plantId(ctx, label));
        assertEquals(200, r.status(), "admin plant status; body: " + r.rawBody());
        assertEquals(expected, r.body().getData().path("quantity").intValue(), "admin plant quantity");
    }

    @Then("the response status code should be either {int} or {int}")
    public void statusEither(int first, int second) {
        ApiResult<JsonNode> r = last();
        assertTrue(r.status() == first || r.status() == second,
                "Expected HTTP " + first + " or " + second + " but got " + r.status() + "; body: " + r.rawBody());
    }

    @Then("the response should not be a server error")
    public void notServerError() {
        ApiResult<JsonNode> r = last();
        assertTrue(r.status() < 500, "Server error HTTP " + r.status() + "; body: " + r.rawBody());
        assertFalse("Unexpected server error".equals(r.body().getMessage()), "message: " + r.body().getMessage());
    }

    @Then("the purchase list should contain {int} purchases")
    public void listTotal(int expected) {
        assertEquals(expected, last().body().getData().path("totalElements").intValue(),
                "totalElements; body: " + last().rawBody());
    }

    @Then("the purchase list should not contain the fixture plant {string}")
    public void listExcludes(String label) {
        String name = plantName(ctx, label);
        for (JsonNode p : last().body().getData().path("content")) {
            assertFalse(name.equals(p.path("plantName").asText()),
                    "Another Client's purchase of '" + name + "' is visible in this list");
        }
    }

    @Then("the purchase list should contain the fixture plant {string}")
    public void listIncludes(String label) {
        String name = plantName(ctx, label);
        boolean found = false;
        for (JsonNode p : last().body().getData().path("content")) {
            found |= name.equals(p.path("plantName").asText());
        }
        assertTrue(found, "Own purchase of '" + name + "' is missing from the list");
    }
}
