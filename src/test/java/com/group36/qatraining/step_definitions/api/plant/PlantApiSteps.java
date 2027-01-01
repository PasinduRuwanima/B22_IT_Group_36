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

import static com.group36.qatraining.support.plant.PlantData.createCategory;
import static com.group36.qatraining.support.plant.PlantData.dataOf;
import static com.group36.qatraining.support.plant.PlantData.fixture;
import static com.group36.qatraining.support.plant.PlantData.matching;
import static com.group36.qatraining.support.plant.PlantData.parseJson;
import static com.group36.qatraining.support.plant.PlantData.payload;
import static com.group36.qatraining.support.plant.PlantData.rawField;
import static com.group36.qatraining.support.plant.PlantData.seedPlant;
import static com.group36.qatraining.support.plant.PlantData.seedSale;
import static com.group36.qatraining.support.plant.PlantData.setupFixture;
import static com.group36.qatraining.support.plant.PlantData.track;
import static com.group36.qatraining.support.plant.PlantData.uniqueCategoryName;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    // ---- Functional test case steps (TC_API_PLT_001 - TC_API_PLT_015 & shared UI preconditions) ----

    private JsonNode namedPlant(String alias) {
        JsonNode plant = fixture(ctx).namedPlants.get(alias);
        if (plant == null) {
            throw new IllegalStateException("Fixture plant not seeded for alias: " + alias);
        }
        return plant;
    }

    @Given("a fixture plant named {string} exists with price {double} and quantity {int}")
    public void namedFixturePlant(String alias, double price, int quantity) {
        var f = fixture(ctx);
        String uniqueName = f.prefix + " " + alias;
        JsonNode plant = seedPlant(ctx, uniqueName, price, quantity);
        f.namedPlants.put(alias, plant);
        f.plant = plant;
    }

    @Given("fixture plant {string} has {int} recorded sale")
    public void plantHasSales(String alias, int count) {
        JsonNode plant = namedPlant(alias);
        int plantId = plant.path("id").intValue();
        for (int i = 0; i < count; i++) {
            seedSale(ctx, plantId, 1);
        }
    }

    @Given("three priced fixture plants exist with prices {double}, {double} and {double}")
    public void threePricedFixturePlants(double p1, double p2, double p3) {
        var f = fixture(ctx);
        f.namedPlants.put("low", seedPlant(ctx, f.prefix + " Aloe Mini", p1, 5));
        f.namedPlants.put("mid", seedPlant(ctx, f.prefix + " ZZ Plant", p2, 5));
        f.namedPlants.put("high", seedPlant(ctx, f.prefix + " Boston", p3, 5));
    }

    @Given("a second main category and sub-category exist in the fixture")
    public void secondCategoryPair() {
        var f = fixture(ctx);
        String main2 = uniqueCategoryName("M");
        int main2Id = createCategory(ctx, main2, null);
        String sub2 = uniqueCategoryName("S");
        int sub2Id = createCategory(ctx, sub2, main2Id);
        f.extraCategories.put("main2", main2Id);
        f.extraCategoryNames.put("main2", main2);
        f.extraCategories.put("sub2", sub2Id);
        f.extraCategoryNames.put("sub2", sub2);
    }

    @Given("fixture search plants for {string} and {string} exist")
    public void fixtureSearchPlants(String firstAlias, String secondAlias) {
        var f = fixture(ctx);
        // Place the unique fixture prefix inside the name so searching uppercase suffix is partial and isolated.
        String firstWord = firstAlias.contains(" ") ? firstAlias.substring(0, firstAlias.indexOf(' ')) : "P1";
        String firstTail = firstAlias.contains(" ") ? firstAlias.substring(firstAlias.indexOf(' ') + 1) : firstAlias;
        String secondWord = secondAlias.contains(" ") ? secondAlias.substring(0, secondAlias.indexOf(' ')) : "P2";
        String secondTail = secondAlias.contains(" ") ? secondAlias.substring(secondAlias.indexOf(' ') + 1) : secondAlias;

        String firstName = firstWord + " " + f.prefix + " " + firstTail;
        String secondName = secondWord + " " + f.prefix + " " + secondTail;
        f.namedPlants.put(firstAlias, seedPlant(ctx, firstName, 12.00, 10));
        f.namedPlants.put(secondAlias, seedPlant(ctx, secondName, 14.00, 10));
        ctx.state().put("plant.partialSearch." + firstAlias, f.prefix + " " + firstTail);
    }

    @Given("fixture plants exist across two sub-categories of the first main category and one sub-category of a second main category")
    public void hierarchicalFilterPlants() {
        var f = fixture(ctx);
        String sub1b = uniqueCategoryName("S");
        int sub1bId = createCategory(ctx, sub1b, f.parentCategoryId);
        f.extraCategories.put("sub1b", sub1bId);
        f.extraCategoryNames.put("sub1b", sub1b);

        String main2 = uniqueCategoryName("M");
        int main2Id = createCategory(ctx, main2, null);
        String sub2 = uniqueCategoryName("S");
        int sub2Id = createCategory(ctx, sub2, main2Id);
        f.extraCategories.put("main2", main2Id);
        f.extraCategoryNames.put("main2", main2);
        f.extraCategories.put("sub2", sub2Id);
        f.extraCategoryNames.put("sub2", sub2);

        f.namedPlants.put("main1PlantA", seedPlant(ctx, f.prefix + " Aloe", f.categoryId, 10.00, 10));
        f.namedPlants.put("main1PlantB", seedPlant(ctx, f.prefix + " Fern", sub1bId, 12.00, 10));
        f.namedPlants.put("main2Plant", seedPlant(ctx, f.prefix + " Palm", sub2Id, 15.00, 10));
    }

    @When("the admin creates a fixture plant with padded name {string}, price {double} and quantity {int}")
    public void createPaddedPlant(String baseName, double price, int quantity) {
        var f = fixture(ctx);
        String trimmed = f.prefix + " " + baseName;
        String padded = " " + trimmed + " ";
        ApiResult<JsonNode> r = PlantApi.create(ctx.api(), ctx.admin(), payload(ctx, padded, price, quantity));
        track(ctx, r);
        ctx.setLastResponse(r);
        ctx.state().put("plant.expectedTrimmed." + baseName, trimmed);
    }

    @When("the admin creates a duplicate fixture plant using uppercase name of {string} with price {double} and quantity {int}")
    public void createUppercaseDuplicate(String alias, double price, int quantity) {
        String existingName = namedPlant(alias).path("name").asText();
        ApiResult<JsonNode> r = PlantApi.create(
                ctx.api(),
                ctx.admin(),
                payload(ctx, existingName.toUpperCase(Locale.ROOT), price, quantity)
        );
        track(ctx, r);
        ctx.setLastResponse(r);
    }

    @When("the admin creates a fixture plant assigned to its main category with price {double} and quantity {int}")
    public void createInMainCategory(double price, int quantity) {
        var f = fixture(ctx);
        ApiResult<JsonNode> r = PlantApi.create(
                ctx.api(),
                ctx.admin(),
                payload(ctx, f.prefix + " Ivy Vine", f.parentCategoryId, price, quantity)
        );
        track(ctx, r);
        ctx.setLastResponse(r);
    }

    @When("the admin lists fixture plants sorted by {string} {string} on page {int} with size {int}")
    public void listFixtureSortedPaged(String sortBy, String sortDir, int page, int size) {
        var f = fixture(ctx);
        ctx.setLastResponse(PlantApi.list(ctx.api(), ctx.admin(), Map.of(
                "search", f.prefix,
                "sortBy", sortBy,
                "sortDir", sortDir,
                "page", page,
                "size", size
        )));
    }

    @When("the admin lists plants with sortBy {string}")
    public void listWithSortBy(String sortBy) {
        ctx.setLastResponse(PlantApi.list(ctx.api(), ctx.admin(), Map.of("sortBy", sortBy)));
    }

    @When("the client requests the admin plants list")
    public void clientRequestsAdminPlants() {
        ctx.setLastResponse(PlantApi.list(ctx.api(), ctx.client(), Map.of()));
    }

    @When("the admin retrieves fixture plant {string} by ID")
    public void retrieveNamedPlant(String alias) {
        int id = namedPlant(alias).path("id").intValue();
        ctx.setLastResponse(PlantApi.getById(ctx.api(), ctx.admin(), id));
    }

    @When("the admin retrieves plant ID {int}")
    public void retrievePlantById(int id) {
        ctx.setLastResponse(PlantApi.getById(ctx.api(), ctx.admin(), id));
    }

    @When("the admin updates fixture plant {string} keeping its name with price {double} and quantity {int}")
    public void updateKeepingOwnName(String alias, double price, int quantity) {
        JsonNode plant = namedPlant(alias);
        int id = plant.path("id").intValue();
        String name = plant.path("name").asText();
        ctx.setLastResponse(PlantApi.update(ctx.api(), ctx.admin(), id, payload(ctx, name, price, quantity)));
    }

    @When("the admin updates fixture plant {string} to the lowercase name of {string} with price {double} and quantity {int}")
    public void updateToLowercaseExistingName(String targetAlias, String existingAlias, double price, int quantity) {
        int targetId = namedPlant(targetAlias).path("id").intValue();
        String conflictName = namedPlant(existingAlias).path("name").asText().toLowerCase(Locale.ROOT);
        ctx.setLastResponse(PlantApi.update(ctx.api(), ctx.admin(), targetId, payload(ctx, conflictName, price, quantity)));
    }

    @When("the admin deletes fixture plant {string}")
    public void deleteNamedPlant(String alias) {
        int id = namedPlant(alias).path("id").intValue();
        ctx.setLastResponse(PlantApi.remove(ctx.api(), ctx.admin(), id));
    }

    @Then("the created plant response should have trimmed name for {string}, price {double}, quantity {int} and lowStock {word}")
    public void assertCreatedPlantTrimmed(String baseName, double price, int quantity, String lowStock) {
        JsonNode data = dataOf(ctx.response());
        assertTrue(data.path("id").isIntegralNumber() && data.path("id").intValue() > 0, "data.id positive integer");
        String expectedName = (String) ctx.state().get("plant.expectedTrimmed." + baseName);
        assertEquals(expectedName, data.path("name").asText(), "trimmed data.name");
        assertEquals(price, Double.parseDouble(data.path("price").asText()), 0.0, "data.price");
        assertEquals(quantity, data.path("quantity").intValue(), "data.quantity");
        assertEquals(Boolean.parseBoolean(lowStock), data.path("lowStock").asBoolean(), "data.lowStock");
    }

    @Then("the plant list page {int} of size {int} should return {int} plants ordered by prices {double} then {double} out of {int} total")
    public void assertSortedPagedList(int page, int size, int returnedCount, double firstPrice, double secondPrice, int totalElements) {
        var f = fixture(ctx);
        JsonNode data = dataOf(ctx.response());
        JsonNode content = data.path("content");
        assertTrue(content.isArray(), "data.content is array");
        assertEquals(returnedCount, content.size(), "data.content size");
        assertEquals(f.namedPlants.get("high").path("name").asText(), content.get(0).path("name").asText(), "first plant name");
        assertEquals(firstPrice, Double.parseDouble(content.get(0).path("price").asText()), 0.0, "first plant price");
        assertEquals(f.namedPlants.get("mid").path("name").asText(), content.get(1).path("name").asText(), "second plant name");
        assertEquals(secondPrice, Double.parseDouble(content.get(1).path("price").asText()), 0.0, "second plant price");
        assertEquals(page, data.path("page").intValue(), "data.page");
        assertEquals(size, data.path("size").intValue(), "data.size");
        assertEquals(totalElements, data.path("totalElements").intValue(), "data.totalElements");
        assertEquals((int) Math.ceil((double) totalElements / size), data.path("totalPages").intValue(), "data.totalPages");
        assertTrue(data.path("first").asBoolean(), "data.first");
        assertFalse(data.path("last").asBoolean(), "data.last");
    }

    @Then("the retrieved plant {string} should have fixture category details, price {double}, quantity {int} and lowStock {word}")
    public void assertRetrievedPlantDetails(String alias, double price, int quantity, String lowStock) {
        var f = fixture(ctx);
        JsonNode data = dataOf(ctx.response());
        assertEquals(namedPlant(alias).path("name").asText(), data.path("name").asText(), "data.name");
        assertEquals(f.categoryName, data.path("categoryName").asText(), "data.categoryName");
        assertEquals(f.parentCategoryName, data.path("parentCategoryName").asText(), "data.parentCategoryName");
        assertEquals(price, Double.parseDouble(data.path("price").asText()), 0.0, "data.price");
        assertEquals(quantity, data.path("quantity").intValue(), "data.quantity");
        assertEquals(Boolean.parseBoolean(lowStock), data.path("lowStock").asBoolean(), "data.lowStock");
    }

    @Then("the response JSON should omit the {string} and {string} fields")
    public void assertOmitTwoFields(String field1, String field2) {
        JsonNode raw = parseJson(ctx.response().rawBody());
        assertFalse(raw.has(field1), "field omitted: " + field1);
        assertFalse(raw.has(field2), "field omitted: " + field2);
    }

    @Then("the response JSON should omit the {string} field")
    public void assertOmitOneField(String field) {
        JsonNode raw = parseJson(ctx.response().rawBody());
        assertFalse(raw.has(field), "field omitted: " + field);
    }

    @Then("the updated plant response should keep name of {string} with price {double}, quantity {int} and lowStock {word}")
    public void assertUpdatedPlantResponse(String alias, double price, int quantity, String lowStock) {
        JsonNode data = dataOf(ctx.response());
        assertEquals(namedPlant(alias).path("name").asText(), data.path("name").asText(), "data.name");
        assertEquals(price, Double.parseDouble(data.path("price").asText()), 0.0, "data.price");
        assertEquals(quantity, data.path("quantity").intValue(), "data.quantity");
        assertEquals(Boolean.parseBoolean(lowStock), data.path("lowStock").asBoolean(), "data.lowStock");
    }

    @Then("fixture plant {string} should retain its original name")
    public void assertRetainsOriginalName(String alias) {
        JsonNode original = namedPlant(alias);
        ApiResult<JsonNode> r = PlantApi.getById(ctx.api(), ctx.admin(), original.path("id").intValue());
        assertEquals(200, r.status(), "follow-up GET status");
        assertEquals(original.path("name").asText(), dataOf(r).path("name").asText(), "retained original name");
    }

    @Then("retrieving deleted fixture plant {string} should return 404")
    public void assertDeletedReturns404(String alias) {
        int id = namedPlant(alias).path("id").intValue();
        ApiResult<JsonNode> r = PlantApi.getById(ctx.api(), ctx.admin(), id);
        assertEquals(404, r.status(), "subsequent GET after delete");
    }

    @Then("fixture plant {string} should still exist via GET")
    public void assertStillExistsViaGet(String alias) {
        JsonNode original = namedPlant(alias);
        ApiResult<JsonNode> r = PlantApi.getById(ctx.api(), ctx.admin(), original.path("id").intValue());
        assertEquals(200, r.status(), "follow-up GET status");
        assertEquals(original.path("name").asText(), dataOf(r).path("name").asText(), "plant still exists");
    }
}
