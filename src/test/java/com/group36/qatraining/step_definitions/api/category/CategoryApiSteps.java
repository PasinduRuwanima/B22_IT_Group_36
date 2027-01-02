package com.group36.qatraining.step_definitions.api.category;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.group36.qatraining.support.common.Config;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class CategoryApiSteps {

    private static final String BASE_URL = Config.baseUrl();
    private static final String ADMIN_USER = Config.adminUsername();
    private static final String ADMIN_PASS = Config.adminPassword();
    private static final String CLIENT_USER = Config.clientUsername();
    private static final String CLIENT_PASS = Config.clientPassword();

    private final ObjectMapper mapper = new ObjectMapper();
    private Playwright playwright;
    private APIRequestContext api;
    private String token;
    private String seedToken;
    private APIResponse response;
    private JsonNode jsonBody;
    private Integer createdCategoryId;
    private Integer seededMainId;
    private final List<Integer> createdCategoryIds = new ArrayList<>();
    private final List<Integer> seededCategoryIds = new ArrayList<>();

    @Before("@category and @api")
    public void setUp() throws Exception {
        playwright = Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
        api = playwright.request().newContext(new APIRequest.NewContextOptions().setBaseURL(BASE_URL));
        seedFixtureCategories();
    }

    @After("@category and @api")
    public void tearDown() {
        String cleanupToken = token != null ? token : seedToken;
        if (cleanupToken != null && api != null) {
            List<Integer> toDelete = new ArrayList<>(createdCategoryIds);
            Collections.reverse(toDelete);
            for (Integer id : toDelete) {
                api.delete("/api/admin/categories/" + id,
                        RequestOptions.create().setHeader("Authorization", "Bearer " + cleanupToken));
            }
            List<Integer> seededToDelete = new ArrayList<>(seededCategoryIds);
            Collections.reverse(seededToDelete);
            for (Integer id : seededToDelete) {
                api.delete("/api/admin/categories/" + id,
                        RequestOptions.create().setHeader("Authorization", "Bearer " + cleanupToken));
            }
        }
        createdCategoryId = null;
        seededMainId = null;
        createdCategoryIds.clear();
        seededCategoryIds.clear();
        if (api != null) api.dispose();
        if (playwright != null) playwright.close();
    }

    private String loginAdmin() throws Exception {
        Map<String, String> payload = Map.of("username", ADMIN_USER, "password", ADMIN_PASS);
        APIResponse res = api.post("/api/admin/auth/login", RequestOptions.create().setData(payload));
        assertEquals(200, res.status(), "Admin login failed");
        JsonNode body = mapper.readTree(res.text());
        return body.has("data") && body.get("data").has("token")
                ? body.get("data").get("token").asText()
                : body.get("token").asText();
    }

    private Integer findCategoryIdByName(String name, boolean mainOnly) throws Exception {
        String path = mainOnly ? "/api/admin/categories/main" : "/api/admin/categories?search=" + name + "&size=100";
        APIResponse res = api.get(path, RequestOptions.create().setHeader("Authorization", "Bearer " + seedToken));
        if (res.status() != 200) return null;
        JsonNode root = mapper.readTree(res.text()).path("data");
        JsonNode list = mainOnly ? root : root.path("content");
        if (list.isArray()) {
            for (JsonNode item : list) {
                if (name.equalsIgnoreCase(item.path("name").asText())) {
                    return item.path("id").asInt();
                }
            }
        }
        return null;
    }

    private int createSeedCategory(String name, Integer parentId) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        APIResponse res = api.post("/api/admin/categories", RequestOptions.create()
                .setHeader("Authorization", "Bearer " + seedToken)
                .setHeader("Content-Type", "application/json")
                .setData(body));
        assertEquals(201, res.status(), "Failed to seed category '" + name + "': " + res.text());
        int id = mapper.readTree(res.text()).path("data").path("id").asInt();
        seededCategoryIds.add(id);
        return id;
    }

    private void seedFixtureCategories() throws Exception {
        seedToken = loginAdmin();
        Integer existingMain = findCategoryIdByName("M1ApiMain", true);
        if (existingMain != null) {
            seededMainId = existingMain;
        } else {
            seededMainId = createSeedCategory("M1ApiMain", null);
        }

        if (findCategoryIdByName("M1ApiChd", false) == null) {
            createSeedCategory("M1ApiChd", seededMainId);
        }

        APIResponse countRes = api.get("/api/admin/categories?size=1",
                RequestOptions.create().setHeader("Authorization", "Bearer " + seedToken));
        int total = countRes.status() == 200
                ? mapper.readTree(countRes.text()).path("data").path("totalElements").asInt(0)
                : 0;
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 4);
        int needed = Math.max(0, 11 - total);
        for (int i = 1; i <= needed; i++) {
            createSeedCategory("M1P" + suffix + String.format("%02d", i), null);
        }
    }

    @Given("I have an active Admin API token")
    public void iHaveAnActiveAdminApiToken() throws Exception {
        token = loginAdmin();
    }

    @When("I send a GET request to {string}")
    public void iSendAGetRequestTo(String endpoint) throws Exception {
        response = api.get(endpoint,
                RequestOptions.create().setHeader("Authorization", "Bearer " + token));
        jsonBody = mapper.readTree(response.text());
    }

    @Then("the API status code should be {int}")
    public void theApiStatusCodeShouldBe(int expected) {
        assertEquals(expected, response.status());
    }

    @Then("the API success flag should be {word}")
    public void theApiSuccessFlagShouldBe(String expected) {
        assertEquals(Boolean.valueOf(expected), jsonBody.get("success").asBoolean());
    }

    @Then("the API message should be {string}")
    public void theApiMessageShouldBe(String expected) {
        assertEquals(expected, jsonBody.get("message").asText());
    }

    @Then("the category list should have {int} items sorted by ID ascending")
    public void theCategoryListShouldHaveItemsSortedByIdAscending(int count) {
        JsonNode content = jsonBody.get("data").get("content");
        assertEquals(count, content.size(), "Expected " + count + " categories on page 1");
        List<Integer> ids = new ArrayList<>();
        for (JsonNode item : content) {
            ids.add(item.get("id").asInt());
        }
        List<Integer> sorted = new ArrayList<>(ids);
        Collections.sort(sorted);
        assertEquals(sorted, ids, "Category IDs should be sorted ascending");
    }

    @Then("every returned category name should contain {string} ignoring case")
    public void everyReturnedCategoryNameShouldContain(String term) {
        JsonNode content = jsonBody.get("data").get("content");
        assertTrue(content.size() > 0, "Expected at least 1 matching category");
        for (JsonNode item : content) {
            assertTrue(item.get("name").asText().toLowerCase().contains(term.toLowerCase()));
        }
    }

    @When("I send a GET request to {string} without a token")
    public void iSendAGetRequestWithoutAToken(String endpoint) throws Exception {
        response = api.get(endpoint);
        jsonBody = mapper.readTree(response.text());
    }

    @When("I send a POST request to {string} with name {string} and null parentId")
    public void iSendAPostRequestWithNameAndNullParentId(String endpoint, String name) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", null);
        response = api.post(endpoint, RequestOptions.create()
                .setHeader("Authorization", "Bearer " + token)
                .setHeader("Content-Type", "application/json")
                .setData(body));
        jsonBody = mapper.readTree(response.text());
        if (response.status() == 201 && jsonBody.has("data") && jsonBody.get("data").has("id")) {
            createdCategoryId = jsonBody.get("data").get("id").asInt();
            createdCategoryIds.add(createdCategoryId);
        }
    }

    @Then("the created category should have name {string} and a positive ID")
    public void theCreatedCategoryShouldHaveNameAndPositiveId(String expectedName) {
        JsonNode data = jsonBody.get("data");
        assertEquals(expectedName, data.get("name").asText());
        assertTrue(data.get("id").asInt() > 0, "Expected data.id to be a positive integer");
    }

    @When("I send a POST request to {string} with name {string} under main category {string}")
    public void iSendAPostRequestWithNameUnderMainCategory(String endpoint, String name, String parentName) throws Exception {
        APIResponse mainRes = api.get("/api/admin/categories/main",
                RequestOptions.create().setHeader("Authorization", "Bearer " + token));
        assertEquals(200, mainRes.status(), "Failed to retrieve main categories");
        JsonNode mainList = mapper.readTree(mainRes.text()).get("data");
        int parentId = -1;
        for (JsonNode item : mainList) {
            if (parentName.equals(item.get("name").asText())) {
                parentId = item.get("id").asInt();
                break;
            }
        }
        assertTrue(parentId > 0, "Main category '" + parentName + "' not found");

        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        response = api.post(endpoint, RequestOptions.create()
                .setHeader("Authorization", "Bearer " + token)
                .setHeader("Content-Type", "application/json")
                .setData(body));
        jsonBody = mapper.readTree(response.text());
        if (response.status() == 201 && jsonBody.has("data") && jsonBody.get("data").has("id")) {
            createdCategoryId = jsonBody.get("data").get("id").asInt();
            createdCategoryIds.add(createdCategoryId);
        }
    }

    @Then("the created category should have name {string} and parent {string}")
    public void theCreatedCategoryShouldHaveNameAndParent(String expectedName, String expectedParent) {
        JsonNode data = jsonBody.get("data");
        assertEquals(expectedName, data.get("name").asText());
        assertEquals(expectedParent, data.get("parentName").asText());
    }

    @Given("I create a temporary category named {string}")
    public void iCreateATemporaryCategoryNamed(String name) throws Exception {
        iSendAPostRequestWithNameAndNullParentId("/api/admin/categories", name);
        assertEquals(201, response.status(), "Failed to create temporary category: " + response.text());
    }

    @When("I send a PUT request to update the created category name to {string}")
    public void iSendAPutRequestToUpdateTheCreatedCategoryNameTo(String newName) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("name", newName);
        body.put("parentId", null);
        response = api.put("/api/admin/categories/" + createdCategoryId, RequestOptions.create()
                .setHeader("Authorization", "Bearer " + token)
                .setHeader("Content-Type", "application/json")
                .setData(body));
        jsonBody = mapper.readTree(response.text());
    }

    @Then("the updated category name should be {string}")
    public void theUpdatedCategoryNameShouldBe(String expectedName) {
        assertEquals(expectedName, jsonBody.get("data").get("name").asText());
    }

    @When("I send a DELETE request for the created category")
    public void iSendADeleteRequestForTheCreatedCategory() throws Exception {
        response = api.delete("/api/admin/categories/" + createdCategoryId,
                RequestOptions.create().setHeader("Authorization", "Bearer " + token));
        jsonBody = mapper.readTree(response.text());
        createdCategoryIds.remove(createdCategoryId);
        createdCategoryId = null;
    }

    @When("I send a GET request for the existing main category {string}")
    public void iSendAGetRequestForTheExistingMainCategory(String name) throws Exception {
        Integer id = findCategoryIdByName(name, true);
        assertTrue(id != null && id > 0, "Main category '" + name + "' not found");
        seededMainId = id;
        iSendAGetRequestTo("/api/admin/categories/" + id);
    }

    @When("I send a DELETE request for the existing main category {string}")
    public void iSendADeleteRequestForTheExistingMainCategory(String name) throws Exception {
        Integer id = findCategoryIdByName(name, true);
        assertTrue(id != null && id > 0, "Main category '" + name + "' not found");
        seededMainId = id;
        iSendADeleteRequestTo("/api/admin/categories/" + id);
    }

    @When("I send a DELETE request to {string}")
    public void iSendADeleteRequestTo(String endpoint) throws Exception {
        response = api.delete(endpoint,
                RequestOptions.create().setHeader("Authorization", "Bearer " + token));
        jsonBody = mapper.readTree(response.text());
    }

    @When("I send a PUT request to {string} with name {string}")
    public void iSendAPutRequestToWithName(String endpoint, String name) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", null);
        response = api.put(endpoint, RequestOptions.create()
                .setHeader("Authorization", "Bearer " + token)
                .setHeader("Content-Type", "application/json")
                .setData(body));
        jsonBody = mapper.readTree(response.text());
    }

    @When("I send a POST request to {string} with name {string} and parentId {int}")
    public void iSendAPostRequestWithNameAndParentId(String endpoint, String name, int parentId) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        response = api.post(endpoint, RequestOptions.create()
                .setHeader("Authorization", "Bearer " + token)
                .setHeader("Content-Type", "application/json")
                .setData(body));
        jsonBody = mapper.readTree(response.text());
    }

    @Then("the API field error for {string} should be {string}")
    public void theApiFieldErrorForShouldBe(String field, String expectedError) {
        assertEquals(expectedError, jsonBody.get("errors").get(field).asText());
    }

    @When("I send a PUT request to {string} with name {string} using a Client token")
    public void iSendAPutRequestUsingAClientToken(String endpoint, String name) throws Exception {
        Map<String, String> clientCreds = Map.of("username", CLIENT_USER, "password", CLIENT_PASS);
        APIResponse loginRes = api.post("/api/client/public/auth/login",
                RequestOptions.create().setData(clientCreds));
        assertEquals(200, loginRes.status(), "Client login failed");
        JsonNode loginBody = mapper.readTree(loginRes.text());
        String clientToken = loginBody.has("data") && loginBody.get("data").has("token")
                ? loginBody.get("data").get("token").asText()
                : loginBody.get("token").asText();

        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", null);
        response = api.put(endpoint, RequestOptions.create()
                .setHeader("Authorization", "Bearer " + clientToken)
                .setHeader("Content-Type", "application/json")
                .setData(body));
        jsonBody = mapper.readTree(response.text());
    }
    @Then("the returned category ID should be {int}")
    public void theReturnedCategoryIdShouldBe(int expectedId) {
        assertEquals(expectedId, jsonBody.get("data").get("id").asInt());
    }

    @Then("the returned category ID should match the existing main category ID")
    public void theReturnedCategoryIdShouldMatchExistingMainCategoryId() {
        assertTrue(seededMainId != null && seededMainId > 0, "Seeded main category ID missing");
        assertEquals(seededMainId.intValue(), jsonBody.get("data").get("id").asInt());
    }

}
