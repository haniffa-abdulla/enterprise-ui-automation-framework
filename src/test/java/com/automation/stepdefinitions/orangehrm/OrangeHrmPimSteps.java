package com.automation.stepdefinitions.orangehrm;

import com.automation.apps.orangehrm.pages.OrangeHrmAddEmployeePage;
import com.automation.apps.orangehrm.pages.OrangeHrmEmployeeDetailsPage;
import com.automation.apps.orangehrm.pages.OrangeHrmPimPage;
import com.automation.core.context.TestContext;
import com.automation.core.utils.DataGeneratorUtils;
import com.automation.hooks.OrangeHrmCleanupHooks;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Cucumber step definitions for the OrangeHRM PIM (Personnel Information Management) module.
 *
 * <p>Reuses login steps from {@link OrangeHrmLoginSteps} and shares scenario-scoped data and
 * Page Objects through PicoContainer-injected {@link TestContext}.
 */
public class OrangeHrmPimSteps {

    private static final String PIM_PAGE_KEY = "orangehrm.pimPage";
    private static final String ADD_EMPLOYEE_PAGE_KEY = "orangehrm.addEmployeePage";
    private static final String EMPLOYEE_DETAILS_PAGE_KEY = "orangehrm.employeeDetailsPage";

    private static final String CREATED_FIRST_NAME_KEY = "pim.employee.firstName";
    private static final String CREATED_MIDDLE_NAME_KEY = "pim.employee.middleName";
    private static final String CREATED_LAST_NAME_KEY = "pim.employee.lastName";
    private static final String CREATED_EMPLOYEE_ID_KEY = "pim.employee.id";

    private final TestContext testContext;

    public OrangeHrmPimSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    private OrangeHrmPimPage pimPage() {
        OrangeHrmPimPage page = testContext.get(PIM_PAGE_KEY, OrangeHrmPimPage.class);
        if (page == null) {
            page = new OrangeHrmPimPage(testContext.getDriver());
            testContext.set(PIM_PAGE_KEY, page);
        }
        return page;
    }

    private OrangeHrmAddEmployeePage addEmployeePage() {
        OrangeHrmAddEmployeePage page = testContext.get(ADD_EMPLOYEE_PAGE_KEY, OrangeHrmAddEmployeePage.class);
        if (page == null) {
            page = new OrangeHrmAddEmployeePage(testContext.getDriver());
            testContext.set(ADD_EMPLOYEE_PAGE_KEY, page);
        }
        return page;
    }

    private OrangeHrmEmployeeDetailsPage employeeDetailsPage() {
        OrangeHrmEmployeeDetailsPage page = testContext.get(EMPLOYEE_DETAILS_PAGE_KEY, OrangeHrmEmployeeDetailsPage.class);
        if (page == null) {
            page = new OrangeHrmEmployeeDetailsPage(testContext.getDriver());
            testContext.set(EMPLOYEE_DETAILS_PAGE_KEY, page);
        }
        return page;
    }

    @When("the user navigates to the OrangeHRM PIM module")
    public void theUserNavigatesToTheOrangeHrmPimModule() {
        pimPage().navigateToPim();
        assertTrue("Expected OrangeHRM PIM module page to be displayed", pimPage().isPimPageDisplayed());
    }

    @When("the user opens the Add Employee page")
    public void theUserOpensTheAddEmployeePage() {
        pimPage().openAddEmployee();
        assertTrue("Expected Add Employee page to be displayed", addEmployeePage().isAddEmployeePageDisplayed());
    }

    @When("the user creates a new employee with unique synthetic details")
    public void theUserCreatesANewEmployeeWithUniqueSyntheticDetails() {
        String suffix = DataGeneratorUtils.uniqueTimestamp().substring(11);
        String firstName = "AutoFirst" + suffix;
        String middleName = "Mid";
        String lastName = "AutoLast" + suffix;
        String employeeId = DataGeneratorUtils.uniqueEmployeeId();

        testContext.set(CREATED_FIRST_NAME_KEY, firstName);
        testContext.set(CREATED_MIDDLE_NAME_KEY, middleName);
        testContext.set(CREATED_LAST_NAME_KEY, lastName);
        testContext.set(CREATED_EMPLOYEE_ID_KEY, employeeId);
        testContext.set(OrangeHrmCleanupHooks.CLEANUP_PIM_EMPLOYEE_ID, employeeId);
        testContext.set(OrangeHrmCleanupHooks.CLEANUP_PIM_FIRST_NAME, firstName);

        addEmployeePage().enterFirstName(firstName);
        addEmployeePage().enterMiddleName(middleName);
        addEmployeePage().enterLastName(lastName);
        addEmployeePage().setEmployeeId(employeeId);
        addEmployeePage().clickSave();
    }

    @When("the user submits the Add Employee form without entering required fields")
    public void theUserSubmitsTheAddEmployeeFormWithoutEnteringRequiredFields() {
        addEmployeePage().clickSave();
    }

