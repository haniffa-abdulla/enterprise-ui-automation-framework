@orangehrm @leave @Leave @Regression
Feature: OrangeHRM Leave List Management
  As an authenticated OrangeHRM administrator
  I want to navigate to the Leave module, search and filter leave records, inspect leave details, and verify filter validation
  So that employee leave tracking works reliably without modifying pre-existing demo leave requests

  Background:
    Given the user is logged in to OrangeHRM

  @smoke @Smoke @regression
  Scenario: Navigate to Leave module and verify Leave List page
    When the user navigates to the OrangeHRM Leave module
    Then the OrangeHRM Leave List page should be displayed

  @regression @demo-data-dependent
  Scenario: Search and filter leave records by employee, status, date range, combined filters, and reset
    When the user navigates to the OrangeHRM Leave module
    And the user identifies an available leave record and searches by its employee name
    Then the Leave List results should match the selected employee
    When the user filters leave records by the discovered leave status and date range
    Then all returned leave records should match the filtered leave status
    When the user combines employee name, status, date range, and sub unit filters where supported
    And the user resets the Leave List search filters
    Then the Leave List search filters should return to their default state

  @regression
  Scenario: Search Leave List with an unmatched date range displays no records found
    When the user navigates to the OrangeHRM Leave module
    And the user searches Leave List with a date range that has no matching records
    Then the Leave List table should display no records found

  @regression @demo-data-dependent
  Scenario: Open an available leave record, verify Leave Request Details, and return to Leave List
    When the user navigates to the OrangeHRM Leave module
    And the user opens the details page for an available leave record
    Then the Leave Request Details page should display the leave record details
    When the user returns to the Leave List from Leave Request Details
    Then the OrangeHRM Leave List page should be displayed

  @regression
  Scenario: Validate invalid date range and required leave status filter on Leave List
    When the user navigates to the OrangeHRM Leave module
    And the user enters an invalid Leave List date range where To Date is before From Date
    Then the Leave List filter should reject the invalid date range with a validation error
    When the user clears all Leave List status filters and submits search
    Then the Leave List filter should display a required validation error for leave status
