// Area: PUR - My Purchases page steps (TC_UI_PUR_012 to 015)
package com.group36.qatraining.step_definitions.ui.purchasing_account;

import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.support.purchasing_account.ClientUiSession;
import com.group36.qatraining.ui.purchasing_account.AdminStorePage;
import com.group36.qatraining.ui.purchasing_account.MyPurchasesPage;
import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static com.group36.qatraining.support.purchasing_account.PurchasingData.clientPurchases;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantId;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.plantName;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.secondClientLogin;
import static com.group36.qatraining.support.purchasing_account.PurchasingData.secondClientPurchases;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class MyPurchasesSteps {
    private final TestContext ctx;

    public MyPurchasesSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private MyPurchasesPage purchases() {
        return new MyPurchasesPage(ctx.ui());
    }

    @Given("the second purchasing client is logged in to the Client App")
    public void secondClientLoggedIn() {
        ClientUiSession.start(ctx, secondClientLogin(ctx));
    }

    @When("the admin changes the price of the fixture plant {string} to {string} in the Admin App")
    public void changePrice(String label, String price) {
        var admin = new AdminStorePage(ctx.ui());
        admin.changePlantPrice(plantId(ctx, label), price);
        assertThat(admin.alert()).containsText("Plant updated successfully");
    }

    @When("the admin deletes the sale of the fixture plant {string} in the Admin App")
    public void deleteSale(String label) {
        var admin = new AdminStorePage(ctx.ui());
        admin.searchSales(plantName(ctx, label));
        assertThat(admin.sales(plantName(ctx, label))).hasCount(1);
        admin.deleteSale(plantName(ctx, label));
        assertThat(admin.alert()).containsText("Sale deleted successfully");
    }

    @Then("My Purchases should show {string} with a Browse plants button")
    public void emptyMessage(String message) {
        assertThat(purchases().emptyMessage()).hasText(message);
        assertThat(purchases().browsePlants()).isVisible();
    }

    @Then("My Purchases should list the fixture plant {string} with quantity {string}, unit price {string} and total {string}")
    public void listsPurchase(String label, String quantity, String unitPrice, String total) {
        Locator row = purchases().row(plantName(ctx, label));
        assertThat(row).hasCount(1);
        assertThat(purchases().cell(row, "quantity")).hasText(quantity);
        assertThat(purchases().cell(row, "unit-price")).hasText(unitPrice);
        assertThat(purchases().cell(row, "total")).hasText(total);
    }

    @Then("My Purchases should not list the fixture plant {string}")
    public void doesNotList(String label) {
        assertThat(purchases().row(plantName(ctx, label))).hasCount(0);
    }

    @Then("My Purchases should have the columns Plant, Quantity, Unit Price, Total Price and Purchase Date")
    public void columns() {
        assertThat(purchases().headers()).containsText(
                new String[]{"Plant", "Quantity", "Unit Price", "Total Price", "Purchase Date"});
    }

    @Then("My Purchases should offer no edit or cancel action")
    public void readOnly() {
        assertThat(purchases().rowActions()).hasCount(0);
    }

    @Then("My Purchases should not show the second client's purchases")
    public void hidesSecondClient() {
        for (int id : secondClientPurchases(ctx)) {
            assertThat(purchases().rowById(id)).hasCount(0);
        }
    }

    @Then("My Purchases should start with the client's purchases from this scenario, newest first")
    public void newestFirst() {
        List<Integer> oldestFirst = clientPurchases(ctx);
        for (int i = 0; i < oldestFirst.size(); i++) {
            String id = String.valueOf(oldestFirst.get(oldestFirst.size() - 1 - i));
            assertThat(purchases().rows().nth(i)).hasAttribute("data-id", id);
        }
    }
}
