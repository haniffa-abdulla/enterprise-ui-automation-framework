package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object representing the OrangeHRM PIM Add Employee page.
 */
public class OrangeHrmAddEmployeePage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("h6.orangehrm-main-title");
    private static final By FIRST_NAME_INPUT = By.cssSelector("input[name='firstName']");
    private static final By MIDDLE_NAME_INPUT = By.cssSelector("input[name='middleName']");
    private static final By LAST_NAME_INPUT = By.cssSelector("input[name='lastName']");
    private static final By EMPLOYEE_ID_INPUT = By.xpath(
            "//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By FIELD_ERROR_MESSAGES = By.cssSelector(".oxd-input-field-error-message");
    private static final By SUCCESS_TOAST = By.cssSelector(".oxd-toast--success");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    public OrangeHrmAddEmployeePage(WebDriver driver) {
        super(driver);
    }

    /**
     * Verifies whether the Add Employee form is displayed.
     */
    public boolean isAddEmployeePageDisplayed() {
        waitForFormReady();
        return elementUtils.isDisplayed(PAGE_HEADING, Duration.ofSeconds(10))
                && "Add Employee".equalsIgnoreCase(elementUtils.getText(PAGE_HEADING))
                && elementUtils.isDisplayed(FIRST_NAME_INPUT, Duration.ofSeconds(5));
    }

    public void enterFirstName(String firstName) {
        waitForFormReady();
        elementUtils.type(FIRST_NAME_INPUT, firstName);
    }

    public void enterMiddleName(String middleName) {
        elementUtils.type(MIDDLE_NAME_INPUT, middleName);
    }

    public void enterLastName(String lastName) {
        elementUtils.type(LAST_NAME_INPUT, lastName);
    }

    /**
     * Reads the current (auto-generated or entered) Employee ID value from the form.
     */
    public String getEmployeeId() {
        waitForFormReady();
        String value = elementUtils.getAttribute(EMPLOYEE_ID_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    /**
     * Replaces the default Employee ID with a custom unique ID (max 10 characters in OrangeHRM).
     */
    public void setEmployeeId(String employeeId) {
        waitForFormReady();
        WebElement input = waitUtils.waitForVisibility(EMPLOYEE_ID_INPUT);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(employeeId);
    }

    /**
     * Submits the Add Employee form after ensuring any OXD form loader overlay has cleared.
     */
    public void clickSave() {
        logger.info("Saving new OrangeHRM employee");
        waitForFormReady();
        try {
            elementUtils.click(SAVE_BUTTON);
        } catch (RuntimeException e) {
            logger.debug("Save click interrupted (likely by transient form loader); waiting and retrying once");
            waitForFormReady();
            elementUtils.click(SAVE_BUTTON);
        }
    }

    /**
     * Waits for confirmation that the employee was created (success toast or redirect to Personal Details).
     */
    public boolean isEmployeeCreationSuccessful() {
        boolean toastShown = elementUtils.isDisplayed(SUCCESS_TOAST, Duration.ofSeconds(10));
        waitUtils.waitForUrlContains("/pim/viewPersonalDetails");
        waitForFormReady();
        return toastShown || isUrlContains("/pim/viewPersonalDetails");
    }

    /**
     * Returns all visible inline validation messages on the Add Employee form.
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
