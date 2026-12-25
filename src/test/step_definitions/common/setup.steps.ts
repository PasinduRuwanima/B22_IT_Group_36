// Area: COMMON - non-scored installation smoke check
import { When, Then } from "@cucumber/cucumber";
import assert from "node:assert/strict";
import { apiRequest } from "../../api/common/apiClient";
import { TestWorld } from "../../support/common/world";

When("the setup health check is requested", async function (this: TestWorld) {
  this.lastResponse = await apiRequest(this.api, { method: "GET", url: "/api/health" });
});

Then("the setup health status should be UP", function (this: TestWorld) {
  assert.equal(this.response<{ status: string }>().body.data?.status, "UP", "health status");
});
