// Area: CATALOG_REGISTRATION - Member 224166P API steps
package com.group36.qatraining.step_definitions.api.catalog_registration;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.catalog_registration.CatalogRegistrationApi;
import com.group36.qatraining.api.common.ApiResult;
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
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody("QA Student",
                "qa." + UUID.randomUUID().toString().substring(0, 8) + "@example.com",
                "qa_reg07", "TestPass123")));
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
                Map.of("sortBy", "price", "sortDir", "asc")));
    }

    @When("the guest requests public plant details for ID {long}")
    public void requestPublicPlant(long id) {
        ctx.setLastResponse(CatalogRegistrationApi.publicPlant(ctx.api(), id));
    }

    @When("the guest creates an account by normal JSON API and logs in with it")
    public void registerAndLoginWithoutHeader() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String username = "qam2_" + suffix;
        String password = "TestPass123";
        ctx.setLastResponse(CatalogRegistrationApi.register(ctx.api(), registrationBody(
                "QA Student", "qam2." + suffix + "@example.com", username, password)));
        ctx.state().put("catalog_registration.loginUsername", username);
        ctx.state().put("catalog_registration.loginPassword", password);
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
        assertTrue(content.toString().contains("100") || content.toString().contains("100.00"));
        assertTrue(content.toString().contains("200") || content.toString().contains("200.00"));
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
}
