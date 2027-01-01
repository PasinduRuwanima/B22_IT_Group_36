# Part 2 — 224192P: Plant Management automation and local Jenkins

IS4600 · QA Training App | Member 3 | Admin Plant Management

**Prerequisite:** complete Part 1. Do not initialize a second Maven project. Use the same group repository, common World, hooks, config, authentication and API transport. This guide adds only the Plant suite, a small Category fixture client to merge with Member 1, and local Jenkins. Copy the Java source files from the two updated guides into the same Maven repository; the old TypeScript starter ZIP is not suitable without migration.

## 1. Identify what is actually yours

Your assigned endpoints are GET/POST /api/admin/plants and GET/PUT/DELETE /api/admin/plants/{id} (Member 3 in module split p. 1). The list, add and edit pages are described in SRS §6.4. GET /api/admin/plants/in-stock is Member 4's endpoint. Category creation/deletion is a prerequisite, not a scored case for you. The old guide's BUG-004 client catalog Out of Stock example is not present among your nine reports; Client Catalog belongs to Member 2. Do not copy that example into your submitted Plant bug suite.

The uploaded Test Cases.pdf contains bug reports, not a table of all 15 API and 15 UI manual cases. Pages 21–29 identify nine distinct reports for 224192P. Use the final report IDs where given, not the original guide's provisional BUG-001/002/003. Pages 24–29 have blank ID fields; the labels P224192_P24 etc. are proposed temporary traceability tags, not official bug IDs. All TC_... identifiers below are newly proposed automation IDs; reconcile them with your team's actual test-case sheet before submission.

| Report / page | Coverage | SRS and expected behaviour | Automation cases |
|---|---|---|---|
| BUG-021 / 21 | API + UI, POST/PUT | §§4.3, 6.4.2: price >0; reject zero and preserve stored data | 10 API (5 raw variants × create/update); 6 UI (3 text variants × add/edit) |
| BUG-022 / 22 | UI | §6.4.1: yellow Low badge only below 5 | 1 UI boundary scenario (0,4,5,6) |
| BUG-023 / 23 | API + UI | §§2.4, 4.8, 6.4.1: each record occurs on exactly one page | 5 API traversals; 1 UI scenario (12 rows, 10/page) |
| P224192_P24 / 24 | API POST | §4.7: field-level error for invalid quantity; exact maximum not specified | 2 API review cases (2147483648, 99999999999) |
| P224192_P25 / 25 | API POST | §§4.7, 6.4.2: proposed strict name type validation; exact wrong-type message unspecified | 2 API review cases (number and array) |
| P224192_P26 / 26 | API GET | §4.8: proposed rejection of explicitly empty sortBy, sortDir, page, size | 4 API review cases |
| P224192_P27 / 27 | API PUT | §4.6: 404 for absent record; invalid-body vs absence precedence unspecified | 1 API review + 1 control |
| P224192_P28 / 28 | API POST | §§4.7, 6.4.2: numeric text accepted; whitespace trimming unspecified | 1 API review case |
| P224192_P29 / 29 | API GET | §§4.8, 6.4.1: partial case-insensitive search; whitespace trimming unspecified | 2 API review cases |

Coverage: 27 API bug scenarios (15 confirmed and 12 review) and 8 UI bug scenarios, plus one API control (36 total scenarios). Treat BUG-021, BUG-022, BUG-023 as confirmed regression expectations. Other reports are exploratory; their proposed assertions are deliberately tagged @review and should not be treated as confirmed defects until your team/SRS owner validates the interpretation. The uploaded evidence says some ambiguous inputs are accepted; accepting them may be intentional. The overflow report is about field-level errors, not an SRS-specified 32-bit bound. For the array name case, an errors.name response already observed may pass the supplied generic check; to detect the reported non-SRS message, obtain the required exact wrong-type message and tighten that assertion. Do not invent it. For BUG-022 the supplied locators test Low presence/absence; verify the yellow styling in the live app and add a computed-colour or CSS assertion if required by your marking rubric.

## 2. Add the module-specific files

From the Part 1 repository root, copy the files below into their specified locations. The folder allocation is already created. If Member 1 has an existing `CategoryApi.java`, merge the two methods and adapt calls to their shared interface rather than overwriting their work. Verify the category JSON request key parentId in Swagger; the SRS describes hierarchy but does not define endpoint body keys. Confirm data.content, data.totalElements, data.id, categoryId, and price response fields against Swagger and the live app. The original guide's code snippets use those model conventions.

### 2.1 Request templates and clients

`src/test/resources/payloads/category/category.json`

```json
{"name":"", "parentId":null}
```

`src/test/resources/payloads/plant/plant.json`

```json
{"name":"", "categoryId":0, "price":100, "quantity":10}
```

`src/test/java/qa/training/api/category/CategoryApi.java`

```java
// Area: CAT - shared endpoint client owned by Member 1
// Coordinate with Member 1: merge these methods into their client, not a duplicate.
package qa.training.api.category;
import com.microsoft.playwright.APIRequestContext;
import qa.training.api.common.ApiClient;
import qa.training.api.common.ApiClient.ApiResult;

public final class CategoryApi {
    private static final String BASE = "/api/admin/categories";
    public static ApiResult create(APIRequestContext api, String token, Object body) {
        return ApiClient.request(api, "POST", BASE, token, body, null);
    }
    public static ApiResult remove(APIRequestContext api, String token, int id) {
        return ApiClient.request(api, "DELETE", BASE + "/" + id, token, null, null);
    }
}
```

`src/test/java/qa/training/api/plant/PlantApi.java`

```java
// Area: PLT - Member 3 endpoint client
package qa.training.api.plant;
import com.microsoft.playwright.APIRequestContext;
import qa.training.api.common.ApiClient;
import qa.training.api.common.ApiClient.ApiResult;
import java.util.Map;

public final class PlantApi {
    private static final String BASE = "/api/admin/plants";
    // JSON responses retain id, name, categoryId, price, quantity, lowStock;
    // list responses retain content and totalElements. No coercion in the client.
    public static ApiResult create(APIRequestContext api, String token, Object body) {
        return ApiClient.request(api, "POST", BASE, token, body, null);
    }
    public static ApiResult getById(APIRequestContext api, String token, int id) {
        return ApiClient.request(api, "GET", BASE + "/" + id, token, null, null);
    }
    public static ApiResult update(APIRequestContext api, String token, int id, Object body) {
        return ApiClient.request(api, "PUT", BASE + "/" + id, token, body, null);
    }
    public static ApiResult remove(APIRequestContext api, String token, int id) {
        return ApiClient.request(api, "DELETE", BASE + "/" + id, token, null, null);
    }
    public static ApiResult list(APIRequestContext api, String token, Map<String, ?> query) {
        return ApiClient.request(api, "GET", BASE, token, null, query);
    }
}
```

