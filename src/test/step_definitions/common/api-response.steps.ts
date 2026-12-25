// Area: COMMON - API assertions
import { Then } from "@cucumber/cucumber";
import assert from "node:assert/strict";
import { TestWorld } from "../../support/common/world";

Then("the response status code should be {int}", function (this: TestWorld, n: number) {
  const r = this.response();
  assert.equal(r.status, n, `HTTP status; body: ${JSON.stringify(r.body)}`);
});

Then("the response should fail with message {string}", function (this: TestWorld, m: string) {
  assert.equal(this.response().body.success, false, "success flag");
  assert.equal(this.response().body.message, m, "response message");
});

Then("the response should be successful with message {string}", function (this: TestWorld, m: string) {
  assert.equal(this.response().body.success, true, "success flag");
  assert.equal(this.response().body.message, m, "response message");
});

Then("the response error for {string} should be {string}", function (this: TestWorld, f: string, m: string) {
  assert.equal(this.response().body.errors?.[f], m, `errors.${f}`);
});

Then("the response should contain an error for {string}", function (this: TestWorld, f: string) {
  assert.ok(this.response().body.errors?.[f]?.trim(), `Missing errors.${f}`);
});
