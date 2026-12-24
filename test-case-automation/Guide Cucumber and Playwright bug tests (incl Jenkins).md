# Guide: writing bug tests with Cucumber and Playwright

Dec 17, 2026 · Sahan Tharaka

This guide walks you from an empty folder to running, reported tests for your Plant Management bugs. It follows the same structure and rules as your teammate’s reference project, but uses **Cucumber + Playwright** instead of Cypress.

Every piece of code below comes from a working example project. I ran it against the real QA Training App: with the planted bugs on, all 8 bug scenarios **fail**, and with `TRAINING_BUGS=none` all 8 **pass**. That is exactly how a bug test should behave. The full example is in the project files as `bug-tests/plant-bug-tests-starter.zip`, so you can compare your files with it at any step.

Worked examples used throughout: **BUG-001** (price 0 accepted, API and UI). **BUG-002** (Low badge at quantity 5, UI) and **BUG-003** (page 2 skips a record, API) are shown more briefly.

## 1. The idea in one picture

Every test goes through the same four layers. Each layer has one job:

| Layer | Folder | Its only job |
| --- | --- | --- |
| Feature file | `features/` | Says **what** is tested, in plain Gherkin. No code. |
| Step definitions | `step_definitions/` | Glue: turns each Gherkin line into calls, and holds **all the assertions**. |
| API clients | `api/` | Send one HTTP request and return the result. **Never assert.** |
| Page Objects | `ui/` | Find elements and click or type. **Never assert.** |
| Support | `support/` | World (shared state), hooks (setup and clean-up), test-data helpers, config. |
| Resources | `resources/payloads/` | JSON request templates, so no payload is hard-coded. |

Flow: **feature file → step definition → API client or Page Object → app**.

## 2. What you need installed

1. **Java 21** and **MySQL 8**, to run the app (you already have these from the bug-finding task).
2. **Node.js 20 or newer** (`node -v` to check).
3. **VS Code** with the “Cucumber (Gherkin) Full Support” extension, so feature files are coloured and you can Ctrl+click a step to jump to its code.

## 3. Create the project

In an empty folder (for example `plant-bug-tests`):

```bash
npm init -y
npm install -D @cucumber/cucumber @playwright/test tsx typescript @types/node dotenv cross-env
npx playwright install chromium
```

What each package is for:

| Package | Why |
| --- | --- |
| `@cucumber/cucumber` | Runs the `.feature` files and matches steps to code |
| `@playwright/test` | Browser automation (`chromium`), the API client (`request`) and `expect` for UI checks |
| `tsx` | Lets Cucumber load TypeScript files directly, with no build step |
| `typescript`, `@types/node` | Type checking (`npm run typecheck`) |
| `dotenv` | Reads passwords and URLs from `.env` |
| `cross-env` | Sets `HEADLESS=false` in an npm script on Windows too |

## 4. Create the folder structure

Same rule as the reference project: **every layer has one subfolder per module, plus `common/`**. Your module is `plant`.

```text
plant-bug-tests/
├─ package.json  cucumber.js  tsconfig.json  .env.example  .env  .gitignore  README.md
└─ src/test/
   ├─ features/
   │  ├─ api/plant/plant-bugs.feature
   │  └─ ui/plant/plant-bugs.feature
   ├─ step_definitions/
   │  ├─ common/        auth.steps.ts  api-response.steps.ts  testdata.steps.ts
   │  ├─ api/plant/     plant.steps.ts
   │  └─ ui/plant/      plant.steps.ts
   ├─ api/
   │  ├─ common/        apiClient.ts
   │  ├─ admin/         adminAuthApi.ts
   │  ├─ client-auth/   clientAuthApi.ts
   │  ├─ category/      categoryApi.ts
   │  ├─ sales/         salesApi.ts
   │  └─ plant/         plantApi.ts
   ├─ ui/
   │  ├─ common/        (shared components, e.g. a confirm dialog)
   │  └─ plant/         PlantListPage.ts  PlantFormPage.ts
   ├─ support/
   │  ├─ common/        config.ts  world.ts  hooks.ts  auth.ts  payloads.ts
   │  ├─ category/      categoryData.ts
   │  ├─ sales/         salesData.ts
   │  └─ plant/         plantData.ts  hooks.ts
   └─ resources/payloads/
      ├─ category/category.json
      └─ plant/plant.json
```

Create all the folders in one go (Git Bash, macOS or Linux):

```bash
mkdir -p src/test/{features/{api,ui}/plant,step_definitions/{common,api/plant,ui/plant},api/{common,admin,client-auth,category,sales,plant},ui/{common,plant},support/{common,category,sales,plant},resources/payloads/{plant,category}}
```

Naming rules (from the reference project): module folders are lower-case (`plant`); API clients are `<module>Api.ts`; Page Objects are `<PageName>Page.ts` in PascalCase; steps are `<module>.steps.ts`. Every `.ts` file starts with a one-line `// Area: …` header comment saying what it is for.

## 5. Configuration files

### `package.json` scripts

```json
"scripts": {
  "test": "cucumber-js",
  "test:api": "cucumber-js --tags @api",
  "test:ui": "cucumber-js --tags @ui",
  "test:bugs": "cucumber-js --tags @bug",
  "test:dry": "cucumber-js --dry-run",
  "test:headed": "cross-env HEADLESS=false cucumber-js",
  "typecheck": "tsc -p ."
}
```

### `cucumber.js` (Cucumber’s settings)

```javascript
module.exports = {
  default: {
    paths: ["src/test/features/**/*.feature"],
    requireModule: ["tsx/cjs"],               // load .ts files directly
    require: [
      "src/test/support/common/**/*.ts",      // World + shared hooks: must load FIRST
      "src/test/support/**/*.ts",             // module hooks and data helpers
      "src/test/step_definitions/**/*.ts",
    ],
    format: [
      "progress-bar",
      "html:reports/cucumber-report.html",
      "json:reports/cucumber-report.json",
    ],
    formatOptions: { snippetInterface: "async-await" },
  },
};
```