### 2.2 Scenario-owned fixtures

The helpers create a uniquely named main/subcategory pair and unique plant prefix per scenario. Names meet SRS lengths (categories 3–10; plants 3–25). API requests that unexpectedly succeed are tracked before asserting. On every After hook, delete only the scenario's plant IDs and plants matching its unique prefix/category, then the subcategory, then the main category. The cleanup query requests 100 rows; each scenario creates fewer than 100. No purge of sales or the whole store. The original guide's wipe-all strategy was intentionally replaced because of the group split. If the DB contains client/sale activity referencing the fixture, cleanup may fail; use a disposable local database and avoid other users during execution. The raw JSON helper inserts values as exact JSON literals; Parsing and reserializing numbers in Java can normalize 0.00 or -0; the raw helper therefore sends the literal string unchanged.

`src/test/java/qa/training/support/plant/PlantData.java`

```java
// Area: PLT - isolated data, raw JSON and scoped cleanup
package qa.training.support.plant;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import qa.training.support.common.*;
import qa.training.api.common.ApiClient;
import qa.training.api.common.ApiClient.ApiResult;
import qa.training.api.category.CategoryApi;
import qa.training.api.plant.PlantApi;
import java.util.*;

public final class PlantData {
    public static class Fixture {
        public final String prefix, categoryName;
        public final int categoryId;
        public JsonNode plant;
        public final List<String> names = new ArrayList<>();
        public final Set<Integer> tracked = new LinkedHashSet<>();
        public Fixture(String prefix, int categoryId, String categoryName) {
            this.prefix = prefix; this.categoryId = categoryId; this.categoryName = categoryName;
        }
    }
    public static Fixture fixture(TestWorld w) {
        var f = (Fixture) w.state.get("plant.fixture");
        if (f == null) throw new IllegalStateException("Plant fixture missing");
        return f;
    }
    private static void removePlant(TestWorld w, int id) {
        var r = PlantApi.remove(w.api, w.admin(), id);
        if (!Set.of(200, 404).contains(r.status()))
            throw new IllegalStateException("Plant cleanup " + id + ": " + r.status());
    }
    private static int category(TestWorld w, String name, Integer parentId) {
        ObjectNode body = Payloads.loadPayload("category/category.json");
        body.put("name", name);
        if (parentId == null) body.putNull("parentId"); else body.put("parentId", parentId.intValue());
        var r = CategoryApi.create(w.api, w.admin(), body);
        JsonNode idNode = r.body().path("data").path("id");
        if (r.status() != 201 || !idNode.isIntegralNumber() || !idNode.canConvertToInt())
            throw new IllegalStateException("Category precondition: " + r);
        int id = idNode.intValue();
        w.cleanup.add(() -> {
            var d = CategoryApi.remove(w.api, w.admin(), id);
            if (!Set.of(200, 404).contains(d.status()))
                throw new IllegalStateException("Category cleanup: " + d.status());
        });
        return id;
    }
    public static void setupFixture(TestWorld w) {
        Config.requireWrites();
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 7);
        int parent = category(w, "M" + suffix, null);
        String categoryName = "S" + suffix;
        int categoryId = category(w, categoryName, parent);
        Fixture f = new Fixture("P" + suffix, categoryId, categoryName);
        w.state.put("plant.fixture", f);
        // LIFO: delete only this fixture's plants before its two categories.
        w.cleanup.add(() -> {
            Set<Integer> ids = new LinkedHashSet<>(f.tracked);
            var r = PlantApi.list(w.api, w.admin(), Map.of("search", f.prefix, "size", 100));
            JsonNode content = r.body().path("data").path("content");
            if (r.status() != 200 || !content.isArray())
                throw new IllegalStateException("Cannot find fixture for cleanup");
            for (JsonNode p : content) {
                if (p.path("name").asText().startsWith(f.prefix)
                    && p.path("categoryId").asInt(-1) == f.categoryId) ids.add(p.path("id").intValue());
            }
            for (int id : ids) removePlant(w, id);
        });
    }
    public static ObjectNode payload(TestWorld w, String name) {
        return payload(w, name, 12.50, 5);
    }
    public static ObjectNode payload(TestWorld w, String name, double price, int quantity) {
        ObjectNode body = Payloads.loadPayload("plant/plant.json");
        body.put("name", name).put("categoryId", fixture(w).categoryId)
            .put("price", price).put("quantity", quantity);
        return body;
    }
    // Keep 0.00, -0 and JSON strings exactly as written in the case.
    public static String rawField(ObjectNode body, String field, String raw) {
        if (!Set.of("price", "quantity", "name").contains(field))
            throw new IllegalArgumentException("Unknown field: " + field);
        ApiClient.parse(raw); // syntax guard; do not coerce the parsed value
        ObjectNode copy = body.deepCopy();
        copy.put(field, "__RAW_FIELD__");
        return ApiClient.stringify(copy).replace("\"__RAW_FIELD__\"", raw);
    }
    public static void track(TestWorld w, ApiResult r) {
        JsonNode id = r.body().path("data").path("id");
        if (r.status() == 201 && id.isIntegralNumber() && id.canConvertToInt())
            fixture(w).tracked.add(id.intValue());
    }
    public static JsonNode seedPlant(TestWorld w, String name) { return seedPlant(w, name, 5); }
    public static JsonNode seedPlant(TestWorld w, String name, int quantity) {
        var r = PlantApi.create(w.api, w.admin(), payload(w, name, 12.50, quantity));
        track(w, r);
        JsonNode data = r.body().path("data");
        if (r.status() != 201 || !data.isObject()) throw new IllegalStateException("Plant precondition: " + r);
        return data;
    }
    public static List<JsonNode> matching(TestWorld w, String search) {
        var r = PlantApi.list(w.api, w.admin(), Map.of("search", search, "size", 100,
            "sortBy", "name", "sortDir", "asc"));
        JsonNode content = r.body().path("data").path("content");
        if (r.status() != 200 || !content.isArray()) throw new IllegalStateException("Follow-up list: " + r);
        List<JsonNode> plants = new ArrayList<>();
        content.forEach(plants::add);
        return plants;
    }
}
```

