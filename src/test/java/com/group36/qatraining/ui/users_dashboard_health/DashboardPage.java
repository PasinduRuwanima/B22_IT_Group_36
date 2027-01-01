// Area: DSH - Dashboard cards and the Admin left navigation panel
package com.group36.qatraining.ui.users_dashboard_health;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class DashboardPage {
    private final Page page;

    public DashboardPage(Page page) {
        this.page = page;
    }

    public void open(String path) {
        page.navigate(path);
    }

    public void clickNavigation(String label) {
        navigationLink(label).click();
    }

    public void clickCardLink(String card, String label) {
        cardLink(card, label).click();
    }

    public Locator navigationLink(String label) {
        return page.locator("#admin-menu a.nav-link")
                .filter(new Locator.FilterOptions().setHasText(label));
    }

    // card is the heading on the card: Categories, Plants, Sales or Client Users
    private Locator card(String card) {
        return page.locator(".dashboard-card").filter(new Locator.FilterOptions().setHas(
                page.locator(".card-title", new Page.LocatorOptions().setHasText(card))
        ));
    }

    // label is the text next to the value, for example "Low stock"
    public Locator value(String card, String label) {
        return card(card).locator(".stat").filter(new Locator.FilterOptions().setHas(
                page.locator("dt").getByText(label, new Locator.GetByTextOptions().setExact(true))
        )).locator("dd");
    }

    public Locator cardLink(String card, String label) {
        return card(card).locator("a", new Locator.LocatorOptions().setHasText(label));
    }
}
