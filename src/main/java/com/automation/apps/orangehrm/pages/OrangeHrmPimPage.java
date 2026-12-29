package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Page Object representing the OrangeHRM PIM Employee List page.
 */
public class OrangeHrmPimPage extends BasePage {

    private static final By MODULE_HEADER = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
    private static final By ADD_EMPLOYEE_TAB = By.linkText("Add Employee");
    private static final By EMPLOYEE_LIST_TAB = By.linkText("Employee List");
    private static final By EMPLOYEE_NAME_INPUT = By.cssSelector(".oxd-autocomplete-text-input input");
    private static final By EMPLOYEE_ID_INPUT = By.xpath(
            "//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESET_BUTTON = By.cssSelector("button[type='reset']");
    private static final By TABLE_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card .oxd-table-row");
    private static final By TABLE_CELLS = By.cssSelector(".oxd-table-cell");
    private static final By EDIT_ROW_BUTTON = By.cssSelector("button i.bi-pencil-fill");
    private static final By DELETE_ROW_BUTTON = By.cssSelector("button i.bi-trash");
    private static final By CONFIRM_DELETE_BUTTON = By.cssSelector(".orangehrm-modal-footer button.oxd-button--label-danger");
    private static final By RECORDS_FOUND_HEADER = By.cssSelector(".orangehrm-paper-container span.oxd-text");
    private static final By DELETE_SUCCESS_TOAST = By.xpath(
            "//div[contains(@class,'oxd-toast--success')][contains(.,'Successfully Deleted')]");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    private final OrangeHrmSideMenu sideMenu;

    public OrangeHrmPimPage(WebDriver driver) {
        super(driver);
        this.sideMenu = new OrangeHrmSideMenu(driver);
    }

    /**
     * Navigates to the PIM module using the shared left sidebar menu.
     */
    public void navigateToPim() {
        sideMenu.openPimModule();
        waitUtils.waitForUrlContains("/pim/");
        waitForPimReady();
    }

    /**
     * Verifies whether the PIM module page is currently displayed.
     */
    public boolean isPimPageDisplayed() {
        waitForPimReady();
        return elementUtils.isDisplayed(MODULE_HEADER, Duration.ofSeconds(10))
                && "PIM".equalsIgnoreCase(elementUtils.getText(MODULE_HEADER))
                && isUrlContains("/pim/");
    }

    /**
     * Opens the Add Employee tab within the PIM module.
     */
    public void openAddEmployee() {
        logger.info("Opening PIM Add Employee page");
        waitForPimReady();
        elementUtils.click(ADD_EMPLOYEE_TAB);
        waitUtils.waitForUrlContains("/pim/addEmployee");
        waitForPimReady();
    }

    /**
     * Opens the Employee List tab within the PIM module.
     */
    public void openEmployeeList() {
        logger.info("Opening PIM Employee List page");
        elementUtils.click(EMPLOYEE_LIST_TAB);
        waitForPimReady();
    }

    /**
     * Searches employees by Employee ID and waits until the table reflects that search.
     *
     * @throws TimeoutException if the table does not show matching rows or "No Records Found" in time
     */
    public void searchByEmployeeId(String employeeId) {
        logger.info("Searching PIM Employee List by Employee ID: {}", employeeId);
        waitForPimReady();
        elementUtils.type(EMPLOYEE_ID_INPUT, employeeId);
        clickSearchAndWaitForRefresh();
        waitForEmployeeIdResults(employeeId);
    }

    /**
     * Searches employees by Employee Name text and waits for table results to finish loading.
     */
    public void searchByEmployeeName(String employeeName) {
        logger.info("Searching PIM Employee List by Employee Name: {}", employeeName);
        waitForPimReady();
        elementUtils.type(EMPLOYEE_NAME_INPUT, employeeName);
        clickSearchAndWaitForRefresh();
    }

    /**
     * Clears all active search filters by clicking the Reset button.
     */
    public void clearSearchFilters() {
        logger.info("Clearing PIM search filters");
        elementUtils.click(RESET_BUTTON);
        waitForPimReady();
    }

    /**
     * Returns the current value inside the Employee ID filter input.
     */
    public String getEmployeeIdFilterValue() {
        String value = elementUtils.getAttribute(EMPLOYEE_ID_INPUT, "value");
        return value != null ? value.trim() : "";
    }

    /**
     * Reads all visible rows from the Employee List table into structured maps
     * containing {@code id}, {@code firstAndMiddleName}, and {@code lastName}.
     */
    public List<Map<String, String>> getEmployeeTableResults() {
        waitForPimReady();
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        List<Map<String, String>> results = new ArrayList<>();

        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(TABLE_CELLS);
            if (cells.size() >= 4) {
                Map<String, String> record = new LinkedHashMap<>();
                record.put("id", cells.get(1).getText().trim());
                record.put("firstAndMiddleName", cells.get(2).getText().trim());
                record.put("lastName", cells.get(3).getText().trim());
                results.add(record);
            }
        }
        return results;
    }