The order of `require` matters: Cucumber runs `Before` hooks in the order their files load and `After` hooks in reverse. Loading `support/common` first means the API context exists before the plant clean-up hook uses it, and is closed only after it.

### `tsconfig.json`

```json
{
  "compilerOptions": {
    "target": "es2022",
    "module": "nodenext",
    "moduleResolution": "nodenext",
    "strict": true,
    "esModuleInterop": true,
    "resolveJsonModule": true,
    "skipLibCheck": true,
    "noEmit": true,
    "types": ["node"]
  },
  "include": ["src/test/**/*.ts"]
}
```

### `.env.example`, `.env` and `.gitignore`

Passwords never go in code. `.env.example` is committed as a template, `.env` holds your real values and is git-ignored. (This fixes a weak spot in the reference project, which hardcoded the passwords.)

```dotenv
# .env.example
BASE_URL=http://localhost:8080
ADMIN_USER=admin
ADMIN_PASSWORD=
CLIENT_USER=user
CLIENT_PASSWORD=
HEADLESS=true
```

```gitignore
# .gitignore
node_modules/
reports/
test-results/
.env
```

## 6. Support layer: config, World and hooks

### `support/common/config.ts`

Reads `.env` once. Everything else imports `config` and never touches `process.env`.

```typescript
import "dotenv/config";

function required(name: string): string {
  const value = process.env[name];
  if (!value) throw new Error(`Missing setting ${name}. Copy .env.example to .env and fill it in.`);
  return value;
}

export const config = {
  baseUrl: process.env.BASE_URL ?? "http://localhost:8080",
  admin: { username: process.env.ADMIN_USER ?? "admin", password: required("ADMIN_PASSWORD") },
  client: { username: process.env.CLIENT_USER ?? "user", password: required("CLIENT_PASSWORD") },
  headless: process.env.HEADLESS !== "false",
  browserChannel: process.env.BROWSER_CHANNEL || undefined, // "chrome" to use installed Chrome
  maxPageSize: 100,
};
```

### `support/common/world.ts` (shared state for one scenario)

Cypress kept state in aliases. In Cucumber the **World** does that: Cucumber creates a fresh World object for every scenario, and every step gets it as `this`. It holds the page, the API context, the tokens, the last response, and the real IDs of the data the scenario created, so feature files can use names and never IDs.

```typescript
import { IWorldOptions, setDefaultTimeout, setWorldConstructor, World } from "@cucumber/cucumber";
import { APIRequestContext, Browser, BrowserContext, Page } from "@playwright/test";
import { ApiResult } from "../../api/common/apiClient";

setDefaultTimeout(30 * 1000);

export class TestWorld extends World {
  api!: APIRequestContext;
  browser?: Browser;
  context?: BrowserContext;
  page?: Page;
  adminToken?: string;
  clientToken?: string;
  lastResponse?: ApiResult;
  readonly categoryIds = new Map<string, number>();
  readonly plantIds = new Map<string, number>();

  constructor(options: IWorldOptions) {
    super(options);
  }

  get ui(): Page {
    if (!this.page) throw new Error("No browser page. Tag the scenario with @ui.");
    return this.page;
  }

  categoryId(name: string): number { /* get from map, or throw a clear error */ }
  plantId(name: string): number { /* same */ }
  response<T = unknown>(): ApiResult<T> { /* lastResponse, or throw a clear error */ }
}

setWorldConstructor(TestWorld);
```

The helper getters throw a **clear message** when something is missing (for example `“Plant "Jade Pot" was not created in this scenario.”`) instead of a confusing “cannot read properties of undefined”. The full file is in the starter zip.

### `support/common/hooks.ts`

- `Before` (every scenario): open a Playwright API context with the base URL.
- `Before` for `@ui` scenarios: open a new browser context and page (1280x800, same everywhere). The browser itself is launched once, the first time a UI scenario needs it.
- `After` for `@ui`: if the scenario failed, attach a full-page **screenshot** to the report, then close the context.
- `After` (every scenario): dispose of the API context.

```typescript
Before(async function (this: TestWorld) {
  this.api = await request.newContext({ baseURL: config.baseUrl });
});

Before({ tags: "@ui" }, async function (this: TestWorld) {
  this.browser = await sharedBrowser();
  this.context = await this.browser.newContext({
    baseURL: config.baseUrl,
    viewport: { width: 1280, height: 800 },
  });
  this.page = await this.context.newPage();
});

After({ tags: "@ui" }, async function (this: TestWorld, { result }) {
  if (result?.status === Status.FAILED && this.page) {
    this.attach(await this.page.screenshot({ fullPage: true }), "image/png");
  }
  await this.context?.close();
});
```

### `support/common/auth.ts` (login as a precondition)

Login is a precondition, not the thing under test, so it is done through the API. For UI tests the token is put into the browser’s `localStorage` under the key the Admin App reads (`qa.admin.session`), before the first page loads. The UI login page is never clicked, which keeps the tests fast and stable.

```typescript
export async function startAdminUiSession(page: Page, login: LoginData): Promise<void> {
  const session = {
    token: login.token,
    expiresAt: login.expiresAt,
    username: login.user.username,
    fullName: login.user.fullName,
  };
  await page.addInitScript(
    ([key, value]) => window.localStorage.setItem(key, value),
    ["qa.admin.session", JSON.stringify(session)],
  );
}
```

### `support/plant/hooks.ts` (clean data before and after)

The app has no reset endpoint, so every `@plant` scenario empties the store before and after itself: delete all sales, then plants, then categories (in that order, because sales block plant deletion and plants block category deletion). The `After` hook runs even when the scenario fails, so tests never depend on each other’s leftovers and can run in any order.

