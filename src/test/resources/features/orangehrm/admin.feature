# Public OrangeHRM Demo credentials must be supplied externally via
# -Dapp.username / -Dapp.password or APP_USERNAME / APP_PASSWORD.

@orangehrm @admin @Admin @Regression
Feature: OrangeHRM Admin System User Management

  @smoke @Smoke @regression
  Scenario: Navigate to Admin and verify User Management page
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM Admin module
    Then the OrangeHRM User Management page should be displayed

  @smoke @Smoke @regression
  Scenario: Search system users by username, role, status, combined filters, and reset
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM Admin module
    And the user searches system users by username "Admin"
    Then the Admin user table should contain username "Admin"
    When the user clears the Admin user search filters
    Then the Admin user search filters should be cleared
    When the user searches system users by role "Admin"
    Then all returned Admin user results should have role "Admin"
    When the user clears the Admin user search filters
    And the user searches system users by status "Enabled"
    Then all returned Admin user results should have status "Enabled"
    When the user clears the Admin user search filters
    And the user searches system users with username "Admin", role "Admin", and status "Enabled"
    Then the Admin user table should contain username "Admin"
    And all returned Admin user results should have role "Admin"
    And all returned Admin user results should have status "Enabled"

  @regression
  Scenario: Search with an unmatched username displays no records found
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM Admin module
    And the user searches system users with a non-existent unique username
    Then the Admin user table should display no records found

  @smoke @Smoke @regression
  Scenario: Create a new system user, verify in user list, and clean up
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM Admin module
    And the user creates a new system user with role "ESS" and status "Enabled"
    Then the newly created system user should appear in the Admin user list
    When the user deletes the test-created system user for cleanup
    Then the Admin user table should display no records found

  @regression
  Scenario: Open a test-created user record, update account status, verify update, and clean up
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM Admin module
    And the user creates a new system user with role "ESS" and status "Enabled"
    And the user opens the newly created system user details page
    Then the user details page should display the created user's information
    When the user updates the system user account status to "Disabled" and saves
    Then the updated system user status "Disabled" should be reflected in the Admin user list
    When the user deletes the test-created system user for cleanup
    Then the Admin user table should display no records found

  @regression
  Scenario: Validate required fields and password confirmation mismatch on Add User form
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM Admin module
    And the user opens the Add User page
    And the user submits the Add User form without entering required fields
    Then the Add User form should display required field validation errors
    When the user enters mismatched password and confirmation on the Add User form
    Then the Add User form should display password mismatch validation error
