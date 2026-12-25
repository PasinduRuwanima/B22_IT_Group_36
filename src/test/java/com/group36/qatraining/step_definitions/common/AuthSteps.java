// Area: COMMON - login prerequisites
package com.group36.qatraining.step_definitions.common;

import com.group36.qatraining.support.common.AuthHelper;
import com.group36.qatraining.support.common.TestContext;
import io.cucumber.java.en.Given;

public class AuthSteps {
    private final TestContext ctx;

    public AuthSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the admin is authenticated with the API")
    public void theAdminIsAuthenticatedWithTheApi() {
        AuthHelper.authenticate(ctx, "admin");
    }

    @Given("the client is authenticated with the API")
    public void theClientIsAuthenticatedWithTheApi() {
        AuthHelper.authenticate(ctx, "client");
    }

    @Given("the admin is logged in to the Admin App")
    public void theAdminIsLoggedInToTheAdminApp() {
        AuthHelper.startAdminUiSession(ctx);
    }
}