### 2.3 Page Objects

Form test IDs and list row CSS are taken from the original guide pp. 17–19. The Search and Next selectors are proposed from SRS common list behaviour; inspect the real DOM with Playwright Inspector and change only the Page Object if those selectors differ. Use no fixed waits; register response listeners before navigation/click, and use Playwright Java assertions to wait for visible rows. Confirm pagination summary uses an en dash and exact text. Edit page ID comes from the fixture, not a hard-coded database record.

`src/test/java/qa/training/ui/plant/PlantFormPage.java`

```java
// Area: PLT - actions and locators, no assertions
package qa.training.ui.plant;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;

public class PlantFormPage {
    private final Page page;
    public PlantFormPage(Page page) { this.page = page; }
    public void open(Integer id) {
        page.navigate(id == null ? "/admin/plants/add" : "/admin/plants/edit/" + id);
        page.getByTestId("plant-form").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }
    public void fill(String name, String category, String price, String quantity) {
        page.getByTestId("plant-name").fill(name);
        page.getByTestId("plant-category").selectOption(new SelectOption().setLabel(category));
        page.getByTestId("plant-price").fill(price);
        page.getByTestId("plant-quantity").fill(quantity);
    }
    public void save() { page.getByTestId("plant-save").click(); }
    public Locator error(String field) { return page.getByTestId("plant-" + field + "-error"); }
}
```

`src/test/java/qa/training/ui/plant/PlantListPage.java`

```java
// Area: PLT - list actions and element getters
package qa.training.ui.plant;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import java.net.URI;
import java.util.regex.Pattern;

public class PlantListPage {
    private final Page page;
    public PlantListPage(Page page) { this.page = page; }
    private void waitList(Runnable action) {
        // Playwright registers the response listener before running the action.
        page.waitForResponse(r -> URI.create(r.url()).getPath().equals("/api/admin/plants")
            && r.request().method().equals("GET"), action);
    }
    public void open() { waitList(() -> page.navigate("/admin/plants")); }
    public void search(String term) {
        // Confirm the textbox and button with Playwright Inspector in your app.
        page.getByRole(AriaRole.TEXTBOX).fill(term);
        waitList(() -> page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Search").setExact(true)).click());
    }
    public void next() {
        waitList(() -> page.getByText("Next", new Page.GetByTextOptions().setExact(true)).click());
    }
    public Locator row(String name) {
        return page.locator("tr[data-id]").filter(new Locator.FilterOptions().setHas(
            page.locator(".plant-name").filter(new Locator.FilterOptions()
                .setHasText(Pattern.compile("^" + Pattern.quote(name) + "$")))));
    }
    public Locator quantity(String name) { return row(name).locator(".plant-quantity"); }
    public Locator badge(String name) { return quantity(name).locator(".badge"); }
    public Locator names() { return page.locator("tr[data-id] .plant-name"); }
    public Locator summary(String text) { return page.getByText(text, new Page.GetByTextOptions().setExact(true)); }
}
```

## 3. Write the Gherkin scenarios

The following are complete proposed feature files. Each scenario has its own traceability tag. Feature- level @api or @ui selects the layer; @plant @224192P isolates your suite. A scenario with raw JSON uses a Gherkin doc string so quoted numbers, arrays and whitespace reach the request intact. You can also consolidate repeated cases into Scenario Outlines with individual Examples tags, as in the original guide; separate scenarios here make IDs explicit.

API: zero-price rejection and persistence checks, full-page traversal with deterministic name sorting, field errors, explicit empty values, missing-ID control and invalid-body case, price whitespace, search whitespace. UI: add/edit rejection with persisted-state checks, badge boundary, and second-page rows and summary. Filter pagination and badge scenarios by the unique fixture prefix so unrelated plants are not counted. For whitespace-only search, the whole dataset may matter; run on a dedicated DB without pre-existing plant names containing two consecutive spaces. If legitimate matches exist, adapt the oracle to compare the expected literal matches rather than an empty result.

`src/test/resources/features/api/plant/plant-bugs.feature`

