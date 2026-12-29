# Public OrangeHRM Demo credentials are displayed on https://opensource-demo.orangehrmlive.com
# and must be supplied externally via -Dapp.username / -Dapp.password or APP_USERNAME / APP_PASSWORD.

@orangehrm @login @Login @Regression
Feature: OrangeHRM Authentication

  @smoke @Smoke @regression
  Scenario: Successful login with valid credentials
    Given the user is on the OrangeHRM login page
    When the user logs in with configured valid credentials
    Then the OrangeHRM dashboard should be displayed

  @regression
  Scenario: Login fails with invalid username
    Given the user is on the OrangeHRM login page
    When the user logs in with an invalid username and configured valid password
    Then the user should see the OrangeHRM login error message "Invalid credentials"

  @regression
  Scenario: Login fails with invalid password
    Given the user is on the OrangeHRM login page
    When the user logs in with configured valid username and an invalid password
    Then the user should see the OrangeHRM login error message "Invalid credentials"

  @regression
  Scenario: Login fails with empty username and password
    Given the user is on the OrangeHRM login page
    When the user submits the login form with empty credentials
    Then the user should see 2 required field validation errors on the login page

  @smoke @Smoke @regression
  Scenario: User logs out successfully after login
    Given the user is logged in to OrangeHRM
    When the user logs out from OrangeHRM
    Then the OrangeHRM login page should be displayed
