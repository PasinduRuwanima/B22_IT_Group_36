// Area: PLT - Admin UI actions and assertions
package com.group36.qatraining.step_definitions.ui.plant;

import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.ui.plant.PlantFormPage;
import com.group36.qatraining.ui.plant.PlantListPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.regex.Pattern;

import static com.group36.qatraining.support.plant.PlantData.fixture;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PlantUiSteps {
    private final TestContext ctx;

    public PlantUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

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
                // Confirm the app's yellow badge CSS or computed colour in Inspector.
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
}