```gherkin
# Area: PLT - SRS 2.4, 4.3, 4.6-4.8, 6.4; reports pp.21-29.
@api @plant @224192P
Feature: Admin Plant Management API bug regression
  Background:
    Given the admin is authenticated with the API
    And an isolated plant fixture exists

  @bug @BUG_021 @TC_API_BUG_021_01
  Scenario: Create rejects price 0
    When the admin sends a create request with raw price:
      """
      0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_06
  Scenario: Update rejects price 0
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_API_BUG_021_02
  Scenario: Create rejects price 0.00
    When the admin sends a create request with raw price:
      """
      0.00
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_07
  Scenario: Update rejects price 0.00
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      0.00
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_API_BUG_021_03
  Scenario: Create rejects price -0
    When the admin sends a create request with raw price:
      """
      -0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_08
  Scenario: Update rejects price -0
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      -0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_API_BUG_021_04
  Scenario: Create rejects price "0"
    When the admin sends a create request with raw price:
      """
      "0"
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_09
  Scenario: Update rejects price "0"
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      "0"
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_API_BUG_021_05
  Scenario: Create rejects price "-0.0"
    When the admin sends a create request with raw price:
      """
      "-0.0"
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_10
  Scenario: Update rejects price "-0.0"
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      "-0.0"
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_023 @TC_API_BUG_023_01
  Scenario: All 11 fixture plants appear with page size 5
    Given 11 ordered fixture plants exist
    When the admin lists all fixture pages of size 5
    Then every fixture page should contain exactly the expected ordered plants

  @bug @BUG_023 @TC_API_BUG_023_02
  Scenario: All 35 fixture plants appear with page size 3
    Given 35 ordered fixture plants exist
    When the admin lists all fixture pages of size 3
    Then every fixture page should contain exactly the expected ordered plants

  @bug @BUG_023 @TC_API_BUG_023_03
  Scenario: All 35 fixture plants appear with page size 4
    Given 35 ordered fixture plants exist
    When the admin lists all fixture pages of size 4
    Then every fixture page should contain exactly the expected ordered plants

  @bug @BUG_023 @TC_API_BUG_023_04
  Scenario: All 35 fixture plants appear with page size 5
    Given 35 ordered fixture plants exist
    When the admin lists all fixture pages of size 5
    Then every fixture page should contain exactly the expected ordered plants

  @bug @BUG_023 @TC_API_BUG_023_05
  Scenario: All 35 fixture plants appear with page size 10
    Given 35 ordered fixture plants exist
    When the admin lists all fixture pages of size 10
    Then every fixture page should contain exactly the expected ordered plants

  @bug @review @P224192_P24 @TC_API_P24_01
  Scenario: Overflow 2147483648 receives a quantity field error
    When the admin sends a create request with raw quantity:
      """
      2147483648
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "quantity"
    And no new fixture plant should exist

  @bug @review @P224192_P24 @TC_API_P24_02
  Scenario: Overflow 99999999999 receives a quantity field error
    When the admin sends a create request with raw quantity:
      """
      99999999999
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "quantity"
    And no new fixture plant should exist

  @bug @review @P224192_P25 @TC_API_P25_01
  Scenario: Wrong name JSON type 12345 receives a name error
    When the admin sends a create request with raw name:
      """
      12345
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "name"
    And no new fixture plant should exist

  @bug @review @P224192_P25 @TC_API_P25_02
  Scenario: Wrong name JSON type ["abc"] receives a name error
    When the admin sends a create request with raw name:
      """
      ["abc"]
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "name"
    And no new fixture plant should exist

  @bug @review @P224192_P26 @TC_API_P26_01
  Scenario: Explicitly empty sortBy is rejected
    When the admin lists plants with empty sortBy
    Then the response status code should be 400
    And the list parameter error should start with "Invalid sortBy value. Allowed:"

  @bug @review @P224192_P26 @TC_API_P26_02
  Scenario: Explicitly empty sortDir is rejected
    When the admin lists plants with empty sortDir
    Then the response status code should be 400
    And the list parameter error should start with "Invalid sortDir value. Allowed: asc, desc"

  @bug @review @P224192_P26 @TC_API_P26_03
  Scenario: Explicitly empty page is rejected
    When the admin lists plants with empty page
    Then the response status code should be 400
    And the list parameter error should start with "Page must be 1 or greater"

  @bug @review @P224192_P26 @TC_API_P26_04
  Scenario: Explicitly empty size is rejected
    When the admin lists plants with empty size
    Then the response status code should be 400
    And the list parameter error should start with "Size must be between 1 and 100"

  @bug @review @P224192_P27 @TC_API_P27_01
  Scenario: Missing plant with invalid body returns not found
    Given plant ID 999999 is absent
    When the admin updates absent plant ID 999999 with invalid body
    Then the response status code should be 404
    And the response should fail with message "Plant not found"

  @control @P224192_P27 @TC_API_P27_02
  Scenario: Missing plant with valid body returns not found
    Given plant ID 999999 is absent
    When the admin updates absent plant ID 999999 with valid body
    Then the response status code should be 404
    And the response should fail with message "Plant not found"

  @bug @review @P224192_P28 @TC_API_P28_01
  Scenario: Whitespace-padded price is rejected if strict numeric parsing is required
    When the admin sends a create request with raw price:
      """
      " 5 "
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be a number"
    And no new fixture plant should exist

  @bug @review @P224192_P29 @TC_API_P29_01
  Scenario: Search preserves only whitespace if literal matching is required
    Given a fixture search target exists
    When the admin searches plants using only whitespace
    Then the response status code should be 200
    And the response should contain no plant records

  @bug @review @P224192_P29 @TC_API_P29_02
  Scenario: Search preserves leading whitespace if literal matching is required
    Given a fixture search target exists
    When the admin searches plants using leading whitespace
    Then the response status code should be 200
    And the response should contain no plant records
```

`src/test/resources/features/ui/plant/plant-bugs.feature`

```gherkin
# Area: PLT - SRS 2.4, 6.4; reports pp.21-23.
@ui @plant @224192P
Feature: Admin Plant Management UI bug regression
  Background:
    Given the admin is logged in to the Admin App
    And an isolated plant fixture exists

  @bug @BUG_021 @TC_UI_BUG_021_01
  Scenario: Add form rejects price 0
    Given the admin opens the Add Plant form
    When the admin saves the Add Plant form with price "0"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Add Plant form
    And no new fixture plant should exist

  @bug @BUG_021 @TC_UI_BUG_021_04
  Scenario: Edit form rejects price 0
    Given a valid fixture plant exists
    And the admin opens the Edit Plant form
    When the admin saves the Edit Plant form with price "0"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Edit Plant form
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_UI_BUG_021_02
  Scenario: Add form rejects price 0.00
    Given the admin opens the Add Plant form
    When the admin saves the Add Plant form with price "0.00"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Add Plant form
    And no new fixture plant should exist

  @bug @BUG_021 @TC_UI_BUG_021_05
  Scenario: Edit form rejects price 0.00
    Given a valid fixture plant exists
    And the admin opens the Edit Plant form
    When the admin saves the Edit Plant form with price "0.00"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Edit Plant form
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_UI_BUG_021_03
  Scenario: Add form rejects price -0
    Given the admin opens the Add Plant form
    When the admin saves the Add Plant form with price "-0"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Add Plant form
    And no new fixture plant should exist

  @bug @BUG_021 @TC_UI_BUG_021_06
  Scenario: Edit form rejects price -0
    Given a valid fixture plant exists
    And the admin opens the Edit Plant form
    When the admin saves the Edit Plant form with price "-0"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Edit Plant form
    And the fixture plant should still have price 12.50

  @bug @BUG_022 @TC_UI_BUG_022_01
  Scenario: Low badge appears only for quantities below 5
    Given plants with quantities 0, 4, 5 and 6 exist
    When the admin opens the list filtered to fixture plants
    Then only quantities below 5 should show the Low badge

  @bug @BUG_023 @TC_UI_BUG_023_01
  Scenario: Page 2 contains the eleventh and twelfth plants
    Given 12 ordered fixture plants exist
    When the admin opens the list filtered to fixture plants
    Then fixture positions 1 through 10 should be visible in order
    And the fixture list summary should read "Showing 1–10 of 12 plants"
    When the admin goes to the next fixture page
    Then fixture positions 11 through 12 should be visible in order
    And the fixture list summary should read "Showing 11–12 of 12 plants"
```

## 4. Connect the feature files to Java steps

