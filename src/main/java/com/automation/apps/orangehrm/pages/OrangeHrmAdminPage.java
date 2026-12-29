package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Page Object representing the OrangeHRM Admin System Users management page.
 */
public class OrangeHrmAdminPage extends BasePage {

    private static final By MODULE_HEADER = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
    private static final By LEVEL_HEADER = By.cssSelector("h6.oxd-topbar-header-breadcrumb-level");
    private static final By USER_MANAGEMENT_MENU = By.xpath(
            "//span[contains(@class,'oxd-topbar-body-nav-tab-item') and contains(normalize-space(),'User Management')]");
    private static final By USERS_MENU_LINK = By.cssSelector("a.oxd-topbar-body-nav-tab-link");
    private static final By ADD_USER_BUTTON = By.cssSelector(".orangehrm-header-container button.oxd-button--secondary");

    private static final By USERNAME_FILTER_INPUT = By.xpath(
            "//label[normalize-space()='Username']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By USER_ROLE_FILTER_DROPDOWN = By.xpath(
            "//label[normalize-space()='User Role']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By USER_ROLE_FILTER_TEXT = By.xpath(
            "//label[normalize-space()='User Role']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
    private static final By STATUS_FILTER_DROPDOWN = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By STATUS_FILTER_TEXT = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESET_BUTTON = By.cssSelector(".oxd-form-actions button.oxd-button--ghost");

    private static final By TABLE_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card .oxd-table-row");
    private static final By TABLE_CELLS = By.cssSelector(".oxd-table-cell");
    private static final By EDIT_ROW_BUTTON = By.cssSelector("button i.bi-pencil-fill");
    private static final By DELETE_ROW_BUTTON = By.cssSelector("button i.bi-trash");
    private static final By CONFIRM_DELETE_BUTTON = By.cssSelector(".orangehrm-modal-footer button.oxd-button--label-danger");
    private static final By RECORDS_FOUND_HEADER = By.cssSelector(".orangehrm-horizontal-padding span.oxd-text");
    private static final By DELETE_SUCCESS_TOAST = By.xpath(
            "//div[contains(@class,'oxd-toast--success')][contains(.,'Successfully Deleted')]");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    private final OrangeHrmSideMenu sideMenu;

    public OrangeHrmAdminPage(WebDriver driver) {
        super(driver);
        this.sideMenu = new OrangeHrmSideMenu(driver);
    }

    /**
     * Navigates to the Admin module using the shared sidebar menu.
     */
    public void navigateToAdmin() {
        sideMenu.openAdminModule();
        waitUtils.waitForUrlContains("/admin/");
        waitForAdminReady();
    }

    /**
     * Verifies whether the Admin / User Management page is displayed.
     */
    public boolean isAdminPageDisplayed() {
        waitForAdminReady();
        return elementUtils.isDisplayed(MODULE_HEADER, Duration.ofSeconds(10))
                && "Admin".equalsIgnoreCase(elementUtils.getText(MODULE_HEADER))
                && isUrlContains("/admin/");
    }

    /**
     * Verifies whether the User Management breadcrumb level is visible.
     */
    public boolean isUserManagementDisplayed() {
        waitForAdminReady();
        return elementUtils.isDisplayed(LEVEL_HEADER, Duration.ofSeconds(10))
                && "User Management".equalsIgnoreCase(elementUtils.getText(LEVEL_HEADER));
    }

    /**
     * Explicitly opens User Management -> Users from the Admin top navigation bar.
     */
    public void openUserManagementUsers() {
        logger.info("Opening Admin -> User Management -> Users");
        elementUtils.click(USER_MANAGEMENT_MENU);
        elementUtils.click(USERS_MENU_LINK);
        waitForAdminReady();
    }

    /**
     * Clicks the Add button to open the Add User form.
     */
    public void clickAddUser() {
        logger.info("Opening Add User form");
        waitForAdminReady();
        elementUtils.click(ADD_USER_BUTTON);
        waitForAdminReady();
    }

    /**
     * Searches system users by username.
     */
    public void searchByUsername(String username) {
        logger.info("Searching Admin users by username: {}", username);
        waitForAdminReady();
        setUsernameFilter(username);
        clickSearch();
    }

    /**
     * Searches system users by user role (e.g., "Admin" or "ESS").
     */
    public void searchByUserRole(String role) {
        logger.info("Searching Admin users by role: {}", role);
        waitForAdminReady();
        selectRoleFilter(role);
        clickSearch();
    }

    /**
     * Searches system users by account status (e.g., "Enabled" or "Disabled").
     */
    public void searchByStatus(String status) {
        logger.info("Searching Admin users by status: {}", status);
        waitForAdminReady();
        selectStatusFilter(status);
        clickSearch();
    }

    /**
     * Searches system users using any non-null combination of username, role, and status.
     */
    public void searchByCombinedFilters(String username, String role, String status) {
        logger.info("Searching Admin users with combined filters [username={}, role={}, status={}]",
                username, role, status);
        waitForAdminReady();
        if (username != null && !username.isEmpty()) {
            setUsernameFilter(username);
        }
        if (role != null && !role.isEmpty()) {
            selectRoleFilter(role);
        }
        if (status != null && !status.isEmpty()) {
            selectStatusFilter(status);
        }
        clickSearch();
    }

    private void setUsernameFilter(String username) {
        WebElement input = waitUtils.waitForVisibility(USERNAME_FILTER_INPUT);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(username);
    }

    private void selectRoleFilter(String role) {
        By optionLocator = By.xpath("//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + role + "']");
        elementUtils.selectCustomDropdown(USER_ROLE_FILTER_DROPDOWN, optionLocator);
    }

    private void selectStatusFilter(String status) {
        By optionLocator = By.xpath("//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + status + "']");
        elementUtils.selectCustomDropdown(STATUS_FILTER_DROPDOWN, optionLocator);
    }

    private void clickSearch() {
        elementUtils.click(SEARCH_BUTTON);
        waitForAdminReady();
        waitUtils.fluentWait(d -> !d.findElements(TABLE_ROWS).isEmpty()
                || !d.findElements(RECORDS_FOUND_HEADER).isEmpty(), Duration.ofSeconds(10), Duration.ofMillis(250));
        waitForAdminReady();
    }

    /**
     * Clears all search filters by clicking Reset.
     */
    public void clearSearchFilters() {
        logger.info("Clearing Admin user search filters");
        elementUtils.click(RESET_BUTTON);
        waitForAdminReady();
    }

    public String getUsernameFilterValue() {
        String value = elementUtils.getAttribute(USERNAME_FILTER_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    public String getRoleFilterValue() {
        return elementUtils.getText(USER_ROLE_FILTER_TEXT);
    }

    public String getStatusFilterValue() {
        return elementUtils.getText(STATUS_FILTER_TEXT);
    }

    /**
     * Reads all visible rows from the System Users table into structured maps
     * containing {@code username}, {@code userRole}, {@code employeeName}, and {@code status}.
     */
    public List<Map<String, String>> getUserTableResults() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForAdminReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                List<Map<String, String>> results = new ArrayList<>();

                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 5) {
                        Map<String, String> record = new LinkedHashMap<>();
                        record.put("username", cells.get(1).getText().trim());
                        record.put("userRole", cells.get(2).getText().trim());
                        record.put("employeeName", cells.get(3).getText().trim());
                        record.put("status", cells.get(4).getText().trim());
                        results.add(record);
                    }
                }
                return results;
            } catch (StaleElementReferenceException e) {
                logger.debug("Admin user table refreshed during read (attempt {}/3), retrying...", attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return new ArrayList<>();
    }

    /**
     * Verifies whether the table indicates "No Records Found" and has zero rows.
     */
    public boolean isNoRecordsFoundDisplayed() {
        waitForAdminReady();
        boolean noRows = driver.findElements(TABLE_ROWS).isEmpty();
        boolean labelMatches = elementUtils.isDisplayed(RECORDS_FOUND_HEADER, Duration.ofSeconds(5))
                && elementUtils.getText(RECORDS_FOUND_HEADER).toLowerCase().contains("no records found");
        return noRows && labelMatches;
    }

    /**
     * Opens the Edit User page for the user matching {@code username}.
     *
     * @param username exact username to open
     * @return {@code true} if the user row was found and opened
     */
    public boolean openUserRecordByUsername(String username) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForAdminReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 5 && username.equals(cells.get(1).getText().trim())) {
                        logger.info("Opening Edit User page for username: {}", username);
                        List<WebElement> editButtons = row.findElements(EDIT_ROW_BUTTON);
                        if (!editButtons.isEmpty()) {
                            elementUtils.click(editButtons.get(0));
                            waitForAdminReady();
                            return true;
                        }
                    }
                }
                return false;
            } catch (StaleElementReferenceException e) {
                logger.debug("Admin user table refreshed while opening user '{}' (attempt {}/3), retrying...",
                        username, attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return false;
    }

    /**
     * Deletes a test-created user matching {@code username} from the current table results.
     * Refuses to delete the built-in {@code Admin} account as a safety guard.
     *
     * @param username exact test-created username to delete
     * @return {@code true} only if the deletion confirmation message was observed
     */
    public boolean deleteTestUserByUsername(String username) {
        if (username == null || username.trim().isEmpty() || "Admin".equalsIgnoreCase(username.trim())) {
            throw new IllegalArgumentException("Refusing to delete protected or empty username: " + username);
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForAdminReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 5 && username.equals(cells.get(1).getText().trim())) {
                        List<WebElement> deleteButtons = row.findElements(DELETE_ROW_BUTTON);
                        if (!deleteButtons.isEmpty()) {
                            logger.info("Deleting test-created user: {}", username);
                            elementUtils.click(deleteButtons.get(0));
                            elementUtils.click(CONFIRM_DELETE_BUTTON);
                            boolean confirmed = elementUtils.isDisplayed(DELETE_SUCCESS_TOAST, Duration.ofSeconds(10));
                            if (!confirmed) {
                                logger.warn("No deletion confirmation observed for user: {}", username);
                            }
                            waitForAdminReady();
                            return confirmed;
                        }
                    }
                }
                return false;
            } catch (StaleElementReferenceException e) {
                logger.debug("Admin user table refreshed while deleting user '{}' (attempt {}/3), retrying...",
                        username, attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return false;
    }

    private void waitForAdminReady() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
    }
}