    /**
     * Opens the employee record matching the supplied Employee ID from the current search results.
     *
     * @param employeeId target employee ID
     * @return {@code true} if the matching employee record was found and opened
     */
    public boolean openEmployeeRecordById(String employeeId) {
        waitForPimReady();
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(TABLE_CELLS);
            if (cells.size() >= 4 && employeeId.equals(cells.get(1).getText().trim())) {
                logger.info("Opening employee record for ID: {}", employeeId);
                List<WebElement> editIcons = row.findElements(EDIT_ROW_BUTTON);
                if (!editIcons.isEmpty()) {
                    elementUtils.click(editIcons.get(0));
                } else {
                    elementUtils.click(row);
                }
                waitForPimReady();
                return true;
            }
        }
        return false;
    }

    /**
     * Deletes a test-created employee matching {@code employeeId} from the current PIM table results.
     * Enforces a strict {@code AutoFirst} first-name prefix guard so pre-existing demo employees are never deleted.
     *
     * @param employeeId        synthetic employee ID to delete
     * @param expectedFirstName expected first name (must start with {@code AutoFirst})
     * @return {@code true} only if the deletion confirmation message was observed
     */
    public boolean deleteTestEmployeeById(String employeeId, String expectedFirstName) {
        if (employeeId == null || employeeId.trim().isEmpty()
                || expectedFirstName == null || !expectedFirstName.startsWith("AutoFirst")) {
            throw new IllegalArgumentException(
                    "Refusing to delete non-test PIM employee record: id=" + employeeId + ", name=" + expectedFirstName);
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForPimReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 4
                            && employeeId.equals(cells.get(1).getText().trim())
                            && cells.get(2).getText().trim().startsWith("AutoFirst")) {
                        List<WebElement> deleteButtons = row.findElements(DELETE_ROW_BUTTON);
                        if (!deleteButtons.isEmpty()) {
                            logger.info("Deleting test-created PIM employee id={} ({})", employeeId, expectedFirstName);
                            elementUtils.click(deleteButtons.get(0));
                            elementUtils.click(CONFIRM_DELETE_BUTTON);
                            boolean confirmed = elementUtils.isDisplayed(DELETE_SUCCESS_TOAST, Duration.ofSeconds(10));
                            if (!confirmed) {
                                logger.warn("No deletion confirmation observed for PIM employee id={}", employeeId);
                            }
                            waitForPimReady();
                            return confirmed;
                        }
                    }
                }
                logger.warn("PIM employee id={} not found in the current table results", employeeId);
                return false;
            } catch (StaleElementReferenceException e) {
                logger.debug("PIM table refreshed while deleting employee (attempt {}/3), retrying...", attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return false;
    }

    /**
     * Clicks Search and waits for the previously rendered rows to be replaced.
     */
    private void clickSearchAndWaitForRefresh() {
        List<WebElement> previousRows = driver.findElements(TABLE_ROWS);
        WebElement firstPreviousRow = previousRows.isEmpty() ? null : previousRows.get(0);

        elementUtils.click(SEARCH_BUTTON);

        if (firstPreviousRow != null) {
            try {
                waitUtils.fluentWait(d -> {
                    try {
                        firstPreviousRow.isDisplayed();
                        return false;
                    } catch (StaleElementReferenceException e) {
                        return true;
                    }
                }, Duration.ofSeconds(5), Duration.ofMillis(150));
            } catch (TimeoutException e) {
                logger.debug("Previous PIM rows were not replaced within 5s; continuing with loader checks");
            }
        }
        waitForPimReady();
    }

    /**
     * Waits until every visible row matches the searched Employee ID, or "No Records Found" is shown.
     */
    private void waitForEmployeeIdResults(String employeeId) {
        try {
            waitUtils.fluentWait(d -> {
                List<WebElement> rows = d.findElements(TABLE_ROWS);
                if (rows.isEmpty()) {
                    return d.findElements(RECORDS_FOUND_HEADER).stream()
                            .anyMatch(el -> el.getText().toLowerCase().contains("no records found"));
                }
                return rows.stream().allMatch(row -> {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    return cells.size() >= 4 && cells.get(1).getText().trim().contains(employeeId);
                });
            }, Duration.ofSeconds(10), Duration.ofMillis(250));
        } catch (TimeoutException e) {
            throw new TimeoutException("PIM search results did not refresh for Employee ID: " + employeeId, e);
        }
    }

    private void waitForPimReady() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
    }
}
