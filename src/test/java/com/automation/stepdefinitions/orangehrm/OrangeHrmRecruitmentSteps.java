package com.automation.stepdefinitions.orangehrm;

import com.automation.apps.orangehrm.pages.OrangeHrmAddCandidatePage;
import com.automation.apps.orangehrm.pages.OrangeHrmCandidateDetailsPage;
import com.automation.apps.orangehrm.pages.OrangeHrmRecruitmentPage;
import com.automation.core.context.TestContext;
import com.automation.core.driver.DriverFactory;
import com.automation.core.utils.DataGeneratorUtils;
import com.automation.hooks.OrangeHrmCleanupHooks;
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
 * Cucumber step definitions for OrangeHRM Recruitment Candidates management.
 *
 * <p>Uses PicoContainer constructor injection for scenario-scoped {@link TestContext}.
 * Only modifies or deletes candidates created within the current scenario (prefixed with
 * {@code QACand}); never modifies or deletes pre-existing demo candidates.
 */
public class OrangeHrmRecruitmentSteps {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrangeHrmRecruitmentSteps.class);

    private static final String FIRST_NAME_KEY = "recruitment.candidate.firstName";
    private static final String MIDDLE_NAME_KEY = "recruitment.candidate.middleName";
    private static final String LAST_NAME_KEY = "recruitment.candidate.lastName";
    private static final String FULL_NAME_KEY = "recruitment.candidate.fullName";
    private static final String EMAIL_KEY = "recruitment.candidate.email";
    private static final String CONTACT_KEY = "recruitment.candidate.contact";
    private static final String VACANCY_KEY = "recruitment.candidate.vacancy";
    private static final String KEYWORDS_KEY = "recruitment.candidate.keywords";
    private static final String NOTES_KEY = "recruitment.candidate.notes";
    private static final String UPDATED_CONTACT_KEY = "recruitment.candidate.updatedContact";
    private static final String UPDATED_NOTES_KEY = "recruitment.candidate.updatedNotes";

    private final TestContext testContext;

    public OrangeHrmRecruitmentSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    private OrangeHrmRecruitmentPage recruitmentPage() {
        return new OrangeHrmRecruitmentPage(DriverFactory.getDriver());
    }

    private OrangeHrmAddCandidatePage addCandidatePage() {
        return new OrangeHrmAddCandidatePage(DriverFactory.getDriver());
    }

    private OrangeHrmCandidateDetailsPage candidateDetailsPage() {
        return new OrangeHrmCandidateDetailsPage(DriverFactory.getDriver());
    }

    @When("the user navigates to the OrangeHRM Recruitment module")
    public void theUserNavigatesToTheOrangeHrmRecruitmentModule() {
        recruitmentPage().navigateToRecruitment();
    }

    @Then("the OrangeHRM Recruitment Candidates page should be displayed")
    public void theOrangeHrmRecruitmentCandidatesPageShouldBeDisplayed() {
        assertTrue("Expected OrangeHRM Recruitment module page to be displayed",
                recruitmentPage().isRecruitmentPageDisplayed());
        assertTrue("Expected OrangeHRM Candidates list section to be displayed",
                recruitmentPage().isCandidatesListDisplayed());
    }

    @When("the user opens the Add Candidate page")
    public void theUserOpensTheAddCandidatePage() {
        recruitmentPage().clickAddCandidate();
        assertTrue("Expected Add Candidate page to be displayed",
                addCandidatePage().isAddCandidatePageDisplayed());
    }

    @When("the user creates a new candidate with unique synthetic details")
    public void theUserCreatesANewCandidateWithUniqueSyntheticDetails() {
        String uniqueToken = DataGeneratorUtils.uniqueEmployeeId().substring(0, 6);
        String firstName = "QACand" + uniqueToken;
        String middleName = "Auto";
        String lastName = "Recruit" + DataGeneratorUtils.uniqueEmployeeId().substring(0, 4);
        String email = DataGeneratorUtils.uniqueEmail("qacand");
        String contact = "555" + DataGeneratorUtils.uniqueEmployeeId().substring(0, 7);
        String keywords = "qaauto_" + uniqueToken;
        String notes = "Synthetic automation candidate " + uniqueToken;

        OrangeHrmAddCandidatePage page = addCandidatePage();
        page.enterFirstName(firstName);
        page.enterMiddleName(middleName);
        page.enterLastName(lastName);
        String selectedVacancy = page.selectFirstAvailableVacancy();
        assertNotNull("Expected at least one available vacancy on Add Candidate page", selectedVacancy);
        page.enterEmail(email);
        page.enterContactNumber(contact);
        page.enterKeywords(keywords);
        page.enterNotes(notes);
        page.clickSave();

        assertTrue("Expected candidate creation to succeed", page.isCandidateCreationSuccessful());

        testContext.set(FIRST_NAME_KEY, firstName);
        testContext.set(MIDDLE_NAME_KEY, middleName);
        testContext.set(LAST_NAME_KEY, lastName);
        testContext.set(FULL_NAME_KEY, firstName + " " + middleName + " " + lastName);
        testContext.set(EMAIL_KEY, email);
        testContext.set(CONTACT_KEY, contact);
        testContext.set(VACANCY_KEY, selectedVacancy);
        testContext.set(KEYWORDS_KEY, keywords);
        testContext.set(NOTES_KEY, notes);
        testContext.set(OrangeHrmCleanupHooks.CLEANUP_CANDIDATE_FIRST_NAME, firstName);

        LOGGER.info("Created synthetic test candidate '{}' for vacancy '{}'", firstName, selectedVacancy);
    }

    @Then("the Candidate Details page should display the created candidate's information")
    public void theCandidateDetailsPageShouldDisplayTheCreatedCandidatesInformation() {
        OrangeHrmCandidateDetailsPage detailsPage = candidateDetailsPage();
        assertTrue("Expected Candidate Details page to be displayed",
                detailsPage.isCandidateDetailsPageDisplayed());

        assertEquals("First name mismatch", testContext.getRequired(FIRST_NAME_KEY, String.class), detailsPage.getFirstName());
        assertEquals("Middle name mismatch", testContext.getRequired(MIDDLE_NAME_KEY, String.class), detailsPage.getMiddleName());
        assertEquals("Last name mismatch", testContext.getRequired(LAST_NAME_KEY, String.class), detailsPage.getLastName());
        assertEquals("Email mismatch", testContext.getRequired(EMAIL_KEY, String.class), detailsPage.getEmail());
        assertEquals("Vacancy mismatch", testContext.getRequired(VACANCY_KEY, String.class), detailsPage.getVacancy());
        assertTrue("Expected candidate status to contain 'Application Initiated', found: " + detailsPage.getStatus(),
                detailsPage.getStatus().toLowerCase().contains("application initiated"));
    }

    @When("the user returns to the Recruitment Candidates list")
    public void theUserReturnsToTheRecruitmentCandidatesList() {
        candidateDetailsPage().returnToCandidatesList();
        assertTrue("Expected Candidates list page to be displayed",
                recruitmentPage().isCandidatesListDisplayed());
    }

    @When("the user searches candidates by the created candidate name")
    public void theUserSearchesCandidatesByTheCreatedCandidateName() {
        String firstName = testContext.getRequired(FIRST_NAME_KEY, String.class);
        OrangeHrmRecruitmentPage page = recruitmentPage();
        String selected = page.selectCandidateNameFilter(firstName);
        assertTrue("Expected autocomplete to select candidate '" + firstName + "', selected: " + selected,
                selected.toLowerCase().contains(firstName.toLowerCase()));
        page.clickSearch();
    }

    @Then("the Candidates table should contain the created candidate")
    public void theCandidatesTableShouldContainTheCreatedCandidate() {
        String firstName = testContext.getRequired(FIRST_NAME_KEY, String.class);
        String expectedVacancy = testContext.getRequired(VACANCY_KEY, String.class);
        List<Map<String, String>> rows = recruitmentPage().getCandidateTableResults();

        assertFalse("Expected created candidate '" + firstName + "' in Candidates table", rows.isEmpty());
        boolean matched = rows.stream().anyMatch(r ->
                r.get("candidate").toLowerCase().contains(firstName.toLowerCase())
                        && expectedVacancy.equalsIgnoreCase(r.get("vacancy")));
        assertTrue("Expected candidate '" + firstName + "' with vacancy '" + expectedVacancy
                + "' in rows: " + rows, matched);
    }

    @When("the user filters candidates by the created candidate's vacancy")
    public void theUserFiltersCandidatesByTheCreatedCandidatesVacancy() {
        String vacancy = testContext.getRequired(VACANCY_KEY, String.class);
        OrangeHrmRecruitmentPage page = recruitmentPage();
        page.clickReset();
        page.selectVacancyFilter(vacancy);
        page.clickSearch();
    }

    @Then("all returned candidates should match the filtered vacancy")
    public void allReturnedCandidatesShouldMatchTheFilteredVacancy() {
        String expectedVacancy = testContext.getRequired(VACANCY_KEY, String.class);
        List<Map<String, String>> rows = recruitmentPage().getCandidateTableResults();
        assertFalse("Expected at least one candidate for vacancy: " + expectedVacancy, rows.isEmpty());
        for (Map<String, String> row : rows) {
            assertEquals("Vacancy mismatch in filtered candidate row", expectedVacancy, row.get("vacancy"));
        }
    }

    @When("the user filters candidates by status {string}")
    public void theUserFiltersCandidatesByStatus(String status) {
        OrangeHrmRecruitmentPage page = recruitmentPage();
        page.clickReset();
        page.selectStatusFilter(status);
        page.clickSearch();
    }

    @Then("all returned candidates should have status {string}")
    public void allReturnedCandidatesShouldHaveStatus(String expectedStatus) {
        List<Map<String, String>> rows = recruitmentPage().getCandidateTableResults();
        assertFalse("Expected at least one candidate for status: " + expectedStatus, rows.isEmpty());
        for (Map<String, String> row : rows) {
            assertEquals("Status mismatch in filtered candidate row", expectedStatus, row.get("status"));
        }
    }

    @When("the user searches candidates using combined candidate name, vacancy, and status {string}")
    public void theUserSearchesCandidatesUsingCombinedCandidateNameVacancyAndStatus(String status) {
        String firstName = testContext.getRequired(FIRST_NAME_KEY, String.class);
        String vacancy = testContext.getRequired(VACANCY_KEY, String.class);

        OrangeHrmRecruitmentPage page = recruitmentPage();
        page.clickReset();
        page.selectVacancyFilter(vacancy);
        page.selectStatusFilter(status);
        page.selectCandidateNameFilter(firstName);
        page.clickSearch();
    }

    @When("the user resets the Recruitment Candidates filters")
    public void theUserResetsTheRecruitmentCandidatesFilters() {
        recruitmentPage().clickReset();
    }

    @Then("the Recruitment Candidates filters should be cleared")
    public void theRecruitmentCandidatesFiltersShouldBeCleared() {
        OrangeHrmRecruitmentPage page = recruitmentPage();
        assertEquals("Expected Candidate Name filter to be cleared", "", page.getCandidateNameFilterValue());
        assertEquals("Expected Keywords filter to be cleared", "", page.getKeywordsFilterValue());
        assertTrue("Expected Vacancy filter to reset to '-- Select --'",
                page.getVacancyFilterValue().contains("Select"));
        assertTrue("Expected Status filter to reset to '-- Select --'",
                page.getStatusFilterValue().contains("Select"));
    }

    @When("the user searches candidates with an unmatched unique keyword")
    public void theUserSearchesCandidatesWithAnUnmatchedUniqueKeyword() {
        String nonExistentKeyword = "zznomatch" + DataGeneratorUtils.uniqueEmployeeId();
        OrangeHrmRecruitmentPage page = recruitmentPage();
        page.setKeywordsFilter(nonExistentKeyword);
        page.setDateOfApplicationRange("2010-01-01", "2010-02-01");
        page.clickSearch();
    }

    @Then("the Candidates table should display no records found")
    public void theCandidatesTableShouldDisplayNoRecordsFound() {
        assertTrue("Expected 'No Records Found' in Candidates table",
                recruitmentPage().isNoRecordsFoundDisplayed());
    }

    @When("the user opens the created candidate details from the Candidates table")
    public void theUserOpensTheCreatedCandidateDetailsFromTheCandidatesTable() {
        String firstName = testContext.getRequired(FIRST_NAME_KEY, String.class);
        OrangeHrmRecruitmentPage page = recruitmentPage();
        page.clickReset();
        page.selectCandidateNameFilter(firstName);
        page.clickSearch();
        assertTrue("Expected to open Candidate Details for: " + firstName,
                page.openCandidateDetailsByName(firstName));
    }

    @When("the user updates the candidate contact number and notes and saves")
    public void theUserUpdatesTheCandidateContactNumberAndNotesAndSaves() {
        String updatedContact = "555" + DataGeneratorUtils.uniqueEmployeeId().substring(0, 7);
        String updatedNotes = "Updated synthetic candidate notes " + DataGeneratorUtils.uniqueEmployeeId().substring(0, 6);

        OrangeHrmCandidateDetailsPage detailsPage = candidateDetailsPage();
        detailsPage.updateContactAndNotes(updatedContact, updatedNotes);
        assertTrue("Expected save confirmation toast after updating candidate details",
                detailsPage.isSaveConfirmationDisplayed());

        testContext.set(UPDATED_CONTACT_KEY, updatedContact);
        testContext.set(UPDATED_NOTES_KEY, updatedNotes);
    }

    @Then("the updated candidate contact number and notes should be persisted")
    public void theUpdatedCandidateContactNumberAndNotesShouldBePersisted() {
        OrangeHrmCandidateDetailsPage detailsPage = candidateDetailsPage();
        assertEquals("Updated contact number did not persist",
                testContext.getRequired(UPDATED_CONTACT_KEY, String.class), detailsPage.getContactNumber());
        assertEquals("Updated notes did not persist",
                testContext.getRequired(UPDATED_NOTES_KEY, String.class), detailsPage.getNotes());
    }

    @When("the user deletes the test-created candidate for cleanup")
    public void theUserDeletesTheTestCreatedCandidateForCleanup() {
        String firstName = testContext.getRequired(FIRST_NAME_KEY, String.class);
        OrangeHrmRecruitmentPage page = recruitmentPage();
        page.clickReset();
        page.selectCandidateNameFilter(firstName);
        page.clickSearch();
        assertTrue("Failed to clean up test-created candidate: " + firstName,
                page.deleteTestCandidateByName(firstName));
        testContext.remove(OrangeHrmCleanupHooks.CLEANUP_CANDIDATE_FIRST_NAME);
    }

    @When("the user submits the Add Candidate form without entering required fields")
    public void theUserSubmitsTheAddCandidateFormWithoutEnteringRequiredFields() {
        addCandidatePage().clickSave();
    }

    @Then("the Add Candidate form should display {int} required field validation errors")
    public void theAddCandidateFormShouldDisplayRequiredFieldValidationErrors(int expectedCount) {
        List<String> messages = addCandidatePage().getValidationMessages();
        long requiredCount = messages.stream().filter("Required"::equals).count();
        assertEquals("Unexpected count of required field validation errors (all messages: " + messages + ")",
                expectedCount, requiredCount);
    }
}
