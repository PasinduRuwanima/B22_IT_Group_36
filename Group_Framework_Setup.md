# Part 1 — Group automation framework setup

**IS4600 · IT Quality Assurance | QA Training App | Cucumber + Playwright + TypeScript**

**Audience:** all six group members. **Finish point:** common framework configured, shared code in place and connectivity smoke test passes. Do not create individual bug features in this part. Jenkins is covered in Part 2 for 224192P.

## 1. What we are building

The original guide uses Cucumber for Gherkin and step definitions, Playwright for API and browser automation, and TypeScript for typing. Keep its separation of concerns: feature → step definition → API client or Page Object → app. Assertions live in steps, not in API clients or Page Objects. Support contains configuration, scenario World, authentication, hooks and fixture helpers. JSON templates live in resources/payloads. The original guide was Plant-specific; this version uses one group repository, one dependency lockfile and a separate folder per assigned module.

## 2. Assign the six modules before writing tests

The names and tags below are proposed conventions; the allocation itself is from QA_Module_Split_6_Members.pdf (pp. 1–2). Agree the folder names before anyone branches.

| Member | Module / folder / tag | Assigned API endpoints |
|---|---|---|
| 1 | Admin Category Management — `category`, `@category` | GET/POST `/api/admin/categories`; GET/PUT/DELETE `/api/admin/categories/{id}` |
| 2 | Registration, Category Lookup & Client Catalog — `catalog-registration`, `@catalog_registration` | POST `/api/client/public/auth/register`; GET `/api/admin/categories/main`, `/api/admin/categories/sub`, `/api/client/public/categories`, `/api/client/public/plants`, `/api/client/public/plants/{id}` |
| 3 | Admin Plant Management — `plant`, `@plant` (224192P) | GET/POST `/api/admin/plants`; GET/PUT/DELETE `/api/admin/plants/{id}` |
| 4 | Inventory & Sales Management — `sales`, `@sales` | GET `/api/admin/plants/in-stock`; GET/POST `/api/admin/sales`; DELETE `/api/admin/sales/{id}` |
| 5 | User Administration, Dashboard & Health — `users-dashboard-health`, `@users_dashboard_health` | GET `/api/admin/users`; PATCH `/api/admin/users/{id}/activate`, `/api/admin/users/{id}/deactivate`; GET `/api/admin/dashboard/summary`, `/api/health` |
| 6 | Client Purchasing & Account Information — `purchasing-account`, `@purchasing_account` | GET `/api/client/plants/{id}/buy-info`, `/api/client/purchases`, `/api/client/me`; POST `/api/client/purchases` |

**29 scored endpoints.** Login/logout are excluded from allocation; login is a prerequisite only. Registration belongs to Member 2. `/api/admin/plants/in-stock` belongs to Member 4, even though its path contains plants. Member 3 may call Category Management to prepare test data, but does not own its test cases. The module allocation describes Task 1's minimum 15 API + 15 UI cases per member; this automation guide focuses on the reported bugs supplied in the upload, not an unseen full manual test sheet.

**Shared ownership:** nominate one maintainer of `common/` configuration, authentication and assertions. Each member owns their feature/step files, module API client and Page Objects. Reuse shared endpoint clients rather than creating competing copies. Coordinate helpers with the endpoint owner (e.g., Member 1 owns Category API even when used for Plant fixtures).

## 3. Prepare the local application and tools (Windows)

Install JDK 21, MySQL 8, Git, a supported Node.js LTS (prefer Node 22/24, verify compatibility with installed Cucumber and Playwright), and VS Code. The original guide recommends the Cucumber (Gherkin) Full Support extension. Verify in PowerShell:

```powershell
java -version
mysql --version
node -v
npm -v
git --version
```

Use the supplied application JAR (not included with these uploads). Create a disposable test schema named `qa_training_app_test` in MySQL, with a dedicated local `qa_user` account that has the application-required permissions on that schema only. Use the app distribution's setup instructions for schema initialization. The original guide says the JAR supports DB_URL, DB_USERNAME, DB_PASSWORD; it defaults to port 3307, while its worked Jenkins setup uses 3306. Adjust to your actual MySQL port. Do not use your shared demonstration database for mutation tests. Configure the local environment and start the app from the directory containing the JAR:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/qa_training_app_test?serverTimezone=UTC'
$env:DB_USERNAME='qa_user'
# Set DB_PASSWORD privately in your terminal, not in Git.
java -jar qa-training-app.jar
```

Set `DB_PASSWORD` before the last command. Wait for the app to start, then in another terminal run `Invoke-RestMethod http://localhost:8080/api/health`. Expect the app to be UP (check the actual `data.status` shape). Open the Admin UI at `/admin`, Client UI at `/client`, and the supplied Swagger UI. The SRS deliberately omits endpoint field details, so use Swagger to confirm exact request/response schemas before implementation. The default test accounts are documented in SRS §3.1; use your actual local credentials. Do not commit passwords.

