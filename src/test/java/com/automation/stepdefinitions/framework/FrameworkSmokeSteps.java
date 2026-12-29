package com.automation.stepdefinitions.framework;

import com.automation.core.config.ConfigManager;
import com.automation.core.context.TestContext;
import com.automation.core.utils.ScreenshotUtils;
import com.automation.core.utils.WaitUtils;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Generic, application-independent step definitions validating core framework lifecycle:
 * browser initialization, PicoContainer TestContext sharing, navigation, screenshot capture, and teardown.
 */
public class FrameworkSmokeSteps {

    private static final String TARGET_URL_KEY = "smoke.targetUrl";

    private final TestContext testContext;
    private final ConfigManager config = ConfigManager.getInstance();

    public FrameworkSmokeSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    @Given("the browser session is initialized")
    public void theBrowserSessionIsInitialized() {
        WebDriver driver = testContext.getDriver();
        assertNotNull("Expected WebDriver to be initialized by CoreHooks", driver);
    }

    @When("the user navigates to the configured smoke test URL")
    public void theUserNavigatesToTheConfiguredSmokeTestUrl() {
        String url = config.getRequiredString("smoke.test.url");
        testContext.set(TARGET_URL_KEY, url);

        WebDriver driver = testContext.getDriver();
        driver.get(url);
        new WaitUtils(driver).waitForPageLoad();
    }

    @Then("the page title should match the configured expected title")
    public void thePageTitleShouldMatchTheConfiguredExpectedTitle() {
        String expectedTitle = config.getRequiredString("smoke.test.expected.title");
        String actualTitle = testContext.getDriver().getTitle();
        assertEquals("Unexpected page title", expectedTitle, actualTitle);
    }

    @Then("the current URL should contain the configured smoke test host")
    public void theCurrentUrlShouldContainTheConfiguredSmokeTestHost() {
        String targetUrl = testContext.getRequired(TARGET_URL_KEY, String.class);
        String actualUrl = testContext.getDriver().getCurrentUrl();
        assertTrue("Expected current URL '" + actualUrl + "' to start with '" + targetUrl + "'",
                actualUrl != null && actualUrl.startsWith(targetUrl));
    }

    @Then("a viewport screenshot can be captured successfully")
    public void aViewportScreenshotCanBeCapturedSuccessfully() {
        byte[] screenshotBytes = ScreenshotUtils.captureAsBytes(testContext.getDriver());
        assertTrue("Expected non-empty screenshot bytes", screenshotBytes.length > 0);
    }
}
