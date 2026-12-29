package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Page Object representing the OrangeHRM Dashboard page and top-bar user menu.
 */
public class OrangeHrmDashboardPage extends BasePage {

    private static final By DASHBOARD_HEADER = By.cssSelector("h6.oxd-topbar-header-breadcrumb-module");
    private static final By DASHBOARD_WIDGETS = By.cssSelector(".orangehrm-dashboard-widget");
    private static final By USER_DROPDOWN_TRIGGER = By.cssSelector(".oxd-userdropdown-tab");
    private static final By LOGGED_IN_USER_NAME = By.cssSelector(".oxd-userdropdown-name");
    private static final By USER_DROPDOWN_MENU = By.cssSelector("ul.oxd-dropdown-menu");
    private static final By LOGOUT_MENU_ITEM = By.cssSelector("a[href*='/auth/logout']");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");

    public OrangeHrmDashboardPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Verifies whether the OrangeHRM Dashboard page has loaded and is visible.
     *
     * @return {@code true} if the dashboard URL and header are displayed
     */
    public boolean isDashboardDisplayed() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        boolean headerVisible = elementUtils.isDisplayed(DASHBOARD_HEADER, Duration.ofSeconds(15));
        if (!headerVisible) {
            return false;
        }
        return isUrlContains("/dashboard") && "Dashboard".equalsIgnoreCase(getDashboardHeaderText());
    }

    /**
     * Returns the module header text displayed in the top navigation bar.
     */
    public String getDashboardHeaderText() {
        return elementUtils.getText(DASHBOARD_HEADER);
    }

    /**
     * Waits for dashboard widgets to render and returns the visible widget count.
     */
    public int getVisibleWidgetCount() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        return waitUtils.waitForAllVisible(DASHBOARD_WIDGETS).size();
    }

    /**
     * Verifies whether the logged-in user display name is visible in the top-right user menu.
     */
    public boolean isLoggedInUserDisplayed() {
        return elementUtils.isDisplayed(LOGGED_IN_USER_NAME, Duration.ofSeconds(10));
    }

    /**
     * Returns the trimmed display name of the currently logged-in user.
     */
    public String getLoggedInUserName() {
        return elementUtils.getText(LOGGED_IN_USER_NAME);
    }

    /**
     * Opens the top-right user profile dropdown menu and waits for menu items to become visible.
     */
    public void openUserMenu() {
        elementUtils.click(USER_DROPDOWN_TRIGGER);
        waitUtils.waitForVisibility(USER_DROPDOWN_MENU);
    }

    /**
     * Checks whether the top-right user dropdown menu is currently open.
     */
    public boolean isUserMenuOpen() {
        return elementUtils.isDisplayed(USER_DROPDOWN_MENU, Duration.ofSeconds(5));
    }

    /**
     * Logs out of OrangeHRM via the top-right user menu.
     */
    public void logout() {
        logger.info("Logging out of OrangeHRM");
        if (!isUserMenuOpen()) {
            openUserMenu();
        }
        elementUtils.click(LOGOUT_MENU_ITEM);
    }
}