The API step definitions manage setup, request capture and assertions; the UI step definitions call Page Objects and use Playwright Java assertions. The shared status, message and field assertions from Part 1 are reused. Cucumber steps are global: UI can use the API step no new fixture plant should exist or the fixture plant should still have price ... to prove the saved state. No assertions inside the Page Objects or API clients. Fixture helpers throw descriptive prerequisite errors; do not count these as reproduced bugs. Each step class receives the same scenario World through PicoContainer constructor injection.

`src/test/java/qa/training/step_definitions/api/plant/PlantApiSteps.java`

```java
// Area: PLT - fixture, API actions and assertions
package qa.training.step_definitions.api.plant;
import io.cucumber.java.en.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import qa.training.support.common.TestWorld;
import qa.training.api.common.ApiClient;
import qa.training.api.common.ApiClient.ApiResult;
import qa.training.api.plant.PlantApi;
import java.util.*;
import static org.junit.Assert.*;
import static qa.training.support.plant.PlantData.*;

public class PlantApiSteps {
    private final TestWorld w;
    public PlantApiSteps(TestWorld w) { this.w = w; }
    private void wName(String raw) {
        JsonNode value = ApiClient.parse(raw);
        w.state.put("plant.rawName", value.isArray() ? value.path(0).asText() : value.asText());
    }
    // ---- Given ----
    @Given("an isolated plant fixture exists")
    public void isolated() { setupFixture(w); }
    @Given("a valid fixture plant exists")
    public void valid() {
        var f = fixture(w);
        f.plant = seedPlant(w, f.prefix + "One");
    }
    @Given("{int} ordered fixture plants exist")
    public void ordered(int n) {
        var f = fixture(w);
        for (int i = 1; i <= n; i++) {
            String name = f.prefix + String.format(Locale.ROOT, "%02d", i);
            seedPlant(w, name);
            f.names.add(name);
        }
    }
    @Given("plants with quantities 0, 4, 5 and 6 exist")
    public void quantities() {
        var f = fixture(w);
        for (int n : new int[]{0,4,5,6}) seedPlant(w, f.prefix + "Q" + n, n);
    }
    @Given("a fixture search target exists")
    public void target() { seedPlant(w, fixture(w).prefix + "dupnm"); }
    @Given("plant ID {int} is absent")
    public void absent(int id) {
        var r = PlantApi.getById(w.api, w.admin(), id);
        assertEquals("Missing-ID precondition; choose another absent ID if needed", 404, r.status());
    }
    // ---- When ----
    @When("the admin sends a create request with raw {word}:")
    public void createRaw(String field, String raw) {
        var f = fixture(w);
        String body = rawField(payload(w, f.prefix + "New"), field, raw);
        var r = PlantApi.create(w.api, w.admin(), body);
        track(w, r); // even an unexpected 201 must be cleaned up
        w.lastResponse = r;
        if (field.equals("name")) wName(raw);
    }
    @When("the admin sends an update request with raw price:")
    public void updateRaw(String raw) {
        JsonNode p = fixture(w).plant;
        w.lastResponse = PlantApi.update(w.api, w.admin(), p.path("id").intValue(),
            rawField(payload(w, p.path("name").asText()), "price", raw));
    }
    @When("the admin lists all fixture pages of size {int}")
    public void pages(int size) {
        var f = fixture(w);
        List<ApiResult> pages = new ArrayList<>();
        for (int page = 1; page <= (int) Math.ceil((double) f.names.size() / size); page++) {
            pages.add(PlantApi.list(w.api, w.admin(), Map.of("page", page, "size", size,
                "search", f.prefix, "sortBy", "name", "sortDir", "asc")));
        }
        w.state.put("plant.pages", pages);
        w.state.put("plant.pageSize", size);
    }
    @When("the admin lists plants with empty {word}")
    public void empty(String param) { w.lastResponse = PlantApi.list(w.api, w.admin(), Map.of(param, "")); }
    @When("the admin updates absent plant ID {int} with {word} body")
    public void updateAbsent(int id, String kind) {
        w.lastResponse = PlantApi.update(w.api, w.admin(), id,
            kind.equals("valid") ? payload(w, fixture(w).prefix + "Missing") : ApiClient.JSON.createObjectNode());
    }
    @When("the admin searches plants using {word} whitespace")
    public void whitespace(String kind) {
        String term = kind.equals("only") ? " " : " " + fixture(w).prefix + "dupnm";
        w.lastResponse = PlantApi.list(w.api, w.admin(), Map.of("search", term, "size", 100));
    }
    // ---- Then ----
    @Then("no new fixture plant should exist")
    public void noNew() {
        var f = fixture(w);
        var candidates = matching(w, f.prefix);
        assertEquals("new fixture plants", 0L,
            candidates.stream().filter(p -> p.path("categoryId").asInt(-1) == f.categoryId).count());
        Object rawName = w.state.get("plant.rawName");
        if (rawName instanceof String name) {
            var extra = matching(w, name);
            assertEquals("wrong-type name not stored", 0L,
                extra.stream().filter(p -> p.path("categoryId").asInt(-1) == f.categoryId).count());
        }
        assertEquals("unexpected successful create", 0, f.tracked.size());
    }
    @Then("the fixture plant should still have price {float}")
    public void savedPrice(float price) {
        JsonNode p = fixture(w).plant;
        var r = PlantApi.getById(w.api, w.admin(), p.path("id").intValue());
        assertEquals("follow-up GET", 200, r.status());
        double actual = Double.parseDouble(r.body().path("data").path("price").asText());
        assertEquals("saved price", (double) price, actual, 0.0);
    }
    @Then("every fixture page should contain exactly the expected ordered plants")
    @SuppressWarnings("unchecked")
    public void orderedPages() {
        var f = fixture(w);
        var pages = (List<ApiResult>) w.state.get("plant.pages");
        int size = (Integer) w.state.get("plant.pageSize");
        assertTrue("first page contains records", size > 0);
        List<String> names = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) {
            var r = pages.get(i);
            assertEquals("page " + (i+1) + " status", 200, r.status());
            assertEquals("page " + (i+1) + " success", BooleanNode.TRUE, r.body().get("success"));
            JsonNode data = r.body().path("data");
            JsonNode total = data.path("totalElements");
            assertTrue("page total is numeric", total.isIntegralNumber());
            assertEquals("page " + (i+1) + " total", f.names.size(), total.intValue());
            JsonNode content = data.path("content");
            assertTrue("page content is an array", content.isArray());
            List<String> got = new ArrayList<>();
            content.forEach(p -> got.add(p.path("name").asText()));
            assertEquals("page " + (i+1) + " rows", f.names.subList(i*size, Math.min((i+1)*size, f.names.size())), got);
            names.addAll(got);
        }
        assertEquals("complete ordered traversal, no missing or duplicate rows", f.names, names);
    }
    @Then("the list parameter error should start with {string}")
    public void parameterError(String prefix) {
        JsonNode body = w.response().body();
        assertEquals("success flag", BooleanNode.FALSE, body.get("success"));
        // SRS lists the message text; Swagger must confirm top-level vs errors field.
        List<JsonNode> messages = new ArrayList<>();
        messages.add(body.path("message"));
        body.path("errors").forEach(messages::add);
        assertTrue("Expected " + prefix + "; got " + body,
            messages.stream().anyMatch(m -> m.isTextual() && m.asText().startsWith(prefix)));
    }
    @Then("the response should contain no plant records")
    public void noRecords() {
        var r = w.response();
        assertEquals("success flag", BooleanNode.TRUE, r.body().get("success"));
        JsonNode data = r.body().path("data");
        assertEquals("search results", ApiClient.JSON.createArrayNode(), data.get("content"));
        JsonNode total = data.path("totalElements");
        assertTrue("search total is numeric", total.isIntegralNumber());
        assertEquals("search total", 0, total.intValue());
    }
}
```

