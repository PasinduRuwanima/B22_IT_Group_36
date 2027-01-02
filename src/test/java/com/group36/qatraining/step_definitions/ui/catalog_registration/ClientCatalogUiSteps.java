// Area: CATALOG_REGISTRATION - Member 224166P UI steps
package com.group36.qatraining.step_definitions.ui.catalog_registration;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.catalog_registration.CatalogRegistrationApi;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.support.common.AuthHelper;
import com.group36.qatraining.support.common.CatalogFixtureSupport;
import com.group36.qatraining.support.common.CatalogFixtureSupport.CategoryTree;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.ui.catalog_registration.ClientCatalogPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.UUID;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ClientCatalogUiSteps {
    private final TestContext ctx;

    public ClientCatalogUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the guest opens the registration page")
    public void openRegistrationPage() {
        ctx.ui().navigate("/client/register");
    }

    @Given("the guest opens the login page with return target {string}")
    public void openLoginWithReturn(String returnTo) {
        ctx.state().put("catalog_registration.returnTarget", returnTo);
        ctx.ui().navigate("/client/login?returnTo=" + java.net.URLEncoder.encode(returnTo,
                java.nio.charset.StandardCharsets.UTF_8));
    }

    @When("the guest submits an empty Full Name")
    public void submitEmptyFullName() {
        submitRegistration("", "qa@example.com", "qa_" + UUID.randomUUID().toString().substring(0, 8),
                "TestPass123", "full-name");
    }

    @When("the guest submits a one-character Full Name")
    public void submitShortFullName() {
        submitRegistration("A", "qa@example.com", "qa_" + UUID.randomUUID().toString().substring(0, 8),
                "TestPass123", "full-name");
    }

    @When("the guest submits an invalid email")
    public void submitInvalidEmail() {
        submitRegistration("QA Student", "invalidemail",
                "qa_" + UUID.randomUUID().toString().substring(0, 8), "TestPass123", "email");
    }

    @When("the guest submits a username containing special characters")
    public void submitSpecialUsername() {
        submitRegistration("QA Student", "qa@example.com", "qa!student", "TestPass123", "username");
    }

    @When("the guest submits a seven-character password")
    public void submitShortPassword() {
        submitRegistration("QA Student", "qa@example.com",
                "qa_" + UUID.randomUUID().toString().substring(0, 8), "Test123", "password");
    }

    @When("the guest submits whitespace-only passwords")
    public void submitWhitespacePasswords() {
        submitRegistration("QA Student", "qa@example.com",
                "qa_" + UUID.randomUUID().toString().substring(0, 8), "        ", "password");
    }

    @Then("the guest should see validation errors")
    public void assertValidationErrors() {
        String field = (String) ctx.state().get("catalog_registration.validationField");
        Locator error = ctx.ui().getByTestId("register-" + field + "-error");
        assertThat(error).isVisible();
        String message = error.textContent();
        assertTrue(message != null && !message.isBlank(),
                "Expected a non-empty validation message for " + field);
    }

    @When("the guest registers and continues to login")
    public void registerAndContinue() {
        ctx.ui().getByTestId("register-link").click();
        assertTrue(ctx.ui().url().contains("/client/register"),
                "Register link should open the registration form");
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        submitRegistration("QA Student", "qa." + suffix + "@example.com",
                "qa_" + suffix, "TestPass123", null);
        Page page = ctx.ui();
        page.waitForURL(java.util.regex.Pattern.compile(".*/client/login(?:\\?.*)?$"));
        page.getByTestId("login-username").fill("qa_" + suffix);
        page.getByTestId("login-password").fill("TestPass123");
        page.getByTestId("login-submit").click();
        page.waitForURL(java.util.regex.Pattern.compile(".*/client/plants(?:\\?.*)?$"));
    }

    @Given("the guest opens the public Plant Catalog")
    public void openCatalog() {
        new ClientCatalogPage(ctx.ui()).open();
    }

    @Then("the catalog cards and summary should be visible")
    public void assertCatalogLayout() {
        assertThat(ctx.ui().getByText("Plant Catalog").first()).isVisible();
        ClientCatalogPage catalog = new ClientCatalogPage(ctx.ui());
        assertThat(catalog.search()).isVisible();
        assertEquals(1, catalog.summary().count(), "Catalog summary element should be rendered");
    }

    @Then("at most 12 catalog cards should be visible")
    public void assertCatalogCapacity() {
        int count = new ClientCatalogPage(ctx.ui()).cards().count();
        assertEquals(12, count, "The seeded catalog has 13 matches and should show 12 on page 1");
    }

    @When("the guest searches for a value that has no plants")
    public void searchNoPlants() {
        ClientCatalogPage catalog = new ClientCatalogPage(ctx.ui());
        catalog.search().fill("zzzz-no-such-plant");
        catalog.searchButton().click();
    }

    @Then("the catalog empty-state should be shown")
    public void assertEmptyState() {
        assertThat(ctx.ui().getByText("No plants found").first()).isVisible();
    }

    @When("the guest filters by the seeded main category")
    public void filterMainCategory() {
        CategoryTree fixture = (CategoryTree) ctx.state().get("catalog_registration.categoryTree");
        Locator filter = new ClientCatalogPage(ctx.ui()).categoryFilter();
        String matchingLabel = filter.locator("option").allTextContents().stream()
                .map(String::trim)
                .filter(label -> label.contains(fixture.mainName()))
                .findFirst()
                .orElse(null);
        assertTrue(matchingLabel != null,
                "The seeded main category should be available in the catalog filter");
        filter.selectOption(
                new com.microsoft.playwright.options.SelectOption().setLabel(matchingLabel));
    }

    @Then("only related indoor plants should be shown")
    public void assertCategoryFilter() {
        ClientCatalogPage catalog = new ClientCatalogPage(ctx.ui());
        String expectedPlant = (String) ctx.state().get("catalog_registration.categoryPlant");
        String otherPlant = (String) ctx.state().get("catalog_registration.otherCategoryPlant");
        assertThat(catalog.card(expectedPlant)).isVisible();
        assertEquals(0, catalog.card(otherPlant).count(),
                "Plant from the unrelated category must not be shown");
    }

    @Then("plant prices should use two decimal places")
    public void assertPriceFormat() {
        ClientCatalogPage catalog = new ClientCatalogPage(ctx.ui());
        String first = (String) ctx.state().get("catalog_registration.price100Plant");
        String second = (String) ctx.state().get("catalog_registration.price200Plant");
        assertPriceVisible(catalog.card(first), "100.00");
        assertPriceVisible(catalog.card(second), "200.00");
    }

    @Then("M2 Stock0 should be red Out of Stock and Buy disabled")
    public void assertStockCard() {
        ClientCatalogPage catalog = new ClientCatalogPage(ctx.ui());
        Locator card = catalog.cards().filter(
                new Locator.FilterOptions().setHasText("M2 Stock0"));
        assertThat(card).isVisible();
        Locator outOfStockBadge = card.getByText("Out of Stock");
        boolean outOfStockDisplayed = outOfStockBadge.count() > 0
                && outOfStockBadge.isVisible();
        String outOfStockClass = outOfStockDisplayed
                ? outOfStockBadge.getAttribute("class") : null;
        boolean outOfStockRed = outOfStockClass != null && outOfStockClass.contains("bg-danger");
        boolean inStockDisplayed = card.getByText("In Stock").isVisible();
        boolean buyDisabled = card.getByRole(
                com.microsoft.playwright.options.AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Buy")).isDisabled();
        assertTrue(outOfStockDisplayed && outOfStockRed && buyDisabled,
                "Expected red Out of Stock and disabled Buy; actual: outOfStock="
                        + outOfStockDisplayed + ", badgeClass=" + outOfStockClass
                        + ", inStock=" + inStockDisplayed + ", buyEnabled=" + !buyDisabled);
    }

    @When("the guest clicks a plant name")
    public void clickPlantName() {
        ClientCatalogPage catalog = new ClientCatalogPage(ctx.ui());
        String name = (String) ctx.state().get("catalog_registration.detailsPlant");
        catalog.card(name).getByRole(com.microsoft.playwright.options.AriaRole.LINK).click();
    }

    @Then("the Plant Details page should open")
    public void assertPlantDetails() {
        assertTrue(ctx.ui().url().matches(".*\\/client\\/plants\\/[^?]+.*"),
                "Expected Plant Details URL, got " + ctx.ui().url());
    }

    @Given("the guest opens Plant Details for unknown ID")
    public void openUnknownPlant() {
        ctx.ui().navigate("/client/plants/999999");
    }

    @Then("the Plant Details page should show Plant not found")
    public void assertPlantNotFound() {
        assertThat(ctx.ui().getByText("Plant not found").first()).isVisible();
    }

    @Given("the guest opens catalog with page value {string}")
    public void openCatalogWithPage(String page) {
        new ClientCatalogPage(ctx.ui()).open("?page=" + page);
    }

    @Then("the catalog address and page should fall back to page 1")
    public void assertPageFallback() {
        String currentUrl = ctx.ui().url();
        assertTrue(currentUrl.startsWith(Config.baseUrl() + "/client/plants"),
                "Expected the Plant Catalog, got " + currentUrl);
        String query = java.net.URI.create(currentUrl).getRawQuery();
        String pageValue = query == null ? null : java.util.Arrays.stream(query.split("&"))
                .filter(parameter -> parameter.startsWith("page="))
                .map(parameter -> java.net.URLDecoder.decode(
                        parameter.substring("page=".length()),
                        java.nio.charset.StandardCharsets.UTF_8))
                .findFirst()
                .orElse(null);
        int visibleCards = new ClientCatalogPage(ctx.ui()).cards().count();
        assertTrue((pageValue == null || "1".equals(pageValue)) && visibleCards == 12,
                "Expected page 1 with 12 matching plants; actual URL=" + currentUrl
                        + ", visible cards=" + visibleCards);
    }

    @Given("the guest opens registration with unsafe return target")
    public void openUnsafeRegistration() {
        ctx.state().put("catalog_registration.returnTarget", "/client/plants");
        ctx.ui().navigate("/client/register?returnTo=%2Fclientevil");
    }

    @When("the guest completes a valid registration and login")
    public void completeUnsafeRegistrationFlow() {
        Config.requireWrites();
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        ctx.state().put("catalog_registration.uiUsername", "qa_" + suffix);
        ctx.state().put("catalog_registration.uiPassword", "TestPass123");
        submitRegistration("QA Student", "qa." + suffix + "@example.com",
                "qa_" + suffix, "TestPass123", null);
        Page page = ctx.ui();
        page.waitForURL(java.util.regex.Pattern.compile(".*/client/login(?:\\?.*)?$"));
        assertTrue(page.url().contains("returnTo=%2Fclientevil")
                        || page.url().contains("returnTo=/clientevil"),
                "Registration should preserve the supplied returnTo value");
        page.getByTestId("login-username").fill(
                (String) ctx.state().get("catalog_registration.uiUsername"));
        page.getByTestId("login-password").fill(
                (String) ctx.state().get("catalog_registration.uiPassword"));
        page.getByTestId("login-submit").click();
        page.waitForURL(java.util.regex.Pattern.compile(".*/(?:client/plants|clientevil)(?:\\?.*)?$"));
    }

    @Then("the guest should be returned to the Plant Catalog")
    public void assertCatalogRedirect() {
        String target = (String) ctx.state().get("catalog_registration.returnTarget");
        assertTrue(ctx.ui().url().startsWith(Config.baseUrl() + target),
                "Expected the requested catalog page " + target + ", got " + ctx.ui().url());
    }

    @Given("the guest opens the zero-stock test fixture")
    public void openZeroStockFixture() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "MI", "MF");
        String name = "M2 Stock0 " + UUID.randomUUID().toString().substring(0, 8);
        long plantId = CatalogFixtureSupport.createPlant(ctx, name, fixture.subId(), 50.00, 0);
        ctx.state().put("catalog_registration.zeroStockPlant", name);

        JsonNode plant = CatalogRegistrationApi.publicPlant(ctx.api(), plantId).body().getData();
        assertEquals(name, plant.path("name").asText());
        assertEquals("OUT_OF_STOCK", plant.path("stockStatus").asText());
        assertEquals("Out of Stock", plant.path("stockLabel").asText());
        assertFalse(plant.path("canBuy").asBoolean());
        assertTrue(plant.has("availableQuantity") && plant.get("availableQuantity").isNull(),
                "The public API fixture must not expose the exact quantity");

        new ClientCatalogPage(ctx.ui()).open("?search=" + java.net.URLEncoder.encode(name,
                java.nio.charset.StandardCharsets.UTF_8));
    }

    @Given("the guest opens the catalog with a 13-plant test fixture")
    public void openThirteenPlantCatalogFixture() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "MP", "MQ");
        String prefix = "M2UiPage" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        for (int i = 1; i <= 13; i++) {
            CatalogFixtureSupport.createPlant(ctx, prefix + String.format("%02d", i),
                    fixture.subId(), 30.00 + i, 5);
        }
        new ClientCatalogPage(ctx.ui()).open("?search=" + prefix);
    }

    @Given("the guest opens the catalog with category filtering fixtures")
    public void openCategoryFilteringFixtures() {
        CategoryTree matching = CatalogFixtureSupport.createCategoryTree(ctx, "MC", "MD");
        CategoryTree other = CatalogFixtureSupport.createCategoryTree(ctx, "ME", "MF");
        String matchingPlant = "M2 Indoor " + UUID.randomUUID().toString().substring(0, 8);
        String otherPlant = "M2 Outdoor " + UUID.randomUUID().toString().substring(0, 8);
        CatalogFixtureSupport.createPlant(ctx, matchingPlant, matching.subId(), 75.00, 5);
        CatalogFixtureSupport.createPlant(ctx, otherPlant, other.subId(), 85.00, 5);
        ctx.state().put("catalog_registration.categoryTree", matching);
        ctx.state().put("catalog_registration.categoryPlant", matchingPlant);
        ctx.state().put("catalog_registration.otherCategoryPlant", otherPlant);
        new ClientCatalogPage(ctx.ui()).open();
    }

    @Given("the guest opens the catalog with price formatting fixtures")
    public void openPriceFormattingFixtures() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "MR", "MS");
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String name100 = "M2 Price100 " + suffix;
        String name200 = "M2 Price200 " + suffix;
        CatalogFixtureSupport.createPlant(ctx, name100, fixture.subId(), 100.00, 3);
        CatalogFixtureSupport.createPlant(ctx, name200, fixture.subId(), 200.00, 3);
        ctx.state().put("catalog_registration.price100Plant", name100);
        ctx.state().put("catalog_registration.price200Plant", name200);
        new ClientCatalogPage(ctx.ui()).open("?search=M2%20Price");
    }

    @Given("the guest opens the catalog with a plant details fixture")
    public void openPlantDetailsFixture() {
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "MT", "MU");
        String name = "M2 Details " + UUID.randomUUID().toString().substring(0, 8);
        CatalogFixtureSupport.createPlant(ctx, name, fixture.subId(), 40.00, 2);
        ctx.state().put("catalog_registration.detailsPlant", name);
        new ClientCatalogPage(ctx.ui()).open("?search=" + java.net.URLEncoder.encode(name,
                java.nio.charset.StandardCharsets.UTF_8));
    }

    @Given("the guest opens the catalog with an invalid page value after seeding 13 plants")
    public void openCatalogWithInvalidPageAfterSeeding() {
        Config.requireWrites();
        AuthHelper.authenticate(ctx, "admin");
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        CategoryTree fixture = CatalogFixtureSupport.createCategoryTree(ctx, "MP", "MS");

        String searchPrefix = "M2Page" + suffix;
        for (int i = 1; i <= 13; i++) {
            CatalogFixtureSupport.createPlant(ctx, searchPrefix + String.format("%02d", i),
                    fixture.subId(), 10.00 + i, 5);
        }

        ApiResult<JsonNode> result = CatalogRegistrationApi.publicPlants(ctx.api(),
                java.util.Map.of("search", searchPrefix, "size", 20));
        assertEquals(200, result.status(),
                "verify pagination fixture through public catalog: " + result.rawBody());
        assertEquals(13, result.body().getData().path("totalElements").asInt(),
                "The page-value test needs exactly 13 matching fixture plants");

        new ClientCatalogPage(ctx.ui()).open(
                "?search=" + searchPrefix + "&page=2abc");
    }

    private void submitRegistration(
            String fullName, String email, String username, String password, String validationField) {
        Page page = ctx.ui();
        page.getByTestId("register-full-name").fill(fullName);
        page.getByTestId("register-email").fill(email);
        page.getByTestId("register-username").fill(username);
        page.getByTestId("register-password").fill(password);
        page.getByTestId("register-confirm-password").fill(password);
        if (validationField != null) {
            ctx.state().put("catalog_registration.validationField", validationField);
        }
        page.getByTestId("register-submit").click();
    }

    private static void assertPriceVisible(Locator card, String expectedPrice) {
        assertThat(card).isVisible();
        assertTrue(card.innerText().matches("(?s).*\\b" + expectedPrice + "\\b.*"),
                "Expected price " + expectedPrice + " in card: " + card.innerText());
    }
}
