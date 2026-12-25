# Part 1 — Group automation framework setup

IS4600 · IT Quality Assurance | QA Training App | Cucumber + Playwright + Java (Maven)

**Audience:** all six group members. **Finish point:** common framework configured, shared code in place and connectivity smoke test passes. Do not create individual bug features in this part. Jenkins is covered in Part 2 for 224192P.

## 1. What we are building

The framework uses Cucumber for Gherkin and step definitions, Playwright for API and browser automation, and Java (Maven) for implementation and dependency management. Keep its separation of concerns: feature → step definition → API client or Page Object → app. Assertions live in steps, not in API clients or Page Objects. Support contains configuration, scenario World, authentication, hooks and fixture helpers. JSON templates live in resources/payloads. The original guide was Plant-specific; this version uses one group repository, one shared Maven POM and a separate folder/package per assigned module.

## 2. Assign the six modules before writing tests

The names and tags below follow the README conventions; the allocation itself is from QA_Module_Split_6_Members.pdf (pp. 1–2). Agree the folder names before anyone branches.

| Member | Module / Java package / resources folder / tag | Assigned API endpoints |
|---|---|---|
| 1 | Admin Category Management — `category`, `category`, `@category` | GET/POST `/api/admin/categories`; GET/PUT/DELETE `/api/admin/categories/{id}` |
| 2 | Registration, Category Lookup & Client Catalog — `catalog_registration`, `catalog-registration`, `@catalog_registration` | POST `/api/client/public/auth/register`; GET `/api/admin/categories/main`, `/api/admin/categories/sub`, `/api/client/public/categories`, `/api/client/public/plants`, `/api/client/public/plants/{id}` |
| 3 | Admin Plant Management — `plant`, `plant`, `@plant` (224192P) | GET/POST `/api/admin/plants`; GET/PUT/DELETE `/api/admin/plants/{id}` |
| 4 | Inventory & Sales Management — `sales`, `sales`, `@sales` | GET `/api/admin/plants/in-stock`; GET/POST `/api/admin/sales`; DELETE `/api/admin/sales/{id}` |
| 5 | User Administration, Dashboard & Health — `users_dashboard_health`, `users-dashboard-health`, `@users_dashboard_health` | GET `/api/admin/users`; PATCH `/api/admin/users/{id}/activate`, `/api/admin/users/{id}/deactivate`; GET `/api/admin/dashboard/summary`, `/api/health` |
| 6 | Client Purchasing & Account Information — `purchasing_account`, `purchasing-account`, `@purchasing_account` | GET `/api/client/plants/{id}/buy-info`, `/api/client/purchases`, `/api/client/me`; POST `/api/client/purchases` |

29 scored endpoints. Login/logout are excluded from allocation; login is a prerequisite only. Registration belongs to Member 2. /api/admin/plants/in-stock belongs to Member 4, even though its path contains plants. Member 3 may call Category Management to prepare test data, but does not own its test cases. The module allocation describes Task 1's minimum 15 API + 15 UI cases per member; this automation guide focuses on the reported bugs supplied in the upload, not an unseen full manual test sheet.

Shared ownership: nominate one maintainer of common/ configuration, authentication and assertions. Each member owns their feature/step files, module API client and Page Objects. Reuse shared endpoint clients rather than creating competing copies. Coordinate helpers with the endpoint owner (e.g., Member 1 owns Category API even when used for Plant fixtures).

## 3. Prepare the local application and tools (Windows)

Install JDK 21+ (tested with JDK 21 / 23 according to the README), Apache Maven 3.9+, MySQL 8, Git, and VS Code with Java support. The original guide recommends the Cucumber (Gherkin) Full Support extension. Verify in PowerShell:

```powershell
java -version
mvn -v
mysql --version
git --version
```

