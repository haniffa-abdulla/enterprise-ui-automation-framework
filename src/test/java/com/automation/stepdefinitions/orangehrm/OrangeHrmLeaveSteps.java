package com.automation.stepdefinitions.orangehrm;

import com.automation.apps.orangehrm.pages.OrangeHrmLeaveDetailsPage;
import com.automation.apps.orangehrm.pages.OrangeHrmLeavePage;
import com.automation.core.context.TestContext;
import com.automation.core.driver.DriverFactory;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Cucumber step definitions for OrangeHRM Leave List search, filtering,
 * validation, and read-only Leave Request Details verification.
 *
 * <p>Uses PicoContainer constructor injection for scenario-scoped {@link TestContext}.
 * Does not modify, approve, reject, or cancel any pre-existing demo leave requests.
 */
public class OrangeHrmLeaveSteps {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrangeHrmLeaveSteps.class);

    private static final String SAMPLE_EMPLOYEE_KEY = "leave.sample.employee";
    private static final String SAMPLE_DATE_KEY = "leave.sample.date";
    private static final String SAMPLE_LEAVE_TYPE_KEY = "leave.sample.leaveType";
    private static final String SAMPLE_STATUS_KEY = "leave.sample.status";
    private static final String FILTER_STATUS_KEY = "leave.filter.status";

    private final TestContext testContext;

    public OrangeHrmLeaveSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    private OrangeHrmLeavePage leavePage() {
        return new OrangeHrmLeavePage(DriverFactory.getDriver());
    }

    private OrangeHrmLeaveDetailsPage leaveDetailsPage() {
        return new OrangeHrmLeaveDetailsPage(DriverFactory.getDriver());
    }

    /**
     * Dynamically discovers an existing demo leave record from Leave List
     * (first checking default view, then expanding across all statuses and wide date range)
     * and stores its metadata in scenario-scoped {@link TestContext}.
     */
    private Map<String, String> discoverAvailableLeaveRecord() {
        OrangeHrmLeavePage page = leavePage();
        List<Map<String, String>> rows = page.getLeaveTableResults();

        if (rows.isEmpty()) {
            LOGGER.info("No rows in default Leave List view; expanding search across all statuses");
            page.setFromDate("2022-01-01");
            page.setToDate("2028-31-12");
            page.selectAllLeaveStatuses();
            page.clickSearch();
            rows = page.getLeaveTableResults();
        }

        assertFalse("No existing leave records were found in the OrangeHRM Demo Leave List to verify.", rows.isEmpty());
        Map<String, String> sample = rows.get(0);
        testContext.set(SAMPLE_EMPLOYEE_KEY, sample.get("employeeName"));
        testContext.set(SAMPLE_DATE_KEY, sample.get("date"));
        testContext.set(SAMPLE_LEAVE_TYPE_KEY, sample.get("leaveType"));
        testContext.set(SAMPLE_STATUS_KEY, sample.get("status"));
        return sample;
    }

    private String normalizeStatusLabel(String tableStatus) {
        if (tableStatus == null) {
            return "";
        }
        int parenIndex = tableStatus.indexOf('(');
        return (parenIndex > 0 ? tableStatus.substring(0, parenIndex) : tableStatus).trim();
    }

    @When("the user navigates to the OrangeHRM Leave module")
    public void theUserNavigatesToTheOrangeHrmLeaveModule() {
        leavePage().navigateToLeave();
    }

    @Then("the OrangeHRM Leave List page should be displayed")
    public void theOrangeHrmLeaveListPageShouldBeDisplayed() {
        assertTrue("Expected OrangeHRM Leave module page to be displayed", leavePage().isLeavePageDisplayed());
        assertTrue("Expected OrangeHRM Leave List section to be displayed", leavePage().isLeaveListDisplayed());
        assertFalse("Expected default Show Leave with Status filter to have a selected status",
                leavePage().getSelectedLeaveStatuses().isEmpty());
    }

    @When("the user identifies an available leave record and searches by its employee name")
    public void theUserIdentifiesAnAvailableLeaveRecordAndSearchesByItsEmployeeName() {
        Map<String, String> sample = discoverAvailableLeaveRecord();
        String employeeName = sample.get("employeeName");
        String firstToken = employeeName.split("\\s+")[0];

        OrangeHrmLeavePage page = leavePage();
        String selected = page.selectEmployeeNameFilter(firstToken);
        assertFalse("Expected Employee Name autocomplete to select a valid employee", selected.isEmpty());
        page.clickSearch();
    }

    @Then("the Leave List results should match the selected employee")
    public void theLeaveListResultsShouldMatchTheSelectedEmployee() {
        String expectedEmployee = testContext.getRequired(SAMPLE_EMPLOYEE_KEY, String.class);
        String expectedFirstName = expectedEmployee.split("\\s+")[0].toLowerCase();
        List<Map<String, String>> rows = leavePage().getLeaveTableResults();

        assertFalse("Expected at least one leave record for employee: " + expectedEmployee, rows.isEmpty());
        for (Map<String, String> row : rows) {
            assertTrue("Expected employee name '" + row.get("employeeName")
                            + "' to match '" + expectedFirstName + "'",
                    row.get("employeeName").toLowerCase().contains(expectedFirstName));
        }
    }

    @When("the user filters leave records by the discovered leave status and date range")
    public void theUserFiltersLeaveRecordsByTheDiscoveredLeaveStatusAndDateRange() {
        String rawStatus = testContext.getRequired(SAMPLE_STATUS_KEY, String.class);
        String statusLabel = normalizeStatusLabel(rawStatus);
        testContext.set(FILTER_STATUS_KEY, statusLabel);

        OrangeHrmLeavePage page = leavePage();
        page.clickReset();
        page.setFromDate("2022-01-01");
        page.setToDate("2028-31-12");
        page.setOnlyLeaveStatus(statusLabel);
        page.clickSearch();
    }

    @Then("all returned leave records should match the filtered leave status")
    public void allReturnedLeaveRecordsShouldMatchTheFilteredLeaveStatus() {
        String expectedStatus = testContext.getRequired(FILTER_STATUS_KEY, String.class);
        List<Map<String, String>> rows = leavePage().getLeaveTableResults();

        assertFalse("Expected at least one leave record for status: " + expectedStatus, rows.isEmpty());
        for (Map<String, String> row : rows) {
            assertTrue("Expected leave row status '" + row.get("status")
                            + "' to contain '" + expectedStatus + "'",
                    row.get("status").toLowerCase().contains(expectedStatus.toLowerCase()));
        }
    }

    @When("the user combines employee name, status, date range, and sub unit filters where supported")
    public void theUserCombinesEmployeeNameStatusDateRangeAndSubUnitFiltersWhereSupported() {
        String employeeName = testContext.getRequired(SAMPLE_EMPLOYEE_KEY, String.class);
        String statusLabel = testContext.getRequired(FILTER_STATUS_KEY, String.class);
        String firstToken = employeeName.split("\\s+")[0];

        OrangeHrmLeavePage page = leavePage();
        page.setFromDate("2022-01-01");
        page.setToDate("2028-31-12");
        page.setOnlyLeaveStatus(statusLabel);
        page.selectEmployeeNameFilter(firstToken);
        page.clickSearch();

        // Also verify Sub Unit dropdown is interactive and selectable if options exist
        String selectedSubUnit = page.selectFirstAvailableSubUnit();
        if (selectedSubUnit != null) {
            assertEquals("Expected Sub Unit dropdown to reflect selection",
                    selectedSubUnit, page.getSubUnitFilterValue());
        }
    }

    @When("the user resets the Leave List search filters")
    public void theUserResetsTheLeaveListSearchFilters() {
        leavePage().clickReset();
    }

    @Then("the Leave List search filters should return to their default state")
    public void theLeaveListSearchFiltersShouldReturnToTheirDefaultState() {
        OrangeHrmLeavePage page = leavePage();
        assertEquals("Expected Employee Name filter to be cleared after Reset",
                "", page.getEmployeeNameFilterValue());
        assertTrue("Expected Sub Unit filter to return to default '-- Select --'",
                page.getSubUnitFilterValue().contains("Select"));
        assertTrue("Expected default Leave Status filter to include 'Pending Approval'",
                page.getSelectedLeaveStatuses().stream()
                        .anyMatch(s -> s.equalsIgnoreCase("Pending Approval")));
    }

    @When("the user searches Leave List with a date range that has no matching records")
    public void theUserSearchesLeaveListWithADateRangeThatHasNoMatchingRecords() {
        OrangeHrmLeavePage page = leavePage();
        page.setFromDate("2010-01-01");
        page.setToDate("2010-02-01");
        page.selectAllLeaveStatuses();
        page.clickSearch();
    }

    @Then("the Leave List table should display no records found")
    public void theLeaveListTableShouldDisplayNoRecordsFound() {
        assertTrue("Expected 'No Records Found' state in Leave List table",
                leavePage().isNoRecordsFoundDisplayed());
    }

    @When("the user opens the details page for an available leave record")
    public void theUserOpensTheDetailsPageForAnAvailableLeaveRecord() {
        discoverAvailableLeaveRecord();
        assertTrue("Expected to open View Leave Details for an available leave record",
                leavePage().openFirstLeaveRecordDetails());
    }

    @Then("the Leave Request Details page should display the leave record details")
    public void theLeaveRequestDetailsPageShouldDisplayTheLeaveRecordDetails() {
        OrangeHrmLeaveDetailsPage detailsPage = leaveDetailsPage();
        assertTrue("Expected Leave Request Details page to be displayed",
                detailsPage.isLeaveDetailsPageDisplayed());

        String expectedLeaveType = testContext.getRequired(SAMPLE_LEAVE_TYPE_KEY, String.class);
        String expectedStatus = normalizeStatusLabel(testContext.getRequired(SAMPLE_STATUS_KEY, String.class));
        String expectedDate = testContext.getRequired(SAMPLE_DATE_KEY, String.class);

        List<Map<String, String>> detailRows = detailsPage.getLeaveDetailRows();
        assertFalse("Expected at least one detail row on Leave Request Details page", detailRows.isEmpty());

        assertEquals("Leave type mismatch on Leave Request Details page",
                expectedLeaveType, detailsPage.getLeaveType());
        boolean statusMatchesAnyRow = detailRows.stream()
                .anyMatch(r -> r.get("status").toLowerCase().contains(expectedStatus.toLowerCase()));
        assertTrue("Leave status mismatch on Leave Request Details page: expected at least one row to contain '"
                        + expectedStatus + "' but rows were: " + detailRows,
                statusMatchesAnyRow);
        assertFalse("Expected non-empty leave date on Leave Request Details page",
                detailsPage.getPrimaryDate().isEmpty());
        boolean dateAligns = detailRows.stream()
                .anyMatch(r -> expectedDate.contains(r.get("date"))
                        || r.get("date").contains(expectedDate.split("\\s+")[0]));
        assertTrue("Expected at least one detail date to align with list date '" + expectedDate
                        + "' in rows: " + detailRows,
                dateAligns);
        assertNotNull("Comments value should be readable", detailsPage.getComments());
        assertTrue("Expected Comments button to be available on Leave Request Details page",
                detailsPage.isCommentsButtonDisplayed());
    }

    @When("the user returns to the Leave List from Leave Request Details")
    public void theUserReturnsToTheLeaveListFromLeaveRequestDetails() {
        leaveDetailsPage().returnToLeaveList();
    }

    @When("the user enters an invalid Leave List date range where To Date is before From Date")
    public void theUserEntersAnInvalidLeaveListDateRangeWhereToDateIsBeforeFromDate() {
        OrangeHrmLeavePage page = leavePage();
        page.setFromDate("2026-31-12");
        page.setToDate("2026-01-01");
        page.clickSearch();
    }

    @Then("the Leave List filter should reject the invalid date range with a validation error")
    public void theLeaveListFilterShouldRejectTheInvalidDateRangeWithAValidationError() {
        List<String> errors = leavePage().getValidationMessages();
        boolean hasDateRangeError = errors.stream()
                .anyMatch(msg -> msg.toLowerCase().contains("to date should be after from date"));
        assertTrue("Expected 'To date should be after from date' validation error, found: " + errors,
                hasDateRangeError);
    }

    @When("the user clears all Leave List status filters and submits search")
    public void theUserClearsAllLeaveListStatusFiltersAndSubmitsSearch() {
        OrangeHrmLeavePage page = leavePage();
        page.clickReset();
        page.clearAllLeaveStatuses();
        page.clickSearch();
    }

    @Then("the Leave List filter should display a required validation error for leave status")
    public void theLeaveListFilterShouldDisplayARequiredValidationErrorForLeaveStatus() {
        List<String> errors = leavePage().getValidationMessages();
        assertTrue("Expected 'Required' validation error when no leave status is selected, found: " + errors,
                errors.contains("Required"));
    }
}
