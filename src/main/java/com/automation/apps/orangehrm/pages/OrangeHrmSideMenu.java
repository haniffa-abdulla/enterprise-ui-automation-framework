package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Reusable OrangeHRM left sidebar navigation component shared across application modules.
 */
public class OrangeHrmSideMenu extends BasePage {

    private static final By ADMIN_MENU_LINK = By.cssSelector("a[href*='/admin/viewAdminModule']");
    private static final By PIM_MENU_LINK = By.cssSelector("a[href*='/pim/viewPimModule']");
    private static final By LEAVE_MENU_LINK = By.cssSelector("a[href*='/leave/viewLeaveModule']");
    private static final By RECRUITMENT_MENU_LINK = By.cssSelector("a[href*='/recruitment/viewRecruitmentModule']");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");

    public OrangeHrmSideMenu(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates to the Admin module via the left sidebar menu.
     */
    public void openAdminModule() {
        logger.info("Navigating to OrangeHRM Admin module");
        elementUtils.click(ADMIN_MENU_LINK);
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
    }

    /**
     * Navigates to the PIM module via the left sidebar menu.
     */
    public void openPimModule() {
        logger.info("Navigating to OrangeHRM PIM module");
        elementUtils.click(PIM_MENU_LINK);
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
    }

    /**
     * Navigates to the Leave module via the left sidebar menu.
     */
    public void openLeaveModule() {
        logger.info("Navigating to OrangeHRM Leave module");
        elementUtils.click(LEAVE_MENU_LINK);
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
    }

    /**
     * Navigates to the Recruitment module via the left sidebar menu.
     */
    public void openRecruitmentModule() {
        logger.info("Navigating to OrangeHRM Recruitment module");
        elementUtils.click(RECRUITMENT_MENU_LINK);
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
    }
}
