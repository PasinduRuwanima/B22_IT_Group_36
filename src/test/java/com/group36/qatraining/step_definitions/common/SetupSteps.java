// Area: COMMON - non-scored installation smoke check
package com.group36.qatraining.step_definitions.common;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class SetupSteps {
    private final TestContext ctx;

    public SetupSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("the setup health check is requested")
    public void theSetupHealthCheckIsRequested() {
        ApiResult<HealthData> result = ApiClient.request(
                ctx.api(),
                ApiOptions.of("GET", "/api/health"),
                HealthData.class
        );
        ctx.setLastResponse(result);
    }

    @Then("the setup health status should be UP")
    public void theSetupHealthStatusShouldBeUp() {
        ApiResult<HealthData> result = ctx.response();
        assertNotNull(result.body().getData(), "health data");
        assertEquals("UP", result.body().getData().getStatus(), "health status");
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class HealthData {
        private String status;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