```typescript
async function resetPlantData(this: TestWorld): Promise<void> {
  const login = await loginAsAdmin(this);
  await purgePlantData(this, login.token);
}

Before({ tags: "@plant" }, resetPlantData);
After({ tags: "@plant" }, resetPlantData);
```

Use a local database you don’t mind wiping. Never point the tests at shared data.

## 7. API layer

### `api/common/apiClient.ts` (the single request specification)

One function sends every request. It adds the `Accept`, `Content-Type` and `Authorization: Bearer` headers, sets `failOnStatusCode: false` so 4xx answers can be tested, and returns a plain `{ status, body }` object. That follows the lecturer’s rule from the reference project: **capture the response first, assert separately**.

```typescript
export interface ApiBody<T = unknown> {
  success: boolean;
  message: string;
  data?: T;
  errors?: Record<string, string>;
}

export interface ApiResult<T = unknown> {
  status: number;
  body: ApiBody<T>;
}

export async function apiRequest<T = unknown>(
  api: APIRequestContext,
  options: ApiRequestOptions,
): Promise<ApiResult<T>> {
  const headers: Record<string, string> = { Accept: "application/json" };
  if (options.token) headers.Authorization = `Bearer ${options.token}`;
  if (options.body !== undefined) headers["Content-Type"] = "application/json";

  const response = await api.fetch(options.url, {
    method: options.method,
    headers,
    data: options.body,
    params: options.query,
    failOnStatusCode: false,
  });
  const text = await response.text();
  return { status: response.status(), body: (text ? JSON.parse(text) : {}) as ApiBody<T> };
}
```

### `api/plant/plantApi.ts` (one client per endpoint group)

Typed models plus one method per endpoint, exported as a single shared instance. No assertions.

```typescript
export interface Plant {
  id: number;
  name: string;
  categoryId: number;
  categoryName: string;
  parentCategoryId: number | null;
  parentCategoryName: string | null;
  price: number;
  quantity: number;
  lowStock: boolean;
}

export interface PlantRequest {
  name: string;
  categoryId: number;
  price: number;
  quantity: number;
}

class PlantApi {
  private readonly basePath = "/api/admin/plants";

  create(api: APIRequestContext, token: string, body: PlantRequest | string) {
    return apiRequest<Plant>(api, { method: "POST", url: this.basePath, token, body });
  }
  getById(api, token, id)       { /* GET    /api/admin/plants/{id} */ }
  update(api, token, id, body)  { /* PUT    /api/admin/plants/{id} */ }
  remove(api, token, id)        { /* DELETE /api/admin/plants/{id} */ }
  list(api, token, query = {})  { /* GET    /api/admin/plants?page=&size=&sortBy=&sortDir=&search= */ }
}

export const plantApi = new PlantApi();
```

Note: list pages in this app start at **1**, not 0 (`page=0` returns “Page must be 1 or greater”). You also need small clients for admin login, client login, categories (create, list, remove) and sales (list, remove, for clean-up). They follow the same pattern; copy them from the starter zip.

## 8. Test data: payload templates and helpers

### `resources/payloads/plant/plant.json`

```json
{
  "name": "",
  "categoryId": 0,
  "price": 100,
  "quantity": 10
}
```

`support/common/payloads.ts` reads a template with `loadPayload<T>("plant/plant.json")` and returns a fresh copy each time. Steps fill in only the values the test case is about.

### `support/plant/plantData.ts`

- `createPlant(world, token, name, categoryName, overrides)` builds a body from the template, POSTs it, throws `Precondition failed: …` if it doesn’t get 201, and stores the new ID under the plant’s name.
- `rawPlantBody(name, categoryId, price, quantity)` writes the price **exactly as typed** in the feature file. This matters for BUG-001: in JavaScript `0.00` and `-0` both become `0`, but the bug report says those exact values are accepted, so the test must send them exactly.

```typescript
export function rawPlantBody(name: string, categoryId: number, price: string, quantity: number): string {
  const template = loadPayload<PlantRequest>("plant/plant.json");
  return JSON.stringify({ ...template, name, categoryId, price: "__PRICE__", quantity })
    .replace('"__PRICE__"', price);
}
```

- `purgePlantData` deletes sales, plants and categories in a loop until each list is empty.

## 9. Feature files

### Rules

- One feature file per module per layer, for example `features/api/plant/plant-bugs.feature`.
- A header comment naming the area, the SRS section and the bug IDs.
- A feature-level tag for the layer: `@api` or `@ui`. The `@ui` tag is what opens a browser.
- A `Feature:` with a short user story (“As an Admin, I … so that …”).
- A `Background:` for the login and the base categories.
- **One scenario = one test case.** Each scenario has the tags `@plant @bug @BUG_00x @TC_…`. Use your team’s test case ID scheme. The examples here use `@TC_API_BUG_001_01`.
- Scenario titles are full sentences of the form “Admin cannot … when …”.
- **A bug test asserts the correct behaviour from the SRS**, not what the app does now. It fails while the bug exists and passes once it is fixed.
- For the same check with different values, use a `Scenario Outline` with **one `Examples:` block per test case**, so each row keeps its own TC tag.
- Use names, never IDs. Create preconditions with data tables.

### Worked example: BUG-001 in `features/api/plant/plant-bugs.feature`

