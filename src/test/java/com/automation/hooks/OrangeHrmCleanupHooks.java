package com.automation.hooks;

import com.automation.apps.orangehrm.pages.OrangeHrmAdminPage;
import com.automation.apps.orangehrm.pages.OrangeHrmPimPage;
import com.automation.apps.orangehrm.pages.OrangeHrmRecruitmentPage;
import com.automation.core.config.ConfigManager;
import com.automation.core.context.TestContext;
import com.automation.core.driver.DriverFactory;
import com.automation.core.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application-specific Cucumber cleanup hook for OrangeHRM scenarios.
 *
 * <p>Runs at {@code order = 10} (before {@link CoreHooks#tearDown(Scenario)} at {@code order = 0})
 * so any test-created Admin users, Recruitment candidates, or PIM synthetic employees that were
 * not already removed during the scenario (including after mid-scenario failures) are cleaned up
 * safely using the active browser session.
 *
 * <p>Strictly deletes only records explicitly registered in scenario-scoped {@link TestContext}
 * with synthetic test prefixes ({@code qaadmin_}, {@code QACand}, {@code QATest}) and never
 * touches pre-existing demo records.
 */
public class OrangeHrmCleanupHooks {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrangeHrmCleanupHooks.class);

    public static final String CLEANUP_ADMIN_USERNAME = "orangehrm.cleanup.adminUsername";
    public static final String CLEANUP_CANDIDATE_FIRST_NAME = "orangehrm.cleanup.candidateFirstName";
    public static final String CLEANUP_PIM_EMPLOYEE_ID = "orangehrm.cleanup.pimEmployeeId";
    public static final String CLEANUP_PIM_FIRST_NAME = "orangehrm.cleanup.pimFirstName";

    private final TestContext testContext;

    public OrangeHrmCleanupHooks(TestContext testContext) {
        this.testContext = testContext;
    }

    @After(value = "@orangehrm", order = 10)
    public void cleanupTestCreatedRecords(Scenario scenario) {
        if (!DriverFactory.hasDriver()) {
            return;
        }

        String pendingAdminUser = testContext.get(CLEANUP_ADMIN_USERNAME, String.class);
        String pendingCandidate = testContext.get(CLEANUP_CANDIDATE_FIRST_NAME, String.class);
        String pendingPimId = testContext.get(CLEANUP_PIM_EMPLOYEE_ID, String.class);
        String pendingPimFirstName = testContext.get(CLEANUP_PIM_FIRST_NAME, String.class);

        boolean hasPendingCleanup = pendingAdminUser != null || pendingCandidate != null || pendingPimId != null;
        if (!hasPendingCleanup) {
            return;
        }

        WebDriver driver = DriverFactory.getDriver();

        // Preserve exact failure-page screenshot before navigating away for cleanup
        if (scenario.isFailed() && ConfigManager.getInstance().isScreenshotOnFailure()) {
            try {
                byte[] preCleanupBytes = ScreenshotUtils.captureAsBytes(driver);
                if (preCleanupBytes.length > 0) {
                    scenario.attach(preCleanupBytes, "image/png", "Failure state before cleanup");
                }
            } catch (Exception e) {
                LOGGER.warn("Could not capture pre-cleanup failure screenshot: {}", e.getMessage());
            }
        }

        if (pendingAdminUser != null && pendingAdminUser.startsWith("qaadmin_")) {
            cleanupAdminUser(driver, pendingAdminUser);
        }
        if (pendingCandidate != null && pendingCandidate.startsWith("QACand")) {
            cleanupCandidate(driver, pendingCandidate);
        }
        if (pendingPimId != null && pendingPimFirstName != null && pendingPimFirstName.startsWith("AutoFirst")) {
            cleanupPimEmployee(driver, pendingPimId, pendingPimFirstName);
        }
    }

    private void cleanupAdminUser(WebDriver driver, String username) {
        try {
            LOGGER.info("Post-scenario cleanup: removing orphaned test Admin user '{}'", username);
            OrangeHrmAdminPage adminPage = new OrangeHrmAdminPage(driver);
            adminPage.navigateToAdmin();
            adminPage.searchByUsername(username);
            boolean deleted = adminPage.deleteTestUserByUsername(username);
            LOGGER.info("Post-scenario Admin user '{}' cleanup result: {}", username, deleted);
        } catch (Exception e) {
            LOGGER.warn("Best-effort cleanup for Admin user '{}' did not complete: {}", username, e.getMessage());
        } finally {
            testContext.remove(CLEANUP_ADMIN_USERNAME);
        }
    }

    private void cleanupCandidate(WebDriver driver, String firstName) {
        try {
            LOGGER.info("Post-scenario cleanup: removing orphaned test candidate '{}'", firstName);
            OrangeHrmRecruitmentPage recruitmentPage = new OrangeHrmRecruitmentPage(driver);
            recruitmentPage.navigateToRecruitment();
            recruitmentPage.selectCandidateNameFilter(firstName);
            recruitmentPage.clickSearch();
            boolean deleted = recruitmentPage.deleteTestCandidateByName(firstName);
            LOGGER.info("Post-scenario candidate '{}' cleanup result: {}", firstName, deleted);
        } catch (Exception e) {
            LOGGER.warn("Best-effort cleanup for candidate '{}' did not complete: {}", firstName, e.getMessage());
        } finally {
            testContext.remove(CLEANUP_CANDIDATE_FIRST_NAME);
        }
    }

    private void cleanupPimEmployee(WebDriver driver, String employeeId, String firstName) {
        try {
            LOGGER.info("Post-scenario cleanup: removing synthetic PIM employee id={} ({})", employeeId, firstName);
            OrangeHrmPimPage pimPage = new OrangeHrmPimPage(driver);
            pimPage.navigateToPim();
            pimPage.searchByEmployeeId(employeeId);
            boolean deleted = pimPage.deleteTestEmployeeById(employeeId, firstName);
            LOGGER.info("Post-scenario PIM employee id={} cleanup result: {}", employeeId, deleted);
        } catch (Exception e) {
            LOGGER.warn("Best-effort cleanup for PIM employee id={} did not complete: {}", employeeId, e.getMessage());
        } finally {
            testContext.remove(CLEANUP_PIM_EMPLOYEE_ID);
            testContext.remove(CLEANUP_PIM_FIRST_NAME);
        }
    }
}
