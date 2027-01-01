// Area: USR - Client App login and header, used as "Browser A" in the cross-application case
package com.group36.qatraining.ui.users_dashboard_health;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ClientAppPage {
    private final Page page;

    public ClientAppPage(Page page) {
        this.page = page;
    }

    public void login(String username, String password) {
        page.navigate("/client/login");
        page.getByTestId("login-username").fill(username);
        page.getByTestId("login-password").fill(password);
        page.getByTestId("login-submit").click();
    }

    public void clickMyPurchases() {
        page.getByTestId("header-my-purchases").click();
    }

    public Page page() {
        return page;
    }

    public Locator headerUsername() {
        return page.getByTestId("header-username");
    }

    public Locator loginCardMessage() {
        return page.locator(".auth-card").getByTestId("login-alert").locator(".alert-text");
    }

    public Locator loginLink() {
        return page.getByTestId("header-login");
    }

    public Locator registerLink() {
        return page.getByTestId("header-register");
    }
}
