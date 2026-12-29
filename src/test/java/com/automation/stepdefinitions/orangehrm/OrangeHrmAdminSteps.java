package com.automation.stepdefinitions.orangehrm;

import com.automation.apps.orangehrm.pages.OrangeHrmAddUserPage;
import com.automation.apps.orangehrm.pages.OrangeHrmAdminPage;
import com.automation.apps.orangehrm.pages.OrangeHrmUserDetailsPage;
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
 * Cucumber step definitions for OrangeHRM Admin System User Management.
 *
 * <p>Uses PicoContainer constructor injection for scenario-scoped {@link TestContext},
 * reuses login steps from {@link OrangeHrmLoginSteps}, and cleans up only test-created users.
 */
public class OrangeHrmAdminSteps {

    private static final String ADMIN_PAGE_KEY = "orangehrm.adminPage";
    private static final String ADD_USER_PAGE_KEY = "orangehrm.addUserPage";
    private static final String USER_DETAILS_PAGE_KEY = "orangehrm.userDetailsPage";

    private static final String CREATED_USERNAME_KEY = "admin.created.username";
    private static final String CREATED_ROLE_KEY = "admin.created.role";
    private static final String CREATED_STATUS_KEY = "admin.created.status";
    private static final String CREATED_EMPLOYEE_KEY = "admin.created.employeeName";

    private final TestContext testContext;

    public OrangeHrmAdminSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    private OrangeHrmAdminPage adminPage() {
        OrangeHrmAdminPage page = testContext.get(ADMIN_PAGE_KEY, OrangeHrmAdminPage.class);
        if (page == null) {
            page = new OrangeHrmAdminPage(testContext.getDriver());
            testContext.set(ADMIN_PAGE_KEY, page);
        }
        return page;
    }

    private OrangeHrmAddUserPage addUserPage() {
        OrangeHrmAddUserPage page = testContext.get(ADD_USER_PAGE_KEY, OrangeHrmAddUserPage.class);
        if (page == null) {
            page = new OrangeHrmAddUserPage(testContext.getDriver());
            testContext.set(ADD_USER_PAGE_KEY, page);
        }
        return page;
    }

    private OrangeHrmUserDetailsPage userDetailsPage() {
        OrangeHrmUserDetailsPage page = testContext.get(USER_DETAILS_PAGE_KEY, OrangeHrmUserDetailsPage.class);
        if (page == null) {
            page = new OrangeHrmUserDetailsPage(testContext.getDriver());
            testContext.set(USER_DETAILS_PAGE_KEY, page);
        }
        return page;
    }

    /**
     * Resolves an existing eligible employee's first token from the live System Users table
     * so user creation scenarios remain independent of hardcoded demo employee names.
     */
    private String resolveEligibleEmployeeSearchHint() {
        List<Map<String, String>> existingUsers = adminPage().getUserTableResults();
        for (Map<String, String> user : existingUsers) {
            String empName = user.get("employeeName");
            if (empName != null && !empName.trim().isEmpty()) {
                return empName.trim().split("\\s+")[0];
            }
        }
        throw new IllegalStateException("No eligible existing employee found in the OrangeHRM Admin user table.");
    }

    private String generateSyntheticStrongPassword() {
        return "Qa@" + DataGeneratorUtils.uniqueEmployeeId() + "aB";
    }

    @When("the user navigates to the OrangeHRM Admin module")
    public void theUserNavigatesToTheOrangeHrmAdminModule() {
        adminPage().navigateToAdmin();
        assertTrue("Expected OrangeHRM Admin page to be displayed", adminPage().isAdminPageDisplayed());
    }

    @Then("the OrangeHRM User Management page should be displayed")
    public void theOrangeHrmUserManagementPageShouldBeDisplayed() {
        assertTrue("Expected Admin page to be displayed", adminPage().isAdminPageDisplayed());
        assertTrue("Expected User Management section to be displayed", adminPage().isUserManagementDisplayed());
    }

    @When("the user searches system users by username {string}")
    public void theUserSearchesSystemUsersByUsername(String username) {
        adminPage().searchByUsername(username);
    }

    @When("the user searches system users by role {string}")
    public void theUserSearchesSystemUsersByRole(String role) {
        adminPage().searchByUserRole(role);
    }

    @When("the user searches system users by status {string}")
    public void theUserSearchesSystemUsersByStatus(String status) {
        adminPage().searchByStatus(status);
    }

    @When("the user searches system users with username {string}, role {string}, and status {string}")
    public void theUserSearchesSystemUsersWithCombinedFilters(String username, String role, String status) {
        adminPage().searchByCombinedFilters(username, role, status);
    }