    @Then("the new employee should be created and shown on the Employee Details page")
    public void theNewEmployeeShouldBeCreatedAndShownOnTheEmployeeDetailsPage() {
        assertTrue("Expected employee creation confirmation or redirect", addEmployeePage().isEmployeeCreationSuccessful());
        assertTrue("Expected Employee Details page to be displayed", employeeDetailsPage().isEmployeeDetailsPageDisplayed());

        String expectedFirstName = testContext.getRequired(CREATED_FIRST_NAME_KEY, String.class);
        String expectedMiddleName = testContext.getRequired(CREATED_MIDDLE_NAME_KEY, String.class);
        String expectedLastName = testContext.getRequired(CREATED_LAST_NAME_KEY, String.class);
        String expectedEmployeeId = testContext.getRequired(CREATED_EMPLOYEE_ID_KEY, String.class);

        assertEquals("Unexpected employee first name", expectedFirstName, employeeDetailsPage().getFirstName());
        assertEquals("Unexpected employee middle name", expectedMiddleName, employeeDetailsPage().getMiddleName());
        assertEquals("Unexpected employee last name", expectedLastName, employeeDetailsPage().getLastName());
        assertEquals("Unexpected employee ID", expectedEmployeeId, employeeDetailsPage().getEmployeeId());
    }

    @Then("the Add Employee page should display {int} required field validation errors")
    public void theAddEmployeePageShouldDisplayRequiredFieldValidationErrors(int expectedCount) {
        List<String> messages = addEmployeePage().getValidationMessages();
        long requiredErrorCount = messages.stream()
                .filter("Required"::equals)
                .count();
        assertEquals("Unexpected count of required field validation errors (all messages: " + messages + ")",
                expectedCount, requiredErrorCount);
    }

    @When("the user navigates back to the PIM Employee List")
    public void theUserNavigatesBackToThePimEmployeeList() {
        employeeDetailsPage().navigateBackToEmployeeList();
        assertTrue("Expected PIM page to be displayed", pimPage().isPimPageDisplayed());
    }

    @When("the user searches for the created employee by Employee ID")
    public void theUserSearchesForTheCreatedEmployeeByEmployeeId() {
        String employeeId = testContext.getRequired(CREATED_EMPLOYEE_ID_KEY, String.class);
        pimPage().searchByEmployeeId(employeeId);
    }

    @Then("the created employee should appear in the PIM search results")
    public void theCreatedEmployeeShouldAppearInThePimSearchResults() {
        String expectedId = testContext.getRequired(CREATED_EMPLOYEE_ID_KEY, String.class);
        String expectedLastName = testContext.getRequired(CREATED_LAST_NAME_KEY, String.class);

        List<Map<String, String>> rows = pimPage().getEmployeeTableResults();
        assertFalse("Expected at least one matching row in PIM Employee List", rows.isEmpty());

        boolean matched = rows.stream().anyMatch(row ->
                expectedId.equals(row.get("id")) && expectedLastName.equals(row.get("lastName")));
        assertTrue("Expected employee ID '" + expectedId + "' with last name '" + expectedLastName
                + "' in search results, found: " + rows, matched);
    }

    @When("the user clears the PIM search filters")
    public void theUserClearsThePimSearchFilters() {
        pimPage().clearSearchFilters();
    }

    @Then("the PIM Employee ID search filter should be empty")
    public void thePimEmployeeIdSearchFilterShouldBeEmpty() {
        assertEquals("Expected Employee ID search filter to be cleared", "", pimPage().getEmployeeIdFilterValue());
    }

    @When("the user opens the created employee record from the search results")
    public void theUserOpensTheCreatedEmployeeRecordFromTheSearchResults() {
        String employeeId = testContext.getRequired(CREATED_EMPLOYEE_ID_KEY, String.class);
        assertTrue("Could not find and open employee record for ID: " + employeeId,
                pimPage().openEmployeeRecordById(employeeId));
        assertTrue("Expected Employee Details page to be displayed", employeeDetailsPage().isEmployeeDetailsPageDisplayed());
    }

    @When("the user updates the employee middle name and saves personal details")
    public void theUserUpdatesTheEmployeeMiddleNameAndSavesPersonalDetails() {
        String updatedMiddleName = "Upd" + DataGeneratorUtils.uniqueTimestamp().substring(13);
        testContext.set(CREATED_MIDDLE_NAME_KEY, updatedMiddleName);

        employeeDetailsPage().updatePersonalNameDetails(null, updatedMiddleName, null);
        assertTrue("Expected success toast after saving personal details",
                employeeDetailsPage().isSaveConfirmationDisplayed());
    }

    @Then("the updated employee personal details should be persisted")
    public void theUpdatedEmployeePersonalDetailsShouldBePersisted() {
        employeeDetailsPage().refreshPage();
        assertTrue("Expected Employee Details page to reload cleanly", employeeDetailsPage().isEmployeeDetailsPageDisplayed());

        String expectedMiddleName = testContext.getRequired(CREATED_MIDDLE_NAME_KEY, String.class);
        assertEquals("Updated middle name did not persist after refresh",
                expectedMiddleName, employeeDetailsPage().getMiddleName());
    }
}