```gherkin
# Area: PLT - Plant Management (SRS 6.4) - automated tests for reported bugs.
# Each scenario checks the CORRECT behaviour from the SRS, so it FAILS while the bug is present.

@api
Feature: Plant Management API - reported bugs
  As an Admin, I manage plants through the Admin API,
  so that only valid plants are stored and every plant can be found in the list.

  Background:
    Given the admin is authenticated with the API
    And the following categories exist:
      | name   | parent |
      | Indoor |        |
      | Cactus | Indoor |

  @plant @bug @BUG_001
  Scenario Outline: Admin cannot create a plant via API when the price is zero written as <price>
    When the admin creates a plant via API named "<name>" in category "Cactus" with price <price> and quantity 5
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And exactly 0 plants named "<name>" should exist

    @TC_API_BUG_001_01
    Examples:
      | name      | price |
      | Zero Mint | 0     |

    @TC_API_BUG_001_02
    Examples:
      | name            | price |
      | Zero Point Fern | 0.00  |

    @TC_API_BUG_001_03
    Examples:
      | name           | price |
      | Minus Zero Ivy | -0    |

  @plant @bug @BUG_001 @TC_API_BUG_001_04
  Scenario: Admin cannot update a plant's price to zero via API
    Given the following plants exist:
      | name     | category | price | quantity |
      | Jade Pot | Cactus   | 12.50 | 5        |
    When the admin updates plant "Jade Pot" via API with price 0
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And plant "Jade Pot" should still have price 12.50
```

Notice the last line of each scenario. A good bug test also checks the **side effect**: nothing was saved, or the old value is still there. The status code alone is not enough.

### Second example: BUG-003 (pagination)

```gherkin
  @plant @bug @BUG_003 @TC_API_BUG_003_01
  Scenario: Admin gets the 6th plant on page 2 when listing plants 5 per page via API
    Given the following plants exist:
      | name    | category | price | quantity |
      | Plant A | Cactus   | 10.00 | 10       |
      | Plant B | Cactus   | 10.00 | 10       |
      | Plant C | Cactus   | 10.00 | 10       |
      | Plant D | Cactus   | 10.00 | 10       |
      | Plant E | Cactus   | 10.00 | 10       |
      | Plant F | Cactus   | 10.00 | 10       |
      | Plant G | Cactus   | 10.00 | 10       |
    When the admin lists page 2 of the plants with 5 per page sorted by "name" in "asc" order
    Then the response status code should be 200
    And the response should be successful with message "Plants retrieved successfully"
    And the listed plant names should be, in order:
      | name    |
      | Plant F |
      | Plant G |
```

With the bug present, page 2 returns only `Plant G`. The failure message in the report shows exactly that.

## 10. Step definitions

### Rules

- `Given`, `When` and `Then` sections, each marked with a `// ---- When ----` comment.
- `When` steps call the API client and store the result in `this.lastResponse`.
- `Then` steps do the asserting. For API results use `assert` from `node:assert/strict`, with a label on every assertion. For UI checks use Playwright’s `expect`, which retries until the page settles.
- Write every step function as `async function (this: TestWorld, …)`, **never an arrow function**. Arrow functions don’t get the World as `this`.
- **Search `step_definitions/common` before writing a step.** A duplicate step definition makes Cucumber stop with an “ambiguous step” error, and it costs marks.
- No hard-coded values. Everything comes from the feature file, the payload templates or `config`.

### Shared steps (`step_definitions/common`)

| File | Steps |
| --- | --- |
| `auth.steps.ts` | `the admin is authenticated with the API`, `the client is authenticated with the API`, `the admin is logged in to the Admin App` |
| `test-data.steps.ts` | `the following categories exist:`, `the following plants exist:`, `plant {string} belongs to category {string}` |
| `api-response.steps.ts` | `the response status code should be {int}`, `… successful with message {string}`, `… fail with message {string}`, `the response error for {string} should be {string}` |

```typescript
// step_definitions/common/api-response.steps.ts
Then("the response status code should be {int}", function (this: TestWorld, expected: number) {
  const { status, body } = this.response();
  assert.equal(status, expected, `HTTP status code (body: ${JSON.stringify(body)})`);
});

Then("the response error for {string} should be {string}", function (this: TestWorld, field: string, error: string) {
  const { body } = this.response();
  assert.ok(body.errors, `response has no 'errors' object (body: ${JSON.stringify(body)})`);
  assert.equal(body.errors[field], error, `validation error for field '${field}'`);
});
```

Putting the response body into the status-code message means a failure tells you _why_ at once. For BUG-001 the report shows `201 !== 400` together with `"Plant created successfully"` and `"price":0`.

### Module steps (`step_definitions/api/plant/plant.steps.ts`)

```typescript
When(
  "the admin creates a plant via API named {string} in category {string} with price {word} and quantity {int}",
  async function (this: TestWorld, name: string, category: string, price: string, quantity: number) {
    const body = rawPlantBody(name, this.categoryId(category), price, quantity);
    this.lastResponse = await plantApi.create(this.api, this.adminToken!, body);
  },
);

Then("exactly {int} plant(s) named {string} should exist", async function (this: TestWorld, count: number, name: string) {
  const list = await plantApi.list(this.api, this.adminToken!, { size: config.maxPageSize });
  const matches = (list.body.data?.content ?? []).filter((p) => p.name.toLowerCase() === name.toLowerCase());
  assert.equal(matches.length, count, `plants named "${name}" (any letter case)`);
});

Then("plant {string} should still have price {word}", async function (this: TestWorld, name: string, price: string) {
  const result = await plantApi.getById(this.api, this.adminToken!, this.plantId(name));
  assert.equal(result.status, 200, "HTTP status of follow-up GET");
  assert.equal(result.body.data?.price, Number(price), `saved price of "${name}"`);
});
```

The price uses `{word}`, not `{float}`, so `0.00` and `-0` reach `rawPlantBody` as typed. `plant(s)` makes the `s` optional, so “exactly 0 plants” and “exactly 1 plant” both match.

Tip: write the feature file first, then run `npm run test:dry`. Cucumber prints a readymade code snippet for every step that has no definition yet.

## 11. UI layer: Page Objects

### Rules

