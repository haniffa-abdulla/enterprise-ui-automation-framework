# Public OrangeHRM Demo credentials must be supplied externally via
# -Dapp.username / -Dapp.password or APP_USERNAME / APP_PASSWORD.

@orangehrm @dashboard @Dashboard @Regression
Feature: OrangeHRM Dashboard

  @smoke @Smoke @regression
  Scenario: Dashboard loads with widgets after successful login
    Given the user is logged in to OrangeHRM
    Then the OrangeHRM dashboard should be displayed
    And the OrangeHRM dashboard widgets should be visible

  @regression
  Scenario: Logged-in user information is visible on the dashboard
    Given the user is logged in to OrangeHRM
    Then the logged-in user information should be visible on the dashboard

  @regression
  Scenario: User can open the user menu and log out from the dashboard
    Given the user is logged in to OrangeHRM
    When the user opens the OrangeHRM user menu
    Then the OrangeHRM user menu should be visible
    When the user logs out from OrangeHRM
    Then the OrangeHRM login page should be displayed