## 4. Initialize one repository

If using the included starter ZIP, extract it and skip `npm init -y` because the starter contains package.json. Otherwise create an empty folder as follows. Run installation once and commit the resulting package-lock.json so all members use the same versions.

```powershell
mkdir qa-training-tests
cd qa-training-tests
npm init -y
npm install -D @cucumber/cucumber @playwright/test tsx typescript @types/node dotenv cross-env
npx playwright install chromium
```

Cucumber discovers `.feature` files and matches steps. Playwright runs Chromium, sends API requests and supplies UI `expect` assertions. `tsx` loads TypeScript directly, `typescript` and `@types/node` type-check, `dotenv` supplies local settings, `cross-env` supports cross-platform scripts. After the first install, the rest of the group clones the repository and uses `npm ci` followed by `npx playwright install chromium`.

## 5. Create the folder structure

Use the following root-level layout. Every module has the same structure; the ZIP includes the empty directories using `.gitkeep`. You can run the PowerShell commands below from the repository root if starting from scratch.

```text
qa-training-tests/
  package.json  package-lock.json  cucumber.js  tsconfig.json
  .env.example  .env  .gitignore  README.md
  src/test/
    features/api/<module>/
    features/ui/<module>/
    step_definitions/common/
    step_definitions/api/<module>/
    step_definitions/ui/<module>/
    api/common/ and api/<module>/
    ui/common/ and ui/<module>/
    support/common/ and support/<module>/
    resources/payloads/<module>/
  reports/ (generated, not committed)
```

```powershell
$modules = 'category','catalog-registration','plant','sales', `
  'users-dashboard-health','purchasing-account'
$layers = 'features/api','features/ui','step_definitions/api', `
  'step_definitions/ui','api','ui','support','resources/payloads'
foreach ($m in $modules) {
  foreach ($l in $layers) {
    New-Item -ItemType Directory -Force "src/test/$l/$m" | Out-Null
  }
}
foreach ($l in 'features/api','step_definitions','api','ui','support') {
  New-Item -ItemType Directory -Force "src/test/$l/common" | Out-Null
}
New-Item -ItemType Directory -Force reports | Out-Null
```

Module folders lower-case; clients `<module>Api.ts`; Page Objects `<PageName>Page.ts`; step definitions `<module>.steps.ts`; every TypeScript file starts with `// Area: ...`. Use globally distinct step phrases or reuse a common one. Do not load multiple Worlds or duplicate the hooks. Use `@api` or `@ui` at feature level, module + student ID on feature or scenario, `@bug` + bug ID + test-case tag on scenario. `@review` marks uncertain requirements; `@control` marks non-bug reference checks. `@setup` is for non-scored setup only. Cucumber tags should use underscores where IDs have hyphens (`BUG-021` → `@BUG_021`).

## 6. Configure the project

Copy the following files exactly. If you already ran npm install, **merge only the scripts and private/name fields of package.json**; do not replace the dependency list generated by npm. Cucumber loads the shared World and hooks before optional module hooks; it loads step definitions once. Unlike the old guide's overlapping glob, this avoids accidental duplicate registration. Serial execution (`parallel: 0`) is deliberate until the group proves isolation. JUnit reporting is configured now so Jenkins later needs no format change.

### `package.json`

```json
{
  "name": "qa-training-tests",
  "version": "1.0.0",
  "private": true,
  "scripts": {
    "test": "cucumber-js",
    "test:api": "cucumber-js --tags @api",
    "test:ui": "cucumber-js --tags @ui",
    "test:bugs": "cucumber-js --tags \"@bug and not @review\"",
    "test:review": "cucumber-js --tags @review",
    "test:dry": "cucumber-js --dry-run",
    "test:headed": "cross-env HEADLESS=false cucumber-js",
    "typecheck": "tsc -p ."
  }
}
```

