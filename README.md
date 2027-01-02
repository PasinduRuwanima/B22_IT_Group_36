# QA Training Tests (IS4600 Group 36)

Shared **Cucumber + Playwright + Java (Maven)** automation framework for the QA Training App.

## Prerequisites

- JDK 21+ (tested with JDK 21 / 23)
- Apache Maven 3.9+
- MySQL 8, Git
- Local `qa-training-app.jar` running against a dedicated disposable test schema (`qa_training_app_test`) on `http://localhost:8080`

## Setup

```powershell
mvn test-compile
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
Copy-Item .env.example .env
```

Fill in `ADMIN_PASSWORD` and `CLIENT_PASSWORD` in `.env` (never commit `.env`). Keep `ALLOW_TEST_WRITES=false` until verified against a disposable local database.

## Modules

| Member | Java package | Resources folder | Tag |
|---|---|---|---|
| 1 | `category` | `category` | `@category` |
| 2 | `catalog_registration` | `catalog-registration` | `@catalog_registration` |
| 3 | `plant` | `plant` | `@plant` |
| 4 | `sales` | `sales` | `@sales` |
| 5 | `users_dashboard_health` | `users-dashboard-health` | `@users_dashboard_health` |
| 6 | `purchasing_account` | `purchasing-account` | `@purchasing_account` |

## Playwright Test Structure

Playwright for Java powers both browser UI tests (`Page` / `BrowserContext`) and API tests (`APIRequestContext`), orchestrated via Cucumber and [TestRunner.java](src/test/java/com/group36/qatraining/runners/TestRunner.java):

- **Playwright lifecycle & browser launch:** `src/test/java/com/group36/qatraining/support/common/Hooks.java`
- **UI feature files (`@ui`):** `src/test/resources/features/ui/`
- **UI step definitions:** `src/test/java/com/group36/qatraining/step_definitions/ui/`
- **UI page objects:** `src/test/java/com/group36/qatraining/ui/`
- **API feature files (`@api`):** `src/test/resources/features/api/`
- **API clients & step definitions:** `src/test/java/com/group36/qatraining/api/` and `src/test/java/com/group36/qatraining/step_definitions/api/`

## How to Run Playwright Tests (PowerShell)

Run all commands from the `B22_IT_Group_36` directory. Make sure the local `qa-training-app.jar` is running on `http://localhost:8080` and that you have installed Playwright's Chromium binary during [Setup](#setup) (required because `Hooks.java` sets `PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1`).

> **Note on test writes:** Scenarios that create or modify records require `ALLOW_TEST_WRITES=true` (against `localhost` / `127.0.0.1` only). You can either set `ALLOW_TEST_WRITES=true` in `.env` or pass `"-DALLOW_TEST_WRITES=true"` on the command line.

### Quick Verification

```powershell
# Compile / typecheck
mvn test-compile

# Dry run (validates Gherkin step bindings without calling the app)
mvn test "-Dcucumber.execution.dry-run=true"

# Connectivity smoke check (requires qa-training-app.jar running on port 8080)
mvn test "-Dcucumber.filter.tags=@setup"
```

### Running Playwright UI (Browser) Tests

```powershell
# Run all Playwright UI tests in headless Chromium (default)
mvn test "-Dcucumber.filter.tags=@ui"

# Run Playwright UI tests with a visible browser window (headed mode)
mvn test "-Dcucumber.filter.tags=@ui" "-DHEADLESS=false"

# Run Playwright UI tests in headed mode slowed down by 500ms per action
mvn test "-Dcucumber.filter.tags=@ui" "-DHEADLESS=false" "-DSLOW_MO=500"

# Run Playwright UI tests with test writes enabled inline
mvn test "-Dcucumber.filter.tags=@ui" "-DALLOW_TEST_WRITES=true"

# Run Playwright UI tests for a single module (see module tags above)
mvn test "-Dcucumber.filter.tags=@ui and @plant"

# Run a single UI scenario by name (regex)
mvn test "-Dcucumber.filter.tags=@ui" "-Dcucumber.filter.name=Plant"
```

### Running API and Combined Suites

```powershell
# Run all Playwright API tests (uses Playwright APIRequestContext)
mvn test "-Dcucumber.filter.tags=@api"

# Run all non-setup tests (both UI and API)
mvn test "-Dcucumber.filter.tags=not @setup"

# Run confirmed bug regression scenarios
mvn test "-Dcucumber.filter.tags=@bug and not @review"
```

### Configuration Overrides

Settings can be configured in `.env`, environment variables, or Maven `-D` properties (priority: `-D` > env var > `.env` > default):

| Setting | Default | Description |
|---|---|---|
| `BASE_URL` | `http://localhost:8080` | Target application URL |
| `HEADLESS` | `true` | Set to `false` to watch Playwright run in Chromium |
| `SLOW_MO` | `0` | Delay in milliseconds between Playwright actions (e.g. `500` in headed mode) |
| `ALLOW_TEST_WRITES` | `false` | Must be `true` to run tests that write to the local test DB |
| `ADMIN_USER` / `ADMIN_PASSWORD` | `admin` / empty | Admin account credentials |
| `CLIENT_USER` / `CLIENT_PASSWORD` | `user` / empty | Client account credentials |

## Check Ruwanima's reported bugs

Run all 34 Member 2 scenarios against the disposable local test database:

```powershell
$env:ALLOW_TEST_WRITES = 'true'
mvn test "-Dcucumber.filter.tags=@224166P"
```

The test-owned catalog fixtures (categories, plants, prices, and stock quantities)
are removed after each scenario. Registration scenarios create unique accounts that
are retained because the application has no test-account deletion endpoint. Use only
the isolated test schema.

Run only the four reported bug scenarios when needed:

```powershell
$env:ALLOW_TEST_WRITES = 'true'
mvn test "-Dcucumber.filter.tags=@BUG_001 or @BUG_002 or @BUG_003 or @BUG_004"
```

Set `ADMIN_PASSWORD` in `.env` first. The stock and pagination scenarios create and
remove their own catalog fixtures. The registration scenarios create unique accounts,
so keep this run on the disposable test schema. Until the application defects are fixed,
these four regression scenarios are expected to fail with evidence of the corresponding bugs.

## Test Reports & Failure Evidence

- **Cucumber reports:** `reports/cucumber-report.html` (includes full-page Playwright screenshots attached automatically on UI scenario failures), `reports/cucumber-report.json`, and `reports/cucumber-junit.xml`.
- **Allure report:** Generated from `target/allure-results`:
  ```powershell
  mvn allure:serve
  ```
