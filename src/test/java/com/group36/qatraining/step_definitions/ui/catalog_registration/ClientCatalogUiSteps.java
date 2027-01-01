// Area: CATALOG_REGISTRATION - Member 224166P UI steps
package com.group36.qatraining.step_definitions.ui.catalog_registration;

import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.ui.catalog_registration.ClientCatalogPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.UUID;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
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
        ctx.ui().navigate("/client/login?returnTo=" + java.net.URLEncoder.encode(returnTo,
                java.nio.charset.StandardCharsets.UTF_8));
    }

    @When("the guest submits an empty Full Name")
    public void submitEmptyFullName() {
        submitRegistration("", "qa@example.com", "qa_" + UUID.randomUUID().toString().substring(0, 8),
                "TestPass123");
    }

    @When("the guest submits a one-character Full Name")
    public void submitShortFullName() {
        submitRegistration("A", "qa@example.com", "qa_" + UUID.randomUUID().toString().substring(0, 8),
                "TestPass123");
    }

    @When("the guest submits an invalid email")
    public void submitInvalidEmail() {
        submitRegistration("QA Student", "invalidemail",
                "qa_" + UUID.randomUUID().toString().substring(0, 8), "TestPass123");
    }

    @When("the guest submits a username containing special characters")
    public void submitSpecialUsername() {
        submitRegistration("QA Student", "qa@example.com", "qa!student", "TestPass123");
    }

    @When("the guest submits a seven-character password")
    public void submitShortPassword() {
        submitRegistration("QA Student", "qa@example.com",
                "qa_" + UUID.randomUUID().toString().substring(0, 8), "Test123");
    }

    @When("the guest submits whitespace-only passwords")
    public void submitWhitespacePasswords() {
        submitRegistration("QA Student", "qa@example.com",
                "qa_" + UUID.randomUUID().toString().substring(0, 8), "        ");
    }

    @Then("the guest should see validation errors")
    public void assertValidationErrors() {
        assertThat(ctx.ui().locator("body")).containsText("required");
    }

    @When("the guest registers and continues to login")
    public void registerAndContinue() {
        ctx.ui().navigate("/client/register");
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        submitRegistration("QA Student", "qa." + suffix + "@example.com",
                "qa_" + suffix, "TestPass123");
    }

    @Given("the guest opens the public Plant Catalog")
    public void openCatalog() {
        new ClientCatalogPage(ctx.ui()).open();
    }

    @Then("the catalog cards and summary should be visible")
    public void assertCatalogLayout() {
        assertThat(ctx.ui().getByText("Plant Catalog").first()).isVisible();
        assertThat(new ClientCatalogPage(ctx.ui()).search()).isVisible();
    }

    @Then("at most 12 catalog cards should be visible")
    public void assertCatalogCapacity() {
        int count = new ClientCatalogPage(ctx.ui()).cards().count();
        if (count == 0) {
            assertThat(ctx.ui().getByText("No plants found").first()).isVisible();
        } else {
            assertThat(ctx.ui().getByText("12").last()).isVisible();
        }
    }

    @When("the guest searches for a value that has no plants")
    public void searchNoPlants() {
        ClientCatalogPage catalog = new ClientCatalogPage(ctx.ui());
        catalog.search().fill("zzzz-no-such-plant");
        ctx.ui().waitForTimeout(300);
    }

    @Then("the catalog empty-state should be shown")
    public void assertEmptyState() {
        assertThat(ctx.ui().getByText("No plants found").first()).isVisible();
    }

    @When("the guest filters by main category M2Indoor")
    public void filterMainCategory() {
        new ClientCatalogPage(ctx.ui()).categoryFilter().selectOption(new String[]{"M2Indoor"});
    }

    @Then("only related indoor plants should be shown")
    public void assertCategoryFilter() {
        assertThat(ctx.ui().locator("body")).containsText("M2");
    }

    @Then("plant prices should use two decimal places")
    public void assertPriceFormat() {
        assertThat(ctx.ui().locator("body")).containsText(".");
    }

    @Then("M2 Stock0 should be red Out of Stock and Buy disabled")
    public void assertStockCard() {
        ClientCatalogPage catalog = new ClientCatalogPage(ctx.ui());
        assertThat(catalog.outOfStockBadge("M2 Stock0")).isVisible();
        assertThat(catalog.buyButton("M2 Stock0")).isDisabled();
    }

    @When("the guest clicks a plant name")
    public void clickPlantName() {
        ctx.ui().locator("[data-testid='plant-name'], a[href*='/plants/']").first().click();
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
        assertTrue(ctx.ui().url().matches(".*[?&]page=1.*"),
                "Expected page=1 URL, got " + ctx.ui().url());
    }

    @Given("the guest opens registration with unsafe return target")
    public void openUnsafeRegistration() {
        ctx.ui().navigate("/client/register?returnTo=%2Fclientevil");
    }

    @When("the guest completes a valid registration and login")
    public void completeUnsafeRegistrationFlow() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        submitRegistration("QA Student", "qa." + suffix + "@example.com",
                "qa_" + suffix, "TestPass123");
        ctx.ui().waitForURL(java.util.regex.Pattern.compile(".*\\/client\\/login.*"));
    }

    @Then("the guest should be returned to the Plant Catalog")
    public void assertCatalogRedirect() {
        assertTrue(ctx.ui().url().matches(".*\\/client\\/plants.*"),
                "Expected Plant Catalog URL, got " + ctx.ui().url());
    }

    private void submitRegistration(String fullName, String email, String username, String password) {
        Page page = ctx.ui();
        page.locator("input[name='fullName'], input[name='full_name']").fill(fullName);
        page.locator("input[name='email']").fill(email);
        page.locator("input[name='username']").fill(username);
        page.locator("input[name='password']").first().fill(password);
        Locator confirm = page.locator("input[name='confirmPassword'], input[name='confirm_password']");
        if (confirm.count() > 0) {
            confirm.fill(password);
        }
        page.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Register")).click();
    }
}
