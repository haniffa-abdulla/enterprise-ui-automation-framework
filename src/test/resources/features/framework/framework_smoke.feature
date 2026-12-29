@smoke @Smoke @framework @Framework
Feature: Generic Framework Lifecycle Smoke Verification

  Scenario: Verify browser lifecycle, navigation, context sharing, and screenshot capture
    Given the browser session is initialized
    When the user navigates to the configured smoke test URL
    Then the page title should match the configured expected title
    And the current URL should contain the configured smoke test host
    And a viewport screenshot can be captured successfully