Use the supplied application JAR (not included with these uploads). Create a disposable test schema named qa_training_app_test in MySQL, with a dedicated local qa_user account that has the application-required permissions on that schema only. Use the app distribution's setup instructions for schema initialization. The original guide says the JAR supports DB_URL, DB_USERNAME, DB_PASSWORD; it defaults to port 3307, while its worked Jenkins setup uses 3306. Adjust to your actual MySQL port. Do not use your shared demonstration database for mutation tests. Configure the local environment and start the app from the directory containing the JAR:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/qa_training_app_test?serverTimezone=UTC'
  $env:DB_USERNAME='qa_user'
  # Set DB_PASSWORD privately in your terminal, not in Git.
  java -jar qa-training-app.jar
```

Set DB_PASSWORD before the last command. Wait for the app to start, then in another terminal run Invoke-RestMethod http://localhost:8080/api/health. Expect the app to be UP (check the actual data.status shape). Open the Admin UI at /admin, Client UI at /client, and the supplied Swagger UI. The SRS deliberately omits endpoint field details, so use Swagger to confirm exact request/response schemas before implementation. The default test accounts are documented in SRS §3.1; use your actual local credentials. Do not commit passwords.

## 4. Initialize one repository

If using an existing Java/Maven group repository, use its `pom.xml` and do not create a second project. Otherwise create an empty folder as follows, then add the POM in section 6 before running Maven. Commit the shared POM with pinned dependency and plugin versions so all members use the same versions. The old TypeScript starter ZIP is not suitable without migration.

```powershell
mkdir qa-training-tests
cd qa-training-tests
# After creating pom.xml in section 6:
mvn test-compile
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

Cucumber discovers `.feature` files and matches steps. Playwright runs Chromium, sends API requests and supplies UI assertions. Maven compiles Java and resolves dependencies; JUnit runs Cucumber and supplies API assertions; PicoContainer shares scenario state; Jackson handles JSON; dotenv supplies local settings. After the first setup, the rest of the group clones the repository and runs the same Maven commands.

## 5. Create the folder structure

Use the following root-level layout. Every module has the same structure. The README specifies module package names, resource names and tags but not the base package or internal layout; this guide proposes `qa.training` and retains the original layer separation. If the Java group repository already exists, adapt these paths/packages to its agreed layout rather than adding duplicate glue.

```text
qa-training-tests/
  pom.xml .env.example .env .gitignore README.md
  src/test/
    java/qa/training/
      RunCucumberTest.java
      step_definitions/common/
      step_definitions/api/<java_module>/
      step_definitions/ui/<java_module>/
      api/common/ and api/<java_module>/
      ui/common/ and ui/<java_module>/
      support/common/ and support/<java_module>/
    resources/
      features/api/<resource-module>/
      features/ui/<resource-module>/
      payloads/<resource-module>/
  reports/ (generated, not committed)
  target/ (generated, not committed)
```

```powershell
$modules = 'category','catalog-registration','plant','sales', `
  'users-dashboard-health','purchasing-account'
foreach ($m in $modules) {
  $pkg = $m.Replace('-', '_')
  foreach ($l in 'step_definitions/api','step_definitions/ui','api','ui','support') {
    New-Item -ItemType Directory -Force "src/test/java/qa/training/$l/$pkg" | Out-Null
  }
  foreach ($l in 'features/api','features/ui','payloads') {
    New-Item -ItemType Directory -Force "src/test/resources/$l/$m" | Out-Null
  }
}
foreach ($l in 'step_definitions','api','ui','support') {
  New-Item -ItemType Directory -Force "src/test/java/qa/training/$l/common" | Out-Null
}
New-Item -ItemType Directory -Force src/test/resources/features/api/common | Out-Null
New-Item -ItemType Directory -Force reports | Out-Null
```

Module resource folders lower-case with hyphens; Java packages use underscores as in the README. Clients `<Module>Api.java`; Page Objects `<PageName>Page.java`; step definitions `<Module>Steps.java`; every Java file starts with `// Area: ...`. Use globally distinct step phrases or reuse a common one. Do not load multiple Worlds or duplicate the hooks. Use @api or @ui at feature level, module + student ID on feature or scenario, @bug + bug ID + test-case tag on scenario. @review marks uncertain requirements; @control marks non-bug reference checks. @setup is for non-scored setup only. Cucumber tags should use underscores where IDs have hyphens (BUG-021 → @BUG_021).

