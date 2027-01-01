// Area: PLT - Admin UI actions and assertions
package com.group36.qatraining.step_definitions.ui.plant;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.ui.plant.PlantClientCatalogPage;
import com.group36.qatraining.ui.plant.PlantFormPage;
import com.group36.qatraining.ui.plant.PlantListPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static com.group36.qatraining.support.plant.PlantData.fixture;
import static com.group36.qatraining.support.plant.PlantData.uniqueNameOfLength;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class PlantUiSteps {
    private final TestContext ctx;

    public PlantUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private JsonNode namedPlant(String alias) {
        JsonNode plant = fixture(ctx).namedPlants.get(alias);
        if (plant == null) {
            throw new IllegalStateException("Fixture plant not seeded for alias: " + alias);
        }
        return plant;
    }

    private String createdPlantName() {
        String name = (String) ctx.state().get("plant.ui.createdName");
        if (name == null) {
            throw new IllegalStateException("No UI created plant name recorded");
        }
        return name;
    }

    private Page guestPage() {
        Page page = (Page) ctx.state().get("plant.ui.guestPage");
        if (page == null) {
            throw new IllegalStateException("Guest browser page not opened");
        }
        return page;
    }

    // ---- Existing bug regression steps ----

    @Given("the admin opens the {word} Plant form")
    public void openForm(String mode) {
        new PlantFormPage(ctx.ui()).open(
                mode.equals("Edit") ? fixture(ctx).plant.path("id").intValue() : null
        );
    }

    @When("the admin saves the {word} Plant form with price {string}")
    public void saveForm(String mode, String price) {
        var f = fixture(ctx);
        var form = new PlantFormPage(ctx.ui());
        form.fill(
                mode.equals("Edit") ? f.plant.path("name").asText() : f.prefix + "New",
                f.categoryName,
                price,
                "5"
        );
        form.save();
    }

    @When("the admin opens the list filtered to fixture plants")
    public void openList() {
        var list = new PlantListPage(ctx.ui());
        list.open();
        list.search(fixture(ctx).prefix);
    }

    @When("the admin goes to the next fixture page")
    public void next() {
        new PlantListPage(ctx.ui()).next();
    }

    @Then("the price error should read {string}")
    public void priceError(String msg) {
        assertThat(new PlantFormPage(ctx.ui()).error("price")).hasText(msg);
    }

    @Then("the admin should remain on the {word} Plant form")
    public void remain(String mode) {
        String path = mode.equals("Edit")
                ? "/admin/plants/edit/" + fixture(ctx).plant.path("id").intValue()
                : "/admin/plants/add";
        String escaped = path.replaceAll("([.*+?^${}()|\\[\\]\\\\])", "\\\\$1");
        assertThat(ctx.ui()).hasURL(Pattern.compile(escaped + "$"));
    }

    @Then("only quantities below 5 should show the Low badge")
    public void lowBadge() {
        var list = new PlantListPage(ctx.ui());
        for (int q : new int[]{0, 4, 5, 6}) {
            String name = fixture(ctx).prefix + "Q" + q;
            assertThat(list.row(name)).isVisible();
            if (q < 5) {
                assertThat(list.badge(name)).isVisible();
                assertThat(list.badge(name)).hasText("Low");
            } else {
                assertThat(list.quantity(name)).not().containsText("Low");
            }
        }
    }

    @Then("fixture positions {int} through {int} should be visible in order")
    public void positions(int from, int to) {
        var list = new PlantListPage(ctx.ui());
        assertThat(list.names()).hasText(
                fixture(ctx).names.subList(from - 1, to).toArray(String[]::new)
        );
    }

    @Then("the fixture list summary should read {string}")
    public void summary(String text) {
        assertThat(new PlantListPage(ctx.ui()).summary(text)).isVisible();
    }

    // ---- Functional UI test case steps (TC_UI_PLT_001 - TC_UI_PLT_015) ----

    @Given("the admin opens the Edit Plant form for {string}")
    public void openEditFormForAlias(String alias) {
        int id = namedPlant(alias).path("id").intValue();
        new PlantFormPage(ctx.ui()).open(id);
    }

    @When("the admin submits the Add Plant form for a new plant {string} with price {string} and quantity {string}")
    public void submitAddFormForNewPlant(String alias, String price, String quantity) {
        var f = fixture(ctx);
        String name = f.prefix + " " + alias;
        ctx.state().put("plant.ui.createdName", name);
        var form = new PlantFormPage(ctx.ui());
        form.fill(name, f.categoryName, price, quantity);
        form.save();
    }

    @When("the admin submits the Add Plant form with a unique {int}-character name, price {string} and quantity {string}")
    public void submitAddFormWithLengthName(int length, String price, String quantity) {
        var f = fixture(ctx);
        String name = uniqueNameOfLength(ctx, length);
        assertEquals(length, name.length(), "generated plant name length");
        ctx.state().put("plant.ui.createdName", name);
        var form = new PlantFormPage(ctx.ui());
        form.fill(name, f.categoryName, price, quantity);
        form.save();
    }

    @When("the admin submits the Add Plant form with all fields empty")
    public void submitEmptyAddForm() {
        var form = new PlantFormPage(ctx.ui());
        form.fill("", null, "", "");
        form.save();
    }

    @When("the admin updates the Edit Plant form price to {string} and quantity to {string} and clicks Save")
    public void updateEditFormAndSave(String price, String quantity) {
        var form = new PlantFormPage(ctx.ui());
        form.fillPrice(price);
        form.fillQuantity(quantity);
        form.save();
    }

    @When("the admin changes the Edit Plant price to {string} and clicks Cancel")
    public void changeEditPriceAndCancel(String price) {
        var form = new PlantFormPage(ctx.ui());
        form.fillPrice(price);
        form.cancel();
    }

    @When("the admin navigates to the Edit Plant page for missing plant ID {int}")
    public void openMissingEditPage(int id) {
        new PlantFormPage(ctx.ui()).openExpectingNotFound(id);
    }

    @When("the admin searches the Admin Plants list by uppercase partial name of {string}")
    public void searchByUppercasePartialName(String alias) {
        String partial = (String) ctx.state().get("plant.partialSearch." + alias);
        if (partial == null) {
            throw new IllegalStateException("No partial search term recorded for: " + alias);
        }
        var list = new PlantListPage(ctx.ui());
        list.open();
        list.search(partial.toUpperCase(Locale.ROOT));
    }

    @When("the admin opens the Admin Plants list and filters by the first main category")
    public void openListAndFilterByFirstMainCategory() {
        var f = fixture(ctx);
        var list = new PlantListPage(ctx.ui());
        list.open();
        list.filterByCategory("All " + f.parentCategoryName);
    }

    @When("the admin opens the Admin Plants list for {string} and clicks Delete")
    public void openListForAliasAndClickDelete(String alias) {
        String name = namedPlant(alias).path("name").asText();
        var list = new PlantListPage(ctx.ui());
        list.open();
        list.search(name);
        list.clickDelete(name);
    }

    @When("the admin confirms deletion in the dialog")
    public void confirmDeletionInDialog() {
        new PlantListPage(ctx.ui()).confirmDelete();
    }

    @When("a guest opens the Client Plant Catalog in a separate unauthenticated session and searches for {string}")
    public void guestOpensCatalogAndSearches(String alias) {
        String name = namedPlant(alias).path("name").asText();
        Browser browser = ctx.ui().context().browser();
        BrowserContext guestContext = browser.newContext(
                new Browser.NewContextOptions()
                        .setBaseURL(Config.baseUrl())
                        .setViewportSize(1280, 800)
        );
        ctx.addCleanup(guestContext::close);
        Page page = guestContext.newPage();
        ctx.state().put("plant.ui.guestPage", page);

        var catalog = new PlantClientCatalogPage(page);
        catalog.open();
        catalog.search(name);
    }

    @Then("the admin should be redirected to the Admin Plants list")
    public void redirectedToAdminPlantsList() {
        assertThat(ctx.ui()).hasURL(Pattern.compile("/admin/plants$"));
        new PlantListPage(ctx.ui()).waitUntilLoaded();
    }

    @Then("the admin plants page should show success message {string}")
    public void plantsPageSuccessMessage(String message) {
        assertThat(new PlantListPage(ctx.ui()).alertText("success")).hasText(message);
    }

    @Then("the admin plants page should show error message {string}")
    public void plantsPageErrorMessage(String message) {
        assertThat(new PlantListPage(ctx.ui()).alertText("danger")).hasText(message);
    }

    @Then("the created plant should appear on the Admin Plants list with fixture sub-category, main category, price {string}, quantity {string} and no Low badge")
    public void createdPlantListedWithMainCategoryAndNoLowBadge(String price, String quantity) {
        var f = fixture(ctx);
        String name = createdPlantName();
        var list = new PlantListPage(ctx.ui());
        list.search(name);
        assertThat(list.row(name)).isVisible();
        assertThat(list.categorySub(name)).hasText(f.categoryName);
        assertThat(list.categoryMain(name)).isVisible();
        assertThat(list.categoryMain(name)).hasText(f.parentCategoryName);
        assertThat(list.categoryMain(name)).hasClass(Pattern.compile(".*\\bsmall\\b.*\\btext-muted\\b.*"));
        assertThat(list.price(name)).hasText(price);
        assertThat(list.quantityValue(name)).hasText(quantity);
        assertThat(list.badge(name)).hasCount(0);
    }

    @Then("the created plant should appear on the Admin Plants list with fixture sub-category, price {string} and quantity {string}")
    public void createdPlantListedWithDetails(String price, String quantity) {
        var f = fixture(ctx);
        String name = createdPlantName();
        var list = new PlantListPage(ctx.ui());
        list.search(name);
        assertThat(list.row(name)).isVisible();
        assertThat(list.categorySub(name)).hasText(f.categoryName);
        assertThat(list.price(name)).hasText(price);
        assertThat(list.quantityValue(name)).hasText(quantity);
    }

    @Then("the Category dropdown first option should be {string}")
    public void categoryDropdownFirstOption(String expected) {
        var form = new PlantFormPage(ctx.ui());
        assertThat(form.categoryFirstOption()).hasText(expected);
        assertThat(form.categoryFirstOption()).hasAttribute("value", "");
    }

    @Then("the Category dropdown should group each fixture sub-category under its main category")
    public void categoryDropdownGroupsSubCategories() {
        var f = fixture(ctx);
        var form = new PlantFormPage(ctx.ui());
        assertThat(form.categoryOptgroup(f.parentCategoryName)).hasCount(1);
        assertThat(form.categoryOptgroupOptions(f.parentCategoryName)).containsText(new String[]{f.categoryName});

        String main2 = f.extraCategoryNames.get("main2");
        String sub2 = f.extraCategoryNames.get("sub2");
        assertThat(form.categoryOptgroup(main2)).hasCount(1);
        assertThat(form.categoryOptgroupOptions(main2)).containsText(new String[]{sub2});
    }

    @Then("main categories should not be selectable options in the Category dropdown")
    public void mainCategoriesNotSelectableOptions() {
        var f = fixture(ctx);
        var form = new PlantFormPage(ctx.ui());
        List<String> optionTexts = form.categoryAllOptions().allTextContents();
        assertFalse(optionTexts.contains(f.parentCategoryName), "first main category must not be a selectable option");
        assertFalse(optionTexts.contains(f.extraCategoryNames.get("main2")), "second main category must not be a selectable option");
    }

    @Then("the {string} field error should read {string}")
    public void fieldErrorShouldRead(String field, String message) {
        var err = new PlantFormPage(ctx.ui()).error(field);
        assertThat(err).isVisible();
        assertThat(err).hasText(message);
        assertThat(err).hasClass(Pattern.compile(".*\\binvalid-feedback\\b.*"));
    }

    @Then("the Edit Plant price field should be pre-filled with {string}")
    public void editPricePreFilled(String expected) {
        assertThat(new PlantFormPage(ctx.ui()).priceInput()).hasValue(expected);
    }

    @Then("fixture plant {string} should appear on the Admin Plants list with price {string}, quantity {string} and a yellow Low badge")
    public void namedPlantListedWithLowBadge(String alias, String price, String quantity) {
        String name = namedPlant(alias).path("name").asText();
        var list = new PlantListPage(ctx.ui());
        list.search(name);
        assertThat(list.row(name)).isVisible();
        assertThat(list.price(name)).hasText(price);
        assertThat(list.quantityValue(name)).hasText(quantity);
        assertThat(list.badge(name)).isVisible();
        assertThat(list.badge(name)).hasText("Low");
        assertThat(list.badge(name)).hasClass(Pattern.compile(".*\\btext-bg-warning\\b.*"));
    }

    @Then("fixture plant {string} should appear on the Admin Plants list with price {string} and quantity {string}")
    public void namedPlantListedWithPriceAndQty(String alias, String price, String quantity) {
        String name = namedPlant(alias).path("name").asText();
        var list = new PlantListPage(ctx.ui());
        list.search(name);
        assertThat(list.row(name)).isVisible();
        assertThat(list.price(name)).hasText(price);
        assertThat(list.quantityValue(name)).hasText(quantity);
    }

    @Then("the Edit Plant page should display {string} instead of the form")
    public void editPageDisplaysNotFound(String expectedMessage) {
        var form = new PlantFormPage(ctx.ui());
        assertThat(form.notFoundMessage()).isVisible();
        assertThat(form.notFoundMessage()).hasText(expectedMessage);
        assertThat(form.form()).isHidden();
    }

    @Then("a {string} button should be visible")
    public void backToPlantsVisible(String expectedText) {
        var button = new PlantFormPage(ctx.ui()).backToPlantsButton();
        assertThat(button).isVisible();
        assertThat(button).hasText(expectedText);
    }

    @Then("fixture plant {string} should be visible on the Admin Plants list")
    public void namedPlantVisibleOnList(String alias) {
        String name = namedPlant(alias).path("name").asText();
        assertThat(new PlantListPage(ctx.ui()).row(name)).isVisible();
    }

    @Then("fixture plant {string} should not be visible on the Admin Plants list")
    public void namedPlantNotVisibleOnList(String alias) {
        String name = namedPlant(alias).path("name").asText();
        assertThat(new PlantListPage(ctx.ui()).row(name)).hasCount(0);
    }

    @Then("both plants under the first main category should be visible on the Admin Plants list")
    public void bothMain1PlantsVisible() {
        var list = new PlantListPage(ctx.ui());
        assertThat(list.row(namedPlant("main1PlantA").path("name").asText())).isVisible();
        assertThat(list.row(namedPlant("main1PlantB").path("name").asText())).isVisible();
    }

    @Then("the plant under the second main category should not be visible on the Admin Plants list")
    public void main2PlantNotVisible() {
        var list = new PlantListPage(ctx.ui());
        assertThat(list.row(namedPlant("main2Plant").path("name").asText())).hasCount(0);
    }

    @Then("the delete confirmation dialog should prompt to delete fixture plant {string}")
    public void confirmDialogPromptsDelete(String alias) {
        String name = namedPlant(alias).path("name").asText();
        var list = new PlantListPage(ctx.ui());
        assertThat(list.confirmDialog()).isVisible();
        assertThat(list.confirmMessage()).hasText("Are you sure you want to delete the plant \"" + name + "\"?");
        assertThat(list.confirmCancelButton()).isVisible();
        assertThat(list.confirmCancelButton()).hasText("Cancel");
        assertThat(list.confirmOkButton()).isVisible();
        assertThat(list.confirmOkButton()).hasText("Delete");
    }

    @Then("the guest catalog card for {string} should show fixture category path, price {string}, orange stock badge {string} and an enabled Buy button")
    public void guestCatalogCardShowsUpdatedPlant(String alias, String price, String stockBadgeText) {
        var f = fixture(ctx);
        String name = namedPlant(alias).path("name").asText();
        var catalog = new PlantClientCatalogPage(guestPage());
        assertThat(catalog.card(name)).isVisible();
        assertThat(catalog.category(name)).hasText(f.parentCategoryName + " > " + f.categoryName);
        assertThat(catalog.price(name)).hasText(price);
        assertThat(catalog.stockBadge(name)).isVisible();
        assertThat(catalog.stockBadge(name)).hasText(stockBadgeText);
        assertThat(catalog.stockBadge(name)).hasClass(Pattern.compile(".*\\bbadge-orange\\b.*"));
        assertThat(catalog.stockBadge(name)).hasCSS("background-color", "rgb(253, 126, 20)");
        assertThat(catalog.buyButton(name)).isEnabled();
    }
}
