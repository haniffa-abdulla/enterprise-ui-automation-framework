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
 * Page Object representing the OrangeHRM Leave List module page.
 */
public class OrangeHrmLeavePage extends BasePage {

    private static final By MODULE_HEADER = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
    private static final By FILTER_TITLE = By.cssSelector(".oxd-table-filter-header-title");
    private static final By LEAVE_LIST_TAB = By.xpath(
            "//nav[@aria-label='Topbar Menu']//a[normalize-space()='Leave List']");

    private static final By FROM_DATE_INPUT = By.xpath(
            "//label[normalize-space()='From Date']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By TO_DATE_INPUT = By.xpath(
            "//label[normalize-space()='To Date']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By STATUS_MULTISELECT_DROPDOWN = By.xpath(
            "//label[contains(normalize-space(),'Show Leave with Status')]/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By STATUS_CHIPS = By.cssSelector(".oxd-multiselect-chips-area .oxd-chip");
    private static final By STATUS_CHIP_CLOSE_ICONS = By.cssSelector(".oxd-multiselect-chips-area .oxd-chip i.bi-x");
    private static final By EMPLOYEE_NAME_INPUT = By.xpath(
            "//label[normalize-space()='Employee Name']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By AUTOCOMPLETE_OPTIONS = By.cssSelector(".oxd-autocomplete-dropdown .oxd-autocomplete-option");
    private static final By SUB_UNIT_DROPDOWN = By.xpath(
            "//label[normalize-space()='Sub Unit']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By SUB_UNIT_SELECTED_TEXT = By.xpath(
            "//label[normalize-space()='Sub Unit']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
    private static final By DROPDOWN_LISTBOX_OPTIONS = By.cssSelector("div[role='listbox'] div[role='option'] span");

    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESET_BUTTON = By.cssSelector("button[type='reset']");

    private static final By TABLE_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card .oxd-table-row");
    private static final By TABLE_CELLS = By.cssSelector(".oxd-table-cell");
    private static final By RECORDS_FOUND_HEADER = By.cssSelector(".orangehrm-paper-container span.oxd-text");
    private static final By VALIDATION_ERRORS = By.cssSelector(".oxd-input-field-error-message");
    private static final By KEBAB_BUTTON = By.cssSelector("button i.bi-three-dots-vertical");
    private static final By VIEW_LEAVE_DETAILS_ITEM = By.xpath(
            "//ul[contains(@class,'oxd-dropdown-menu')]//li[contains(normalize-space(),'View Leave Details')]");

    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    private final OrangeHrmSideMenu sideMenu;

    public OrangeHrmLeavePage(WebDriver driver) {
        super(driver);
        this.sideMenu = new OrangeHrmSideMenu(driver);
    }

    /**
     * Navigates to the Leave module via the shared sidebar menu.
     */
    public void navigateToLeave() {
        sideMenu.openLeaveModule();
        waitUtils.waitForUrlContains("/leave/");
        waitForLeaveReady();
    }

    /**
     * Explicitly opens the Leave List tab from the Leave top navigation bar.
     */
    public void openLeaveList() {
        logger.info("Opening Leave List tab");
        elementUtils.click(LEAVE_LIST_TAB);
        waitUtils.waitForUrlContains("/leave/viewLeaveList");
        waitForLeaveReady();
    }

    /**
     * Verifies whether the Leave module and Leave List filter panel are visible.
     */
    public boolean isLeavePageDisplayed() {
        waitForLeaveReady();
        return elementUtils.isDisplayed(MODULE_HEADER, Duration.ofSeconds(10))
                && "Leave".equalsIgnoreCase(elementUtils.getText(MODULE_HEADER))
                && isUrlContains("/leave/");
    }

    /**
     * Verifies whether the Leave List filter heading is visible.
     */
    public boolean isLeaveListDisplayed() {
        waitForLeaveReady();
        return elementUtils.isDisplayed(FILTER_TITLE, Duration.ofSeconds(10))
                && "Leave List".equalsIgnoreCase(elementUtils.getText(FILTER_TITLE))
                && isUrlContains("/leave/viewLeaveList");
    }

    /**
     * Sets the From Date filter using Ctrl+A + Backspace to cleanly update Vue v-model.
     */
    public void setFromDate(String dateValue) {
        logger.info("Setting Leave From Date filter: {}", dateValue);
        setDateInput(FROM_DATE_INPUT, dateValue);
    }

    /**
     * Sets the To Date filter using Ctrl+A + Backspace to cleanly update Vue v-model.
     */
    public void setToDate(String dateValue) {
        logger.info("Setting Leave To Date filter: {}", dateValue);
        setDateInput(TO_DATE_INPUT, dateValue);
    }

    private void setDateInput(By locator, String value) {
        WebElement input = waitUtils.waitForVisibility(locator);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            input.sendKeys(value);
        }
        input.sendKeys(Keys.TAB);
    }

    public String getFromDateValue() {
        String val = elementUtils.getAttribute(FROM_DATE_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getToDateValue() {
        String val = elementUtils.getAttribute(TO_DATE_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    /**
     * Returns the list of currently selected Leave Status chip labels.
     */
    public List<String> getSelectedLeaveStatuses() {
        List<String> statuses = new ArrayList<>();
        for (WebElement chip : driver.findElements(STATUS_CHIPS)) {
            String text = chip.getText().trim();
            if (!text.isEmpty()) {
                statuses.add(text);
            }
        }
        return statuses;
    }

    /**
     * Clears all selected status chips from the Show Leave with Status multiselect.
     */
    public void clearAllLeaveStatuses() {
        logger.info("Clearing all selected Leave Status chips");
        while (!driver.findElements(STATUS_CHIP_CLOSE_ICONS).isEmpty()) {
            driver.findElements(STATUS_CHIP_CLOSE_ICONS).get(0).click();
        }
    }

    /**
     * Adds a leave status option (e.g. "Pending Approval", "Scheduled", "Taken",
     * "Rejected", "Cancelled") to the Show Leave with Status multiselect if not already selected.
     */
    public void addLeaveStatus(String status) {
        if (getSelectedLeaveStatuses().stream().anyMatch(s -> s.equalsIgnoreCase(status))) {
            return;
        }
        logger.info("Adding Leave Status filter: {}", status);
        By optionLocator = By.xpath(
                "//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + status + "']");
        elementUtils.selectCustomDropdown(STATUS_MULTISELECT_DROPDOWN, optionLocator);
    }

    /**
     * Replaces all selected leave statuses with the single requested status.
     */
    public void setOnlyLeaveStatus(String status) {
        clearAllLeaveStatuses();
        addLeaveStatus(status);
    }

    /**
     * Selects all standard OrangeHRM leave statuses so available demo records can be discovered.
     */
    public void selectAllLeaveStatuses() {
        for (String status : new String[]{"Pending Approval", "Scheduled", "Taken", "Rejected", "Cancelled"}) {
            addLeaveStatus(status);
        }
    }

    /**
     * Searches and selects an employee using OrangeHRM's asynchronous Employee Name autocomplete.
     *
     * @param employeeHint first name or partial name hint
     * @return the full selected suggestion text
     */
    public String selectEmployeeNameFilter(String employeeHint) {
        logger.info("Selecting Employee Name filter using hint: {}", employeeHint);
        WebElement input = waitUtils.waitForVisibility(EMPLOYEE_NAME_INPUT);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(employeeHint);

        WebElement validOption = waitUtils.fluentWait(d -> {
            List<WebElement> options = d.findElements(AUTOCOMPLETE_OPTIONS);
            for (WebElement option : options) {
                String text = option.getText().trim();
                if (!text.isEmpty()
                        && !text.toLowerCase().contains("searching")
                        && !text.toLowerCase().contains("no records found")) {
                    return option;
                }
            }
            return null;
        }, Duration.ofSeconds(10), Duration.ofMillis(250));

        String selectedName = validOption.getText().trim();
        validOption.click();
        return selectedName;
    }

    public String getEmployeeNameFilterValue() {
        String val = elementUtils.getAttribute(EMPLOYEE_NAME_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    /**
     * Selects the first available Sub Unit option from the Sub Unit dropdown, if any exist.
     *
     * @return selected sub-unit name, or {@code null} if none available
     */
    public String selectFirstAvailableSubUnit() {
        elementUtils.click(SUB_UNIT_DROPDOWN);
        List<WebElement> options = waitUtils.fluentWait(d -> {
            List<WebElement> list = d.findElements(DROPDOWN_LISTBOX_OPTIONS);
            return list.isEmpty() ? null : list;
        }, Duration.ofSeconds(5), Duration.ofMillis(200));

        for (WebElement opt : options) {
            String text = opt.getText().trim();
            if (!text.isEmpty() && !text.contains("-- Select --")) {
                logger.info("Selecting Sub Unit filter: {}", text);
                opt.click();
                return text;
            }
        }
        return null;
    }

    public String getSubUnitFilterValue() {
        return elementUtils.getText(SUB_UNIT_SELECTED_TEXT);
    }

    /**
     * Clicks Search and waits for table results to refresh or validation messages to appear.
     */
    public void clickSearch() {
        logger.info("Clicking Leave List Search button");
        List<WebElement> previousRows = driver.findElements(TABLE_ROWS);
        WebElement firstPreviousRow = previousRows.isEmpty() ? null : previousRows.get(0);

        elementUtils.click(SEARCH_BUTTON);

        if (firstPreviousRow != null) {
            try {
                waitUtils.fluentWait(d -> {
                    if (!d.findElements(VALIDATION_ERRORS).isEmpty()) {
                        return true;
                    }
                    try {
                        firstPreviousRow.isDisplayed();
                        return false;
                    } catch (StaleElementReferenceException e) {
                        return true;
                    }
                }, Duration.ofSeconds(5), Duration.ofMillis(150));
            } catch (Exception ignored) {
                // Proceed to standard loader and result checks
            }
        }

        waitForLeaveReady();
        waitUtils.fluentWait(d -> !d.findElements(TABLE_ROWS).isEmpty()
                || !d.findElements(RECORDS_FOUND_HEADER).isEmpty()
                || !d.findElements(VALIDATION_ERRORS).isEmpty(), Duration.ofSeconds(10), Duration.ofMillis(250));
        waitForLeaveReady();
    }

    /**
     * Clicks Reset and waits for Leave List filters and table to reset.
     */
    public void clickReset() {
        logger.info("Resetting Leave List search filters");
        elementUtils.click(RESET_BUTTON);
        waitForLeaveReady();
    }

    /**
     * Reads all visible rows from the Leave List table into structured maps containing
     * {@code date}, {@code employeeName}, {@code leaveType}, {@code leaveBalance},
     * {@code numberOfDays}, {@code status}, and {@code comments}.
     */
    public List<Map<String, String>> getLeaveTableResults() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForLeaveReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                List<Map<String, String>> results = new ArrayList<>();

                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 8) {
                        Map<String, String> record = new LinkedHashMap<>();
                        record.put("date", cells.get(1).getText().trim());
                        record.put("employeeName", cells.get(2).getText().trim());
                        record.put("leaveType", cells.get(3).getText().trim());
                        record.put("leaveBalance", cells.get(4).getText().trim());
                        record.put("numberOfDays", cells.get(5).getText().trim());
                        record.put("status", cells.get(6).getText().trim());
                        record.put("comments", cells.get(7).getText().trim());
                        results.add(record);
                    }
                }
                return results;
            } catch (StaleElementReferenceException e) {
                logger.debug("Leave table refreshed during read (attempt {}/3), retrying...", attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return new ArrayList<>();
    }

    /**
     * Verifies whether the Leave List table displays "No Records Found" with zero rows.
     */
    public boolean isNoRecordsFoundDisplayed() {
        waitForLeaveReady();
        boolean noRows = driver.findElements(TABLE_ROWS).isEmpty();
        boolean labelMatches = driver.findElements(RECORDS_FOUND_HEADER).stream()
                .anyMatch(el -> el.getText().toLowerCase().contains("no records found"));
        return noRows && labelMatches;
    }

    /**
     * Returns all visible validation error messages on the Leave List filter form.
     */
    public List<String> getValidationMessages() {
        List<String> messages = new ArrayList<>();
        for (WebElement el : driver.findElements(VALIDATION_ERRORS)) {
            String text = el.getText().trim();
            if (!text.isEmpty()) {
                messages.add(text);
            }
        }
        return messages;
    }

    /**
     * Opens Leave Request Details for the first visible leave record using the row's
     * three-dot action menu ("View Leave Details").
     *
     * @return {@code true} if the leave details page was opened
     */
    public boolean openFirstLeaveRecordDetails() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForLeaveReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                if (rows.isEmpty()) {
                    return false;
                }
                List<WebElement> kebabIcons = rows.get(0).findElements(KEBAB_BUTTON);
                if (kebabIcons.isEmpty()) {
                    return false;
                }
                logger.info("Opening View Leave Details for the first Leave List record");
                elementUtils.click(kebabIcons.get(0));
                elementUtils.click(VIEW_LEAVE_DETAILS_ITEM);
                waitUtils.waitForUrlContains("/leave/viewLeaveRequest/");
                waitForLeaveReady();
                return true;
            } catch (StaleElementReferenceException e) {
                logger.debug("Leave table refreshed while opening details (attempt {}/3), retrying...", attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return false;
    }

    private void waitForLeaveReady() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
    }
}
