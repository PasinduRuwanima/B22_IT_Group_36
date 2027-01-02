// Area: CATALOG_REGISTRATION - Member 224166P API steps
package com.group36.qatraining.step_definitions.api.catalog_registration;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.catalog_registration.CatalogRegistrationApi;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.CatalogFixtureSupport;
import com.group36.qatraining.support.common.CatalogFixtureSupport.CategoryTree;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CatalogRegistrationApiSteps {
    private final TestContext ctx;

    public CatalogRegistrationApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("a unique registration payload is prepared")
    public void prepareUniqueRegistrationPayload() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        ctx.state().put("catalog_registration.fullName", "QA Student");
        ctx.state().put("catalog_registration.email", "qa." + suffix + "@example.com");
        ctx.state().put("catalog_registration.username", "qa_" + suffix);
        ctx.state().put("catalog_registration.password", "TestPass123");
    }

    @When("the guest sends a valid registration request")
    public void sendValidRegistration() {
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody(
                "QA Student",
                (String) ctx.state().get("catalog_registration.email"),
                (String) ctx.state().get("catalog_registration.username"),
                "TestPass123")));
    }

    @When("the guest sends registration with Full Name {string}")
    public void sendRegistrationWithFullName(String fullName) {
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody(fullName,
                "qa." + UUID.randomUUID().toString().substring(0, 8) + "@example.com",
                "qa_" + UUID.randomUUID().toString().substring(0, 8),
                "TestPass123")));
    }

    @When("the guest sends registration with email {string}")
    public void sendRegistrationWithEmail(String email) {
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody("QA Student",
                email, "qa_" + UUID.randomUUID().toString().substring(0, 8), "TestPass123")));
    }

    @When("the guest sends registration with username {string}")
    public void sendRegistrationWithUsername(String username) {
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody("QA Student",
                "qa." + UUID.randomUUID().toString().substring(0, 8) + "@example.com",
                username, "TestPass123")));
    }

    @When("the guest sends registration with password {string}")
    public void sendRegistrationWithPassword(String password) {
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody("QA Student",
                "qa." + UUID.randomUUID().toString().substring(0, 8) + "@example.com",
                "qa_" + UUID.randomUUID().toString().substring(0, 8),
                password)));
    }

    @When("the guest sends registration with mismatched confirmation")
    public void sendMismatchedConfirmation() {
        Map<String, String> body = registrationBody("QA Student",
                "qa." + UUID.randomUUID().toString().substring(0, 8) + "@example.com",
                "qa_" + UUID.randomUUID().toString().substring(0, 8),
                "TestPass123");
        body.put("confirmPassword", "TestPass124");
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), body));
    }

    @When("the guest sends registration for the existing username regardless of case")
    public void sendDuplicateUsername() {
        Config.requireWrites();
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String username = "qam2_" + suffix;
        ApiResult<JsonNode> existing = CatalogRegistrationApi.register(ctx.api(), registrationBody(
                "QA Student", "qam2." + suffix + "@example.com", username, "TestPass123"));
        assertEquals(201, existing.status(), "Create duplicate-username fixture: " + existing.rawBody());
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody(
                "QA Student", "qam2.duplicate." + suffix + "@example.com",
                username.toUpperCase(java.util.Locale.ROOT), "TestPass123")));
    }

    @io.cucumber.java.en.Given("a main and sub-category fixture are created")
    public void createCategoryFixture() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "AM", "AS");
        ctx.state().put("catalog_registration.categoryTree", fixture);
    }

    @io.cucumber.java.en.Given("a 13-plant catalog fixture is created")
    public void createThirteenPlantFixture() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "AP", "AQ");
        String prefix = "M2ApiPage" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        for (int i = 1; i <= 13; i++) {
            CatalogFixtureSupport.createPlant(ctx, prefix + String.format("%02d", i),
                    fixture.subId(), 20.00 + i, 4);
        }
    }

    @io.cucumber.java.en.Given("Rose and Fern catalog fixtures are created")
    public void createSearchFixtures() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "AR", "AF");
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        CatalogFixtureSupport.createPlant(ctx, "Rose " + suffix, fixture.subId(), 150.00, 3);
        CatalogFixtureSupport.createPlant(ctx, "Fern " + suffix, fixture.subId(), 175.00, 3);
    }

    @io.cucumber.java.en.Given("catalog fixtures with prices 100 and 200 are created")
    public void createPriceFixtures() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "AP", "AS");
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        CatalogFixtureSupport.createPlant(ctx, "M2 API Price100 " + suffix, fixture.subId(), 100.00, 3);
        CatalogFixtureSupport.createPlant(ctx, "M2 API Price200 " + suffix, fixture.subId(), 200.00, 3);
    }

    @io.cucumber.java.en.Given("a zero-stock public plant fixture is created")
    public void createZeroStockFixture() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "AZ", "AS");
        String name = "M2 API Stock0 " + UUID.randomUUID().toString().substring(0, 8);
        long plantId = CatalogFixtureSupport.createPlant(ctx, name, fixture.subId(), 50.00, 0);
        ctx.state().put("catalog_registration.stockPlantId", plantId);
    }

    @When("the guest requests admin main categories")
    public void requestAdminMainCategories() {
        ctx.setLastResponse(CatalogRegistrationApi.adminMainCategories(ctx.api(), ctx.admin()));
    }

    @When("the guest requests admin sub categories")
    public void requestAdminSubCategories() {
        ctx.setLastResponse(CatalogRegistrationApi.adminSubCategories(ctx.api(), ctx.admin()));
    }

    @When("the guest requests public categories")
    public void requestPublicCategories() {
        ctx.setLastResponse(CatalogRegistrationApi.publicCategories(ctx.api()));
    }

    @When("the guest requests public plants with no parameters")
    public void requestPublicPlants() {
        ctx.setLastResponse(CatalogRegistrationApi.publicPlants(ctx.api(), Map.of()));
    }

    @When("the guest searches public plants with {string}")
    public void searchPublicPlants(String search) {
        ctx.setLastResponse(CatalogRegistrationApi.publicPlants(ctx.api(), Map.of("search", search)));
    }

    @When("the guest sorts public plants by price ascending")
    public void sortPublicPlants() {
        ctx.setLastResponse(CatalogRegistrationApi.publicPlants(ctx.api(),
                Map.of("sortBy", "price", "sortDir", "asc", "size", 100)));
    }

    @When("the guest requests public plant details for ID {long}")
    public void requestPublicPlant(long id) {
        ctx.setLastResponse(CatalogRegistrationApi.publicPlant(ctx.api(), id));
    }

    @When("the guest requests the public details for the seeded zero-stock plant")
    public void requestSeededZeroStockPlant() {
        long id = (long) ctx.state().get("catalog_registration.stockPlantId");
        ctx.setLastResponse(CatalogRegistrationApi.publicPlant(ctx.api(), id));
    }

    @When("the guest registers an account through the normal JSON API")
    public void registerWithoutRequestedWithHeader() {
        Config.requireWrites();
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String username = "qam2_" + suffix;
        String password = "TestPass123";
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody(
                "QA Student", "qam2." + suffix + "@example.com", username, password)));
        ctx.state().put("catalog_registration.loginUsername", username);
        ctx.state().put("catalog_registration.loginPassword", password);
    }

    @When("the guest logs in with the account just registered through the API")
    public void loginWithRegisteredApiAccount() {
        String username = (String) ctx.state().get("catalog_registration.loginUsername");
        String password = (String) ctx.state().get("catalog_registration.loginPassword");
        ctx.setLastResponse(CatalogRegistrationApi.login(ctx.api(),
                Map.of("username", username, "password", password)));
    }

    @Then("the registration data should have active Client role")
    public void assertActiveClientRegistration() {
        ApiResult<JsonNode> result = ctx.response();
        JsonNode data = result.body().getData();
        assertTrue(data != null && data.path("role").asText().equals("CLIENT"));
        assertTrue(data.path("status").asText().equals("ACTIVE"));
    }

    @Then("public catalog data should contain at most 12 plants")
    public void assertDefaultCatalog() {
        JsonNode data = ctx.<JsonNode>response().body().getData();
        assertTrue(data != null);
        JsonNode content = data.path("content");
        assertTrue(content.isArray());
        assertTrue(content.size() <= 12);
    }

    @Then("public catalog results should contain {string} and exclude {string}")
    public void assertCatalogSearch(String included, String excluded) {
        JsonNode content = ctx.<JsonNode>response().body().getData().path("content");
        String text = content.toString();
        assertTrue(text.toLowerCase().contains(included.toLowerCase()));
        assertFalse(text.toLowerCase().contains(excluded.toLowerCase()));
    }

    @Then("public catalog should contain prices 100.00 followed by 200.00")
    public void assertAscendingPrices() {
        JsonNode content = ctx.<JsonNode>response().body().getData().path("content");
        double price100 = fixturePrice(content, "M2 API Price100 ");
        double price200 = fixturePrice(content, "M2 API Price200 ");
        assertEquals(100.00, price100, 0.001, "Price100 fixture value");
        assertEquals(200.00, price200, 0.001, "Price200 fixture value");
        assertTrue(fixtureIndex(content, "M2 API Price100 ")
                        < fixtureIndex(content, "M2 API Price200 "),
                "Expected the 100.00 fixture before the 200.00 fixture");
    }

    @Then("admin category responses should include the seeded category names")
    public void assertAdminCategoriesContainFixtures() {
        CategoryTree fixture = (CategoryTree) ctx.state().get("catalog_registration.categoryTree");
        String response = ctx.<JsonNode>response().body().getData().toString();
        assertTrue(response.contains(fixture.mainName()), "Missing fixture main category");
    }

    @Then("admin sub-categories should include the seeded sub-category")
    public void assertAdminSubCategoriesContainFixture() {
        CategoryTree fixture = (CategoryTree) ctx.state().get("catalog_registration.categoryTree");
        String response = ctx.<JsonNode>response().body().getData().toString();
        assertTrue(response.contains(fixture.subName()), "Missing fixture sub-category");
    }

    @Then("public categories should include the seeded hierarchy")
    public void assertPublicCategoriesContainFixture() {
        CategoryTree fixture = (CategoryTree) ctx.state().get("catalog_registration.categoryTree");
        String response = ctx.<JsonNode>response().body().getData().toString();
        assertTrue(response.contains(fixture.mainName()), "Missing fixture main category");
        assertTrue(response.contains(fixture.subName()), "Missing fixture sub-category");
    }

    @Then("the public plant response should hide exact stock quantity")
    public void assertStockPrivacy() {
        JsonNode data = ctx.<JsonNode>response().body().getData();
        assertEquals("OUT_OF_STOCK", data.path("stockStatus").asText());
        assertFalse(data.path("canBuy").asBoolean());
    }

    private static Map<String, String> registrationBody(String fullName, String email,
                                                         String username, String password) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("username", username);
        body.put("password", password);
        body.put("confirmPassword", password);
        return body;
    }

    private static double fixturePrice(JsonNode content, String namePrefix) {
        for (JsonNode plant : content) {
            if (plant.path("name").asText().startsWith(namePrefix)) {
                return plant.path("price").asDouble(Double.NaN);
            }
        }
        throw new AssertionError("Missing price fixture with name prefix " + namePrefix);
    }

    private static int fixtureIndex(JsonNode content, String namePrefix) {
        for (int i = 0; i < content.size(); i++) {
            if (content.get(i).path("name").asText().startsWith(namePrefix)) {
                return i;
            }
        }
        throw new AssertionError("Missing price fixture with name prefix " + namePrefix);
    }
}
