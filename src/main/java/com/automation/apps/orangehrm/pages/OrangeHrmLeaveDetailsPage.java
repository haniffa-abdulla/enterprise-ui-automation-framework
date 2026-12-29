package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Page Object representing the OrangeHRM Leave Request Details page
 * ({@code /leave/viewLeaveRequest/<id>}).
 */
public class OrangeHrmLeaveDetailsPage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("h6.orangehrm-main-title");
    private static final By EMPLOYEE_NAME_TEXT = By.cssSelector(".orangehrm-card-container .oxd-text--p, .oxd-table-filter-header-title p");
    private static final By TABLE_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card .oxd-table-row");
    private static final By TABLE_CELLS = By.cssSelector(".oxd-table-cell");
    private static final By COMMENTS_BUTTON = By.xpath("//button[contains(normalize-space(),'Comments')]");
    private static final By BACK_BUTTON = By.xpath("//button[normalize-space()='Back']");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    public OrangeHrmLeaveDetailsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Verifies whether the Leave Request Details page is displayed.
     */
    public boolean isLeaveDetailsPageDisplayed() {
        waitForDetailsReady();
        return isUrlContains("/leave/viewLeaveRequest/")
                && elementUtils.isDisplayed(PAGE_HEADING, Duration.ofSeconds(10))
                && elementUtils.getText(PAGE_HEADING).toLowerCase().contains("leave request details");
    }

    /**
     * Reads the employee name displayed in the Leave Request Details summary header, if present.
     */
    public String getEmployeeName() {
        waitForDetailsReady();
        for (WebElement el : driver.findElements(EMPLOYEE_NAME_TEXT)) {
            String text = el.getText().trim();
            if (!text.isEmpty() && !text.equalsIgnoreCase("Leave Request Details")) {
                return text;
            }
        }
        return "";
    }

    /**
     * Reads all leave-day rows in the Leave Request Details table into structured maps
     * containing {@code date}, {@code leaveType}, {@code leaveBalance}, {@code durationHours},
     * {@code status}, and {@code comments}.
     */
    public List<Map<String, String>> getLeaveDetailRows() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForDetailsReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                List<Map<String, String>> details = new ArrayList<>();
                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 6) {
                        Map<String, String> entry = new LinkedHashMap<>();
                        entry.put("date", cells.get(0).getText().trim());
                        entry.put("leaveType", cells.get(1).getText().trim());
                        entry.put("leaveBalance", cells.get(2).getText().trim());
                        entry.put("durationHours", cells.get(3).getText().trim());
                        entry.put("status", cells.get(4).getText().trim());
                        entry.put("comments", cells.get(5).getText().trim());
                        details.add(entry);
                    }
                }
                return details;
            } catch (StaleElementReferenceException e) {
                logger.debug("Leave Details table refreshed during read (attempt {}/3), retrying...", attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return new ArrayList<>();
    }

    public String getPrimaryDate() {
        List<Map<String, String>> rows = getLeaveDetailRows();
        return rows.isEmpty() ? "" : rows.get(0).get("date");
    }

    public String getLeaveType() {
        List<Map<String, String>> rows = getLeaveDetailRows();
        return rows.isEmpty() ? "" : rows.get(0).get("leaveType");
    }

    public String getLeaveStatus() {
        List<Map<String, String>> rows = getLeaveDetailRows();
        return rows.isEmpty() ? "" : rows.get(0).get("status");
    }

    public String getComments() {
        List<Map<String, String>> rows = getLeaveDetailRows();
        return rows.isEmpty() ? "" : rows.get(0).get("comments");
    }

    /**
     * Checks whether the Comments action button is visible on the Leave Request Details page.
     */
    public boolean isCommentsButtonDisplayed() {
        return elementUtils.isDisplayed(COMMENTS_BUTTON, Duration.ofSeconds(5));
    }

    /**
     * Clicks the Back button to return to the Leave List page.
     */
    public void returnToLeaveList() {
        logger.info("Returning from Leave Request Details to Leave List");
        elementUtils.click(BACK_BUTTON);
        waitUtils.waitForUrlContains("/leave/viewLeaveList");
        waitForDetailsReady();
    }

    private void waitForDetailsReady() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
    }
}
