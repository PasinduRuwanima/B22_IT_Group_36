// Area: PUR - My Purchases test case steps (TC_API_PUR_011 to 013)
package com.group36.qatraining.step_definitions.api.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.plant.PlantApi;
import com.group36.qatraining.api.purchasing_account.PurchasingApi;
import com.group36.qatraining.support.common.PayloadLoader;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static com.group36.qatraining.support.purchasing_account.PurchasingData.clientPurchases;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.fixture;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantId;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantName;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.purchaseBody;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.secondClientPurchases;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.secondClientToken;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PurchaseHistorySteps {
    private final TestContext ctx;

    public PurchaseHistorySteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private List<JsonNode> listed() {
        ApiResult<JsonNode> r = ctx.response();
        List<JsonNode> purchases = new ArrayList<>();
        r.body().getData().path("content").forEach(purchases::add);
        return purchases;
    }

    private List<Integer> listedIds() {
        return listed().stream().map(p -> p.path("id").intValue()).toList();
    }

    @Given("the second client purchases {int} of the fixture plant {string}")
    public void secondClientPurchase(int quantity, String label) {
        ApiResult<JsonNode> r = PurchasingApi.purchase(
                ctx.api(), secondClientToken(ctx), purchaseBody(ctx, label).put("quantity", quantity));
        assertEquals(201, r.status(), "second client purchase; body: " + r.rawBody());
        secondClientPurchases(ctx).add(r.body().getData().path("id").intValue());
    }

    @Given("the admin changes the price of the fixture plant {string} to {double}")
    public void changePrice(String label, double price) {
        JsonNode current = PlantApi.getById(ctx.api(), ctx.admin(), plantId(ctx, label)).body().getData();
        ObjectNode body = PayloadLoader.loadPayload("plant/plant.json", ObjectNode.class);
        body.put("name", plantName(ctx, label));
        body.put("categoryId", fixture(ctx).subCategoryId);
        body.put("price", price);
        body.put("quantity", current.path("quantity").intValue());
        ApiResult<JsonNode> r = PlantApi.update(ctx.api(), ctx.admin(), plantId(ctx, label), body);
        assertEquals(200, r.status(), "price change; body: " + r.rawBody());
    }

    @When("the client lists their purchases sorted by {string}")
    public void listSortedBy(String sortBy) {
        ctx.setLastResponse(PurchasingApi.purchases(ctx.api(), ctx.client(), Map.of("sortBy", sortBy)));
    }

    @Then("the purchase list should be sorted by purchase date, newest first")
    public void newestFirst() {
        List<Instant> dates = listed().stream().map(p -> Instant.parse(p.path("purchaseDate").asText())).toList();
        assertEquals(dates.stream().sorted(Comparator.reverseOrder()).toList(), dates, "purchase dates");
    }

    @Then("the purchase list should contain the client's purchases from this scenario")
    public void containsOwn() {
        assertTrue(listedIds().containsAll(clientPurchases(ctx)),
                "own purchases " + clientPurchases(ctx) + " in " + listedIds());
    }

    @Then("the purchase list should not contain the second client's purchases")
    public void excludesSecondClient() {
        assertTrue(listedIds().stream().noneMatch(secondClientPurchases(ctx)::contains),
                "another Client's purchase " + secondClientPurchases(ctx) + " is visible in " + listedIds());
    }

    @Then("the purchase list should contain only the second client's purchases")
    public void onlySecondClient() {
        assertEquals(secondClientPurchases(ctx), listedIds(), "second client purchase list");
    }

    @Then("the listed purchase of the fixture plant {string} should have unit price {double} and total price {double}")
    public void listedPrices(String label, double unitPrice, double totalPrice) {
        JsonNode purchase = listed().stream()
                .filter(p -> plantName(ctx, label).equals(p.path("plantName").asText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No listed purchase of " + plantName(ctx, label)));
        assertEquals(unitPrice, purchase.path("unitPrice").doubleValue(), 0.001, "unitPrice");
        assertEquals(totalPrice, purchase.path("totalPrice").doubleValue(), 0.001, "totalPrice");
    }
}