### `cucumber.js`

```javascript
// Load the shared World and hooks exactly once, before module hooks.
module.exports = {
  default: {
    paths: ["src/test/features/**/*.feature"],
    requireModule: ["tsx/cjs"],
    require: [
      "src/test/support/common/world.ts",
      "src/test/support/common/hooks.ts",
      "src/test/support/*/hooks.ts",
      "src/test/step_definitions/**/*.ts"
    ],
    parallel: 0,
    format: [
      "progress-bar",
      "html:reports/cucumber-report.html",
      "json:reports/cucumber-report.json",
      "junit:reports/cucumber-junit.xml"
    ],
    formatOptions: { snippetInterface: "async-await" }
  }
};
```

### `tsconfig.json`

```json
{
  "compilerOptions": {
    "target": "es2022", "module": "nodenext",
    "moduleResolution": "nodenext", "strict": true,
    "esModuleInterop": true, "resolveJsonModule": true,
    "skipLibCheck": true, "noEmit": true, "types": ["node"]
  },
  "include": ["src/test/**/*.ts"]
}
```

### `.env.example`

```ini
BASE_URL=http://localhost:8080
ADMIN_USER=admin
ADMIN_PASSWORD=
CLIENT_USER=user
CLIENT_PASSWORD=
HEADLESS=true
# Only enable writes on a dedicated local test database.
ALLOW_TEST_WRITES=false
```

### `.gitignore`

```text
node_modules/
reports/
test-results/
.env
app.pid
app*.log
*.jar
```

Copy `.env.example` to `.env` (`Copy-Item .env.example .env`), enter the two local account passwords, and leave `ALLOW_TEST_WRITES=false` until you have verified the disposable local DB. If using the starter, `npm install -D ...` adds dependency versions to the supplied package.json. Use `.env.example` for version control, never `.env`.

## 7. Implement shared support and API transport

The World is fresh for each scenario. It stores tokens, the last HTTP response, the browser page and a map for module-owned state. Each module registers cleanup functions in the World; common After runs them in reverse order even when a test fails. It captures a screenshot before cleanup, and reports cleanup problems. Do not register a second World in your module. No blanket database deletion: the original Plant-only guide purged sales, plants and categories; in a six-member repository this could destroy another member's fixtures. Use uniquely named records and delete only IDs you created, in reverse dependency order. Guard writes to localhost and a dedicated test schema; `ALLOW_TEST_WRITES` is a safeguard, not proof of database identity.

### `src/test/support/common/config.ts`

```typescript
// Area: COMMON - environment settings
import "dotenv/config";
export const config = {
  baseUrl: process.env.BASE_URL ?? "http://localhost:8080",
  admin: { username: process.env.ADMIN_USER ?? "admin",
    password: process.env.ADMIN_PASSWORD ?? "" },
  client: { username: process.env.CLIENT_USER ?? "user",
    password: process.env.CLIENT_PASSWORD ?? "" },
  headless: process.env.HEADLESS !== "false",
  allowWrites: process.env.ALLOW_TEST_WRITES === "true"
};
export function requireWrites() {
  const url = new URL(config.baseUrl);
  if (!config.allowWrites || !["localhost", "127.0.0.1"].includes(url.hostname))
    throw new Error("Use a dedicated local database; enable ALLOW_TEST_WRITES.");
}
```

### `src/test/api/common/apiClient.ts`

```typescript
// Area: COMMON - transport; no test assertions
import { APIRequestContext } from "@playwright/test";
export interface ApiBody<T = unknown> {
  success: boolean; message: string; data?: T;
  errors?: Record<string, string>;
}
export interface ApiResult<T = unknown> {
  status: number; body: ApiBody<T>;
}
export type Query = Record<string, string | number | boolean>;
export interface ApiOptions {
  method: string; url: string; token?: string;
  body?: object | string; query?: Query;
}
export async function apiRequest<T = unknown>(api: APIRequestContext,
    options: ApiOptions): Promise<ApiResult<T>> {
  const headers: Record<string, string> = { Accept: "application/json" };
  if (options.token) headers.Authorization = `Bearer ${options.token}`;
  if (options.body !== undefined) headers["Content-Type"] = "application/json";
  const res = await api.fetch(options.url, {
    method: options.method, headers, data: options.body,
    params: options.query, failOnStatusCode: false
  });
  const text = await res.text();
  return { status: res.status(), body: (text ? JSON.parse(text) : {}) as ApiBody<T> };
}
```

