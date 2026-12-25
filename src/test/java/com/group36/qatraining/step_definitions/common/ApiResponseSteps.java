// Area: COMMON - API assertions
package com.group36.qatraining.step_definitions.common;

import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Then;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ApiResponseSteps {
    private final TestContext ctx;

    public ApiResponseSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Then("the response status code should be {int}")
    public void theResponseStatusCodeShouldBe(int expectedStatus) {
        ApiResult<?> r = ctx.response();
        assertEquals(expectedStatus, r.status(), "HTTP status; body: " + r.rawBody());
    }

    @Then("the response should fail with message {string}")
    public void theResponseShouldFailWithMessage(String message) {
        assertEquals(Boolean.FALSE, ctx.response().body().getSuccess(), "success flag");
        assertEquals(message, ctx.response().body().getMessage(), "response message");
    }

    @Then("the response should be successful with message {string}")
    public void theResponseShouldBeSuccessfulWithMessage(String message) {
        assertEquals(Boolean.TRUE, ctx.response().body().getSuccess(), "success flag");
        assertEquals(message, ctx.response().body().getMessage(), "response message");
    }

    @Then("the response error for {string} should be {string}")
    public void theResponseErrorForShouldBe(String field, String message) {
        Map<String, String> errors = ctx.response().body().getErrors();
        assertNotNull(errors, "Missing errors map");
        assertEquals(message, errors.get(field), "errors." + field);
    }

    @Then("the response should contain an error for {string}")
    public void theResponseShouldContainAnErrorFor(String field) {
        Map<String, String> errors = ctx.response().body().getErrors();
        assertNotNull(errors, "Missing errors map");
        String value = errors.get(field);
        assertTrue(value != null && !value.trim().isEmpty(), "Missing errors." + field);
    }
}
