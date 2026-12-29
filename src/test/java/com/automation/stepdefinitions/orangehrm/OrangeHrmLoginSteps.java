package com.automation.stepdefinitions.orangehrm;

import com.automation.apps.orangehrm.config.OrangeHrmConfig;
import com.automation.apps.orangehrm.pages.OrangeHrmDashboardPage;
import com.automation.apps.orangehrm.pages.OrangeHrmLoginPage;
import com.automation.core.context.TestContext;
import com.automation.core.utils.DataGeneratorUtils;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Cucumber step definitions for OrangeHRM Login and Logout flows.
 *
 * <p>Uses PicoContainer constructor injection for scenario-scoped {@link TestContext}
 * and keeps all assertions in step definitions rather than Page Objects.
 */
public class OrangeHrmLoginSteps {

    static final String LOGIN_PAGE_KEY = "orangehrm.loginPage";
    static final String DASHBOARD_PAGE_KEY = "orangehrm.dashboardPage";

    private final TestContext testContext;

    public OrangeHrmLoginSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    private OrangeHrmLoginPage loginPage() {
        OrangeHrmLoginPage page = testContext.get(LOGIN_PAGE_KEY, OrangeHrmLoginPage.class);
        if (page == null) {
            page = new OrangeHrmLoginPage(testContext.getDriver());
            testContext.set(LOGIN_PAGE_KEY, page);
        }
        return page;
    }

    private OrangeHrmDashboardPage dashboardPage() {
        OrangeHrmDashboardPage page = testContext.get(DASHBOARD_PAGE_KEY, OrangeHrmDashboardPage.class);
        if (page == null) {
            page = new OrangeHrmDashboardPage(testContext.getDriver());
            testContext.set(DASHBOARD_PAGE_KEY, page);
        }
        return page;
    }

    @Given("the user is on the OrangeHRM login page")
    public void theUserIsOnTheOrangeHrmLoginPage() {
        loginPage().open(OrangeHrmConfig.getLoginUrl());
        assertTrue("Expected OrangeHRM login page to be displayed", loginPage().isLoginPageDisplayed());
    }

    @Given("the user is logged in to OrangeHRM")
    public void theUserIsLoggedInToOrangeHrm() {
        theUserIsOnTheOrangeHrmLoginPage();
        theUserLogsInWithConfiguredValidCredentials();
        assertTrue("Expected OrangeHRM dashboard to load after login", dashboardPage().isDashboardDisplayed());
    }

    @When("the user logs in with configured valid credentials")
    public void theUserLogsInWithConfiguredValidCredentials() {
        loginPage().login(OrangeHrmConfig.getUsername(), OrangeHrmConfig.getPassword());
    }

    @When("the user logs in with an invalid username and configured valid password")
    public void theUserLogsInWithAnInvalidUsernameAndConfiguredValidPassword() {
        String invalidUsername = DataGeneratorUtils.uniqueUsername("invalid");
        loginPage().login(invalidUsername, OrangeHrmConfig.getPassword());
    }

    @When("the user logs in with configured valid username and an invalid password")
    public void theUserLogsInWithConfiguredValidUsernameAndAnInvalidPassword() {
        String invalidPassword = "Invalid_" + DataGeneratorUtils.uniqueTimestamp();
        loginPage().login(OrangeHrmConfig.getUsername(), invalidPassword);
    }

    @When("the user submits the login form with empty credentials")
    public void theUserSubmitsTheLoginFormWithEmptyCredentials() {
        loginPage().clickLogin();
    }

    @When("the user logs out from OrangeHRM")
    public void theUserLogsOutFromOrangeHrm() {
        dashboardPage().logout();
    }

    @Then("the user should see the OrangeHRM login error message {string}")
    public void theUserShouldSeeTheOrangeHrmLoginErrorMessage(String expectedMessage) {
        String actualMessage = loginPage().getInvalidCredentialsErrorMessage();
        assertEquals("Unexpected OrangeHRM authentication error message", expectedMessage, actualMessage);
    }

    @Then("the user should see {int} required field validation errors on the login page")
    public void theUserShouldSeeRequiredFieldValidationErrorsOnTheLoginPage(int expectedCount) {
        List<String> errors = loginPage().getFieldValidationErrorMessages();
        assertEquals("Unexpected number of required field validation errors", expectedCount, errors.size());
        for (String error : errors) {
            assertEquals("Expected 'Required' validation message", "Required", error);
        }
    }

    @Then("the OrangeHRM login page should be displayed")
    public void theOrangeHrmLoginPageShouldBeDisplayed() {
        assertTrue("Expected OrangeHRM login page to be displayed", loginPage().isLoginPageDisplayed());
    }
}
