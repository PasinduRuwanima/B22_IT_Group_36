// Area: PUR - account details test case steps (TC_API_PUR_014 and 015)
package com.group36.qatraining.step_definitions.api.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.purchasing_account.PurchasingApi;
import com.group36.qatraining.api.users_dashboard_health.UsersDashboardHealthApi;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Locale;
import java.util.Map;

import static com.group36.qatraining.support.purchasing_account.PurchasingData.SECOND_USER;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.secondClientToken;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class AccountSteps {
    private final TestContext ctx;

    public AccountSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private JsonNode secondClient() {
        ApiResult<JsonNode> r = UsersDashboardHealthApi.listUsers(
                ctx.api(), ctx.admin(), Map.of("search", SECOND_USER, "size", 100));
        for (JsonNode user : r.body().getData().path("content")) {
            if (SECOND_USER.equals(user.path("username").asText())) {
                return user;
            }
        }
        throw new IllegalStateException("User " + SECOND_USER + " not found: " + r.rawBody());
    }

    private void changeStatus(String action) {
        ApiResult<JsonNode> r = UsersDashboardHealthApi.changeStatus(
                ctx.api(), ctx.admin(), secondClient().path("id").intValue(), action);
        assertEquals(200, r.status(), action + " second client; body: " + r.rawBody());
    }

    @When("the client requests their account details")
    public void ownDetails() {
        ctx.setLastResponse(PurchasingApi.me(ctx.api(), ctx.client()));
    }

    @When("the second client requests their account details")
    public void secondDetails() {
        ctx.setLastResponse(PurchasingApi.me(ctx.api(), secondClientToken(ctx)));
    }

    @When("the admin deactivates the second purchasing client")
    public void deactivate() {
        Config.requireWrites();
        // Later scenarios need this account, so it is made active again even if this one fails.
        ctx.addCleanup(() -> {
            if (!"ACTIVE".equals(secondClient().path("status").asText())) {
                changeStatus("activate");
            }
        });
        changeStatus("deactivate");
    }

    @When("the admin reactivates the second purchasing client")
    public void reactivate() {
        changeStatus("activate");
    }

    @Then("the account details should be:")
    public void details(Map<String, String> expected) {
        ApiResult<JsonNode> r = ctx.response();
        expected.forEach((field, value) ->
                assertEquals(value, r.body().getData().path(field).asText(), "account " + field));
    }

    @Then("the account details should not expose a password")
    public void noPassword() {
        String body = ctx.response().rawBody().toLowerCase(Locale.ROOT);
        assertFalse(body.contains("password") || body.contains("hash"), "credential field in: " + body);
    }
}
