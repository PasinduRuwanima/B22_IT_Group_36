// Area: SAL - sales API steps and assertions
package com.group36.qatraining.step_definitions.api.sales;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.sales.SalesApi;
import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.support.sales.SalesData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SalesApiSteps {
    private static final String RAW_SALE = "{\"plantId\": %d, \"quantity\": %s}";

    private final TestContext ctx;

    public SalesApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("an isolated sales plant fixture exists")
    public void anIsolatedSalesPlantFixtureExists() {
        SalesData.setupFixture(ctx);
    }

    @Given("a sales fixture sale exists")
    public void aSalesFixtureSaleExists() {
        SalesData.seedSale(ctx);
    }

    @When("the admin sells plant ID {int} through the sales API")
    public void theAdminSellsPlantId(int plantId) {
        sell(SalesData.salePayload(plantId));
    }

    // The quantity is written into the JSON exactly as given, without type coercion.
    @When("the admin sells the sales fixture plant with raw quantity:")
    public void theAdminSellsWithRawQuantity(String rawQuantity) {
        sell(String.format(Locale.ROOT, RAW_SALE, SalesData.fixture(ctx).plantId(), rawQuantity));
    }

    @When("the admin lists sales with raw query {string}")
    public void theAdminListsSalesWithRawQuery(String query) {
        ctx.setLastResponse(SalesApi.list(ctx.api(), ctx.admin(), query));
    }

    @When("the admin searches sales for the fixture plant name with a leading space")
    public void theAdminSearchesWithALeadingSpace() {
        search(" " + SalesData.fixture(ctx).plantName());
    }

    @When("the admin searches sales for the fixture plant name")
    public void theAdminSearchesForTheFixturePlantName() {
        search(SalesData.fixture(ctx).plantName());
    }

    @When("the admin searches sales for two spaces")
    public void theAdminSearchesForTwoSpaces() {
        search("  ");
    }

    @Then("the created sale quantity should be {int}")
    public void theCreatedSaleQuantityShouldBe(int quantity) {
        assertEquals(quantity, data().path("quantity").asInt(), "sale quantity");
    }

    @Then("the sales list should contain {int} sale(s)")
    public void theSalesListShouldContain(int count) {
        assertEquals(count, data().path("totalElements").asInt(-1), "totalElements");
    }

    @Then("every listed sale should contain two spaces in its plant name or customer")
    public void everyListedSaleShouldContainTwoSpaces() {
        JsonNode content = data().path("content");
        assertTrue(content.isArray(), "content array");
        for (JsonNode sale : content) {
            assertTrue(sale.path("plantName").asText().contains("  ")
                            || sale.path("customer").asText().contains("  "),
                    "sale does not match a two-space search: " + sale);
        }
    }

    @Then("the sales response body should mention {string}")
    public void theSalesResponseBodyShouldMention(String text) {
        ApiResult<JsonNode> r = ctx.response();
        assertTrue(r.rawBody().contains(text), "expected '" + text + "' in: " + r.rawBody());
    }

    private void sell(Object body) {
        ApiResult<JsonNode> r = SalesApi.create(ctx.api(), ctx.admin(), body);
        SalesData.trackSale(ctx, r);
        ctx.setLastResponse(r);
    }

    private void search(String text) {
        String encoded = URLEncoder.encode(text, StandardCharsets.UTF_8).replace("+", "%20");
        ctx.setLastResponse(SalesApi.list(ctx.api(), ctx.admin(), "search=" + encoded));
    }

    private JsonNode data() {
        ApiResult<JsonNode> r = ctx.response();
        JsonNode data = r.body().getData();
        assertTrue(data != null, "missing data; body: " + r.rawBody());
        return data;
    }
}
