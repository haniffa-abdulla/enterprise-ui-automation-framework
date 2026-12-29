package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;

/**
 * Page Object representing the OrangeHRM Candidate Profile / Details page
 * ({@code /recruitment/addCandidate/<id>}).
 */
public class OrangeHrmCandidateDetailsPage extends BasePage {

    private static final By CANDIDATE_PROFILE_HEADING = By.xpath(
            "//h6[normalize-space()='Candidate Profile']");
    private static final By APPLICATION_STAGE_STATUS = By.cssSelector(".orangehrm-recruitment-status p");
    private static final By EDIT_TOGGLE_SWITCH = By.cssSelector(".oxd-switch-input");
    private static final By FIRST_NAME_INPUT = By.cssSelector("input[name='firstName']");
    private static final By MIDDLE_NAME_INPUT = By.cssSelector("input[name='middleName']");
    private static final By LAST_NAME_INPUT = By.cssSelector("input[name='lastName']");
    private static final By VACANCY_SELECTED_TEXT = By.xpath(
            "//label[normalize-space()='Job Vacancy']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text-input')]");
    private static final By EMAIL_INPUT = By.xpath(
            "//label[normalize-space()='Email']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By CONTACT_NUMBER_INPUT = By.xpath(
            "//label[normalize-space()='Contact Number']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By KEYWORDS_INPUT = By.xpath(
            "//label[normalize-space()='Keywords']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By NOTES_TEXTAREA = By.xpath(
            "//label[normalize-space()='Notes']/ancestor::div[contains(@class,'oxd-input-group')]//textarea");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By CANDIDATES_TAB = By.xpath(
            "//nav[@aria-label='Topbar Menu']//a[normalize-space()='Candidates']");
    private static final By SUCCESS_TOAST = By.cssSelector(".oxd-toast--success");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    public OrangeHrmCandidateDetailsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Verifies whether the Candidate Details / Profile page is loaded.
     */
    public boolean isCandidateDetailsPageDisplayed() {
        waitForDetailsLoaded();
        return isUrlContains("/recruitment/addCandidate/")
                && elementUtils.isDisplayed(CANDIDATE_PROFILE_HEADING, Duration.ofSeconds(10));
    }

    public String getFirstName() {
        waitForDetailsLoaded();
        String val = elementUtils.getAttribute(FIRST_NAME_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getMiddleName() {
        waitForDetailsLoaded();
        String val = elementUtils.getAttribute(MIDDLE_NAME_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getLastName() {
        waitForDetailsLoaded();
        String val = elementUtils.getAttribute(LAST_NAME_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getEmail() {
        waitForDetailsLoaded();
        String val = elementUtils.getAttribute(EMAIL_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getContactNumber() {
        waitForDetailsLoaded();
        String val = elementUtils.getAttribute(CONTACT_NUMBER_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getKeywords() {
        waitForDetailsLoaded();
        String val = elementUtils.getAttribute(KEYWORDS_INPUT, "value");
        return val != null ? val.trim() : "";
    }

    public String getNotes() {
        waitForDetailsLoaded();
        String val = elementUtils.getAttribute(NOTES_TEXTAREA, "value");
        return val != null ? val.trim() : "";
    }

    public String getVacancy() {
        waitForDetailsLoaded();
        return elementUtils.getText(VACANCY_SELECTED_TEXT);
    }

    /**
     * Reads the candidate's current Application Stage status (e.g., "Status: Application Initiated"),
     * returning the clean status text or empty string if no stage status is shown.
     */
    public String getStatus() {
        waitForDetailsLoaded();
        if (elementUtils.isDisplayed(APPLICATION_STAGE_STATUS, Duration.ofSeconds(3))) {
            return elementUtils.getText(APPLICATION_STAGE_STATUS);
        }
        return "";
    }

    /**
     * Enables Edit mode on the Candidate Profile, updates permitted fields (contact number and notes),
     * and saves the changes.
     */
    public void updateContactAndNotes(String updatedContactNumber, String updatedNotes) {
        logger.info("Enabling Edit mode and updating candidate contact number and notes");
        waitForDetailsLoaded();
        elementUtils.click(EDIT_TOGGLE_SWITCH);

        if (updatedContactNumber != null) {
            setVueInput(CONTACT_NUMBER_INPUT, updatedContactNumber);
        }
        if (updatedNotes != null) {
            setVueInput(NOTES_TEXTAREA, updatedNotes);
        }

        elementUtils.scrollIntoView(SAVE_BUTTON);
        waitForDetailsLoaded();
        elementUtils.click(SAVE_BUTTON);
    }

    private void setVueInput(By locator, String value) {
        WebElement el = waitUtils.waitForVisibility(locator);
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.sendKeys(value);
    }

    /**
     * Waits for the update success confirmation toast and form reload.
     */
    public boolean isSaveConfirmationDisplayed() {
        boolean shown = elementUtils.isDisplayed(SUCCESS_TOAST, Duration.ofSeconds(10));
        waitForDetailsLoaded();
        return shown;
    }

    /**
     * Returns to the Recruitment Candidates List via the topbar Candidates tab.
     */
    public void returnToCandidatesList() {
        logger.info("Returning from Candidate Details to Candidates List");
        elementUtils.click(CANDIDATES_TAB);
        waitUtils.waitForUrlContains("/recruitment/viewCandidates");
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
    }

    private void waitForDetailsLoaded() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
        waitUtils.waitForVisibility(FIRST_NAME_INPUT);
        waitUtils.until(d -> {
            String val = d.findElement(FIRST_NAME_INPUT).getAttribute("value");
            return val != null && !val.trim().isEmpty();
        });
    }
}