### `src/test/support/common/world.ts`

```typescript
// Area: COMMON - one World per scenario
import { World, setWorldConstructor, setDefaultTimeout } from "@cucumber/cucumber";
import { APIRequestContext, BrowserContext, Page } from "@playwright/test";
import { ApiResult } from "../../api/common/apiClient";
setDefaultTimeout(120_000);
export class TestWorld extends World {
  api!: APIRequestContext;
  context?: BrowserContext;
  page?: Page;
  adminToken?: string;
  clientToken?: string;
  lastResponse?: ApiResult;
  readonly state = new Map<string, unknown>();
  readonly cleanup: (() => Promise<void>)[] = [];
  get ui(): Page {
    if (!this.page) throw new Error("Tag the scenario @ui");
    return this.page;
  }
  get admin(): string {
    if (!this.adminToken) throw new Error("Authenticate admin first");
    return this.adminToken;
  }
  response<T = unknown>(): ApiResult<T> {
    if (!this.lastResponse) throw new Error("No captured response");
    return this.lastResponse as ApiResult<T>;
  }
}
setWorldConstructor(TestWorld);
```

### `src/test/support/common/hooks.ts`

```typescript
// Area: COMMON - lifecycle and evidence
import { Before, After, AfterAll, Status } from "@cucumber/cucumber";
import { Browser, chromium, request } from "@playwright/test";
import { config } from "./config";
import { TestWorld } from "./world";
let browser: Browser | undefined;
Before(async function (this: TestWorld) {
  this.api = await request.newContext({ baseURL: config.baseUrl });
});
Before({ tags: "@ui" }, async function (this: TestWorld) {
  browser ??= await chromium.launch({ headless: config.headless });
  this.context = await browser.newContext({ baseURL: config.baseUrl,
    viewport: { width: 1280, height: 800 } });
  this.page = await this.context.newPage();
});
After(async function (this: TestWorld, { result }) {
  const problems: string[] = [];
  if (result?.status === Status.FAILED && this.page) {
    try { await this.attach(await this.page.screenshot({ fullPage: true }), "image/png"); }
    catch (e) { problems.push(`Screenshot: ${e}`); }
  }
  for (const clean of [...this.cleanup].reverse()) {
    try { await clean(); } catch (e) { problems.push(`Cleanup: ${e}`); }
  }
  try { await this.context?.close(); } catch (e) { problems.push(String(e)); }
  try { await this.api?.dispose(); } catch (e) { problems.push(String(e)); }
  if (problems.length) {
    await this.attach(problems.join("\n"), "text/plain");
    throw new Error(problems.join("; "));
  }
});
AfterAll(async () => { await browser?.close(); });
```

### `src/test/api/common/authApi.ts`

```typescript
// Area: COMMON - login prerequisites (not scored cases)
import { APIRequestContext } from "@playwright/test";
import { apiRequest } from "./apiClient";
export interface LoginData {
  token: string; expiresAt: string;
  user: { username: string; fullName: string };
}
export function login(api: APIRequestContext, role: "admin" | "client",
    body: { username: string; password: string }) {
  const url = role === "admin" ? "/api/admin/auth/login"
    : "/api/client/public/auth/login";
  return apiRequest<LoginData>(api, { method: "POST", url, body });
}
```

### `src/test/support/common/auth.ts`

```typescript
// Area: COMMON - authenticated scenario state
import { config } from "./config";
import { TestWorld } from "./world";
import { login } from "../../api/common/authApi";
export async function authenticate(world: TestWorld, role: "admin" | "client") {
  if (!config[role].password) throw new Error(`Missing ${role} password`);
  const result = await login(world.api, role, config[role]);
  const data = result.body.data;
  if (result.status !== 200 || !data?.token)
    throw new Error(`${role} login prerequisite failed: HTTP ${result.status}`);
  if (role === "admin") world.adminToken = data.token;
  else world.clientToken = data.token;
  return data;
}
export async function startAdminUiSession(world: TestWorld) {
  const data = await authenticate(world, "admin");
  const session = { token: data.token, expiresAt: data.expiresAt,
    username: data.user.username, fullName: data.user.fullName };
  await world.ui.addInitScript(([key, value]) =>
    window.localStorage.setItem(key, value),
    ["qa.admin.session", JSON.stringify(session)]);
}
```

