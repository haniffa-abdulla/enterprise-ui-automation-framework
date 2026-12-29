package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object representing the OrangeHRM Login page.
 *
 * <p>Uses semantic CSS selectors verified against the OrangeHRM 5 (OXD) DOM
 * and delegates all synchronization and interactions to {@link BasePage}.
 */
public class OrangeHrmLoginPage extends BasePage {

    private static final By LOGIN_HEADING = By.cssSelector("h5.orangehrm-login-title");
    private static final By USERNAME_INPUT = By.cssSelector("input[name='username']");
    private static final By PASSWORD_INPUT = By.cssSelector("input[name='password']");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By INVALID_CREDENTIALS_ALERT = By.cssSelector(".oxd-alert-content-text");
    private static final By FIELD_ERROR_MESSAGES = By.cssSelector(".oxd-input-field-error-message");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");

    public OrangeHrmLoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the OrangeHRM login page and waits for the login form to become visible.
     *
     * @param loginUrl full OrangeHRM login URL
     */
    public void open(String loginUrl) {
        navigateTo(loginUrl);
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForVisibility(USERNAME_INPUT);
    }

    /**
     * Verifies whether the OrangeHRM login page is currently visible.
     *
     * @return {@code true} if login heading and username field are displayed
     */
    public boolean isLoginPageDisplayed() {
        return elementUtils.isDisplayed(LOGIN_HEADING, Duration.ofSeconds(10))
                && elementUtils.isDisplayed(USERNAME_INPUT, Duration.ofSeconds(5));
    }

    /**
     * Enters a username into the username input field.
     */
    public void enterUsername(String username) {
        elementUtils.type(USERNAME_INPUT, username);
    }

    /**
     * Enters a password into the password input field without logging its value.
     */
    public void enterPassword(String password) {
        elementUtils.type(PASSWORD_INPUT, password);
    }

    /**
     * Clicks the Login submit button.
     */
    public void clickLogin() {
        elementUtils.click(LOGIN_BUTTON);
    }

    /**
     * Performs a complete login submission with the supplied credentials.
     * Password values are never logged.
     */
    public void login(String username, String password) {
        logger.info("Submitting OrangeHRM login form");
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    /**
     * Waits for and returns the authentication error banner text (e.g., "Invalid credentials").
     */
    public String getInvalidCredentialsErrorMessage() {
        return elementUtils.getText(INVALID_CREDENTIALS_ALERT);
    }

    /**
     * Waits for and returns all visible inline field validation messages (e.g., "Required").
     */
    public List<String> getFieldValidationErrorMessages() {
        List<WebElement> errors = waitUtils.waitForAllVisible(FIELD_ERROR_MESSAGES);
        return errors.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .collect(Collectors.toList());
    }
}
