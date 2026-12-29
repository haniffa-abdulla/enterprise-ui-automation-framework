# Public OrangeHRM Demo credentials must be supplied externally via
# -Dapp.username / -Dapp.password or APP_USERNAME / APP_PASSWORD.

@orangehrm @pim @PIM @Regression
Feature: OrangeHRM PIM Employee Management

  @smoke @Smoke @regression
  Scenario: Create a new employee with unique synthetic data
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM PIM module
    And the user opens the Add Employee page
    And the user creates a new employee with unique synthetic details
    Then the new employee should be created and shown on the Employee Details page

  @regression
  Scenario: Validate required fields on the Add Employee page
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM PIM module
    And the user opens the Add Employee page
    And the user submits the Add Employee form without entering required fields
    Then the Add Employee page should display 2 required field validation errors

  @smoke @Smoke @regression
  Scenario: Search for a newly created employee and clear search filters
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM PIM module
    And the user opens the Add Employee page
    And the user creates a new employee with unique synthetic details
    Then the new employee should be created and shown on the Employee Details page
    When the user navigates back to the PIM Employee List
    And the user searches for the created employee by Employee ID
    Then the created employee should appear in the PIM search results
    When the user clears the PIM search filters
    Then the PIM Employee ID search filter should be empty

  @regression
  Scenario: Open an employee from search results and update personal details
    Given the user is logged in to OrangeHRM
    When the user navigates to the OrangeHRM PIM module
    And the user opens the Add Employee page
    And the user creates a new employee with unique synthetic details
    Then the new employee should be created and shown on the Employee Details page
    When the user navigates back to the PIM Employee List
    And the user searches for the created employee by Employee ID
    And the user opens the created employee record from the search results
    And the user updates the employee middle name and saves personal details
    Then the updated employee personal details should be persisted