### `src/test/support/common/payloads.ts`

```typescript
// Area: COMMON - fresh JSON payloads
import { readFileSync } from "node:fs";
import { resolve } from "node:path";
export function loadPayload<T>(file: string): T {
  return JSON.parse(readFileSync(resolve(process.cwd(),
    "src/test/resources/payloads", file), "utf8")) as T;
}
```

### `src/test/step_definitions/common/auth.steps.ts`

```typescript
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
```

The login response shape and Admin localStorage key follow the original guide (pp. 8–10). Check them in Swagger and DevTools if authentication fails. Browser UI login is bypassed here because it is not in the allocated scored scope. Member 6 may add a Client UI session helper once the client localStorage key is verified; do not guess it.

## 8. Add common step definitions and a setup smoke check

API clients return the captured status/body with `failOnStatusCode: false`, so negative scenarios can assert 400/401/403/404/409. The status assertion includes response details to aid debugging. The health smoke check verifies wiring only; Member 5 still owns scored health cases. Shared steps use regular `function (this: TestWorld, ...)`, never an arrow, because Cucumber binds the World as `this`.

### `src/test/step_definitions/common/api-response.steps.ts`

```typescript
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
```

### `src/test/features/api/common/setup.feature`

```gherkin
# Configuration smoke check only; not a scored Module 5 health case.
@api @setup
Feature: Shared framework connectivity
  Scenario: The local training application is reachable
    When the setup health check is requested
    Then the response status code should be 200
    And the setup health status should be UP
```

### `src/test/step_definitions/common/setup.steps.ts`

```typescript
// Area: COMMON - non-scored installation smoke check
import { When, Then } from "@cucumber/cucumber";
import assert from "node:assert/strict";
import { apiRequest } from "../../api/common/apiClient";
import { TestWorld } from "../../support/common/world";
When("the setup health check is requested", async function (this: TestWorld) {
  this.lastResponse = await apiRequest(this.api, { method: "GET", url: "/api/health" });
});
Then("the setup health status should be UP", function (this: TestWorld) {
  assert.equal(this.response<{status: string}>().body.data?.status, "UP", "health status");
});
```

## 9. Run the setup checks

From repository root with the app running:

```powershell
npm run typecheck
npm run test:dry
npx cucumber-js --tags @setup
```

The first checks TypeScript; the second checks that the Gherkin can be mapped to defined steps without executing requests; the third checks actual connectivity. If you have already copied the Part 2 files, dry run discovers those cases too. The setup smoke should produce one passing scenario if the health endpoint and response shape match. The report files are `reports/cucumber-report.html`, `reports/cucumber-report.json` and `reports/cucumber-junit.xml`. Open the HTML report in a browser. Dry-run output is not execution evidence; re-run the real selected tests before submitting reports.

## 10. Group handoff checklist — stop here

- Java, MySQL, Node, Git, Chromium installed; app is reachable on port 8080.
- The six folders, common files, lockfile and `.env.example` are committed. No real credentials are tracked (`git status` and `git check-ignore .env`).
- The module owner, module tag, student tag and endpoint allocation are agreed.
- `npm run typecheck`, `npm run test:dry` and the real `@setup` smoke pass locally. A dry run may discover no tests if the feature is missing.
- Each member creates a feature branch, e.g. `feature/224192P-plant`, and changes their own module. Changes to `common/` and another member's clients require review. Merge before regenerating group reports.
- Use `npx cucumber-js --tags "@plant and @224192P"` for Member 3, and analogous module/student expressions for others; use `npm run test` only for intentional full runs. Never run concurrent mutation suites against the same database until proven safe. Keep `@review` excluded from confirmed bug regression.

Part 1 ends at framework configuration. Part 2 begins with the Plant module's feature files and test-specific clients/helpers, then local execution and Jenkins. A group member can follow Part 1 independently without copying Plant-only code.

### Source basis and verification

Original guide (17 Dec 2026), pp. 1–11, 14–16, 19–24; module allocation pp. 1–2; SRS v2.2 §§2.4, 3, 4, 6–7. This is a proposed implementation adapted from those files, not a live-tested build. The actual JAR, starter ZIP referenced in the old PDF, Swagger and full manual test-case sheet were not uploaded. Node package versions are intentionally not fabricated; generate and commit a lockfile on the actual development machine.
