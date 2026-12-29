@orangehrm @recruitment @Recruitment @Regression
Feature: OrangeHRM Recruitment Candidate Management
  As an authenticated OrangeHRM administrator
  I want to navigate to Recruitment, search and filter candidates, add and update test candidates, and verify mandatory-field validation
  So that candidate management workflows operate reliably without affecting pre-existing demo records

  Background:
    Given the user is logged in to OrangeHRM

  @smoke @Smoke @regression
  Scenario: Navigate to Recruitment and verify Candidates list page
    When the user navigates to the OrangeHRM Recruitment module
    Then the OrangeHRM Recruitment Candidates page should be displayed

  @smoke @Smoke @regression
  Scenario: Add a new candidate with synthetic data, verify details, search by filters, reset, and clean up
    When the user navigates to the OrangeHRM Recruitment module
    And the user opens the Add Candidate page
    And the user creates a new candidate with unique synthetic details
    Then the Candidate Details page should display the created candidate's information
    When the user returns to the Recruitment Candidates list
    And the user searches candidates by the created candidate name
    Then the Candidates table should contain the created candidate
    When the user filters candidates by the created candidate's vacancy
    Then all returned candidates should match the filtered vacancy
    When the user filters candidates by status "Application Initiated"
    Then all returned candidates should have status "Application Initiated"
    When the user searches candidates using combined candidate name, vacancy, and status "Application Initiated"
    Then the Candidates table should contain the created candidate
    When the user resets the Recruitment Candidates filters
    Then the Recruitment Candidates filters should be cleared
    When the user deletes the test-created candidate for cleanup
    Then the Candidates table should display no records found

  @regression
  Scenario: Search candidates with an unmatched keyword displays no records found
    When the user navigates to the OrangeHRM Recruitment module
    And the user searches candidates with an unmatched unique keyword
    Then the Candidates table should display no records found

  @regression
  Scenario: Open a test-created candidate, update permitted details, verify persistence, and clean up
    When the user navigates to the OrangeHRM Recruitment module
    And the user opens the Add Candidate page
    And the user creates a new candidate with unique synthetic details
    When the user returns to the Recruitment Candidates list
    And the user opens the created candidate details from the Candidates table
    Then the Candidate Details page should display the created candidate's information
    When the user updates the candidate contact number and notes and saves
    Then the updated candidate contact number and notes should be persisted
    When the user returns to the Recruitment Candidates list
    And the user deletes the test-created candidate for cleanup
    Then the Candidates table should display no records found

  @regression
  Scenario: Validate mandatory fields on the Add Candidate form
    When the user navigates to the OrangeHRM Recruitment module
    And the user opens the Add Candidate page
    And the user submits the Add Candidate form without entering required fields
    Then the Add Candidate form should display 3 required field validation errors