    @When("the user searches system users with a non-existent unique username")
    public void theUserSearchesSystemUsersWithANonExistentUniqueUsername() {
        String missingUsername = DataGeneratorUtils.uniqueUsername("nouser");
        adminPage().searchByUsername(missingUsername);
    }

    @When("the user clears the Admin user search filters")
    public void theUserClearsTheAdminUserSearchFilters() {
        adminPage().clearSearchFilters();
    }

    @Then("the Admin user table should contain username {string}")
    public void theAdminUserTableShouldContainUsername(String expectedUsername) {
        List<Map<String, String>> rows = adminPage().getUserTableResults();
        assertFalse("Expected at least one user row for username: " + expectedUsername, rows.isEmpty());
        boolean found = rows.stream().anyMatch(r -> expectedUsername.equalsIgnoreCase(r.get("username")));
        assertTrue("Expected username '" + expectedUsername + "' in results: " + rows, found);
    }

    @Then("all returned Admin user results should have role {string}")
    public void allReturnedAdminUserResultsShouldHaveRole(String expectedRole) {
        List<Map<String, String>> rows = adminPage().getUserTableResults();
        assertFalse("Expected at least one user row for role: " + expectedRole, rows.isEmpty());
        for (Map<String, String> row : rows) {
            assertEquals("Unexpected user role in filtered results", expectedRole, row.get("userRole"));
        }
    }

    @Then("all returned Admin user results should have status {string}")
    public void allReturnedAdminUserResultsShouldHaveStatus(String expectedStatus) {
        List<Map<String, String>> rows = adminPage().getUserTableResults();
        assertFalse("Expected at least one user row for status: " + expectedStatus, rows.isEmpty());
        for (Map<String, String> row : rows) {
            assertEquals("Unexpected status in filtered results", expectedStatus, row.get("status"));
        }
    }

    @Then("the Admin user search filters should be cleared")
    public void theAdminUserSearchFiltersShouldBeCleared() {
        assertEquals("Expected username filter to be empty", "", adminPage().getUsernameFilterValue());
        assertEquals("Expected role filter to reset", "-- Select --", adminPage().getRoleFilterValue());
        assertEquals("Expected status filter to reset", "-- Select --", adminPage().getStatusFilterValue());
    }

    @Then("the Admin user table should display no records found")
    public void theAdminUserTableShouldDisplayNoRecordsFound() {
        assertTrue("Expected 'No Records Found' in Admin user table", adminPage().isNoRecordsFoundDisplayed());
    }

    @When("the user opens the Add User page")
    public void theUserOpensTheAddUserPage() {
        adminPage().clickAddUser();
        assertTrue("Expected Add User page to be displayed", addUserPage().isAddUserPageDisplayed());
    }

    @When("the user creates a new system user with role {string} and status {string}")
    public void theUserCreatesANewSystemUserWithRoleAndStatus(String role, String status) {
        String employeeHint = resolveEligibleEmployeeSearchHint();
        String username = DataGeneratorUtils.uniqueUsername("qaadmin");
        String syntheticPassword = generateSyntheticStrongPassword();

        adminPage().clickAddUser();
        assertTrue("Expected Add User page to be displayed", addUserPage().isAddUserPageDisplayed());

        addUserPage().selectUserRole(role);
        String selectedEmployee = addUserPage().searchAndSelectEmployee(employeeHint);
        addUserPage().selectStatus(status);
        addUserPage().enterUsername(username);
        addUserPage().enterPassword(syntheticPassword);
        addUserPage().enterConfirmPassword(syntheticPassword);
        addUserPage().clickSave();

        assertTrue("Expected new system user creation to succeed", addUserPage().isUserCreationSuccessful());

        testContext.set(CREATED_USERNAME_KEY, username);
        testContext.set(CREATED_ROLE_KEY, role);
        testContext.set(CREATED_STATUS_KEY, status);
        testContext.set(CREATED_EMPLOYEE_KEY, selectedEmployee);
        testContext.set(OrangeHrmCleanupHooks.CLEANUP_ADMIN_USERNAME, username);
    }

    @Then("the newly created system user should appear in the Admin user list")
    public void theNewlyCreatedSystemUserShouldAppearInTheAdminUserList() {
        String username = testContext.getRequired(CREATED_USERNAME_KEY, String.class);
        String expectedRole = testContext.getRequired(CREATED_ROLE_KEY, String.class);
        String expectedStatus = testContext.getRequired(CREATED_STATUS_KEY, String.class);

        adminPage().searchByUsername(username);
        List<Map<String, String>> rows = adminPage().getUserTableResults();
        assertFalse("Expected newly created user '" + username + "' in Admin user table", rows.isEmpty());

        boolean matched = rows.stream().anyMatch(r ->
                username.equals(r.get("username"))
                        && expectedRole.equals(r.get("userRole"))
                        && expectedStatus.equals(r.get("status")));
        assertTrue("Created user details did not match table row: " + rows, matched);
    }

