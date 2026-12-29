package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object representing the OrangeHRM Admin Add System User page.
 *
 * <p>Handles OrangeHRM OXD custom select dropdowns and asynchronous employee autocomplete
 * without {@code Thread.sleep} and without logging passwords.
 */
public class OrangeHrmAddUserPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("h6.orangehrm-main-title");
    private static final By USER_ROLE_DROPDOWN = By.xpath(
            "//label[normalize-space()='User Role']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By STATUS_DROPDOWN = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By EMPLOYEE_NAME_INPUT = By.cssSelector(".oxd-autocomplete-text-input input");
    private static final By AUTOCOMPLETE_OPTIONS = By.cssSelector(".oxd-autocomplete-dropdown .oxd-autocomplete-option span");
    private static final By USERNAME_INPUT = By.xpath(
            "//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By PASSWORD_INPUT = By.xpath(
            "//label[normalize-space()='Password']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By CONFIRM_PASSWORD_INPUT = By.xpath(
            "//label[normalize-space()='Confirm Password']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By FIELD_ERROR_MESSAGES = By.cssSelector(".oxd-input-field-error-message");
    private static final By SUCCESS_TOAST = By.cssSelector(".oxd-toast--success");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    public OrangeHrmAddUserPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Verifies whether the Add User form is displayed.
     */
    public boolean isAddUserPageDisplayed() {
        waitForFormReady();
        return elementUtils.isDisplayed(PAGE_HEADING, Duration.ofSeconds(10))
                && "Add User".equalsIgnoreCase(elementUtils.getText(PAGE_HEADING));
    }

    /**
     * Selects a User Role from the custom OXD dropdown (e.g., "Admin" or "ESS").
     */
    public void selectUserRole(String role) {
        By optionLocator = By.xpath("//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + role + "']");
        elementUtils.selectCustomDropdown(USER_ROLE_DROPDOWN, optionLocator);
    }

    /**
     * Selects an Account Status from the custom OXD dropdown (e.g., "Enabled" or "Disabled").
     */
    public void selectStatus(String status) {
        By optionLocator = By.xpath("//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + status + "']");
        elementUtils.selectCustomDropdown(STATUS_DROPDOWN, optionLocator);
    }

    /**
     * Types a search query into the Employee Name autocomplete input, waits for asynchronous
     * API suggestions to load (ignoring transient "Searching...." placeholders), and selects
     * the first matching employee suggestion.
     *
     * @param employeeSearchText full or partial employee name
     * @return the exact selected employee display name from the autocomplete suggestion
     */
    public String searchAndSelectEmployee(String employeeSearchText) {
        logger.info("Searching employee autocomplete for '{}'", employeeSearchText);
        elementUtils.type(EMPLOYEE_NAME_INPUT, employeeSearchText);

        WebElement matchedOption = waitUtils.until(d -> {
            List<WebElement> options = d.findElements(AUTOCOMPLETE_OPTIONS);
            for (WebElement option : options) {
                if (option.isDisplayed()) {
                    String text = option.getText().trim();
                    if (!text.isEmpty()
                            && !text.equalsIgnoreCase("Searching....")
                            && !text.equalsIgnoreCase("No Records Found")) {
                        return option;
                    }
                }
            }
            return null;
        });

        String selectedEmployeeName = matchedOption.getText().trim();
        elementUtils.click(matchedOption);
        logger.info("Selected employee from autocomplete: '{}'", selectedEmployeeName);
        return selectedEmployeeName;
    }

    /**
     * Enters the new user's username.
     */
    public void enterUsername(String username) {
        elementUtils.type(USERNAME_INPUT, username);
    }

    /**
     * Enters the new user's password without logging the password value.
     */
    public void enterPassword(String password) {
        elementUtils.type(PASSWORD_INPUT, password);
    }

    /**
     * Enters the password confirmation value without logging the password value.
     */
    public void enterConfirmPassword(String confirmPassword) {
        elementUtils.type(CONFIRM_PASSWORD_INPUT, confirmPassword);
    }

    /**
     * Clicks the Save button to submit the Add User form.
     */
    public void clickSave() {
        logger.info("Submitting Add User form");
        elementUtils.click(SAVE_BUTTON);
    }

    /**
     * Waits for confirmation that the user was created (success toast and redirect back to viewSystemUsers).
     */
    public boolean isUserCreationSuccessful() {
        boolean toastShown = elementUtils.isDisplayed(SUCCESS_TOAST, Duration.ofSeconds(10));
        waitUtils.waitForUrlContains("/admin/viewSystemUsers");
        waitForFormReady();
        return toastShown || isUrlContains("/admin/viewSystemUsers");
    }

    /**
     * Returns all visible inline validation messages on the Add User form.
     */
    public List<String> getValidationMessages() {
        List<WebElement> errors = waitUtils.waitForAllVisible(FIELD_ERROR_MESSAGES);
        return errors.stream()
                .map(WebElement::getText)
                .map(String::trim)
                .collect(Collectors.toList());
    }

    private void waitForFormReady() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
    }
}
