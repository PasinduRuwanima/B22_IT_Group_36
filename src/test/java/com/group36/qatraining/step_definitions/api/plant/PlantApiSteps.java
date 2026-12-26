// Area: PLT - fixture, API actions and assertions
package com.group36.qatraining.step_definitions.api.plant;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiBody;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.plant.PlantApi;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.group36.qatraining.support.plant.PlantData.dataOf;
import static com.group36.qatraining.support.plant.PlantData.fixture;
import static com.group36.qatraining.support.plant.PlantData.matching;
import static com.group36.qatraining.support.plant.PlantData.parseJson;
import static com.group36.qatraining.support.plant.PlantData.payload;
import static com.group36.qatraining.support.plant.PlantData.rawField;
import static com.group36.qatraining.support.plant.PlantData.seedPlant;
import static com.group36.qatraining.support.plant.PlantData.setupFixture;
import static com.group36.qatraining.support.plant.PlantData.track;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantApiSteps {
    private final TestContext ctx;

    public PlantApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private void recordRawName(String raw) {
        JsonNode value = parseJson(raw);
        ctx.state().put("plant.rawName", value.isArray() ? value.path(0).asText() : value.asText());
    }

    // ---- Given ----

    @Given("an isolated plant fixture exists")
    public void isolated() {
        setupFixture(ctx);
    }

    @Given("a valid fixture plant exists")
    public void valid() {
        var f = fixture(ctx);
        f.plant = seedPlant(ctx, f.prefix + "One");
    }

    @Given("{int} ordered fixture plants exist")
    public void ordered(int n) {
        var f = fixture(ctx);
        for (int i = 1; i <= n; i++) {
            String name = f.prefix + String.format(Locale.ROOT, "%02d", i);
            seedPlant(ctx, name);
            f.names.add(name);
        }
    }

    @Given("plants with quantities 0, 4, 5 and 6 exist")
    public void quantities() {
        var f = fixture(ctx);
        for (int n : new int[]{0, 4, 5, 6}) {
            seedPlant(ctx, f.prefix + "Q" + n, n);
        }
    }

    @Given("a fixture search target exists")
    public void target() {
        seedPlant(ctx, fixture(ctx).prefix + "dupnm");
    }

    @Given("plant ID {int} is absent")
    public void absent(int id) {
        ApiResult<JsonNode> r = PlantApi.getById(ctx.api(), ctx.admin(), id);
        assertEquals(404, r.status(), "Missing-ID precondition; choose another absent ID if needed");
    }

    // ---- When ----

    @When("the admin sends a create request with raw {word}:")
    public void createRaw(String field, String raw) {
        var f = fixture(ctx);
        String body = rawField(payload(ctx, f.prefix + "New"), field, raw);
        ApiResult<JsonNode> r = PlantApi.create(ctx.api(), ctx.admin(), body);
        track(ctx, r); // even an unexpected 201 must be cleaned up
        ctx.setLastResponse(r);
        if (field.equals("name")) {
            recordRawName(raw);
        }
    }

    @When("the admin sends an update request with raw price:")
    public void updateRaw(String raw) {
        JsonNode p = fixture(ctx).plant;
        ApiResult<JsonNode> r = PlantApi.update(
                ctx.api(),
                ctx.admin(),
                p.path("id").intValue(),
                rawField(payload(ctx, p.path("name").asText()), "price", raw)
        );
        ctx.setLastResponse(r);
    }

    @When("the admin lists all fixture pages of size {int}")
    public void pages(int size) {
        var f = fixture(ctx);
        List<ApiResult<JsonNode>> pages = new ArrayList<>();
        int totalPages = (int) Math.ceil((double) f.names.size() / size);
        for (int page = 1; page <= totalPages; page++) {
            pages.add(PlantApi.list(ctx.api(), ctx.admin(), Map.of(
                    "page", page,
                    "size", size,
                    "search", f.prefix,
                    "sortBy", "name",
                    "sortDir", "asc"
            )));
        }
        ctx.state().put("plant.pages", pages);
        ctx.state().put("plant.pageSize", size);
    }

    @When("the admin lists plants with empty {word}")
    public void empty(String param) {
        ctx.setLastResponse(PlantApi.list(ctx.api(), ctx.admin(), Map.of(param, "")));
    }

    @When("the admin updates absent plant ID {int} with {word} body")
    public void updateAbsent(int id, String kind) {
        Object body = kind.equals("valid")
                ? payload(ctx, fixture(ctx).prefix + "Missing")
                : ApiClient.mapper().createObjectNode();
        ctx.setLastResponse(PlantApi.update(ctx.api(), ctx.admin(), id, body));
    }

    @When("the admin searches plants using {word} whitespace")
    public void whitespace(String kind) {
        String term = kind.equals("only") ? " " : " " + fixture(ctx).prefix + "dupnm";
        ctx.setLastResponse(PlantApi.list(ctx.api(), ctx.admin(), Map.of("search", term, "size", 100)));
    }

    // ---- Then ----

    @Then("no new fixture plant should exist")
    public void noNew() {
        var f = fixture(ctx);
        List<JsonNode> candidates = matching(ctx, f.prefix);
        assertEquals(
                0L,
                candidates.stream().filter(p -> p.path("categoryId").asInt(-1) == f.categoryId).count(),
                "new fixture plants"
        );
        Object rawName = ctx.state().get("plant.rawName");
        if (rawName instanceof String name) {
            List<JsonNode> extra = matching(ctx, name);
            assertEquals(
                    0L,
                    extra.stream().filter(p -> p.path("categoryId").asInt(-1) == f.categoryId).count(),
                    "wrong-type name not stored"
            );
        }
        assertEquals(0, f.tracked.size(), "unexpected successful create");
    }

    @Then("the fixture plant should still have price {float}")
    public void savedPrice(float price) {
        JsonNode p = fixture(ctx).plant;
        ApiResult<JsonNode> r = PlantApi.getById(ctx.api(), ctx.admin(), p.path("id").intValue());
        assertEquals(200, r.status(), "follow-up GET");
        double actual = Double.parseDouble(dataOf(r).path("price").asText());
        assertEquals((double) price, actual, 0.0, "saved price");
    }

    @Then("every fixture page should contain exactly the expected ordered plants")
    @SuppressWarnings("unchecked")
    public void orderedPages() {
        var f = fixture(ctx);
        var pages = (List<ApiResult<JsonNode>>) ctx.state().get("plant.pages");
        int size = (Integer) ctx.state().get("plant.pageSize");
        assertTrue(size > 0, "first page contains records");
        List<String> names = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) {
            ApiResult<JsonNode> r = pages.get(i);
            assertEquals(200, r.status(), "page " + (i + 1) + " status");
            assertEquals(Boolean.TRUE, r.body().getSuccess(), "page " + (i + 1) + " success");
            JsonNode data = dataOf(r);
            JsonNode total = data.path("totalElements");
            assertTrue(total.isIntegralNumber(), "page total is numeric");
            assertEquals(f.names.size(), total.intValue(), "page " + (i + 1) + " total");
            JsonNode content = data.path("content");
            assertTrue(content.isArray(), "page content is an array");
            List<String> got = new ArrayList<>();
            content.forEach(p -> got.add(p.path("name").asText()));
            assertEquals(
                    f.names.subList(i * size, Math.min((i + 1) * size, f.names.size())),
                    got,
                    "page " + (i + 1) + " rows"
            );
            names.addAll(got);
        }
        assertEquals(f.names, names, "complete ordered traversal, no missing or duplicate rows");
    }

    @Then("the list parameter error should start with {string}")
    public void parameterError(String prefix) {
        ApiResult<JsonNode> r = ctx.response();
        ApiBody<JsonNode> body = r.body();
        assertEquals(Boolean.FALSE, body.getSuccess(), "success flag");
        // SRS lists the message text; Swagger must confirm top-level vs errors field.
        List<String> messages = new ArrayList<>();
        if (body.getMessage() != null) {
            messages.add(body.getMessage());
        }
        if (body.getErrors() != null) {
            messages.addAll(body.getErrors().values());
        }
        assertTrue(
                messages.stream().anyMatch(m -> m != null && m.startsWith(prefix)),
                "Expected " + prefix + "; got " + r.rawBody()
        );
    }

    @Then("the response should contain no plant records")
    public void noRecords() {
        ApiResult<JsonNode> r = ctx.response();
        assertEquals(Boolean.TRUE, r.body().getSuccess(), "success flag");
        JsonNode data = dataOf(r);
        assertEquals(ApiClient.mapper().createArrayNode(), data.get("content"), "search results");
        JsonNode total = data.path("totalElements");
        assertTrue(total.isIntegralNumber(), "search total is numeric");
        assertEquals(0, total.intValue(), "search total");
    }
}