## 6. Configure the project

Copy the following files if starting from scratch. If the group already has a Maven POM/runner, merge only necessary settings and retain the agreed dependency versions. The README does not specify dependency versions or the JUnit integration; the following pinned versions and JUnit 4 runner with PicoContainer are a proposed working layout, not versions extracted from your repository. One runner discovers shared and module glue once. Serial execution is deliberate until the group proves isolation. JUnit reporting is configured now so Jenkins later needs no format change.

`pom.xml`

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>qa.training</groupId>
  <artifactId>qa-training-tests</artifactId>
  <version>1.0.0</version>
  <properties>
    <maven.compiler.release>21</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <cucumber.version>7.20.1</cucumber.version>
    <playwright.version>1.49.0</playwright.version>
  </properties>
  <dependencies>
    <dependency>
      <groupId>io.cucumber</groupId><artifactId>cucumber-java</artifactId>
      <version>${cucumber.version}</version><scope>test</scope>
    </dependency>
    <dependency>
      <groupId>io.cucumber</groupId><artifactId>cucumber-junit</artifactId>
      <version>${cucumber.version}</version><scope>test</scope>
    </dependency>
    <dependency>
      <groupId>io.cucumber</groupId><artifactId>cucumber-picocontainer</artifactId>
      <version>${cucumber.version}</version><scope>test</scope>
    </dependency>
    <dependency>
      <groupId>com.microsoft.playwright</groupId><artifactId>playwright</artifactId>
      <version>${playwright.version}</version><scope>test</scope>
    </dependency>
    <dependency>
      <groupId>junit</groupId><artifactId>junit</artifactId>
      <version>4.13.2</version><scope>test</scope>
    </dependency>
    <dependency>
      <groupId>com.fasterxml.jackson.core</groupId><artifactId>jackson-databind</artifactId>
      <version>2.18.2</version><scope>test</scope>
    </dependency>
    <dependency>
      <groupId>io.github.cdimascio</groupId><artifactId>dotenv-java</artifactId>
      <version>3.0.0</version><scope>test</scope>
    </dependency>
  </dependencies>
  <build>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId><artifactId>maven-compiler-plugin</artifactId>
        <version>3.13.0</version>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId><artifactId>maven-surefire-plugin</artifactId>
        <version>3.5.2</version>
      </plugin>
      <plugin>
        <groupId>org.codehaus.mojo</groupId><artifactId>exec-maven-plugin</artifactId>
        <version>3.5.0</version>
        <configuration><classpathScope>test</classpathScope></configuration>
      </plugin>
    </plugins>
  </build>
</project>
```

`src/test/java/qa/training/RunCucumberTest.java`

```java
// Area: COMMON - one Cucumber runner
package qa.training;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = "classpath:features",
    glue = {"qa.training.support", "qa.training.step_definitions"},
    plugin = {"progress", "html:reports/cucumber-report.html",
        "json:reports/cucumber-report.json", "junit:reports/cucumber-junit.xml"}
)
public class RunCucumberTest {}
```

`.env.example`

```dotenv
BASE_URL=http://localhost:8080
ADMIN_USER=admin
ADMIN_PASSWORD=
CLIENT_USER=user
CLIENT_PASSWORD=
HEADLESS=true
# Only enable writes on a dedicated local test database.
ALLOW_TEST_WRITES=false
```

`.gitignore`

```gitignore
target/
reports/
test-results/
.env
app.pid
app*.log
*.jar
```

Copy `.env.example` to `.env` (`Copy-Item .env.example .env`), enter the two local account passwords, and leave `ALLOW_TEST_WRITES=false` until you have verified the disposable local DB. Use `.env.example` for version control, never `.env`.

## 7. Implement shared support and API transport

The World is fresh for each scenario. It stores tokens, the last HTTP response, the browser page and a map for module-owned state. Each module registers cleanup functions in the World; common After runs them in reverse order even when a test fails. It captures a screenshot before cleanup, and reports cleanup problems. Do not register a second World in your module. No blanket database deletion: the original Plant-only guide purged sales, plants and categories; in a six-member repository this could destroy another member's fixtures. Use uniquely named records and delete only IDs you created, in reverse dependency order. Guard writes to localhost and a dedicated test schema; ALLOW_TEST_WRITES is a safeguard, not proof of database identity. In Java, PicoContainer constructor injection supplies the same TestWorld instance to all hooks and step classes in one scenario. Do not create a World manually in a step. Cucumber-JVM has no equivalent of the old JavaScript global step timeout; the API context below uses a 120-second request timeout and Playwright UI waits remain bounded by its defaults.

`src/test/java/qa/training/support/common/Config.java`

```java
// Area: COMMON - environment settings
package qa.training.support.common;
import io.github.cdimascio.dotenv.Dotenv;
import java.net.URI;
import java.util.Set;

