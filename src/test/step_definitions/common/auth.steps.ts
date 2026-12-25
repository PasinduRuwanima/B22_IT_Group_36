// Area: COMMON - login prerequisites
import { Given } from "@cucumber/cucumber";
import { TestWorld } from "../../support/common/world";
import { authenticate, startAdminUiSession } from "../../support/common/auth";

Given("the admin is authenticated with the API", async function (this: TestWorld) {
  await authenticate(this, "admin");
});

Given("the client is authenticated with the API", async function (this: TestWorld) {
  await authenticate(this, "client");
});

Given("the admin is logged in to the Admin App", async function (this: TestWorld) {
  await startAdminUiSession(this);
});