    @When("the user opens the newly created system user details page")
    public void theUserOpensTheNewlyCreatedSystemUserDetailsPage() {
        String username = testContext.getRequired(CREATED_USERNAME_KEY, String.class);
        adminPage().searchByUsername(username);
        assertTrue("Could not open Edit User page for username: " + username,
                adminPage().openUserRecordByUsername(username));
        assertTrue("Expected Edit User details page to be displayed", userDetailsPage().isUserDetailsPageDisplayed());
    }

    @Then("the user details page should display the created user's information")
    public void theUserDetailsPageShouldDisplayTheCreatedUsersInformation() {
        String expectedUsername = testContext.getRequired(CREATED_USERNAME_KEY, String.class);
        String expectedRole = testContext.getRequired(CREATED_ROLE_KEY, String.class);
        String expectedStatus = testContext.getRequired(CREATED_STATUS_KEY, String.class);
        String expectedEmployee = testContext.getRequired(CREATED_EMPLOYEE_KEY, String.class);

        assertEquals("Unexpected username on details page", expectedUsername, userDetailsPage().getUsername());
        assertEquals("Unexpected role on details page", expectedRole, userDetailsPage().getUserRole());
        assertEquals("Unexpected status on details page", expectedStatus, userDetailsPage().getStatus());
        assertFalse("Expected non-empty employee name on details page", userDetailsPage().getEmployeeName().isEmpty());
        assertTrue("Expected employee name to match created user's employee",
                userDetailsPage().getEmployeeName().contains(expectedEmployee.split("\\s+")[0]));
    }

    @When("the user updates the system user account status to {string} and saves")
    public void theUserUpdatesTheSystemUserAccountStatusToAndSaves(String updatedStatus) {
        userDetailsPage().selectStatus(updatedStatus);
        assertTrue("Expected user update save confirmation", userDetailsPage().saveChanges());
        testContext.set(CREATED_STATUS_KEY, updatedStatus);
    }

    @Then("the updated system user status {string} should be reflected in the Admin user list")
    public void theUpdatedSystemUserStatusShouldBeReflectedInTheAdminUserList(String expectedStatus) {
        String username = testContext.getRequired(CREATED_USERNAME_KEY, String.class);
        adminPage().searchByUsername(username);
        List<Map<String, String>> rows = adminPage().getUserTableResults();
        assertFalse("Expected updated user '" + username + "' in Admin user table", rows.isEmpty());
        assertEquals("Updated account status did not persist", expectedStatus, rows.get(0).get("status"));
    }

    @When("the user deletes the test-created system user for cleanup")
    public void theUserDeletesTheTestCreatedSystemUserForCleanup() {
        String username = testContext.getRequired(CREATED_USERNAME_KEY, String.class);
        adminPage().searchByUsername(username);
        assertTrue("Failed to clean up test-created user: " + username,
                adminPage().deleteTestUserByUsername(username));
        testContext.remove(OrangeHrmCleanupHooks.CLEANUP_ADMIN_USERNAME);
    }

    @When("the user submits the Add User form without entering required fields")
    public void theUserSubmitsTheAddUserFormWithoutEnteringRequiredFields() {
        addUserPage().clickSave();
    }

    @Then("the Add User form should display required field validation errors")
    public void theAddUserFormShouldDisplayRequiredFieldValidationErrors() {
        List<String> messages = addUserPage().getValidationMessages();
        assertTrue("Expected multiple required field validation errors, found: " + messages, messages.size() >= 4);
        assertTrue("Expected 'Required' validation error message", messages.contains("Required"));
    }

    @When("the user enters mismatched password and confirmation on the Add User form")
    public void theUserEntersMismatchedPasswordAndConfirmationOnTheAddUserForm() {
        addUserPage().enterPassword(generateSyntheticStrongPassword());
        addUserPage().enterConfirmPassword(generateSyntheticStrongPassword());
        addUserPage().clickSave();
    }

    @Then("the Add User form should display password mismatch validation error")
    public void theAddUserFormShouldDisplayPasswordMismatchValidationError() {
        List<String> messages = addUserPage().getValidationMessages();
        boolean hasMismatch = messages.stream()
                .anyMatch(m -> m.toLowerCase().contains("passwords do not match"));
        assertTrue("Expected 'Passwords do not match' validation error, found: " + messages, hasMismatch);
    }
}