public final class Config {
    private static final Dotenv ENV = Dotenv.configure().ignoreIfMissing().load();
    private static String get(String key, String fallback) {
        String value = System.getProperty(key);
        if (value == null) value = System.getenv(key);
        if (value == null) value = ENV.get(key);
        return value == null ? fallback : value;
    }
    public record Account(String username, String password) {}
    public static final String BASE_URL = get("BASE_URL", "http://localhost:8080");
    public static final Account ADMIN = new Account(get("ADMIN_USER", "admin"), get("ADMIN_PASSWORD", ""));
    public static final Account CLIENT = new Account(get("CLIENT_USER", "user"), get("CLIENT_PASSWORD", ""));
    public static final boolean HEADLESS = !get("HEADLESS", "true").equals("false");
    public static final boolean ALLOW_WRITES = get("ALLOW_TEST_WRITES", "false").equals("true");
    public static void requireWrites() {
        String host = URI.create(BASE_URL).getHost();
        if (!ALLOW_WRITES || host == null || !Set.of("localhost", "127.0.0.1").contains(host))
            throw new IllegalStateException("Use a dedicated local database; enable ALLOW_TEST_WRITES.");
    }
}
```

`src/test/java/qa/training/api/common/ApiClient.java`

```java
// Area: COMMON - transport; no test assertions
package qa.training.api.common;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import java.util.Map;

public final class ApiClient {
    public static final ObjectMapper JSON = new ObjectMapper();
    public record ApiResult(int status, JsonNode body) {}
    public static ApiResult request(APIRequestContext api, String method, String url,
                                    String token, Object body, Map<String, ?> query) {
        RequestOptions opts = RequestOptions.create().setMethod(method)
            .setHeader("Accept", "application/json").setFailOnStatusCode(false);
        if (token != null) opts.setHeader("Authorization", "Bearer " + token);
        if (body != null) {
            opts.setHeader("Content-Type", "application/json");
            // A raw JSON string must go through unchanged, not be serialized again.
            opts.setData(body instanceof String raw ? raw : stringify(body));
        }
        if (query != null) query.forEach((k,v) -> opts.setQueryParam(k, String.valueOf(v)));
        APIResponse res = api.fetch(url, opts);
        try {
            String text = res.text();
            return new ApiResult(res.status(), text.isEmpty() ? JSON.createObjectNode() : parse(text));
        } finally { res.dispose(); }
    }
    public static JsonNode parse(String text) {
        try { return JSON.readTree(text); }
        catch (Exception e) { throw new IllegalArgumentException("Invalid JSON", e); }
    }
    public static String stringify(Object value) {
        try { return JSON.writeValueAsString(value); }
        catch (Exception e) { throw new IllegalArgumentException("Cannot serialize JSON", e); }
    }
}
```

`src/test/java/qa/training/support/common/TestWorld.java`

```java
// Area: COMMON - one World per scenario
package qa.training.support.common;
import com.microsoft.playwright.*;
import qa.training.api.common.ApiClient.ApiResult;
import java.util.*;

