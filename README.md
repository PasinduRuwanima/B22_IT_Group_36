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

## Common Commands (PowerShell)

```powershell
# Compile / typecheck
mvn test-compile

# Dry run (validates Gherkin step bindings without calling the app)
mvn test "-Dcucumber.execution.dry-run=true"

# Connectivity smoke check (requires qa-training-app.jar running on port 8080)
mvn test "-Dcucumber.filter.tags=@setup"

# Run by tags
mvn test "-Dcucumber.filter.tags=@api"
mvn test "-Dcucumber.filter.tags=@ui"
mvn test "-Dcucumber.filter.tags=@bug and not @review"

# Run UI tests in headed mode
mvn test "-Dcucumber.filter.tags=@ui" "-DHEADLESS=false"
```

Generated reports are written to `reports/cucumber-report.html`, `reports/cucumber-report.json`, and `reports/cucumber-junit.xml`.
