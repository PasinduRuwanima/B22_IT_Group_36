// Area: USR/DSH/HLT - Member 5 API actions and assertions
package com.group36.qatraining.step_definitions.api.users_dashboard_health;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.users_dashboard_health.UsersDashboardHealthApi;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.support.users_dashboard_health.ClientAccounts;
import com.group36.qatraining.support.users_dashboard_health.DatabaseService;
import com.group36.qatraining.support.users_dashboard_health.ResponseHeaders;
import com.group36.qatraining.support.users_dashboard_health.StoreFixture;
import com.microsoft.playwright.APIRequestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UsersDashboardHealthApiSteps {
    private static final String CLIENT_TOKEN = "users_dashboard_health.clientToken";

    private final TestContext ctx;

    public UsersDashboardHealthApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private APIRequestContext api() {
        return ResponseHeaders.recordingApi(ctx);
    }

    private JsonNode data() {
        ApiResult<JsonNode> r = ctx.response();
        assertTrue(r.body().getData() != null, "data is missing; body: " + r.rawBody());
        return r.body().getData();
    }

    private JsonNode content() {
        JsonNode content = data().path("content");
        assertTrue(content.isArray(), "data.content is not a list; body: " + ctx.response().rawBody());
        return content;
    }

    private List<String> returnedUsernames() {
        return content().findValuesAsText("username");
    }

    // ---- User Management ----

    @When("the admin requests the user list without parameters")
    public void listUsers() {
        ctx.setLastResponse(UsersDashboardHealthApi.listUsers(api(), ctx.admin(), null));
    }

    @When("the admin requests the user list with {word} {string}")
    public void listUsersWith(String parameter, String value) {
        ctx.setLastResponse(UsersDashboardHealthApi.listUsers(api(), ctx.admin(), Map.of(parameter, value)));
    }

    @When("the client requests the admin user list")
    public void listUsersAsClient() {
        ctx.setLastResponse(UsersDashboardHealthApi.listUsers(api(), ctx.client(), null));
    }

    @When("the admin sends a request to {word} client {string}")
    public void changeClientStatus(String action, String username) {
        int id = ClientAccounts.find(ctx, username).path("id").intValue();
        ctx.setLastResponse(UsersDashboardHealthApi.changeStatus(api(), ctx.admin(), id, action));
    }

    @When("the admin sends a request to deactivate their own admin account")
    public void deactivateAdmin() {
        // The shared LoginData has no id field, so read data.user.id from the raw login response.
        ApiResult<JsonNode> login = ApiClient.request(
                ctx.api(),
                ApiOptions.of("POST", "/api/admin/auth/login").body(Map.of(
                        "username", Config.adminUsername(),
                        "password", Config.adminPassword())),
                JsonNode.class
        );
        JsonNode id = login.body().getData().path("user").path("id");
        if (!id.isIntegralNumber()) {
            throw new IllegalStateException("Admin ID missing in login response");
        }
        ctx.setLastResponse(UsersDashboardHealthApi.changeStatus(api(), ctx.admin(), id.intValue(), "deactivate"));
    }

    @Given("client {string} holds a token issued before deactivation")
    public void clientHoldsToken(String username) {
        ctx.state().put(CLIENT_TOKEN, ClientAccounts.login(ctx, username));
    }

    @When("the earlier client token is used to request the client profile")
    public void useEarlierToken() {
        String token = (String) ctx.state().get(CLIENT_TOKEN);
        ctx.setLastResponse(UsersDashboardHealthApi.clientProfile(api(), token));
    }

    @Then("the module response should be JSON")
    public void responseIsJson() {
        String contentType = ResponseHeaders.contentType(ctx);
        assertTrue(contentType.startsWith("application/json"), "Content-Type: " + contentType);
    }

    @Then("the module response should not contain a data field")
    public void noDataField() throws JsonProcessingException {
        String raw = ctx.response().rawBody();
        assertFalse(ApiClient.mapper().readTree(raw).has("data"), "data should be omitted; body: " + raw);
    }

    @Then("the returned users should be the newest client accounts with default paging")
    public void defaultList() {
        List<String> all = ClientAccounts.usernames(ClientAccounts.allClients(ctx));
        assertEquals(all.subList(0, Math.min(10, all.size())), returnedUsernames(), "users on page 1");
        assertEquals(1, data().path("page").intValue(), "data.page");
        assertEquals(10, data().path("size").intValue(), "data.size");
        assertEquals(all.size(), data().path("totalElements").intValue(), "data.totalElements");
        assertEquals((all.size() + 9) / 10, data().path("totalPages").intValue(), "data.totalPages");
    }

    @Then("every returned user should have role {string} and a UTC registration date")
    public void rolesAndDates(String role) {
        for (JsonNode user : content()) {
            assertEquals(role, user.path("role").asText(), "role of " + user);
            assertTrue(user.path("registeredAt").asText().matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?Z"),
                    "registeredAt of " + user);
        }
    }

    @Then("no returned user should be {string}")
    public void notReturned(String username) {
        assertFalse(returnedUsernames().contains(username), username + " was returned: " + returnedUsernames());
    }

    @Then("the clients should be registered from newest to oldest as:")
    public void registrationOrder(List<String> expected) {
        List<String> order = ClientAccounts.usernames(ClientAccounts.allClients(ctx)).stream()
                .filter(expected::contains).toList();
        assertEquals(expected, order, "client accounts, newest first");
    }

    @Then("only the inactive clients should be returned, including {string}")
    public void onlyInactive(String username) {
        List<String> inactive = ClientAccounts.usernames(
                ClientAccounts.withStatus(ClientAccounts.allClients(ctx), "INACTIVE"));
        assertEquals(inactive.subList(0, Math.min(10, inactive.size())), returnedUsernames(), "returned users");
        assertTrue(returnedUsernames().contains(username), username + " is missing");
        for (JsonNode user : content()) {
            assertEquals("INACTIVE", user.path("status").asText(), "status of " + user);
        }
        assertEquals(inactive.size(), data().path("totalElements").intValue(), "data.totalElements");
    }

    @Then("only user {string} should be returned")
    public void onlyUser(String username) {
        assertEquals(List.of(username), returnedUsernames(), "returned users");
        assertEquals(1, data().path("totalElements").intValue(), "data.totalElements");
    }

    @Then("the returned user record should be {string} with status {string} and role {string}")
    public void userRecord(String username, String status, String role) {
        assertEquals(username, data().path("username").asText(), "data.username");
        assertEquals(status, data().path("status").asText(), "data.status");
        assertEquals(role, data().path("role").asText(), "data.role");
    }

    @Then("the returned user record should keep full name {string} and email {string}")
    public void userDetails(String fullName, String email) {
        assertEquals(fullName, data().path("fullName").asText(), "data.fullName");
        assertEquals(email, data().path("email").asText(), "data.email");
    }

    @Then("client {string} should have status {string} in the user list")
    public void statusInList(String username, String status) {
        assertEquals(status, ClientAccounts.find(ctx, username).path("status").asText(), "status of " + username);
    }

    // ---- Dashboard ----

    @When("the admin requests the dashboard summary")
    public void dashboardSummary() {
        ctx.setLastResponse(UsersDashboardHealthApi.dashboardSummary(api(), ctx.admin()));
    }

    @When("the dashboard summary is requested with token {string}")
    public void dashboardSummaryWithToken(String token) {
        ctx.setLastResponse(UsersDashboardHealthApi.dashboardSummary(api(), token));
    }

    @Then("the dashboard summary should match the store records")
    public void summaryMatchesStore() {
        StoreFixture.Totals expected = StoreFixture.of(ctx).expected();
        assertEquals(expected.mainCategories(), number("categories", "mainCategories"), "categories.mainCategories");
        assertEquals(expected.subCategories(), number("categories", "subCategories"), "categories.subCategories");
        assertEquals(expected.plants(), number("plants", "total"), "plants.total");
        assertEquals(expected.lowStock(), number("plants", "lowStock"), "plants.lowStock");
        assertEquals(expected.sales(), number("sales", "total"), "sales.total");
        assertEquals(0, expected.revenue().compareTo(data().path("sales").path("revenue").decimalValue()),
                "sales.revenue expected " + expected.revenue() + " but was " + data().path("sales").path("revenue"));
    }

    @Then("the dashboard summary user counts should match the client accounts")
    public void summaryMatchesUsers() {
        List<JsonNode> clients = ClientAccounts.allClients(ctx);
        assertEquals(clients.size(), number("users", "total"), "users.total");
        assertEquals(ClientAccounts.withStatus(clients, "ACTIVE").size(), number("users", "active"), "users.active");
        assertEquals(ClientAccounts.withStatus(clients, "INACTIVE").size(), number("users", "inactive"), "users.inactive");
    }

    private int number(String group, String field) {
        JsonNode value = data().path(group).path(field);
        assertTrue(value.isIntegralNumber(), group + "." + field + " is not a whole number: " + value);
        return value.intValue();
    }

    // ---- Health ----

    @Given("the database service can be stopped and started by the tests")
    public void databaseControl() {
        DatabaseService.requireControl();
    }

    @Given("the database service is stopped while the application is running")
    public void stopDatabase() {
        ctx.addCleanup(() -> {
            if (UsersDashboardHealthApi.health(ctx.api()).status() != 200) {
                DatabaseService.start();
                if (DatabaseService.waitUntilUp(ctx).status() != 200) {
                    throw new IllegalStateException("The database did not come back; start MySQL manually");
                }
            }
        });
        DatabaseService.stop();
    }

    @When("the health endpoint is requested without a token")
    public void health() {
        ctx.setLastResponse(UsersDashboardHealthApi.health(api()));
    }

    @When("the database service is started again and the health endpoint recovers")
    public void restartDatabase() {
        DatabaseService.start();
        ctx.setLastResponse(DatabaseService.waitUntilUp(ctx));
    }

    @Then("the health data should show status {string} and database {string}")
    public void healthData(String status, String database) {
        assertEquals(status, data().path("status").asText(), "data.status");
        assertEquals(database, data().path("database").asText(), "data.database");
    }
}