public class TestWorld {
    public APIRequestContext api;
    public BrowserContext context;
    public Page page;
    public String adminToken, clientToken;
    public ApiResult lastResponse;
    public final Map<String, Object> state = new HashMap<>();
    public final List<Runnable> cleanup = new ArrayList<>();
    public Page ui() {
        if (page == null) throw new IllegalStateException("Tag the scenario @ui");
        return page;
    }
    public String admin() {
        if (adminToken == null) throw new IllegalStateException("Authenticate admin first");
        return adminToken;
    }
    public ApiResult response() {
        if (lastResponse == null) throw new IllegalStateException("No captured response");
        return lastResponse;
    }
}
```

`src/test/java/qa/training/support/common/Hooks.java`

```java
// Area: COMMON - lifecycle and evidence
package qa.training.support.common;
import com.microsoft.playwright.*;
import io.cucumber.java.*;
import java.util.*;

public class Hooks {
    private static Playwright playwright;
    private static Browser browser;
    private final TestWorld w;
    public Hooks(TestWorld w) { this.w = w; }
    @Before(order = 0)
    public void before() {
        if (playwright == null) playwright = Playwright.create();
        w.api = playwright.request().newContext(new APIRequest.NewContextOptions()
            .setBaseURL(Config.BASE_URL).setTimeout(120_000));
    }
    @Before(value = "@ui", order = 1)
    public void beforeUi() {
        if (browser == null) browser = playwright.chromium().launch(
            new BrowserType.LaunchOptions().setHeadless(Config.HEADLESS));
        w.context = browser.newContext(new Browser.NewContextOptions()
            .setBaseURL(Config.BASE_URL).setViewportSize(1280, 800));
        w.page = w.context.newPage();
    }
    @After(order = 0)
    public void after(Scenario scenario) {
        List<String> problems = new ArrayList<>();
        if (scenario.isFailed() && w.page != null) {
            try { scenario.attach(w.page.screenshot(new Page.ScreenshotOptions().setFullPage(true)),
                    "image/png", "Failure screenshot"); }
            catch (Exception e) { problems.add("Screenshot: " + e); }
        }
        for (int i = w.cleanup.size() - 1; i >= 0; i--) {
            try { w.cleanup.get(i).run(); }
            catch (Exception e) { problems.add("Cleanup: " + e); }
        }
        try { if (w.context != null) w.context.close(); }
        catch (Exception e) { problems.add(e.toString()); }
        try { if (w.api != null) w.api.dispose(); }
        catch (Exception e) { problems.add(e.toString()); }
        if (!problems.isEmpty()) {
            scenario.attach(String.join("\n", problems), "text/plain", "Cleanup problems");
            throw new IllegalStateException(String.join("; ", problems));
        }
    }
    @AfterAll
    public static void afterAll() {
        try { if (browser != null) browser.close(); }
        finally { if (playwright != null) playwright.close(); browser = null; playwright = null; }
    }
}
```

`src/test/java/qa/training/api/common/AuthApi.java`

```java
// Area: COMMON - login prerequisites (not scored cases)
package qa.training.api.common;
import com.microsoft.playwright.APIRequestContext;
import qa.training.support.common.Config.Account;
import qa.training.api.common.ApiClient.ApiResult;

public final class AuthApi {
    public static ApiResult login(APIRequestContext api, String role, Account body) {
        String url = role.equals("admin") ? "/api/admin/auth/login" : "/api/client/public/auth/login";
        return ApiClient.request(api, "POST", url, null, body, null);
    }
}
```

`src/test/java/qa/training/support/common/Auth.java`

```java
// Area: COMMON - authenticated scenario state
package qa.training.support.common;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import qa.training.api.common.ApiClient;
import qa.training.api.common.AuthApi;

