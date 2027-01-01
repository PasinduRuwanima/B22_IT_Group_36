// Area: USR/DSH - preconditions shared by the API and UI features of this module
package com.group36.qatraining.step_definitions.api.users_dashboard_health;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.support.users_dashboard_health.ClientAccounts;
import com.group36.qatraining.support.users_dashboard_health.StoreFixture;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;

import java.util.List;
import java.util.Map;

public class StoreFixtureSteps {
    private final TestContext ctx;

    public StoreFixtureSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the standard User Management client accounts exist")
    public void standardClients() {
        ClientAccounts.ensure(ctx, ClientAccounts.STANDARD);
    }

    @Given("the client accounts {string} and {string} exist for the underscore search")
    public void underscoreClients(String first, String second) {
        ClientAccounts.ensure(ctx, ClientAccounts.UNDERSCORE_SEARCH);
        requireMatches("sam", List.of(second, first));
    }

    @Given("exactly {int} client accounts match the search {string}, from {string} down to the oldest {string}")
    public void pagingClients(int count, String search, String newest, String oldest) {
        ClientAccounts.ensure(ctx, ClientAccounts.paging());
        List<String> found = matches(search);
        if (found.size() != count || !found.get(0).equals(newest) || !found.get(count - 1).equals(oldest)) {
            throw new IllegalStateException("Paging precondition not met; accounts matching '" + search + "': " + found);
        }
    }

    @Given("the store has {int} more main categories and {int} more sub-categories for the Dashboard")
    public void categories(int mains, int subs) {
        StoreFixture.start(ctx).addCategories(mains, subs);
    }

    @Given("the store has these more plants for the Dashboard:")
    public void plants(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            StoreFixture.of(ctx).addPlant(row.get("plant"), row.get("price"), Integer.parseInt(row.get("quantity")));
        }
    }

    @Given("these more sales are made for the Dashboard:")
    public void sales(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            String customer = row.get("customer");
            String token = "Admin".equals(customer) ? null : ClientAccounts.login(ctx, customer);
            StoreFixture.of(ctx).sell(
                    row.get("plant"), Integer.parseInt(row.get("quantity")), row.get("total"), token);
        }
    }

    private List<String> matches(String search) {
        List<JsonNode> clients = ClientAccounts.matching(ClientAccounts.allClients(ctx), search);
        return ClientAccounts.usernames(clients);
    }

    private void requireMatches(String search, List<String> expected) {
        if (!matches(search).equals(expected)) {
            throw new IllegalStateException("Other accounts match '" + search + "': " + matches(search));
        }
    }
}
