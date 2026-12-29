package com.automation.apps.orangehrm.pages;

import com.automation.core.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object representing the OrangeHRM Recruitment Add Candidate page
 * ({@code /recruitment/addCandidate}).
 */
public class OrangeHrmAddCandidatePage extends BasePage {

    private static final By PAGE_HEADING = By.cssSelector("h6.orangehrm-main-title");
    private static final By FIRST_NAME_INPUT = By.cssSelector("input[name='firstName']");
    private static final By MIDDLE_NAME_INPUT = By.cssSelector("input[name='middleName']");
    private static final By LAST_NAME_INPUT = By.cssSelector("input[name='lastName']");
    private static final By VACANCY_DROPDOWN = By.xpath(
            "//label[normalize-space()='Vacancy']/ancestor::div[contains(@class,'oxd-input-group')]//div[contains(@class,'oxd-select-text')]");
    private static final By DROPDOWN_LISTBOX_OPTIONS = By.cssSelector("div[role='listbox'] div[role='option'] span");
    private static final By EMAIL_INPUT = By.xpath(
            "//label[normalize-space()='Email']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By CONTACT_NUMBER_INPUT = By.xpath(
            "//label[normalize-space()='Contact Number']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By KEYWORDS_INPUT = By.xpath(
            "//label[normalize-space()='Keywords']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private static final By NOTES_TEXTAREA = By.xpath(
            "//label[normalize-space()='Notes']/ancestor::div[contains(@class,'oxd-input-group')]//textarea");
    private static final By SAVE_BUTTON = By.cssSelector("button[type='submit']");
    private static final By FIELD_ERROR_MESSAGES = By.cssSelector(".oxd-input-field-error-message");
    private static final By SUCCESS_TOAST = By.cssSelector(".oxd-toast--success");
    private static final By LOADING_SPINNER = By.cssSelector(".oxd-loading-spinner");
    private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

    public OrangeHrmAddCandidatePage(WebDriver driver) {
        super(driver);
    }

    /**
     * Verifies whether the Add Candidate form is displayed.
     */
    public boolean isAddCandidatePageDisplayed() {
        waitForFormReady();
        return isUrlContains("/recruitment/addCandidate")
                && elementUtils.isDisplayed(PAGE_HEADING, Duration.ofSeconds(10))
                && "Add Candidate".equalsIgnoreCase(elementUtils.getText(PAGE_HEADING));
    }

    public void enterFirstName(String firstName) {
        waitForFormReady();
        elementUtils.type(FIRST_NAME_INPUT, firstName);
    }

    public void enterMiddleName(String middleName) {
        elementUtils.type(MIDDLE_NAME_INPUT, middleName);
    }

    public void enterLastName(String lastName) {
        elementUtils.type(LAST_NAME_INPUT, lastName);
    }

    public void enterEmail(String email) {
        elementUtils.type(EMAIL_INPUT, email);
    }

    public void enterContactNumber(String contactNumber) {
        elementUtils.type(CONTACT_NUMBER_INPUT, contactNumber);
    }

    public void enterKeywords(String keywords) {
        elementUtils.type(KEYWORDS_INPUT, keywords);
    }

    public void enterNotes(String notes) {
        elementUtils.type(NOTES_TEXTAREA, notes);
    }

    /**
     * Selects a specific Vacancy by exact label from the OXD Vacancy dropdown.
     */
    public void selectVacancy(String vacancyName) {
        logger.info("Selecting Add Candidate vacancy: {}", vacancyName);
        By optionLocator = By.xpath(
                "//div[@role='listbox']//div[@role='option']//span[normalize-space()='" + vacancyName + "']");
        elementUtils.selectCustomDropdown(VACANCY_DROPDOWN, optionLocator);
    }

    /**
     * Dynamically selects the first available non-placeholder Vacancy option and returns its label.
     */
    public String selectFirstAvailableVacancy() {
        waitForFormReady();
        elementUtils.click(VACANCY_DROPDOWN);
        List<WebElement> options = waitUtils.fluentWait(d -> {
            List<WebElement> list = d.findElements(DROPDOWN_LISTBOX_OPTIONS);
            return list.isEmpty() ? null : list;
        }, Duration.ofSeconds(5), Duration.ofMillis(200));

        for (WebElement option : options) {
            String text = option.getText().trim();
            if (!text.isEmpty() && !text.contains("-- Select --")) {
                logger.info("Selected first available Add Candidate vacancy: {}", text);
                option.click();
                return text;
            }
        }
        return null;
    }

    /**
     * Submits the Add Candidate form after ensuring any OXD form loader overlay has cleared.
     */
    public void clickSave() {
        logger.info("Saving new OrangeHRM candidate");
        waitForFormReady();
        elementUtils.scrollIntoView(SAVE_BUTTON);
        try {
            elementUtils.click(SAVE_BUTTON);
        } catch (RuntimeException e) {
            logger.debug("Add Candidate Save click interrupted; waiting for form loader and retrying once");
            waitForFormReady();
            elementUtils.click(SAVE_BUTTON);
        }
    }

    /**
     * Verifies candidate creation by waiting for the success toast and redirect to
     * {@code /recruitment/addCandidate/<id>}.
     */
    public boolean isCandidateCreationSuccessful() {
        boolean toastShown = elementUtils.isDisplayed(SUCCESS_TOAST, Duration.ofSeconds(10));
        waitUtils.waitForUrlContains("/recruitment/addCandidate/");
        waitForFormReady();
        return toastShown || isUrlContains("/recruitment/addCandidate/");
    }

    /**
     * Returns all visible inline validation messages on the Add Candidate form.
     */
    public List<String> getValidationMessages() {
        List<WebElement> errors = waitUtils.waitForAllVisible(FIELD_ERROR_MESSAGES);
        List<String> messages = new ArrayList<>();
        for (WebElement error : errors) {
            String text = error.getText().trim();
            if (!text.isEmpty()) {
                messages.add(text);
            }
        }
        return messages;
    }

    private void waitForFormReady() {
        waitUtils.waitForLoaderToDisappear(LOADING_SPINNER);
        waitUtils.waitForLoaderToDisappear(FORM_LOADER);
    }
}