public final class Auth {
    public static JsonNode authenticate(TestWorld w, String role) {
        Config.Account account = role.equals("admin") ? Config.ADMIN : Config.CLIENT;
        if (account.password().isEmpty()) throw new IllegalStateException("Missing " + role + " password");
        var result = AuthApi.login(w.api, role, account);
        JsonNode data = result.body().path("data");
        String token = data.path("token").asText("");
        if (result.status() != 200 || token.isEmpty())
            throw new IllegalStateException(role + " login prerequisite failed: HTTP " + result.status());
        if (role.equals("admin")) w.adminToken = token; else w.clientToken = token;
        return data;
    }
    public static void startAdminUiSession(TestWorld w) {
        JsonNode data = authenticate(w, "admin");
        ObjectNode session = ApiClient.JSON.createObjectNode();
        session.set("token", data.path("token"));
        session.set("expiresAt", data.path("expiresAt"));
        session.set("username", data.path("user").path("username"));
        session.set("fullName", data.path("user").path("fullName"));
        String value = ApiClient.stringify(session);
        w.ui().addInitScript("window.localStorage.setItem('qa.admin.session', "
            + ApiClient.stringify(value) + ");");
    }
}
```

`src/test/java/qa/training/support/common/Payloads.java`

```java
// Area: COMMON - fresh JSON payloads
package qa.training.support.common;
import com.fasterxml.jackson.databind.node.ObjectNode;
import qa.training.api.common.ApiClient;
import java.io.InputStream;

public final class Payloads {
    public static ObjectNode loadPayload(String file) {
        try (InputStream in = Payloads.class.getClassLoader().getResourceAsStream("payloads/" + file)) {
            if (in == null) throw new IllegalArgumentException("Missing payload: " + file);
            return (ObjectNode) ApiClient.JSON.readTree(in);
        } catch (Exception e) { throw new IllegalStateException("Cannot load payload: " + file, e); }
    }
}
```

`src/test/java/qa/training/step_definitions/common/AuthSteps.java`

```java
// Area: COMMON - login prerequisites
package qa.training.step_definitions.common;
import io.cucumber.java.en.Given;
import qa.training.support.common.*;

public class AuthSteps {
    private final TestWorld w;
    public AuthSteps(TestWorld w) { this.w = w; }
    @Given("the admin is authenticated with the API")
    public void adminApi() { Auth.authenticate(w, "admin"); }
    @Given("the client is authenticated with the API")
    public void clientApi() { Auth.authenticate(w, "client"); }
    @Given("the admin is logged in to the Admin App")
    public void adminUi() { Auth.startAdminUiSession(w); }
}
```

The login response shape and Admin localStorage key follow the original guide (pp. 8–10). Check them in Swagger and DevTools if authentication fails. Browser UI login is bypassed here because it is not in the allocated scored scope. Member 6 may add a Client UI session helper once the client localStorage key is verified; do not guess it.

## 8. Add common step definitions and a setup smoke check

API clients return the captured status/body with `setFailOnStatusCode(false)`, so negative scenarios can assert 400/401/403/404/409. The status assertion includes response details to aid debugging. The health smoke check verifies wiring only; Member 5 still owns scored health cases. Shared steps use constructor-injected TestWorld; Cucumber matches annotations on Java methods.

`src/test/java/qa/training/step_definitions/common/ApiResponseSteps.java`

```java
// Area: COMMON - API assertions
package qa.training.step_definitions.common;
import io.cucumber.java.en.Then;
import qa.training.support.common.TestWorld;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.TextNode;
import static org.junit.Assert.*;

