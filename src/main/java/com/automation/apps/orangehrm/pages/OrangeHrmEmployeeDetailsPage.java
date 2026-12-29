package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object representing the OrangeHRM PIM Employee Personal Details page.
 */
public class OrangeHrmEmployeeDetailsPage extends BasePage {

    private static final By PERSONAL_DETAILS_HEADING = By.cssSelector("h6.orangehrm-main-title");
    private static final By EMPLOYEE_PROFILE_NAME = By.cssSelector(".orangehrm-edit-employee-name h6");
    private static final By FIRST_NAME_INPUT = By.cssSelector("input[name='firstName']");
    private static final By MIDDLE_NAME_INPUT = By.cssSelector("input[name='middleName']");
    private static final By LAST_NAME_INPUT = By.cssSelector("input[name='lastName']");
    private static final By EMPLOYEE_ID_INPUT = By.xpath(
            "//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By PERSONAL_DETAILS_SAVE_BUTTON = By.cssSelector(
            ".orangehrm-edit-employee-content form:first-of-type button[type='submit']");
    private static final By EMPLOYEE_LIST_TAB = By.linkText("Employee List");
    private static final By SUCCESS_TOAST = By.cssSelector(".oxd-toast--success");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    public OrangeHrmEmployeeDetailsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Verifies whether the Employee Personal Details page has loaded and populated employee data.
     */
    public boolean isEmployeeDetailsPageDisplayed() {
        waitForDetailsLoaded();
        return isUrlContains("/pim/viewPersonalDetails")
                && elementUtils.isDisplayed(PERSONAL_DETAILS_HEADING, Duration.ofSeconds(10))
                && "Personal Details".equalsIgnoreCase(elementUtils.getText(PERSONAL_DETAILS_HEADING));
    }

    public String getProfileDisplayName() {
        waitForDetailsLoaded();
        return elementUtils.getText(EMPLOYEE_PROFILE_NAME);
    }

    public String getFirstName() {
        waitForDetailsLoaded();
        String value = elementUtils.getAttribute(FIRST_NAME_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    public String getMiddleName() {
        waitForDetailsLoaded();
        String value = elementUtils.getAttribute(MIDDLE_NAME_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    public String getLastName() {
        waitForDetailsLoaded();
        String value = elementUtils.getAttribute(LAST_NAME_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    public String getEmployeeId() {
        waitForDetailsLoaded();
        String value = elementUtils.getAttribute(EMPLOYEE_ID_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    /**
     * Updates the employee's first, middle, and last name fields and submits the Personal Details form.
     */
    public void updatePersonalNameDetails(String firstName, String middleName, String lastName) {
        logger.info("Updating employee personal details");
        waitForDetailsLoaded();
        if (firstName != null) {
            elementUtils.type(FIRST_NAME_INPUT, firstName);
        }
        if (middleName != null) {
            elementUtils.type(MIDDLE_NAME_INPUT, middleName);
        }
        if (lastName != null) {
            elementUtils.type(LAST_NAME_INPUT, lastName);
        }
        elementUtils.scrollIntoView(PERSONAL_DETAILS_SAVE_BUTTON);
        elementUtils.click(PERSONAL_DETAILS_SAVE_BUTTON);
    }

    /**
     * Waits for the update success confirmation toast and form loader completion.
     */
    public boolean isSaveConfirmationDisplayed() {
        boolean shown = elementUtils.isDisplayed(SUCCESS_TOAST, Duration.ofSeconds(10));
        waitForDetailsLoaded();
        return shown;
    }

    /**
     * Navigates back to the PIM Employee List page.
     */
    public void navigateBackToEmployeeList() {
        logger.info("Navigating back to PIM Employee List");
        elementUtils.click(EMPLOYEE_LIST_TAB);
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
    }

    private void waitForDetailsLoaded() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
        waitUtils.waitForVisibility(FIRST_NAME_INPUT);
        waitUtils.until(d -> {
            String value = d.findElement(FIRST_NAME_INPUT).getAttribute("value");
            return value != null && !value.trim().isEmpty();
        });
    }
}