- One class per page. The constructor takes the Playwright `page`.
- **Locators are private** fields, using `getByTestId("…")`. The app already has `data-testid` attributes, so use those rather than CSS classes or text where you can.
- Public methods are either **actions** (`openAdd`, `fill`, `save`) or **element getters** that return a `Locator` (`fieldError("price")`, `lowStockBadge(name)`).
- **No assertions** in Page Objects. They return Locators and the steps assert on them.
- No `waitForTimeout`. Wait for an element (`waitFor`) or for the API response the page makes (`waitForResponse`).
- Find rows by the plant’s exact name, never by row number.

### `ui/plant/PlantFormPage.ts`

```typescript
export class PlantFormPage {
  readonly addPath = "/admin/plants/add";
  private readonly form: Locator;
  private readonly nameInput: Locator;
  private readonly categorySelect: Locator;
  private readonly priceInput: Locator;
  private readonly quantityInput: Locator;
  private readonly saveButton: Locator;

  constructor(private readonly page: Page) {
    this.form = page.getByTestId("plant-form");
    this.nameInput = page.getByTestId("plant-name");
    this.categorySelect = page.getByTestId("plant-category");
    this.priceInput = page.getByTestId("plant-price");
    this.quantityInput = page.getByTestId("plant-quantity");
    this.saveButton = page.getByTestId("plant-save");
  }

  async openAdd(): Promise<void> {
    await this.page.goto(this.addPath);
    await this.form.waitFor({ state: "visible" });   // the form shows once its data has loaded
  }

  async fill(name: string, category: string, price: string, quantity: string): Promise<void> {
    await this.nameInput.fill(name);
    await this.categorySelect.selectOption({ label: category });
    await this.priceInput.fill(price);
    await this.quantityInput.fill(quantity);
  }

  async save(): Promise<void> {
    await this.saveButton.click();
  }

  fieldError(field: "name" | "category" | "price" | "quantity"): Locator {
    return this.page.getByTestId(`plant-${field}-error`);
  }
}
```

### `ui/plant/PlantListPage.ts` (excerpt)

```typescript
async open(): Promise<void> {
  const listLoaded = this.page.waitForResponse(
    (r) => new URL(r.url()).pathname === "/api/admin/plants" && r.request().method() === "GET",
  );
  await this.page.goto(this.path);
  await listLoaded;                          // wait for the data, not for a fixed time
}

row(name: string): Locator {
  return this.page
    .locator("tr[data-id]")
    .filter({ has: this.page.locator(".plant-name", { hasText: new RegExp(`^${escape(name)}$`) }) });
}

quantityCell(name: string): Locator {
  return this.row(name).locator(".plant-quantity");
}

lowStockBadge(name: string): Locator {
  return this.quantityCell(name).locator(".badge");
}
```

### UI feature and steps: BUG-001 and BUG-002

```gherkin
@ui
Feature: Plant Management in the Admin App - reported bugs

  Background:
    Given the admin is logged in to the Admin App
    And the following categories exist:
      | name   | parent |
      | Indoor |        |
      | Cactus | Indoor |

  @plant @bug @BUG_001 @TC_UI_BUG_001_01
  Scenario: Admin cannot add a plant with price 0 on the Add Plant page
    Given the admin is on the Add Plant page
    When the admin saves a plant named "Zero Price Fern" in category "Cactus" with price "0" and quantity "5"
    Then the plant "price" error should read "Price must be greater than 0"
    And the admin should stay on the "/admin/plants/add" page
    And exactly 0 plants named "Zero Price Fern" should exist

  @plant @bug @BUG_002 @TC_UI_BUG_002_01
  Scenario: Admin sees the "Low" badge only when quantity is below 5
    Given the following plants exist:
      | name       | category | price | quantity |
      | Low Mint   | Cactus   | 10.00 | 4        |
      | Mint Plant | Cactus   | 10.00 | 5        |
    When the admin opens the Plant list page
    Then plant "Low Mint" should have a yellow "Low" badge
    And plant "Mint Plant" should not have a "Low" badge
```

The last UI step, `exactly 0 plants named … should exist`, is the **API** step from section 10. Steps are global in Cucumber, so a UI scenario can check the database through the API. That is the most reliable way to prove nothing was saved.

```typescript
// step_definitions/ui/plant/plant.steps.ts
Then("the plant {string} error should read {string}", async function (this: TestWorld, field: PlantField, message: string) {
  await expect(new PlantFormPage(this.ui).fieldError(field)).toHaveText(message);
});

Then("plant {string} should not have a {string} badge", async function (this: TestWorld, name: string, badge: string) {
  const list = new PlantListPage(this.ui);
  await expect(list.row(name)).toBeVisible();            // make sure the row is there first
  await expect(list.quantityCell(name)).not.toContainText(badge);
});
```

The `toBeVisible()` line matters. Without it, a “should NOT contain” check could pass on an empty page before the table has loaded.

## 11a. Tagging scheme

| Tag | Where | Meaning |
| --- | --- | --- |
| `@api` / `@ui` | Feature line | Layer. `@ui` opens a browser. |
| `@plant` | Scenario | Module. Turns on the plant clean-up hooks. |
| `@bug` | Scenario | A test for a reported bug (used by `npm run test:bugs`). |
| `@BUG_001` … `@BUG_010` | Scenario | Which bug report it covers. |
| `@TC_API_BUG_001_01` | Scenario or Examples block | The test case ID in your test case sheet. |

## 12. Running the tests

1. **Terminal 1:** start the app (`java -jar qa-training-app.jar`) and wait for `Tomcat started on port 8080`.
2. **Terminal 2**, in the project folder:

| Command | Runs |
| --- | --- |
| `npm test` | everything |
| `npm run test:api` / `npm run test:ui` | API or UI scenarios only |
| `npm run test:bugs` | every bug scenario |
| `npx cucumber-js --tags @BUG_001` | one bug |
| `npx cucumber-js --tags @TC_API_BUG_001_02` | one test case |
| `npx cucumber-js --tags "@bug and @api"` | tag expressions work too |
| `npm run test:headed` | watch the browser |
| `npm run test:dry` | check every step has exactly one definition, without running |
| `npm run typecheck` | TypeScript errors |