public class ApiResponseSteps {
    private final TestWorld w;
    public ApiResponseSteps(TestWorld w) { this.w = w; }
    @Then("the response status code should be {int}")
    public void status(int n) {
        var r = w.response();
        assertEquals("HTTP status; body: " + r.body(), n, r.status());
    }
    @Then("the response should fail with message {string}")
    public void failure(String m) {
        assertEquals("success flag", BooleanNode.FALSE, w.response().body().get("success"));
        assertEquals("response message", TextNode.valueOf(m), w.response().body().get("message"));
    }
    @Then("the response should be successful with message {string}")
    public void success(String m) {
        assertEquals("success flag", BooleanNode.TRUE, w.response().body().get("success"));
        assertEquals("response message", TextNode.valueOf(m), w.response().body().get("message"));
    }
    @Then("the response error for {string} should be {string}")
    public void fieldError(String f, String m) {
        assertEquals("errors." + f, TextNode.valueOf(m), w.response().body().path("errors").get(f));
    }
    @Then("the response should contain an error for {string}")
    public void hasError(String f) {
        var error = w.response().body().path("errors").path(f);
        assertTrue("Missing errors." + f, error.isTextual() && !error.asText().trim().isEmpty());
    }
}
```

`src/test/resources/features/api/common/setup.feature`

```gherkin
# Configuration smoke check only; not a scored Module 5 health case.
@api @setup
Feature: Shared framework connectivity
  Scenario: The local training application is reachable
    When the setup health check is requested
    Then the response status code should be 200
    And the setup health status should be UP
```

`src/test/java/qa/training/step_definitions/common/SetupSteps.java`

```java
// Area: COMMON - non-scored installation smoke check
package qa.training.step_definitions.common;
import io.cucumber.java.en.*;
import qa.training.api.common.ApiClient;
import qa.training.support.common.TestWorld;
import static org.junit.Assert.*;

public class SetupSteps {
    private final TestWorld w;
    public SetupSteps(TestWorld w) { this.w = w; }
    @When("the setup health check is requested")
    public void health() { w.lastResponse = ApiClient.request(w.api, "GET", "/api/health", null, null, null); }
    @Then("the setup health status should be UP")
    public void up() { assertEquals("health status", "UP", w.response().body().path("data").path("status").asText()); }
}
```

## 9. Run the setup checks

From repository root with the app running:

```powershell
mvn test-compile
mvn test "-Dcucumber.execution.dry-run=true"
mvn test "-Dcucumber.filter.tags=@setup"
```

The first compiles Java; the second checks that the Gherkin can be mapped to defined steps without executing requests; the third checks actual connectivity. If you have already copied the Part 2 files, dry run discovers those cases too. The setup smoke should produce one passing scenario if the health endpoint and response shape match. The report files are `reports/cucumber-report.html`, `reports/cucumber-report.json` and `reports/cucumber-junit.xml`. Open the HTML report in a browser. Dry-run output is not execution evidence; re-run the real selected tests before submitting reports.

## 10. Group handoff checklist — stop here

- Java, Maven, MySQL, Git, Chromium installed; app is reachable on port 8080.
- The six module folders/packages, common files, `pom.xml` and `.env.example` are committed. No real credentials are tracked (`git status` and `git check-ignore .env`).
- The module owner, module tag, student tag and endpoint allocation are agreed.
- `mvn test-compile`, `mvn test "-Dcucumber.execution.dry-run=true"` and the real @setup smoke pass locally. A dry run may discover no tests if the feature is missing.
- Each member creates a feature branch, e.g. `feature/224192P-plant`, and changes their own module. Changes to common/ and another member's clients require review. Merge before regenerating group reports.
- Use `mvn test "-Dcucumber.filter.tags=@plant and @224192P"` for Member 3, and analogous module/student expressions for others; use `mvn test` only for intentional full runs. Never run concurrent mutation suites against the same database until proven safe. Keep @review excluded from confirmed bug regression.

Part 1 ends at framework configuration. Part 2 begins with the Plant module's feature files and test-specific clients/helpers, then local execution and Jenkins. A group member can follow Part 1 independently without copying Plant-only code.

### Source basis and verification

Original guide (17 Dec 2026), pp. 1–11, 14–16, 19–24; module allocation pp. 1–2; SRS v2.2 §§2.4, 3, 4, 6–7; uploaded Group 36 README.md for Java/Maven migration. This is a proposed implementation adapted from those files, not a live-tested build. The actual JAR, starter ZIP referenced in the old PDF, Swagger, Maven project source and full manual test-case sheet were not uploaded. Dependency versions, base package and supporting libraries in this guide are proposed because the README does not specify them; reconcile with the group's actual POM before use.
