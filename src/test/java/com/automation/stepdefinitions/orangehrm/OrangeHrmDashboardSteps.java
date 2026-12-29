package com.automation.stepdefinitions.orangehrm;

import com.automation.apps.orangehrm.pages.OrangeHrmDashboardPage;
import com.automation.core.context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Cucumber step definitions for OrangeHRM Dashboard verification and user menu interactions.
 *
 * <p>Reuses login steps from {@link OrangeHrmLoginSteps} and shares scenario-scoped Page Objects
 * through PicoContainer-injected {@link TestContext}.
 */
public class OrangeHrmDashboardSteps {

    private final TestContext testContext;

    public OrangeHrmDashboardSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    private OrangeHrmDashboardPage dashboardPage() {
        OrangeHrmDashboardPage page = testContext.get(OrangeHrmLoginSteps.DASHBOARD_PAGE_KEY, OrangeHrmDashboardPage.class);
        if (page == null) {
            page = new OrangeHrmDashboardPage(testContext.getDriver());
            testContext.set(OrangeHrmLoginSteps.DASHBOARD_PAGE_KEY, page);
        }
        return page;
    }

    @Then("the OrangeHRM dashboard should be displayed")
    public void theOrangeHrmDashboardShouldBeDisplayed() {
        assertTrue("Expected OrangeHRM Dashboard page to be displayed", dashboardPage().isDashboardDisplayed());
    }

    @Then("the OrangeHRM dashboard widgets should be visible")
    public void theOrangeHrmDashboardWidgetsShouldBeVisible() {
        int widgetCount = dashboardPage().getVisibleWidgetCount();
        assertTrue("Expected at least one dashboard widget to be visible, found: " + widgetCount, widgetCount > 0);
    }

    @Then("the logged-in user information should be visible on the dashboard")
    public void theLoggedInUserInformationShouldBeVisibleOnTheDashboard() {
        assertTrue("Expected logged-in user name to be visible in top bar", dashboardPage().isLoggedInUserDisplayed());
        String userName = dashboardPage().getLoggedInUserName();
        assertNotNull("Expected non-null logged-in user name", userName);
        assertFalse("Expected non-empty logged-in user name", userName.trim().isEmpty());
    }

    @When("the user opens the OrangeHRM user menu")
    public void theUserOpensTheOrangeHrmUserMenu() {
        dashboardPage().openUserMenu();
    }

    @Then("the OrangeHRM user menu should be visible")
    public void theOrangeHrmUserMenuShouldBeVisible() {
        assertTrue("Expected OrangeHRM user dropdown menu to be visible", dashboardPage().isUserMenuOpen());
    }
}
