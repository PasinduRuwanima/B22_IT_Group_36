// Area: USR/DSH - Member 5 Admin UI actions and assertions
package com.group36.qatraining.step_definitions.ui.users_dashboard_health;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.TestContext;
import com.group36.qatraining.support.users_dashboard_health.ClientAccounts;
import com.group36.qatraining.support.users_dashboard_health.StoreFixture;
import com.group36.qatraining.ui.users_dashboard_health.ClientAppPage;
import com.group36.qatraining.ui.users_dashboard_health.DashboardPage;
import com.group36.qatraining.ui.users_dashboard_health.UserManagementPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UsersDashboardUiSteps {
    private static final int PAGE_SIZE = 10;
    private static final Pattern GREEN = Pattern.compile("\\btext-bg-success\\b");
    private static final Pattern GREY = Pattern.compile("\\btext-bg-secondary\\b");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
            .withZone(ZoneId.of("Asia/Colombo"));

    private final TestContext ctx;
    private ClientAppPage clientApp;

    public UsersDashboardUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private UserManagementPage users() {
        return new UserManagementPage(ctx.ui());
    }

    private DashboardPage dashboard() {
        return new DashboardPage(ctx.ui());
    }

    private static Pattern exact(String text) {
        return Pattern.compile("^" + text.replaceAll("([.*+?^${}()|\\[\\]\\\\])", "\\\\$1") + "$");
    }

    // Checks every page of the current list: exactly these users, in this order.
    private void assertListedOnAllPages(List<JsonNode> expected) {
        List<String> names = ClientAccounts.usernames(expected);
        for (int from = 0, page = 1; from < names.size(); from += PAGE_SIZE, page++) {
            if (page > 1) {
                users().goToPage(page);
            }
            List<String> onPage = names.subList(from, Math.min(from + PAGE_SIZE, names.size()));
            assertThat(users().usernames()).hasText(
                    onPage.stream().map(UsersDashboardUiSteps::exact).toArray(Pattern[]::new));
        }
    }

    // ---- Navigation ----

    @Given("the admin is on the page {string}")
    public void openPage(String path) {
        dashboard().open(path);
    }

    @When("the admin clicks {string} in the left navigation panel")
    public void clickNavigation(String label) {
        dashboard().clickNavigation(label);
    }

    @Then("the admin should be on {string} with {string} highlighted in the navigation panel")
    public void onPage(String path, String label) {
        assertThat(ctx.ui()).hasURL(Pattern.compile(path + "$"));
        assertThat(dashboard().navigationLink(label)).hasAttribute("aria-current", "page");
        assertThat(dashboard().navigationLink(label)).hasClass(Pattern.compile("\\bactive\\b"));
    }

    // ---- User list ----

    @Given("the admin opens the User Management page")
    public void openUsers() {
        users().open();
    }

    @Given("the admin opens the User Management page at client {string}")
    public void openUsersAt(String username) {
        users().open();
        // Brings the row into view even when more than one page of clients exists.
        users().typeSearch(username);
        users().clickSearch();
        assertThat(users().row(username)).isVisible();
    }

    @When("the admin types {string} in the user search box")
    public void typeSearch(String text) {
        users().typeSearch(text);
    }

    @When("the admin clicks the user Search button")
    public void clickSearch() {
        users().clickSearch();
    }

    @When("the admin presses Enter in the user search box")
    public void pressEnter() {
        users().pressEnterInSearch();
    }

    @When("the admin selects {string} in the user Status filter")
    public void selectStatus(String label) {
        users().selectStatus(label);
    }

    @When("the admin opens page {int} of the user list")
    public void openListPage(int number) {
        users().goToPage(number);
    }

    @When("the admin refreshes the User Management page")
    public void refresh() {
        users().refresh();
    }

    @Then("the user search box should show {string}")
    public void searchBox(String text) {
        assertThat(users().searchBox()).hasValue(text);
    }

    @Then("the user Status filter should show {string}")
    public void statusFilter(String label) {
        assertThat(users().selectedStatus()).hasText(label);
    }

    @Then("the user list should show every client account and not {string}")
    public void everyClient(String admin) {
        List<JsonNode> clients = ClientAccounts.allClients(ctx);
        List<String> names = ClientAccounts.usernames(clients);
        for (ClientAccounts.Account account : ClientAccounts.STANDARD) {
            assertTrue(names.contains(account.username()), account.username() + " is missing");
        }
        assertFalse(names.contains(admin), admin + " must not be a client account");
        assertListedOnAllPages(clients);
    }

    @Then("each client row should show the username, full name, email, registered date, status and one action")
    public void rowDetails() {
        assertThat(users().columnHeaders()).hasText(
                new String[]{"Username", "Full Name", "Email", "Registered Date", "Status", "Action"});
        users().open();
        List<JsonNode> clients = ClientAccounts.allClients(ctx);
        for (JsonNode client : clients.subList(0, Math.min(PAGE_SIZE, clients.size()))) {
            String username = client.path("username").asText();
            boolean active = "ACTIVE".equals(client.path("status").asText());
            assertThat(users().cells(username)).hasText(new Pattern[]{
                    exact(username),
                    exact(client.path("fullName").asText()),
                    exact(client.path("email").asText()),
                    exact(DATE.format(ClientAccounts.registeredAt(client))),
                    exact(active ? "Active" : "Inactive"),
                    Pattern.compile(active ? "^\\s*Deactivate\\s*$" : "^\\s*Activate\\s*$")
            });
            assertThat(users().actions(username)).hasCount(1);
        }
    }

    @Then("the user list should show only {string}")
    public void onlyUser(String username) {
        assertThat(users().usernames()).hasText(new Pattern[]{exact(username)});
    }

    @Then("the user list should show exactly:")
    public void exactUsers(List<String> usernames) {
        assertThat(users().usernames()).hasText(
                usernames.stream().map(UsersDashboardUiSteps::exact).toArray(Pattern[]::new));
    }

    @Then("{string} should not be in the user list")
    public void notListed(String username) {
        assertThat(users().row(username)).hasCount(0);
    }

    @Then("the user list should be empty with the message {string}")
    public void emptyList(String message) {
        assertThat(users().emptyMessage()).hasText(message);
        assertThat(users().rows()).hasCount(0);
    }

    @Then("the user list should have no summary line and no paging controls")
    public void noSummary() {
        assertThat(users().summary()).hasText("");
        assertThat(users().pagingButtons()).hasCount(0);
    }

    @Then("the user list should show only the {word} clients")
    public void onlyStatus(String status) {
        List<JsonNode> expected = ClientAccounts.withStatus(
                ClientAccounts.allClients(ctx), status.toUpperCase(Locale.ROOT));
        assertListedOnAllPages(expected);
        for (String badge : users().statusBadges().allInnerTexts()) {
            assertEquals(status.toLowerCase(Locale.ROOT), badge.toLowerCase(Locale.ROOT), "status badge");
        }
    }

    @Then("the user list should show the client accounts newest first, with the standard clients in this order:")
    public void newestFirst(List<String> order) {
        List<JsonNode> clients = ClientAccounts.allClients(ctx);
        assertEquals(order, ClientAccounts.usernames(clients).stream().filter(order::contains).toList(),
                "registration order of the standard clients");
        assertListedOnAllPages(clients);
    }

    @Then("the registered date column should be sorted in descending order")
    public void sortArrow() {
        assertThat(users().columnHeader("registeredDate")).hasAttribute("aria-sort", "descending");
        assertThat(users().columnHeader("registeredDate").locator(".sort-icon"))
                .hasClass(Pattern.compile("\\bbi-arrow-down\\b(?!-)"));
    }

    @Then("the registered dates should be shown as Sri Lanka dates")
    public void registeredDates() {
        users().open();
        List<JsonNode> clients = ClientAccounts.allClients(ctx);
        assertThat(users().registeredDates()).hasText(clients.stream().limit(PAGE_SIZE)
                .map(client -> exact(DATE.format(ClientAccounts.registeredAt(client))))
                .toArray(Pattern[]::new));
    }

    @Then("the user list summary should read {string}")
    public void summary(String text) {
        assertThat(users().summary()).hasText(text);
    }

    @Then("the user list paging controls should be:")
    public void paging(List<String> labels) {
        assertThat(users().pagingButtons()).hasText(labels.toArray(String[]::new));
    }

    // ---- Row status and actions ----

    @Then("the row of {string} should show a green {string} badge and only the {string} action")
    public void greenBadge(String username, String status, String action) {
        assertBadgeAndAction(username, status, GREEN, action);
    }

    @Then("the row of {string} should show a grey {string} badge and only the {string} action")
    public void greyBadge(String username, String status, String action) {
        assertBadgeAndAction(username, status, GREY, action);
    }

    private void assertBadgeAndAction(String username, String status, Pattern colour, String action) {
        assertThat(users().badge(username)).hasText(exact(status));
        assertThat(users().badge(username)).hasClass(colour);
        // One action per row, so the opposite action and any Edit, Delete or Reset Password are absent.
        assertThat(users().actions(username)).hasText(new Pattern[]{Pattern.compile("^\\s*" + action + "\\s*$")});
    }

    @Then("the row of {string} should have no editable fields")
    public void readOnlyRow(String username) {
        assertThat(users().editableFields(username)).hasCount(0);
    }

    @When("the admin clicks Deactivate on the row of {string}")
    public void clickDeactivate(String username) {
        users().clickDeactivate(username);
    }

    @When("the admin clicks Activate on the row of {string}")
    public void clickActivate(String username) {
        users().clickActivate(username);
    }

    @When("the admin confirms the deactivation")
    public void confirm() {
        users().confirmDeactivation();
    }

    @When("the admin cancels the deactivation")
    public void cancel() {
        users().cancelDialog();
    }

    @Then("the {string} dialog should ask {string}")
    public void dialog(String title, String message) {
        assertThat(users().dialog()).isVisible();
        assertThat(users().dialogTitle()).hasText(exact(title));
        assertThat(users().dialogMessage()).hasText(exact(message));
        assertThat(users().dialogCancelButton()).hasText("Cancel");
        assertThat(users().dialogConfirmButton()).hasText("Deactivate");
    }

    @Then("no confirmation dialog should be displayed")
    public void noDialog() {
        assertThat(users().dialog()).not().isVisible();
    }

    @Then("the User Management page should show the success message {string}")
    public void success(String message) {
        assertThat(users().successMessage()).hasText(exact(message));
    }

    @Then("the User Management page should show no message")
    public void noMessage() {
        assertThat(users().alerts()).hasCount(0);
    }

    // ---- Client App in a second browser ----

    @Given("client {string} is logged in to the Client App in another browser")
    public void clientLogin(String username) {
        Browser browser = ctx.browserContext().browser();
        BrowserContext other = browser.newContext(new Browser.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setViewportSize(1280, 800));
        ctx.addCleanup(other::close);
        clientApp = new ClientAppPage(other.newPage());
        clientApp.login(username, ClientAccounts.account(username).password());
        assertThat(clientApp.page()).hasURL(Pattern.compile("/client/plants$"));
        assertThat(clientApp.headerUsername()).hasText(username);
    }

    @When("the client clicks My Purchases in the other browser")
    public void clickMyPurchases() {
        clientApp.clickMyPurchases();
    }

    @Then("the client should be on the Client login page with the message {string}")
    public void clientLoginPage(String message) {
        assertThat(clientApp.page()).hasURL(Pattern.compile("/client/login(\\?.*)?$"));
        assertThat(clientApp.loginCardMessage()).hasText(exact(message));
    }

    @Then("the client should be logged out in the other browser")
    public void clientLoggedOut() {
        assertThat(clientApp.loginLink()).isVisible();
        assertThat(clientApp.registerLink()).isVisible();
        assertThat(clientApp.headerUsername()).hasCount(0);
    }

    // ---- Dashboard ----

    @Then("the Plants card should count the store plants and the plants below 5 as Low stock")
    public void plantsCard() {
        StoreFixture.Totals expected = StoreFixture.of(ctx).expected();
        assertCard("Plants", "Total plants", expected.plants());
        assertCard("Plants", "Low stock", expected.lowStock());
    }

    @Then("the Sales card should count the Admin and Client sales and their total revenue")
    public void salesCard() {
        StoreFixture.Totals expected = StoreFixture.of(ctx).expected();
        assertCard("Sales", "Total sales", expected.sales());
        assertThat(dashboard().value("Sales", "Total revenue")).hasText(money(expected.revenue()));
    }

    @Then("the Client Users card should count the client accounts without the Admin")
    public void usersCard() {
        List<JsonNode> clients = ClientAccounts.allClients(ctx);
        assertCard("Client Users", "Total", clients.size());
        assertCard("Client Users", "Active", ClientAccounts.withStatus(clients, "ACTIVE").size());
        assertCard("Client Users", "Inactive", ClientAccounts.withStatus(clients, "INACTIVE").size());
    }

    private void assertCard(String card, String label, int expected) {
        assertThat(dashboard().value(card, label)).hasText(exact(String.format(Locale.US, "%,d", expected)));
    }

    private static Pattern money(BigDecimal value) {
        return exact(String.format(Locale.US, "%,.2f", value));
    }

    @Then("the {string} card should have a {string} link")
    public void cardLink(String card, String label) {
        assertThat(dashboard().cardLink(card, label)).isVisible();
    }

    @When("the admin clicks {string} on the {string} card")
    public void clickCardLink(String label, String card) {
        dashboard().clickCardLink(card, label);
    }
}