`src/test/java/qa/training/step_definitions/ui/plant/PlantUiSteps.java`

```java
// Area: PLT - Admin UI actions and assertions
package qa.training.step_definitions.ui.plant;
import io.cucumber.java.en.*;
import qa.training.support.common.TestWorld;
import qa.training.ui.plant.*;
import java.util.regex.Pattern;
import static qa.training.support.plant.PlantData.fixture;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PlantUiSteps {
    private final TestWorld w;
    public PlantUiSteps(TestWorld w) { this.w = w; }
    @Given("the admin opens the {word} Plant form")
    public void openForm(String mode) {
        new PlantFormPage(w.ui()).open(mode.equals("Edit") ? fixture(w).plant.path("id").intValue() : null);
    }
    @When("the admin saves the {word} Plant form with price {string}")
    public void saveForm(String mode, String price) {
        var f = fixture(w);
        var form = new PlantFormPage(w.ui());
        form.fill(mode.equals("Edit") ? f.plant.path("name").asText() : f.prefix + "New",
            f.categoryName, price, "5");
        form.save();
    }
    @When("the admin opens the list filtered to fixture plants")
    public void openList() {
        var list = new PlantListPage(w.ui());
        list.open();
        list.search(fixture(w).prefix);
    }
    @When("the admin goes to the next fixture page")
    public void next() { new PlantListPage(w.ui()).next(); }
    @Then("the price error should read {string}")
    public void priceError(String msg) { assertThat(new PlantFormPage(w.ui()).error("price")).hasText(msg); }
    @Then("the admin should remain on the {word} Plant form")
    public void remain(String mode) {
        String path = mode.equals("Edit") ? "/admin/plants/edit/" + fixture(w).plant.path("id").intValue()
            : "/admin/plants/add";
        assertThat(w.ui()).hasURL(Pattern.compile(Pattern.quote(path) + "$"));
    }
    @Then("only quantities below 5 should show the Low badge")
    public void lowBadge() {
        var list = new PlantListPage(w.ui());
        for (int q : new int[]{0,4,5,6}) {
            String name = fixture(w).prefix + "Q" + q;
            assertThat(list.row(name)).isVisible();
            if (q < 5) {
                assertThat(list.badge(name)).isVisible();
                assertThat(list.badge(name)).hasText("Low");
                // Confirm the app's yellow badge CSS or computed colour in Inspector.
            } else assertThat(list.quantity(name)).not().containsText("Low");
        }
    }
    @Then("fixture positions {int} through {int} should be visible in order")
    public void positions(int from, int to) {
        var list = new PlantListPage(w.ui());
        assertThat(list.names()).hasText(fixture(w).names.subList(from-1, to).toArray(String[]::new));
    }
    @Then("the fixture list summary should read {string}")
    public void summary(String text) { assertThat(new PlantListPage(w.ui()).summary(text)).isVisible(); }
}
```

## 5. Run locally and verify the results

1. From Part 1, compile the project (if not already compiled), install Chromium, set `.env` with real local account passwords and `ALLOW_TEST_WRITES=true` only after verifying your local test DB. Ensure the MySQL schema and application are running as in Part 1. Stop/restart the app before changing the planted-bug mode.
2. Run `mvn test-compile` and `mvn test "-Dcucumber.execution.dry-run=true"`. Resolve undefined/ambiguous steps first. Check `@setup` once with the running app using `mvn test "-Dcucumber.filter.tags=@setup"`.
3. Start the app normally (remove TRAINING_BUGS in PowerShell: `Remove-Item Env:TRAINING_BUGS -ErrorAction SilentlyContinue`, then `java -jar qa-training-app.jar`). Execute the confirmed regression and the review suite separately.

```powershell
mvn test "-Dcucumber.filter.tags=@plant and @224192P and @bug and not @review"
mvn test "-Dcucumber.filter.tags=@plant and @224192P and @review"
mvn test "-Dcucumber.filter.tags=@plant and @224192P and @control"
mvn test "-Dcucumber.filter.tags=@plant and @BUG_021 and @api"
mvn test "-Dcucumber.filter.tags=@TC_UI_BUG_023_01"
mvn test "-Dcucumber.filter.tags=@plant and @ui" "-DHEADLESS=false"
```

4. Archive or copy the three files from reports/ after each actual run; later runs overwrite them. Open the HTML report and inspect the first failed assertion and screenshot, not just the overall pass count. Ensure the failure is from the expected functional difference rather than login, locator, request schema, setup or cleanup.
5. Stop the normal app. In the app terminal set `$env:TRAINING_BUGS='none'`, start the JAR again, and repeat the confirmed regression. In the original guide, eight worked examples reportedly failed with planted bugs on and passed with bugs off. That result belongs to its earlier eight-scenario project only. This expanded suite has not been executed. Exploratory reports may represent unplanted bugs or valid behaviour and need not change with TRAINING_BUGS=none. If a confirmed case fails in both modes, inspect the failure and confirm that this JAR implements the bug switch. A test can fail for reasons other than the target bug.

