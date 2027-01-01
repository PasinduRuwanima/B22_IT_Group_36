package com.group36.qatraining.step_definitions.ui.category;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.group36.qatraining.support.common.Config;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import com.microsoft.playwright.options.SelectOption;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class CategoryUiSteps {

    private static final String BASE_URL = Config.baseUrl();
    private static final String ADMIN_USER = Config.adminUsername();
    private static final String ADMIN_PASS = Config.adminPassword();

    private final ObjectMapper mapper = new ObjectMapper();
    private Playwright playwright;
    private APIRequestContext api;
    private String seedToken;
    private Browser browser;
    private Page page;
    private String lastCreatedCategory;
    private final List<Integer> seededCategoryIds = new ArrayList<>();

    @Before("@category and @ui")
    public void setUp() throws Exception {
        playwright = Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
        api = playwright.request().newContext(new APIRequest.NewContextOptions().setBaseURL(BASE_URL));
        seedUiFixtureCategories();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(Config.headless()));
        page = browser.newPage();
    }

    @After("@category and @ui")
    public void tearDown() {
        if (seedToken != null && api != null) {
            if (lastCreatedCategory != null) {
                try {
                    Integer leftoverId = findCategoryIdByName(lastCreatedCategory, false);
                    if (leftoverId != null) {
                        api.delete("/api/admin/categories/" + leftoverId,
                                RequestOptions.create().setHeader("Authorization", "Bearer " + seedToken));
                    }
                } catch (Exception ignored) {
                }
            }
            List<Integer> seededToDelete = new ArrayList<>(seededCategoryIds);
            Collections.reverse(seededToDelete);
            for (Integer id : seededToDelete) {
                api.delete("/api/admin/categories/" + id,
                        RequestOptions.create().setHeader("Authorization", "Bearer " + seedToken));
            }
        }
        lastCreatedCategory = null;
        seededCategoryIds.clear();
        if (browser != null) browser.close();
        if (api != null) api.dispose();
        if (playwright != null) playwright.close();
    }

    private Integer findCategoryIdByName(String name, boolean mainOnly) throws Exception {
        String path = mainOnly ? "/api/admin/categories/main" : "/api/admin/categories?search=" + name + "&size=100";
        APIResponse res = api.get(path, RequestOptions.create().setHeader("Authorization", "Bearer " + seedToken));
        if (res.status() != 200) return null;
        JsonNode root = mapper.readTree(res.text()).path("data");
        JsonNode list = mainOnly ? root : root.path("content");
        if (list.isArray()) {
            for (JsonNode item : list) {
                if (name.equalsIgnoreCase(item.path("name").asText())) {
                    return item.path("id").asInt();
                }
            }
        }
        return null;
    }

    private int createSeedCategory(String name, Integer parentId) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        APIResponse res = api.post("/api/admin/categories", RequestOptions.create()
                .setHeader("Authorization", "Bearer " + seedToken)
                .setHeader("Content-Type", "application/json")
                .setData(body));
        assertEquals(201, res.status(), "Failed to seed UI category '" + name + "': " + res.text());
        int id = mapper.readTree(res.text()).path("data").path("id").asInt();
        seededCategoryIds.add(id);
        return id;
    }

    private void seedUiFixtureCategories() throws Exception {
        Map<String, String> payload = Map.of("username", ADMIN_USER, "password", ADMIN_PASS);
        APIResponse loginRes = api.post("/api/admin/auth/login", RequestOptions.create().setData(payload));
        assertEquals(200, loginRes.status(), "Admin login failed during UI fixture setup");
        JsonNode body = mapper.readTree(loginRes.text());
        seedToken = body.has("data") && body.get("data").has("token")
                ? body.get("data").get("token").asText()
                : body.get("token").asText();

        Integer indoorId = findCategoryIdByName("M1Indoor", true);
        if (indoorId == null) {
            indoorId = createSeedCategory("M1Indoor", null);
        }
        if (findCategoryIdByName("M1Ferns", false) == null) {
            createSeedCategory("M1Ferns", indoorId);
        }

        APIResponse countRes = api.get("/api/admin/categories?size=1",
                RequestOptions.create().setHeader("Authorization", "Bearer " + seedToken));
        int total = countRes.status() == 200
                ? mapper.readTree(countRes.text()).path("data").path("totalElements").asInt(0)
                : 0;
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 4);
        int needed = Math.max(0, 11 - total);
        for (int i = 1; i <= needed; i++) {
            createSeedCategory("M1U" + suffix + String.format("%02d", i), null);
        }
    }

    private boolean isNoParent(String text) {
        String t = text.trim();
        return t.isEmpty() || t.equals("-") || t.equals("—")
                || t.equals("–") || t.equals("?") || t.equalsIgnoreCase("None");
    }

    @Given("I am not logged in to the web app")
    public void iAmNotLoggedInToTheWebApp() {
        page.context().clearCookies();
    }

    @When("I navigate directly to {string}")
    public void iNavigateDirectlyTo(String path) {
        page.navigate(BASE_URL + path);
        page.waitForLoadState();
    }

    @Then("I should be redirected to {string}")
    public void iShouldBeRedirectedTo(String expectedPath) {
        page.waitForTimeout(500);
        assertTrue(page.url().contains(expectedPath),
                "Expected URL to contain '" + expectedPath + "', but was: " + page.url());
    }

    @Then("the categories table should not be displayed")
    public void theCategoriesTableShouldNotBeDisplayed() {
        assertTrue(page.locator("table tbody tr").count() == 0,
                "Expected categories table not to be displayed for Guest");
    }

    @Given("I am logged in as an Admin on the web app")
    public void iAmLoggedInAsAnAdminOnTheWebApp() {
        page.navigate(BASE_URL + "/admin/login");
        page.locator("input[name='username'], input#username, input[type='text']").first().fill(ADMIN_USER);
        page.locator("input[name='password'], input#password, input[type='password']").first().fill(ADMIN_PASS);
        page.locator("button[type='submit']").first().click();
        page.waitForURL(url -> !url.contains("/login"));
    }

    @When("I navigate to the Admin Categories page")
    public void iNavigateToTheAdminCategoriesPage() {
        page.navigate(BASE_URL + "/admin/categories");
        page.waitForLoadState();
    }

    @Then("the categories page heading should be visible")
    public void theCategoriesPageHeadingShouldBeVisible() {
        Locator heading = page.locator("h1, h2").filter(new Locator.FilterOptions().setHasText("Categor")).first();
        heading.waitFor();
        assertTrue(heading.isVisible(), "Expected Categories page heading to be visible");
    }

    @Then("the categories table should display at least {int} row")
    public void theCategoriesTableShouldDisplayAtLeastRow(int minRows) {
        Locator rows = page.locator("table tbody tr");
        rows.first().waitFor();
        assertTrue(rows.count() >= minRows, "Expected at least " + minRows + " category row(s), found " + rows.count());
    }

    @Then("the categories table should display {int} rows on page 1")
    public void theCategoriesTableShouldDisplayRowsOnPage1(int expectedCount) {
        Locator rows = page.locator("table tbody tr");
        rows.first().waitFor();
        assertTrue(rows.count() == expectedCount,
                "Expected " + expectedCount + " rows on page 1, but found " + rows.count());
    }

    @Then("the category IDs should be sorted in ascending order")
    public void theCategoryIdsShouldBeSortedInAscendingOrder() {
        List<String> idTexts = page.locator("table tbody tr td:first-child").allInnerTexts();
        int prev = Integer.MIN_VALUE;
        for (String text : idTexts) {
            String digits = text.trim().replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                int current = Integer.parseInt(digits);
                assertTrue(current >= prev, "IDs are not in ascending order: " + prev + " before " + current);
                prev = current;
            }
        }
    }

    @When("I go to page 2 of the categories table")
    public void iGoToPage2OfTheCategoriesTable() {
        Locator page2Btn = page.locator("a:has-text('2'), button:has-text('2'), a:has-text('Next'), button:has-text('Next')").first();
        page2Btn.waitFor();
        page2Btn.click();
        page.waitForTimeout(500);
    }

    @When("I search for category {string}")
    public void iSearchForCategory(String searchTerm) {
        Locator searchInput = page.locator("input[type='search'], input[name='search'], input[placeholder*='Search' i]").first();
        searchInput.waitFor();
        searchInput.fill(searchTerm);
        searchInput.press("Enter");
        page.waitForTimeout(500);
    }

    @Then("every visible category row should contain {string} ignoring case")
    public void everyVisibleCategoryRowShouldContainIgnoringCase(String searchTerm) {
        Locator rows = page.locator("table tbody tr");
        rows.first().waitFor();
        int count = rows.count();
        assertTrue(count > 0, "Expected at least 1 matching category row for search term: " + searchTerm);
        for (int i = 0; i < count; i++) {
            String rowText = rows.nth(i).innerText().toLowerCase();
            assertTrue(rowText.contains(searchTerm.toLowerCase()),
                    "Row " + (i + 1) + " did not contain '" + searchTerm + "': " + rowText);
        }
    }

    @Then("every visible category row should have parent {string}")
    public void everyVisibleCategoryRowShouldHaveParent(String expectedParent) {
        Locator rows = page.locator("table tbody tr");
        rows.first().waitFor();
        int count = rows.count();
        assertTrue(count > 0, "Expected at least 1 row for parent filter: " + expectedParent);
        for (int i = 0; i < count; i++) {
            String parentText = rows.nth(i).locator("td").nth(2).innerText().trim();
            assertTrue(parentText.equalsIgnoreCase(expectedParent),
                    "Row " + (i + 1) + " has parent '" + parentText + "' instead of '" + expectedParent + "'");
        }
    }

    @When("I filter categories by parent {string}")
    public void iFilterCategoriesByParent(String parentName) {
        Locator filterSelect = page.locator("select[name*='parent' i], select#parentFilter, select").first();
        filterSelect.waitFor();
        filterSelect.selectOption(new SelectOption().setLabel(parentName));
        page.waitForTimeout(500);
    }

     @When("I sort categories by Parent ascending")
    public void iSortCategoriesByParentAscending() {
        Locator parentHeader = page.locator("th a:has-text('Parent'), th button:has-text('Parent'), a:has-text('Parent')").first();
        if (!parentHeader.isVisible()) {
            parentHeader = page.locator("th:has-text('Parent')").first();
        }
        parentHeader.waitFor();
        parentHeader.click();
        page.waitForLoadState();
        page.waitForTimeout(800);
    }

    @When("I sort categories by Parent descending")
    public void iSortCategoriesByParentDescending() {
        Locator parentHeader = page.locator("th a:has-text('Parent'), th button:has-text('Parent'), a:has-text('Parent')").first();
        if (!parentHeader.isVisible()) {
            parentHeader = page.locator("th:has-text('Parent')").first();
        }
        parentHeader.waitFor();
        parentHeader.click();
        page.waitForLoadState();
        page.waitForTimeout(800);
    }


    @Then("main categories with no parent should appear first")
    public void mainCategoriesWithNoParentShouldAppearFirst() {
        List<String> parents = page.locator("table tbody tr td:nth-child(3)").allInnerTexts();
        assertTrue(!parents.isEmpty(), "Expected at least 1 row in table");
        boolean seenParent = false;
        for (String p : parents) {
            if (isNoParent(p)) {
                assertTrue(!seenParent, "Found a parentless category after a sub-category in ascending sort: " + parents);
            } else {
                seenParent = true;
            }
        }
    }

    @Then("main categories with no parent should appear last")
    public void mainCategoriesWithNoParentShouldAppearLast() {
        List<String> parents = page.locator("table tbody tr td:nth-child(3)").allInnerTexts();
        assertTrue(!parents.isEmpty(), "Expected at least 1 row in table");
        boolean seenNoParent = false;
        for (String p : parents) {
            if (isNoParent(p)) {
                seenNoParent = true;
            } else {
                assertTrue(!seenNoParent, "Found a sub-category after a parentless category in descending sort: " + parents);
            }
        }
    }

    @When("I create a main category named {string} via the UI")
    public void iCreateAMainCategoryNamedViaTheUi(String categoryName) {
        String uniqueSuffix = String.valueOf(System.currentTimeMillis() % 10000);
        String prefix = categoryName.length() > 6 ? categoryName.substring(0, 6) : categoryName;
        lastCreatedCategory = prefix + uniqueSuffix;

        Locator addBtn = page.locator("button:has-text('Add'), button:has-text('New'), button:has-text('Create'), a:has-text('Add'), a:has-text('New')").first();
        if (addBtn.isVisible()) {
            addBtn.click();
        }
        Locator nameInput = page.locator("input[name='name'], input#name, input[placeholder*='name' i]").first();
        nameInput.waitFor();
        nameInput.fill(lastCreatedCategory);

        Locator saveBtn = page.locator("button[type='submit'], button:has-text('Save'), button:has-text('Create')").first();
        saveBtn.click();
        page.waitForTimeout(500);
    }

    @Then("the category {string} should appear in the categories table")
    public void theCategoryShouldAppearInTheCategoriesTable(String categoryName) {
        String nameToCheck = lastCreatedCategory != null ? lastCreatedCategory : categoryName;
        page.navigate(BASE_URL + "/admin/categories");
        page.waitForLoadState();
        iSearchForCategory(nameToCheck);
        Locator row = page.locator("table tbody tr").filter(new Locator.FilterOptions().setHasText(nameToCheck)).first();
        row.waitFor();
        assertTrue(row.isVisible(), "Expected category '" + nameToCheck + "' to appear in the table");
    }

    @When("I create a sub-category named {string} under parent {string} via the UI")
    public void iCreateASubCategoryNamedUnderParentViaTheUi(String subCategoryName, String parentName) {
        String uniqueSuffix = String.valueOf(System.currentTimeMillis() % 10000);
        String prefix = subCategoryName.length() > 6 ? subCategoryName.substring(0, 6) : subCategoryName;
        lastCreatedCategory = prefix + uniqueSuffix;

        Locator addBtn = page.locator("button:has-text('Add'), button:has-text('New'), button:has-text('Create'), a:has-text('Add'), a:has-text('New')").first();
        if (addBtn.isVisible()) {
            addBtn.click();
        }
        Locator nameInput = page.locator("input[name='name'], input#name, input[placeholder*='name' i]").first();
        nameInput.waitFor();
        nameInput.fill(lastCreatedCategory);

        Locator parentSelect = page.locator("select[name='parentId'], select#parentId, select[name='parent'], select").first();
        parentSelect.waitFor();
        parentSelect.selectOption(new SelectOption().setLabel(parentName));

        Locator saveBtn = page.locator("button[type='submit'], button:has-text('Save'), button:has-text('Create')").first();
        saveBtn.click();
        page.waitForTimeout(500);
    }

    @When("I edit category {string} to rename it to {string}")
    public void iEditCategoryToRenameItTo(String oldName, String newName) {
        iSearchForCategory(oldName);
        Locator row = page.locator("table tbody tr").filter(new Locator.FilterOptions().setHasText(oldName)).first();
        row.waitFor();

        Locator editBtn = row.locator("button:has-text('Edit'), a:has-text('Edit'), button[title*='Edit' i]").first();
        editBtn.click();

        Locator nameInput = page.locator("input[name='name'], input#name, input[placeholder*='name' i]").first();
        nameInput.waitFor();
        nameInput.fill(newName);

        Locator saveBtn = page.locator("button[type='submit'], button:has-text('Save'), button:has-text('Update')").first();
        saveBtn.click();
        page.waitForTimeout(500);
    }

    @When("I delete the category {string} via the UI")
    public void iDeleteTheCategoryViaTheUi(String categoryName) {
        String nameToDelete = lastCreatedCategory != null ? lastCreatedCategory : categoryName;
        iSearchForCategory(nameToDelete);
        Locator row = page.locator("table tbody tr").filter(new Locator.FilterOptions().setHasText(nameToDelete)).first();
        row.waitFor();

        page.onceDialog(dialog -> dialog.accept());
        Locator deleteBtn = row.locator("button:has-text('Delete'), a:has-text('Delete'), button[title*='Delete' i]").first();
        deleteBtn.click();

        Locator confirmBtn = page.locator(".modal button:has-text('Delete'), .modal button:has-text('Confirm'), button:has-text('Confirm'), button:has-text('Yes')").first();
        try {
            confirmBtn.waitFor(new Locator.WaitForOptions().setTimeout(2000));
            confirmBtn.click();
        } catch (Exception ignored) {
        }
        page.waitForTimeout(800);
    }

    @Then("the category {string} should not appear in the categories table")
    public void theCategoryShouldNotAppearInTheCategoriesTable(String categoryName) {
        String nameToCheck = lastCreatedCategory != null ? lastCreatedCategory : categoryName;
        page.navigate(BASE_URL + "/admin/categories");
        page.waitForLoadState();
        iSearchForCategory(nameToCheck);
        Locator matchingRows = page.locator("table tbody tr").filter(new Locator.FilterOptions().setHasText(nameToCheck));
        assertTrue(matchingRows.count() == 0,
                "Expected category '" + nameToCheck + "' to be deleted, but it still appears in the table");
        lastCreatedCategory = null;
    }

    @When("I attempt to create a category with name {string} via the UI")
    public void iAttemptToCreateACategoryWithNameViaTheUi(String categoryName) {
        Locator addBtn = page.locator("button:has-text('Add'), button:has-text('New'), button:has-text('Create'), a:has-text('Add'), a:has-text('New')").first();
        if (addBtn.isVisible()) {
            addBtn.click();
        }
        Locator nameInput = page.locator("input[name='name'], input#name, input[placeholder*='name' i]").first();
        nameInput.waitFor();
        nameInput.fill(categoryName);

        Locator saveBtn = page.locator("button[type='submit'], button:has-text('Save'), button:has-text('Create')").first();
        saveBtn.click();
        page.waitForTimeout(500);
    }

    @Then("a category validation error should be visible")
    public void aCategoryValidationErrorShouldBeVisible() {
        Locator errorMsg = page.locator(".invalid-feedback, .text-danger, .alert-danger, [role='alert'], .error").first();
        Locator nameInput = page.locator("input[name='name'], input#name, input[placeholder*='name' i]").first();
        boolean hasBrowserValidation = Boolean.TRUE.equals(
                nameInput.evaluate("el => el.checkValidity && !el.checkValidity()"));
        assertTrue(hasBrowserValidation || errorMsg.isVisible(),
                "Expected a validation error message or HTML5 invalid state for the category name field");
    }

    @Then("no category rows should match {string}")
    public void noCategoryRowsShouldMatch(String searchTerm) {
        Locator matchingRows = page.locator("table tbody tr").filter(new Locator.FilterOptions().setHasText(searchTerm));
        assertTrue(matchingRows.count() == 0,
                "Expected no category rows to match '" + searchTerm + "', but found " + matchingRows.count());
    }

    @Then("the message {string} should be visible")
    public void theMessageShouldBeVisible(String expectedMessage) {
        Locator msg = page.getByText(expectedMessage).first();
        msg.waitFor();
        assertTrue(msg.isVisible(), "Expected message '" + expectedMessage + "' to be visible");
    }

    @When("I navigate to the Admin Categories Add page")
    public void iNavigateToTheAdminCategoriesAddPage() {
        page.navigate(BASE_URL + "/admin/categories/add");
        page.waitForLoadState();
    }

    @When("I attempt to create a sub-category named {string} under parent {string} via the UI")
    public void iAttemptToCreateASubCategoryNamedUnderParentViaTheUi(String subCategoryName, String parentName) {
        Locator nameInput = page.locator("input[name='name'], input#name, input[placeholder*='name' i]").first();
        nameInput.waitFor();
        nameInput.fill(subCategoryName);

        Locator parentSelect = page.locator("select[name='parentId'], select#parentId, select[name='parent'], select").first();
        parentSelect.waitFor();
        parentSelect.selectOption(new SelectOption().setLabel(parentName));

        Locator saveBtn = page.locator("button[type='submit'], button:has-text('Save'), button:has-text('Create')").first();
        saveBtn.click();
        page.waitForTimeout(500);
    }

    @Then("the error message {string} should be visible")
    public void theErrorMessageShouldBeVisible(String expectedMessage) {
        Locator errorLocator = page.getByText(expectedMessage).first();
        errorLocator.waitFor();
        assertTrue(errorLocator.isVisible(),
                "Expected error message '" + expectedMessage + "' to be visible");
    }

    @When("I navigate to the Edit Category page for ID {string}")
    public void iNavigateToTheEditCategoryPageForId(String categoryId) {
        page.navigate(BASE_URL + "/admin/categories/edit/" + categoryId);
        page.waitForLoadState();
    }
}
