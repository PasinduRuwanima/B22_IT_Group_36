// Area: USR - User Management list actions and element getters
package com.group36.qatraining.ui.users_dashboard_health;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;

import java.net.URI;
import java.util.regex.Pattern;

public class UserManagementPage {
    private final Page page;

    public UserManagementPage(Page page) {
        this.page = page;
    }

    private void waitList(Runnable action) {
        page.waitForResponse(
                r -> URI.create(r.url()).getPath().equals("/api/admin/users")
                        && r.request().method().equals("GET"),
                action
        );
    }

    public void open() {
        waitList(() -> page.navigate("/admin/users"));
    }

    public void refresh() {
        waitList(page::reload);
    }

    public void typeSearch(String text) {
        searchBox().fill(text);
    }

    public void clickSearch() {
        waitList(() -> page.getByTestId("user-search-button").click());
    }

    public void pressEnterInSearch() {
        waitList(() -> searchBox().press("Enter"));
    }

    public void selectStatus(String label) {
        waitList(() -> statusFilter().selectOption(new SelectOption().setLabel(label)));
    }

    public void goToPage(int number) {
        waitList(() -> pageButton(number).click());
    }

    public void clickDeactivate(String username) {
        deactivateButton(username).click();
    }

    public void clickActivate(String username) {
        waitList(() -> activateButton(username).click());
    }

    public void confirmDeactivation() {
        waitList(() -> dialogConfirmButton().click());
    }

    public void cancelDialog() {
        dialogCancelButton().click();
    }

    public Locator searchBox() {
        return page.getByTestId("user-search");
    }

    public Locator statusFilter() {
        return page.getByTestId("user-status-filter");
    }

    public Locator selectedStatus() {
        return statusFilter().locator("option:checked");
    }

    public Locator rows() {
        return page.locator("#users-body tr[data-id]");
    }

    public Locator usernames() {
        return page.locator("#users-body .user-username");
    }

    public Locator statusBadges() {
        return page.locator("#users-body .user-status .badge");
    }

    public Locator registeredDates() {
        return page.locator("#users-body .user-registered");
    }

    public Locator columnHeader(String sortField) {
        return page.locator("#users-table th[data-sort='" + sortField + "']");
    }

    public Locator columnHeaders() {
        return page.locator("#users-table thead th");
    }

    public Locator row(String username) {
        return rows().filter(new Locator.FilterOptions().setHas(
                page.locator(".user-username").filter(new Locator.FilterOptions()
                        .setHasText(Pattern.compile("^" + username + "$")))
        ));
    }

    public Locator cells(String username) {
        return row(username).locator("td");
    }

    public Locator badge(String username) {
        return row(username).locator(".user-status .badge");
    }

    public Locator actions(String username) {
        return row(username).locator("button, a");
    }

    public Locator editableFields(String username) {
        return row(username).locator("input, select, textarea, [contenteditable='true']");
    }

    public Locator deactivateButton(String username) {
        return row(username).locator(".btn-deactivate");
    }

    public Locator activateButton(String username) {
        return row(username).locator(".btn-activate");
    }

    public Locator emptyMessage() {
        return page.getByTestId("users-empty");
    }

    public Locator summary() {
        return page.getByTestId("list-summary");
    }

    public Locator pagingButtons() {
        return page.getByTestId("pagination").locator("button");
    }

    public Locator pageButton(int number) {
        return page.getByTestId("pagination").getByRole(
                AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Page " + number).setExact(true));
    }

    public Locator alerts() {
        return page.getByTestId("page-alert").locator(".alert");
    }

    public Locator successMessage() {
        return page.getByTestId("page-alert").locator(".alert[data-type='success'] .alert-text");
    }

    public Locator dialog() {
        return page.getByTestId("confirm-dialog");
    }

    public Locator dialogTitle() {
        return dialog().locator(".modal-title");
    }

    public Locator dialogMessage() {
        return page.getByTestId("confirm-message");
    }

    public Locator dialogCancelButton() {
        return page.getByTestId("confirm-cancel");
    }

    public Locator dialogConfirmButton() {
        return page.getByTestId("confirm-ok");
    }
}