Submission evidence: record mode, tag expression, commit, app version, scenario results, failed assertion, UI screenshot where applicable and report artifact. Compare each scenario's expected result against SRS, not against buggy behaviour. Keep uncertain cases labelled as review; do not modify an assertion to make it green without an agreed requirement. For bug 021 confirm that the API/UI rejected the request and stored data did not change; for bug 023 compare full row

membership/order. The control case for absent ID with valid body should pass in either mode if the reported observation still holds.

## 6. Local Jenkins on Windows

Jenkins is a local CI runner; it does not replace Cucumber. The pipeline installs dependencies, checks the code, optionally starts the app, polls health, runs only 224192P scenarios, publishes reports, then stops only the app it started. Use Jenkins port 8081 and app port 8080. This is an adapted pipeline; it has not been run in a Windows Jenkins instance in this environment.

### 6.1 Install and configure Jenkins

1. Use the Windows LTS installer from https://www.jenkins.io/download/; choose a release compatible with your Java 21 runtime. Install as a service under a dedicated local service account where possible. Grant only permissions needed to read the JAR, run Java/Maven/Git, write workspace and browser cache. On a private training PC the original guide suggests LocalSystem; a dedicated account is preferable.

2. Set the service HTTP port to 8081 during setup and test it. Open http://localhost:8081, unlock using the password file path displayed by Jenkins, install suggested plugins and create your admin account. Keep Jenkins local and authenticated.

3. Make Maven, Git and Java accessible to the Jenkins service account using the system PATH. Restart the Jenkins service after installing tools. Ensure MySQL is running and the service can reach the dedicated schema. Put the app JAR at a fixed path, e.g. C:\qa-app\qa-training-app.jar, and allow the service account to read it. Create C:\pw-browsers and grant write permission to that account (or change the pipeline path).

4. Manage Jenkins → Plugins: install Pipeline, Git, JUnit, Timestamper and HTML Publisher. Cucumber Reports is optional; this pipeline uses JUnit and HTML Publisher only, so it works without the Cucumber plugin. If installing the latter, add its report-publishing step only after confirming the plugin syntax.

5. Manage Jenkins → Credentials → System → Global credentials → Add Credentials. Choose Secret text and create IDs qa-admin-password, qa-client-password, qa-db-password using your actual local passwords. Do not paste secrets into the Jenkinsfile or screenshots. The default account usernames in Part 1 are admin/user; if yours differ, set ADMIN_USER and CLIENT_USER in the environment section. Adjust DB_URL, DB_USERNAME, JAR path and browser cache for your machine.

### 6.2 Create the Jenkinsfile

The root Jenkinsfile below uses fixed suite choices (no arbitrary shell arguments), Maven dependency resolution (requires a committed POM), static checks and cleanup of dry-run reports. It sets TRAINING_BUGS=none only for the managed app in off mode. If START_APP=false, manually set the app's mode and confirm the dedicated DB before building; the parameter cannot change a running process. Do not start a managed app while port 8080 is occupied. Disable concurrent builds. A failed test is UNSTABLE, while setup/health/static failure should be FAILED. Inspect logs for actual failure type. Archive reports even for failures. Do not disable Jenkins CSP; download and open the HTML report locally if the preview is blank.

`Jenkinsfile`

```groovy
// Area: PLT - local Windows Jenkins, Member 3
pipeline {
  agent any
  options {
    timestamps()
    disableConcurrentBuilds()
    timeout(time: 45, unit: 'MINUTES')
    buildDiscarder(logRotator(numToKeepStr: '20'))
  }
  parameters {
    choice(name: 'SUITE', choices: ['confirmed', 'review', 'all', 'api', 'ui'],
      description: 'Choose only the 224192P Plant suite')
    choice(name: 'PLANTED_BUGS', choices: ['on', 'off'],
      description: 'off sets TRAINING_BUGS=none; requires managed app')
    booleanParam(name: 'START_APP', defaultValue: true,
      description: 'False uses a manually started local app')
    string(name: 'APP_JAR', defaultValue: 'C:\\qa-app\\qa-training-app.jar',
      description: 'Full path to the QA Training App JAR')
  }
  environment {
    BASE_URL = 'http://localhost:8080'
    ADMIN_PASSWORD = credentials('qa-admin-password')
    CLIENT_PASSWORD = credentials('qa-client-password')
    DB_URL = 'jdbc:mysql://localhost:3306/qa_training_app_test?serverTimezone=UTC'
    DB_USERNAME = 'qa_user'
    DB_PASSWORD = credentials('qa-db-password')
    HEADLESS = 'true'
    ALLOW_TEST_WRITES = 'true'
    PLAYWRIGHT_BROWSERS_PATH = 'C:\\pw-browsers'
  }
  stages {
    stage('Install') {
      steps {
        bat 'java -version && mvn -v'
        bat 'mvn test-compile'
        bat 'mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"'
        powershell '''
           if (Test-Path reports) { Remove-Item reports -Recurse -Force }
           New-Item reports -ItemType Directory | Out-Null
           if (Test-Path app.pid) { throw "Stale app.pid: verify old process manually" }
        '''
      }
    }
    stage('Static checks') {
      steps {
        bat 'mvn test-compile'
        bat 'mvn test "-Dcucumber.execution.dry-run=true"'
        // Remove dry-run output so it is not published as real test evidence.
        powershell 'Get-ChildItem reports | Remove-Item -Force -Recurse'
      }
    }
    stage('Start app') {
      when { expression { params.START_APP } }
      steps {
        withEnv(['JENKINS_NODE_COOKIE=dontKillMe',
                  "TRAINING_BUGS=${params.PLANTED_BUGS == 'off' ? 'none' : ''}"]) {
           powershell '''
             $ErrorActionPreference = "Stop"
             if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
               throw "Port 8080 is already occupied. Stop the app or untick START_APP."
             }
             if (-not $env:TRAINING_BUGS) { Remove-Item Env:TRAINING_BUGS -ErrorAction SilentlyContinue }
             $jar = (Resolve-Path $env:APP_JAR).Path
             $app = Start-Process -FilePath "java" -ArgumentList "-jar", ('"' + $jar + '"') `
               -WorkingDirectory (Split-Path $jar) `
               -RedirectStandardOutput (Join-Path $pwd "app.log") `
                    -RedirectStandardError (Join-Path $pwd "app-error.log") `
                    -PassThru -WindowStyle Hidden
                  $app.Id | Out-File -Encoding ascii app.pid
                '''
                script { env.APP_STARTED = 'true' }
            }
        }
      }
      stage('Health check') {
        steps {
          powershell '''
            $deadline = (Get-Date).AddMinutes(3)
            do {
              try {
                 $h = Invoke-RestMethod "$env:BASE_URL/api/health" -TimeoutSec 5
                 if ($h.data.status -eq "UP") { Write-Host "App is UP"; exit 0 }
              } catch { }
              Start-Sleep -Seconds 3
            } while ((Get-Date) -lt $deadline)
            throw "App is not UP; check MySQL, app logs and port 8080"
          '''
        }
      }
      stage('Run Plant tests') {
        steps {
          script {
            def expressions = [
              confirmed: '@plant and @224192P and @bug and not @review',
              review: '@plant and @224192P and @review',
              all: '@plant and @224192P',
              api: '@plant and @224192P and @api and not @review',
              ui: '@plant and @224192P and @ui and not @review'
            ]
            catchError(buildResult: 'UNSTABLE', stageResult: 'UNSTABLE') {
              bat "mvn test \"-Dcucumber.filter.tags=${expressions[params.SUITE]}\""
            }
          }
        }
      }
    }
    post {
      always {
        script {
           if (params.START_APP && fileExists('app.pid') && env.APP_STARTED == 'true') {
             // The workspace PID must belong to this build; check stale files before use.
             powershell '''
               $process = Get-Process -Id ([int](Get-Content app.pid)) -ErrorAction SilentlyContinue
               if ($process -and $process.ProcessName -eq "java") {
                 Stop-Process -Id $process.Id -Force
               }
               Remove-Item app.pid
             '''
           }
        }
        archiveArtifacts artifacts: 'reports/**, app*.log', allowEmptyArchive: true
        junit testResults: 'reports/cucumber-junit.xml', allowEmptyResults: true
        publishHTML(target: [reportDir: 'reports', reportFiles: 'cucumber-report.html',
           reportName: 'Cucumber HTML Report', keepAll: true, allowMissing: true])
      }
    }
}
```