### Prove each bug test is right

Run the suite twice:

1. **With the bugs on** (normal start): every bug scenario should **fail**, at the assertion that describes the bug.
2. **With the bugs off**: stop the app and start it with `TRAINING_BUGS=none` (PowerShell: `$env:TRAINING_BUGS="none"; java -jar qa-training-app.jar`; Git Bash: `TRAINING_BUGS=none java -jar qa-training-app.jar`). Every scenario should **pass**.

A test that passes both times is not testing the bug. A test that fails both times has a mistake in it. My run of the example: bugs on, 8 of 8 failed at the expected line; bugs off, 8 of 8 passed.

## 13. Reports

Each run writes:

- `reports/cucumber-report.html`: open it in a browser. You get every feature, scenario and step, green or red, the assertion message for each failure, and a screenshot for each failed UI scenario.
- `reports/cucumber-report.json`: the machine-readable version, for Jenkins or other report tools.

If your team uses **Allure**: `npm i -D allure-cucumberjs allure-commandline`, add `"allure-cucumberjs/reporter"` to `format` in `cucumber.js`, then run `npx allure generate allure-results --clean && npx allure open`. Check the `allure-cucumberjs` README for the current setup first, because it changes between versions.

## 14. Plan for the rest of your bugs

| Bug | Layer | What to add |
| --- | --- | --- |
| BUG-001 | API + UI | Done in the examples above. |
| BUG-002 | UI | Done in the examples above. |
| BUG-003 | API (+ UI) | API done above. For the UI, add pagination getters (next page button, summary text) to `PlantListPage` and check that page 2 shows the 11th and 12th plants. |
| BUG-004 | UI (client) | New Page Object `ui/catalog/PlantCatalogPage.ts` for `/client/plants`. Log in as the client with the same `localStorage` trick: open DevTools → Application → Local Storage after a manual client login to see the key name. Expect a red “Out of Stock” badge and a disabled Buy button for a quantity-0 plant. |
| BUG-005 | API | Quantity `2147483648`: send the raw JSON (make a `rawPlantBody` variant for quantity), expect 400 with an `errors.quantity` message. |
| BUG-006 | API | `"name": 12345` and `"name": ["abc"]`: send raw JSON, expect 400 with the SRS name message, and that nothing was saved. |
| BUG-007 | API | `?sortBy=`, `?sortDir=`, `?page=`, `?size=`: a Scenario Outline with one Examples block per parameter, expecting 400 and the SRS 4.8 message for each. |
| BUG-008 | API | `PUT /api/admin/plants/999999` with `{}`: expect 404 “Plant not found”. |
| BUG-009 | API | `"price": " 5 "`: expect 400. |
| BUG-010 | API | `?search=%20%20` should return no plants; `?search=%20dupnm` should not match “dupnm”. |

For BUG-005 to BUG-010, take the exact expected messages from SRS sections 4.7 and 4.8. Before you write BUG-009 and BUG-010, agree the expected result with your team, because the SRS doesn’t clearly say what should happen. Write down which SRS line you are relying on in the feature file’s header comment.

## 15. Checklist before you submit

- Every `.ts` file starts with an `// Area: …` header.
- No assertion in any Page Object or API client.
- No password, URL or payload hard-coded in steps; `.env` is not committed.
- No `waitForTimeout` anywhere.
- `npm run test:dry` shows no undefined or ambiguous steps.
- `npm run typecheck` is clean.
- Every scenario has `@plant @bug @BUG_00x @TC_…`.
- Each bug test fails with bugs on and passes with `TRAINING_BUGS=none`.
- Each scenario runs on its own: try `--tags @TC_…` for a few.
- HTML report generated and attached if the assignment asks for evidence.

## 16. Run the tests in Jenkins (local, on Windows)

Jenkins runs the same npm commands for you on your own PC. Each build installs the packages, checks the code, starts the app, runs the tags you pick, publishes the reports and stops the app. Bug tests that fail on purpose turn the build **yellow (UNSTABLE)**, not red. Red means the pipeline itself broke.

What was checked: I could not run Jenkins itself here, so the Jenkinsfile is untested inside Jenkins. I did check the parts it relies on: the app starts from the jar with only environment variables (no `application.yml`), the tests run from environment variables with no `.env` file, and the JUnit report is written. If a step fails on your machine, the troubleshooting table at the end covers the usual causes.

### 16.1 Install Jenkins

1. Jenkins needs Java 17 or 21. You already have Java 21.
2. Download the **Windows LTS installer** (`.msi`) from `jenkins.io/download` and run it.
3. Logon type: **Run service as LocalSystem** is the simplest choice on your own PC.
4. **Port: change 8080 to 8081**, then click Test Port. The app under test already uses 8080, so the two would clash.
5. Point it to your JDK 21 folder and finish the installer.
6. Open `http://localhost:8081`. Unlock it with the password from the file the page names (usually `C:\ProgramData\Jenkins\.jenkins\secrets\initialAdminPassword`), choose **Install suggested plugins**, then create your admin user.

### 16.2 Tools Jenkins needs on the same PC

- **Node.js LTS** and **Git for Windows**, installed for all users so they are on the system PATH.
- **MySQL** running, with the `qa_training_app` database and `qa_user` account you already use.
- The app jar in a fixed folder, for example `C:\qa-app\qa-training-app.jar`.
- After installing Node or Git, **restart the Jenkins service** (open `http://localhost:8081/restart`, or Services, then Jenkins, then Restart). Otherwise it can’t see the new PATH.

### 16.3 Plugins

Manage Jenkins → Plugins → Available plugins:

| Plugin | Why |
| --- | --- |
| Pipeline, Git, JUnit, Timestamper | Already in the suggested set: pipelines, checkout, test results, time stamps in the log |
| HTML Publisher | A link to the Cucumber HTML report on each build |
| Cucumber reports | Charts per feature, scenario and step. Optional: if you skip it, delete the `cucumber …` line in the Jenkinsfile |

### 16.4 Credentials (passwords stay out of the repo)

Manage Jenkins → Credentials → System → Global credentials → Add Credentials. Kind: **Secret text**. Add three, with these exact IDs:

| ID | Secret |
| --- | --- |
| `qa-admin-password` | the admin password (`Admin@123`) |
| `qa-client-password` | the client password (`User@123`) |
| `qa-db-password` | your MySQL password for `qa_user` |

Jenkins hides these values as `****` in the build log.

### 16.5 Two small changes to the project

1. In `cucumber.js`, add a JUnit report to `format`, so Jenkins can show test results and trends:

```javascript
format: [
  "progress-bar",
  "html:reports/cucumber-report.html",
  "json:reports/cucumber-report.json",
  "junit:reports/cucumber-junit.xml",     // for Jenkins test results
],
```

2. Add a file called `Jenkinsfile` (no extension) at the project root, next to `package.json`. Its content is in 16.6 and in the starter zip. Then commit and push.

No change to the test code is needed. `config.ts` reads `process.env`, and on Jenkins the values come from the pipeline instead of `.env`. `dotenv` never overwrites a variable that is already set.

### 16.6 The Jenkinsfile

