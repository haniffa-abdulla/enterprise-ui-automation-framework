package com.automation.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * Primary JUnit 4 Cucumber BDD test runner executed by Maven Failsafe ({@code mvn verify}).
 *
 * <p>Tag filtering, browser selection, headless mode, and environment overrides are supplied via CLI:
 * <pre>
 *   mvn verify -Dcucumber.filter.tags="@smoke" -Dbrowser=chrome -Dheadless=true
 * </pre>
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {
                "com.automation.hooks",
                "com.automation.stepdefinitions"
        },
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/Cucumber.json",
                "junit:target/cucumber-reports/cucumber.xml",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        },
        monochrome = true
)
public class TestRunner {
}