### 6.3 Create the local job and run it

Commit and push your group repository to GitHub (private is fine). Ensure pom.xml, Jenkinsfile and source files are in the selected branch, and .env, logs, JAR and reports are not committed. Jenkins → New Item → name qa-224192p-plant → Pipeline. Under Pipeline use Pipeline script from SCM → Git. Enter the repository HTTPS URL and, for private repositories, add a Jenkins credential with username and an appropriate GitHub token as password; choose your branch (*/main or your actual branch) and script path Jenkinsfile. Save. If the repository is local only, use an SCM-backed local checkout supported by your Jenkins configuration or copy the pipeline into a Pipeline job with an explicit checkout; do not weaken local-checkout protections globally just to make the guide work.

For the first Build Now, Jenkins discovers parameters; review the defaults and stop any manually running app if using managed mode. Then use Build with Parameters:

| Run | SUITE | PLANTED_BUGS | START_APP |
|---|---|---|---|
| Baseline defect reproduction | confirmed | on | true |
| Fixed-mode comparison | confirmed | off | true |
| Requirement review | review | on | true |
| API-only confirmed/control | api | on | true |
| UI-only confirmed | ui | on | true |
| All Plant cases including review/control | all | on | true |

If you use START_APP=false, record the actual manually started mode. For single-test debugging, run locally by the exact scenario tag; the Jenkins choices keep the job restricted to your module. Use Console Output for setup logs; Test Result for JUnit pass/fail; Build Artifacts for HTML, JSON, JUnit and app logs. Download the HTML if Jenkins blocks scripts. Capture before/after build numbers and results for evidence. Optional: configure SCM polling in Jenkins if you need builds triggered by pushes; a localhost Jenkins cannot receive a public GitHub webhook directly without additional infrastructure. Do not enable polling until the job works manually.

### 6.4 Troubleshooting

| Symptom | Action |
|---|---|
| mvn, java or git not recognized | Install for service account, update system PATH, restart service. |
| Maven dependency resolution or compilation fails | Verify JDK/Maven versions, committed pom.xml, repository/network access and service account's Maven cache; run `mvn test-compile` and inspect the first error. |
| 8080 occupied | Stop the other app or use START_APP=false only with the verified local test app. |
| Health not UP | Check MySQL schema, DB_URL/port, credentials, app.log and app-error.log. |
| Login returns 401 or browser redirects | Verify passwords, role, actual token shape and session key; not a reproduced bug. |
| 400 on fixture category creation | Confirm Swagger parentId field and allowed hierarchy. |
| UI timeout | Use headed mode/Inspector to verify actual test IDs and Search/Next selectors; check app UI. |
| Chromium executable missing | Check service permissions and PLAYWRIGHT_BROWSERS_PATH, re-run `mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"`. |
| Ambiguous/undefined step | Reuse common phrases, rename conflicting module phrases, run dry check. |
| No HTML report or blank page | Check HTML Publisher plugin; download report from archived artifacts, open locally. |
| Cleanup fails | Inspect only the scenario's generated fixture records. Never purge another module's data. |
| Stale app.pid | Verify the old process manually, stop it only if it belongs to this app, remove stale marker; retry. |
| Confirmed tests fail in both bug modes | Inspect exact first failure, verify JAR switch and requirement; do not report fabricated green results. |

## 7. Final checklist

Run the static checks and both bug modes, reconcile temporary IDs, get requirement-owner approval on @review scenarios, confirm selectors and Swagger fields, capture actual reports, and confirm no other module's test data is touched. The files are a proposed implementation, not evidence of actual execution. Never claim all tests passed or that all nine reports are confirmed defects unless your real results and SRS approval establish that.

### Source basis

QA_Module_Split_6_Members.pdf, pp. 1–2; Test Cases.pdf, pp. 21–29 (reported by 224192P); QA Training App SRS v2.2 §§2.4, 4.3, 4.6–4.8, 6.4; original Cucumber/Playwright guide pp. 8–22, 23–30 (local Jenkins); uploaded Group 36 README.md for Java/Maven migration. The exact app binary, referenced original starter ZIP, Swagger, Java/Maven repository source and full manual test-case sheet were not uploaded, so live verification remains necessary.