```groovy
// Jenkins pipeline for the Plant Management bug tests (Windows agent, local Jenkins).
// Stages: install -> static checks -> start the app -> run the tests -> publish reports -> stop the app.

pipeline {
  agent any

  parameters {
    string(name: 'TAGS', defaultValue: '@bug', description: 'Cucumber tag expression, e.g. @bug, @api, @BUG_001, "@bug and @ui"')
    choice(name: 'PLANTED_BUGS', choices: ['on', 'off'], description: 'off starts the app with TRAINING_BUGS=none (every bug test should then pass)')
    booleanParam(name: 'START_APP', defaultValue: true, description: 'Untick if the app is already running on BASE_URL')
    string(name: 'APP_JAR', defaultValue: 'C:\\qa-app\\qa-training-app.jar', description: 'Full path of the QA Training App jar')
  }

  options {
    timestamps()
    timeout(time: 30, unit: 'MINUTES')
    buildDiscarder(logRotator(numToKeepStr: '20'))
  }

  environment {
    // Read by the tests (support/common/config.ts). Passwords come from Jenkins credentials, never from the repo.
    BASE_URL        = 'http://localhost:8080'
    ADMIN_PASSWORD  = credentials('qa-admin-password')
    CLIENT_PASSWORD = credentials('qa-client-password')
    HEADLESS        = 'true'
    // Read by the app jar (its built-in settings use these names).
    DB_URL          = 'jdbc:mysql://localhost:3306/qa_training_app?createDatabaseIfNotExist=true&serverTimezone=UTC'
    DB_USERNAME     = 'qa_user'
    DB_PASSWORD     = credentials('qa-db-password')
    // One shared browser download for every build, instead of one per workspace.
    PLAYWRIGHT_BROWSERS_PATH = 'C:\\pw-browsers'
  }

  stages {
    stage('Install') {
      steps {
        bat 'node -v && npm -v && java -version'
        bat 'npm ci'
        bat 'npx playwright install chromium'
      }
    }

    stage('Static checks') {
      steps {
        bat 'npm run typecheck'
        bat 'npm run test:dry'
      }
    }

    stage('Start app') {
      when { expression { params.START_APP } }
      steps {
        // dontKillMe stops Jenkins from killing the app as soon as this step ends; the post block stops it.
        withEnv(['JENKINS_NODE_COOKIE=dontKillMe', "TRAINING_BUGS=${params.PLANTED_BUGS == 'off' ? 'none' : ''}"]) {
          powershell '''
            $ErrorActionPreference = "Stop"
            $alreadyRunning = $false
            try { Invoke-RestMethod "$env:BASE_URL/api/health" -TimeoutSec 3 | Out-Null; $alreadyRunning = $true } catch { }
            if ($alreadyRunning) { throw "Something is already running on $env:BASE_URL. Stop your own app, or untick START_APP." }
            if (-not $env:TRAINING_BUGS) { Remove-Item Env:TRAINING_BUGS -ErrorAction SilentlyContinue }   # bugs on = variable not set
            $jar = $env:APP_JAR
            $app = Start-Process -FilePath "java" -ArgumentList "-jar", "`"$jar`"" -WorkingDirectory (Split-Path $jar) `
              -RedirectStandardOutput "app.log" -RedirectStandardError "app-error.log" -PassThru -WindowStyle Hidden
            $app.Id | Out-File -Encoding ascii "app.pid"
            Write-Host "Started the app, process id $($app.Id)"
          '''
        }

        // Wait until /api/health reports UP (at most 3 minutes).
        powershell '''
          $deadline = (Get-Date).AddMinutes(3)
          while ($true) {
            try {
              $health = Invoke-RestMethod "$env:BASE_URL/api/health"
              if ($health.data.status -eq "UP") { Write-Host "App is UP"; break }
            } catch { }
            if ((Get-Date) -gt $deadline) { Get-Content app.log -Tail 60; throw "The app did not start within 3 minutes" }
            Start-Sleep -Seconds 3
          }
        '''
      }
    }

    stage('Run tests') {
      steps {
        // Bug tests fail on purpose while the bugs exist: mark the build UNSTABLE (yellow), not FAILED (red).
        catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE') {
          bat "npx cucumber-js --tags \"${params.TAGS}\""
        }
      }
    }
  }

  post {
    always {
      powershell '''
        if (Test-Path app.pid) {
          Stop-Process -Id ([int](Get-Content app.pid)) -Force -ErrorAction SilentlyContinue
          Remove-Item app.pid
          Write-Host "Stopped the app"
        }
      '''
      junit testResults: 'reports/cucumber-junit.xml', allowEmptyResults: true
      cucumber jsonReportDirectory: 'reports', fileIncludePattern: 'cucumber-report.json'
      publishHTML(target: [
        reportDir: 'reports',
        reportFiles: 'cucumber-report.html',
        reportName: 'Cucumber HTML Report',
        keepAll: true,
        alwaysLinkToLastBuild: true,
        allowMissing: true
      ])
      archiveArtifacts artifacts: 'reports/**, app*.log', allowEmptyArchive: true
    }
  }
}
```

What the parts do:

- **Parameters** let you choose on each build: which tags to run, whether the planted bugs are on or off, whether Jenkins starts the app, and where the jar is.
- **Environment** gives the tests their settings (`BASE_URL` and the passwords from credentials) and gives the app its database settings. The jar’s built-in settings read `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`. Its default database port is 3307, so `DB_URL` sets 3306. Change it if your MySQL uses another port.
- **Install** uses `npm ci`, which installs exactly what `package-lock.json` lists, so commit that file. The Playwright browser is downloaded once into `C:\pw-browsers` and reused.
- **Static checks** fail fast on TypeScript errors or on steps with no definition, before the app is even started.
- **Start app** starts the jar in the background and saves its process ID. By default Jenkins kills every process a step started as soon as that step ends. `JENKINS_NODE_COOKIE=dontKillMe` keeps the app alive until the `post` block stops it.
- It refuses to start if something already answers on port 8080.
- The **health loop** polls `/api/health` every 3 seconds, for at most 3 minutes, until the app reports UP. This is waiting for a condition, not a fixed sleep inside a test.
- **Run tests** wraps Cucumber in `catchError`, so failing bug tests make the build yellow and the reports are still published.
- **`post` / `always`** runs even when something failed. It stops the app, then publishes the JUnit results, the Cucumber charts and the HTML report, and keeps the reports and app logs as build artifacts.

### 16.7 Create the Jenkins job

1. Push the project to a GitHub repository. A private one is fine.
2. In Jenkins, click **New Item**, name it `plant-bug-tests`, choose **Pipeline** and click OK.
3. Under **Pipeline**, set Definition to **Pipeline script from SCM** and SCM to **Git**.
4. Repository URL: your repo’s HTTPS URL. Credentials: Add → **Username with password**, with your GitHub username and a **personal access token** as the password (GitHub no longer accepts your account password).
5. Branch Specifier: `*/main`, or your own branch. Script Path: `Jenkinsfile`. Click Save.

If you don’t want to use GitHub: Jenkins blocks checkouts from a local folder (`file:///C:/…`) by default. On your own PC only, you can allow it by adding `-Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true` to the `<arguments>` in `C:\Program Files\Jenkins\jenkins.xml` and restarting Jenkins.

### 16.8 Run it

1. Stop the app if you started it yourself, because Jenkins will start its own on port 8080. Or untick **START_APP** to use the one that is already running.
2. Click **Build Now** once. This first build reads the Jenkinsfile and creates the parameters, running with the defaults.
3. From then on, use **Build with Parameters**: for example `TAGS = @BUG_001`, `PLANTED_BUGS = on`.
4. What you should see: with `PLANTED_BUGS = on` the build is **yellow** and every bug scenario has failed. With `PLANTED_BUGS = off` the build is **green** and every scenario passed. A screenshot of each build is good evidence for your report.

### 16.9 Read the results

- **Test Result** on the build page, plus the **Test Result Trend** graph on the job page (from the JUnit report): pass or fail per scenario, with the assertion message.
- **Cucumber reports** (plugin): charts by feature, scenario, step and tag.
- **Cucumber HTML Report** link: Jenkins’ security policy (CSP) blocks the report’s JavaScript, so the page may show blank. The simple fix is to download `cucumber-report.html` from **Build Artifacts** and open it on your PC. On a Jenkins that only you use, you can instead run `System.setProperty("hudson.model.DirectoryBrowserSupport.CSP", "")` in Manage Jenkins → Script Console. This lowers Jenkins’ security and resets when Jenkins restarts, so never do it on a shared server.
- **Build Artifacts**: the reports and `app.log`, which is useful when the app didn’t start.
- **Console Output**: the full log of every step.

### 16.10 Run automatically (optional)

Add a `triggers` block inside `pipeline { … }`, after `options`:

```groovy
triggers {
  pollSCM('H/5 * * * *')   // check for new commits every 5 minutes and build if there are any
  // cron('H 2 * * *')     // or: a nightly run around 2 AM
}
```

GitHub webhooks can’t reach a Jenkins on `localhost`, so polling is the way to build on every push. Automatic builds use the default parameters (`@bug`, bugs on).

### 16.11 Troubleshooting

| What you see | What to do |
| --- | --- |
| `'node' is not recognized` or `'git' is not recognized` | Install it for all users, then restart the Jenkins service |
| Jenkins page won’t open, or the app says port 8080 is in use | Jenkins must be on 8081 and the app on 8080 |
| “Something is already running on http://localhost:8080” | Stop your own app, or untick `START_APP` |
| “The app did not start within 3 minutes” | Open `app.log` in Build Artifacts. It is usually MySQL not running, or a wrong `DB_URL` or password |
| Admin login: HTTP 401 | A credential value is wrong (16.4) |
| Playwright: `Executable doesn't exist` | The `playwright install` step failed: check the log and the `C:\pw-browsers` folder |
| `No such DSL method 'cucumber'` or `'publishHTML'` | Install that plugin, or delete its line from the Jenkinsfile |
| `ECONNREFUSED 127.0.0.1:8080` in test failures | The app wasn’t running when the tests ran |
| The HTML report shows a blank page | Jenkins’ CSP, see 16.9 |
