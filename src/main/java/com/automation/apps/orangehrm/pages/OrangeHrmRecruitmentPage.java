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
 * Page Object representing the OrangeHRM Recruitment Candidates List page.
 */
public class OrangeHrmRecruitmentPage extends BasePage {

    private static final By MODULE_HEADER = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
    private static final By FILTER_TITLE = By.cssSelector(".oxd-table-filter-header-title");
    private static final By CANDIDATES_TAB = By.xpath(
            "//nav[@aria-label='Topbar Menu']//a[normalize-space()='Candidates']");
    private static final By ADD_CANDIDATE_BUTTON = By.cssSelector(".orangehrm-header-container button.oxd-button--secondary");

    private static final By VACANCY_DROPDOWN = By.xpath(
            "//label[normalize-space()='Vacancy']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By VACANCY_SELECTED_TEXT = By.xpath(
            "//label[normalize-space()='Vacancy']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
    private static final By STATUS_DROPDOWN = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By STATUS_SELECTED_TEXT = By.xpath(
            "//label[normalize-space()='Status']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
    private static final By CANDIDATE_NAME_INPUT = By.xpath(
            "//label[normalize-space()='Candidate Name']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By KEYWORDS_INPUT = By.xpath(
            "//label[normalize-space()='Keywords']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By FROM_DATE_INPUT = By.cssSelector("input[placeholder='From']");
    private static final By TO_DATE_INPUT = By.cssSelector("input[placeholder='To']");
    private static final By AUTOCOMPLETE_OPTIONS = By.cssSelector(".oxd-autocomplete-dropdown .oxd-autocomplete-option");
    private static final By DROPDOWN_LISTBOX_OPTIONS = By.cssSelector("div[role='listbox'] div[role='option'] span");

    private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
    private static final By RESET_BUTTON = By.cssSelector("button[type='reset']");

    private static final By TABLE_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card .oxd-table-row");
    private static final By TABLE_CELLS = By.cssSelector(".oxd-table-cell");
    private static final By VIEW_ROW_BUTTON = By.cssSelector("button i.bi-eye-fill");
    private static final By DELETE_ROW_BUTTON = By.cssSelector("button i.bi-trash");
    private static final By CONFIRM_DELETE_BUTTON = By.cssSelector(".orangehrm-modal-footer button.oxd-button--label-danger");
    private static final By RECORDS_FOUND_HEADER = By.cssSelector(".orangehrm-paper-container span.oxd-text");
    private static final By DELETE_SUCCESS_TOAST = By.xpath(
            "//div[contains(@class,'oxd-toast--success')][contains(.,'Successfully Deleted')]");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    private final OrangeHrmSideMenu sideMenu;

    public OrangeHrmRecruitmentPage(WebDriver driver) {
        super(driver);
        this.sideMenu = new OrangeHrmSideMenu(driver);
    }

    /**
     * Navigates to the Recruitment module using the shared sidebar menu.
     */
    public void navigateToRecruitment() {
        sideMenu.openRecruitmentModule();
        waitUtils.waitForUrlContains("/recruitment/");
        waitForRecruitmentReady();
    }

    /**
     * Explicitly opens the Candidates list tab from the Recruitment top navigation bar.
     */
    public void openCandidatesList() {
        logger.info("Opening Recruitment Candidates list");
        elementUtils.click(CANDIDATES_TAB);
        waitUtils.waitForUrlContains("/recruitment/viewCandidates");
        waitForRecruitmentReady();
    }

    /**
     * Verifies whether the Recruitment module page is displayed.
     */
    public boolean isRecruitmentPageDisplayed() {
        waitForRecruitmentReady();
        return elementUtils.isDisplayed(MODULE_HEADER, Duration.ofSeconds(10))
                && "Recruitment".equalsIgnoreCase(elementUtils.getText(MODULE_HEADER))
                && isUrlContains("/recruitment/");
    }

    /**
     * Verifies whether the Candidates List filter heading is visible.
     */
    public boolean isCandidatesListDisplayed() {
        waitForRecruitmentReady();
        return elementUtils.isDisplayed(FILTER_TITLE, Duration.ofSeconds(10))
                && "Candidates".equalsIgnoreCase(elementUtils.getText(FILTER_TITLE))
                && isUrlContains("/recruitment/viewCandidates");
    }

    /**
     * Clicks the Add button to open the Add Candidate form.
     */
    public void clickAddCandidate() {
        logger.info("Opening Add Candidate form");
        waitForRecruitmentReady();
        elementUtils.click(ADD_CANDIDATE_BUTTON);
        waitUtils.waitForUrlContains("/recruitment/addCandidate");
        waitForRecruitmentReady();
    }

    /**
     * Searches and selects a candidate from the OXD Candidate Name autocomplete.
     *
     * @param nameHint candidate first or full name hint
     * @return selected suggestion text
     */
    public String selectCandidateNameFilter(String nameHint) {
        logger.info("Selecting Candidate Name filter using hint: {}", nameHint);
        waitForRecruitmentReady();
        WebElement input = waitUtils.waitForVisibility(CANDIDATE_NAME_INPUT);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(nameHint);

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

        String selected = validOption.getText().trim();
        validOption.click();
        return selected;
    }

    /**
     * Enters a Keywords filter value using Ctrl+A + Backspace to cleanly update Vue v-model.
     */
    public void setKeywordsFilter(String keywords) {
        logger.info("Setting Recruitment Keywords filter: {}", keywords);
        waitForRecruitmentReady();
        WebElement input = waitUtils.waitForVisibility(KEYWORDS_INPUT);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(keywords);
        input.sendKeys(Keys.TAB);
    }

    /**
     * Sets the Date of Application From and To filters.
     */
    public void setDateOfApplicationRange(String fromDate, String toDate) {
        logger.info("Setting Date of Application range: {} to {}", fromDate, toDate);
        waitForRecruitmentReady();
        setDateInput(FROM_DATE_INPUT, fromDate);
        setDateInput(TO_DATE_INPUT, toDate);
    }

    private void setDateInput(By locator, String value) {
        WebElement input = waitUtils.waitForVisibility(locator);
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(value);
        input.sendKeys(Keys.TAB);
    }

    /**
     * Selects a specific Vacancy option from the Vacancy dropdown.
     */
    public void selectVacancyFilter(String vacancy) {
        logger.info("Selecting Vacancy filter: {}", vacancy);
        By optionLocator = By.xpath(
                "//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + vacancy + "']");
        elementUtils.selectCustomDropdown(VACANCY_DROPDOWN, optionLocator);
    }

    /**
     * Selects a specific Candidate Status option from the Status dropdown.
     */
    public void selectStatusFilter(String status) {
        logger.info("Selecting Candidate Status filter: {}", status);
        By optionLocator = By.xpath(
                "//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + status + "']");
        elementUtils.selectCustomDropdown(STATUS_DROPDOWN, optionLocator);
    }

    /**
     * Returns all non-placeholder Vacancy option labels available in the Vacancy filter dropdown.
     */
    public List<String> getAvailableVacancyOptions() {
        elementUtils.click(VACANCY_DROPDOWN);
        List<WebElement> options = waitUtils.fluentWait(d -> {
            List<WebElement> list = d.findElements(DROPDOWN_LISTBOX_OPTIONS);
            return list.isEmpty() ? null : list;
        }, Duration.ofSeconds(5), Duration.ofMillis(200));

        List<String> values = new ArrayList<>();
        for (WebElement opt : options) {
            String text = opt.getText().trim();
            if (!text.isEmpty() && !text.contains("-- Select --")) {
                values.add(text);
            }
        }
        // Close dropdown cleanly by clicking the dropdown header again
        elementUtils.click(VACANCY_DROPDOWN);
        return values;
    }

    public String getCandidateNameFilterValue() {
        String val = elementUtils.getAttribute(CANDIDATE_NAME_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getKeywordsFilterValue() {
        String val = elementUtils.getAttribute(KEYWORDS_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getVacancyFilterValue() {
        return elementUtils.getText(VACANCY_SELECTED_TEXT);
    }

    public String getStatusFilterValue() {
        return elementUtils.getText(STATUS_SELECTED_TEXT);
    }

    /**
     * Clicks Search with staleness-aware synchronization so stale rows are not read mid-AJAX reload.
     */
    public void clickSearch() {
        logger.info("Clicking Recruitment Search button");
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
            } catch (Exception ignored) {
                // Proceed to standard loader and result checks
            }
        }

        waitForRecruitmentReady();
        waitUtils.fluentWait(d -> !d.findElements(TABLE_ROWS).isEmpty()
                || !d.findElements(RECORDS_FOUND_HEADER).isEmpty(), Duration.ofSeconds(10), Duration.ofMillis(250));
        waitForRecruitmentReady();
    }

    /**
     * Resets all Recruitment Candidates filters.
     */
    public void clickReset() {
        logger.info("Resetting Recruitment Candidates filters");
        waitForRecruitmentReady();
        elementUtils.click(RESET_BUTTON);
        waitForRecruitmentReady();
    }

    /**
     * Reads all visible rows from the Candidates table into structured maps containing
     * {@code vacancy}, {@code candidate}, {@code hiringManager}, {@code dateOfApplication}, and {@code status}.
     */
    public List<Map<String, String>> getCandidateTableResults() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForRecruitmentReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                List<Map<String, String>> results = new ArrayList<>();

                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 6) {
                        Map<String, String> record = new LinkedHashMap<>();
                        record.put("vacancy", cells.get(1).getText().trim());
                        record.put("candidate", cells.get(2).getText().trim());
                        record.put("hiringManager", cells.get(3).getText().trim());
                        record.put("dateOfApplication", cells.get(4).getText().trim());
                        record.put("status", cells.get(5).getText().trim());
                        results.add(record);
                    }
                }
                return results;
            } catch (StaleElementReferenceException e) {
                logger.debug("Candidates table refreshed during read (attempt {}/3), retrying...", attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return new ArrayList<>();
    }

    /**
     * Verifies whether the Candidates table displays "No Records Found" with zero rows.
     */
    public boolean isNoRecordsFoundDisplayed() {
        waitForRecruitmentReady();
        boolean noRows = driver.findElements(TABLE_ROWS).isEmpty();
        boolean labelMatches = driver.findElements(RECORDS_FOUND_HEADER).stream()
                .anyMatch(el -> el.getText().toLowerCase().contains("no records found"));
        return noRows && labelMatches;
    }

    /**
     * Opens the Candidate Details page for the first row matching {@code candidateNameContains}.
     */
    public boolean openCandidateDetailsByName(String candidateNameContains) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForRecruitmentReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 6
                            && cells.get(2).getText().trim().toLowerCase()
                            .contains(candidateNameContains.toLowerCase())) {
                        List<WebElement> viewButtons = row.findElements(VIEW_ROW_BUTTON);
                        if (!viewButtons.isEmpty()) {
                            logger.info("Opening Candidate Details for: {}", candidateNameContains);
                            elementUtils.click(viewButtons.get(0));
                            waitUtils.waitForUrlContains("/recruitment/addCandidate/");
                            waitForRecruitmentReady();
                            return true;
                        }
                    }
                }
                return false;
            } catch (StaleElementReferenceException e) {
                logger.debug("Candidates table refreshed while opening details (attempt {}/3), retrying...", attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return false;
    }

    /**
     * Deletes a test-created candidate matching {@code expectedCandidateName}.
     * Enforces a safety prefix check so pre-existing demo candidates are never deleted.
     *
     * @return {@code true} only if the deletion confirmation message was observed
     */
    public boolean deleteTestCandidateByName(String expectedCandidateName) {
        if (expectedCandidateName == null || !expectedCandidateName.startsWith("QACand")) {
            throw new IllegalArgumentException(
                    "Refusing to delete non-test candidate record: " + expectedCandidateName);
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waitForRecruitmentReady();
                List<WebElement> rows = driver.findElements(TABLE_ROWS);
                for (WebElement row : rows) {
                    List<WebElement> cells = row.findElements(TABLE_CELLS);
                    if (cells.size() >= 6
                            && cells.get(2).getText().trim().toLowerCase()
                            .contains(expectedCandidateName.toLowerCase())) {
                        List<WebElement> deleteButtons = row.findElements(DELETE_ROW_BUTTON);
                        if (!deleteButtons.isEmpty()) {
                            logger.info("Deleting test-created candidate: {}", expectedCandidateName);
                            elementUtils.click(deleteButtons.get(0));
                            elementUtils.click(CONFIRM_DELETE_BUTTON);
                            boolean confirmed = elementUtils.isDisplayed(DELETE_SUCCESS_TOAST, Duration.ofSeconds(10));
                            if (!confirmed) {
                                logger.warn("No deletion confirmation observed for candidate: {}", expectedCandidateName);
                            }
                            waitForRecruitmentReady();
                            return confirmed;
                        }
                    }
                }
                return false;
            } catch (StaleElementReferenceException e) {
                logger.debug("Candidates table refreshed while deleting candidate (attempt {}/3), retrying...", attempt);
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        return false;
    }

    private void waitForRecruitmentReady() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
    }
}
