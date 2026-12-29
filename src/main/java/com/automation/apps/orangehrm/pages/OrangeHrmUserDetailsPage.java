package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object representing the OrangeHRM Admin Edit System User details page.
 */
public class OrangeHrmUserDetailsPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("h6.orangehrm-main-title");
    private static final By USER_ROLE_VALUE = By.xpath(
            "//label[normalize-space()='User Role']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
    private static final By USER_ROLE_DROPDOWN = By.xpath(
            "//label[normalize-space()='User Role']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By STATUS_VALUE = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
    private static final By STATUS_DROPDOWN = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By EMPLOYEE_NAME_INPUT = By.cssSelector(".oxd-autocomplete-text-input input");
    private static final By USERNAME_INPUT = By.xpath(
            "//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By CANCEL_BUTTON = By.cssSelector("button.oxd-button--ghost");
    private static final By SUCCESS_TOAST = By.cssSelector(".oxd-toast--success");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    public OrangeHrmUserDetailsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Verifies whether the Edit User details page is displayed with loaded user values.
     */
    public boolean isUserDetailsPageDisplayed() {
        waitForDetailsLoaded();
        return isUrlContains("/admin/saveSystemUser")
                && elementUtils.isDisplayed(PAGE_HEADING, Duration.ofSeconds(10))
                && "Edit User".equalsIgnoreCase(elementUtils.getText(PAGE_HEADING));
    }

    public String getUsername() {
        waitForDetailsLoaded();
        String value = elementUtils.getAttribute(USERNAME_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    public String getUserRole() {
        waitForDetailsLoaded();
        return elementUtils.getText(USER_ROLE_VALUE);
    }

    public String getEmployeeName() {
        waitForDetailsLoaded();
        String value = elementUtils.getAttribute(EMPLOYEE_NAME_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    public String getStatus() {
        waitForDetailsLoaded();
        return elementUtils.getText(STATUS_VALUE);
    }

    /**
     * Updates the user's account status (e.g., "Enabled" / "Disabled").
     */
    public void selectStatus(String status) {
        waitForDetailsLoaded();
        By optionLocator = By.xpath("//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + status + "']");
        elementUtils.selectCustomDropdown(STATUS_DROPDOWN, optionLocator);
    }

    /**
     * Updates the user's role (e.g., "Admin" / "ESS").
     */
    public void selectUserRole(String role) {
        waitForDetailsLoaded();
        By optionLocator = By.xpath("//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + role + "']");
        elementUtils.selectCustomDropdown(USER_ROLE_DROPDOWN, optionLocator);
    }

    /**
     * Saves user changes and waits for confirmation and redirect back to the System Users list.
     */
    public boolean saveChanges() {
        logger.info("Saving updated OrangeHRM user details");
        elementUtils.click(SAVE_BUTTON);
        boolean toastShown = elementUtils.isDisplayed(SUCCESS_TOAST, Duration.ofSeconds(10));
        waitUtils.waitForUrlContains("/admin/viewSystemUsers");
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        return toastShown || isUrlContains("/admin/viewSystemUsers");
    }

    /**
     * Navigates back to the System Users list via Cancel.
     */
    public void navigateBackToUserList() {
        elementUtils.click(CANCEL_BUTTON);
        waitUtils.waitForUrlContains("/admin/viewSystemUsers");
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
    }

    private void waitForDetailsLoaded() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
        waitUtils.waitForVisibility(USERNAME_INPUT);
        waitUtils.until(d -> {
            String value = d.findElement(USERNAME_INPUT).getAttribute("value");
            return value != null && !value.trim().isEmpty();
        });
    }
}
