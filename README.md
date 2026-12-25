# QA Training Tests (IS4600 Group 36)

Shared Cucumber + Playwright + TypeScript automation framework for the QA Training App.

## Prerequisites

- JDK 21, MySQL 8, Git, Node.js LTS
- Local `qa-training-app.jar` running against a dedicated disposable test schema (`qa_training_app_test`) on `http://localhost:8080`

## Setup

```powershell
npm ci
npx playwright install chromium
Copy-Item .env.example .env
```

Fill in `ADMIN_PASSWORD` and `CLIENT_PASSWORD` in `.env` (never commit `.env`). Keep `ALLOW_TEST_WRITES=false` until verified against a disposable local database.

## Modules

| Member | Module folder | Tag |
|---|---|---|
| 1 | `category` | `@category` |
| 2 | `catalog-registration` | `@catalog_registration` |
| 3 | `plant` | `@plant` |
| 4 | `sales` | `@sales` |
| 5 | `users-dashboard-health` | `@users_dashboard_health` |
| 6 | `purchasing-account` | `@purchasing_account` |

## Common Commands

```powershell
npm run typecheck
npm run test:dry
npx cucumber-js --tags "@setup"
npm run test:api
npm run test:ui
npm run test:bugs
```
