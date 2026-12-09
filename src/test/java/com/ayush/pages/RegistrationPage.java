package com.ayush.pages;

import com.ayush.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Page Object Model for the XTEN-AV multi-step Registration Page
 * (https://datadog.xtenav.com/register).
 */
public class RegistrationPage {

    private final WebDriver driver;

    // ==================== Step 1 Locators ====================
    @FindBy(id = "step1")
    private WebElement step1Container;

    @FindBy(id = "username")
    private WebElement nameInput;

    @FindBy(id = "user-email")
    private WebElement emailInput;

    @FindBy(id = "organisation-name")
    private WebElement orgNameInput;

    @FindBy(id = "id_password1")
    private WebElement passwordInput;

    @FindBy(id = "eye")
    private WebElement passwordVisibilityToggle;

    @FindBy(id = "terms")
    private WebElement termsCheckbox;

    @FindBy(id = "continueBtn")
    private WebElement continueButton;

    @FindBy(css = ".signin-link a[href='/login']")
    private WebElement signInLink;

    // Step 1 Error Locators
    @FindBy(id = "username-error")
    private WebElement nameError;

    @FindBy(id = "email-error")
    private WebElement emailError;

    @FindBy(id = "organization-error")
    private WebElement organizationError;

    @FindBy(id = "password-error")
    private WebElement passwordError;

    @FindBy(id = "terms-error")
    private WebElement termsError;

    // ==================== Step 2 Locators ====================
    @FindBy(id = "step2")
    private WebElement step2Container;

    @FindBy(css = "[aria-labelledby='select2-id_country-container']")
    private WebElement countryDropdownTrigger;

    @FindBy(id = "select2-id_country-container")
    private WebElement selectedCountryText;

    @FindBy(id = "dial-code-display")
    private WebElement dialCodeDisplay;

    @FindBy(id = "phone")
    private WebElement phoneInput;

    @FindBy(css = "[aria-labelledby='select2-id_state-container']")
    private WebElement stateDropdownTrigger;

    @FindBy(id = "select2-id_state-container")
    private WebElement selectedStateText;

    @FindBy(id = "smsOptIn")
    private WebElement smsOptInCheckbox;

    @FindBy(id = "register_button")
    private WebElement registerButton;

    @FindBy(css = "#step2 .go-back a")
    private WebElement goBackButton;

    // Step 2 Error Locators
    @FindBy(id = "country-error")
    private WebElement countryError;

    @FindBy(id = "phone-error")
    private WebElement phoneError;

    @FindBy(id = "state-error")
    private WebElement stateError;

    @FindBy(id = "user-error")
    private WebElement userError;

    // Dynamic Select2 Locators
    private static final By SELECT2_SEARCH_INPUT = By.cssSelector(".select2-container--open .select2-search__field");
    private static final By SELECT2_RESULT_OPTIONS = By
            .cssSelector(".select2-container--open .select2-results__options .select2-results__option:not(.select2-results__message)");
    private static final By COUNTRY_SELECT = By.id("id_country");
    private static final By STATE_SELECT = By.id("id_state");

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public RegistrationPage open(String url) {
        driver.get(url);
        WaitUtils.waitForVisible(driver, nameInput);
        WaitUtils.waitForVisible(driver, continueButton);
        return this;
    }

    // ==================== Step 1 Actions ====================

    public RegistrationPage enterName(String name) {
        WebElement el = WaitUtils.waitForVisible(driver, nameInput);
        el.clear();
        if (name != null && !name.isEmpty()) {
            el.sendKeys(name);
        } else {
            // Trigger input listener when clearing so validation state refreshes
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", el);
        }
        return this;
    }

    public RegistrationPage enterEmail(String email) {
        WebElement el = WaitUtils.waitForVisible(driver, emailInput);
        el.clear();
        if (email != null && !email.isEmpty()) {
            el.sendKeys(email);
        }
        // Trigger blur to run email validation and update Continue button state
        el.sendKeys(Keys.TAB);
        return this;
    }

    public RegistrationPage enterOrgName(String orgName) {
        WebElement el = WaitUtils.waitForVisible(driver, orgNameInput);
        el.clear();
        if (orgName != null && !orgName.isEmpty()) {
            el.sendKeys(orgName);
        } else {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", el);
        }
        return this;
    }

    public RegistrationPage enterPassword(String password) {
        WebElement el = WaitUtils.waitForVisible(driver, passwordInput);
        el.clear();
        if (password != null && !password.isEmpty()) {
            el.sendKeys(password);
        }
        return this;
    }

    public RegistrationPage togglePasswordVisibility() {
        WaitUtils.waitForClickable(driver, passwordVisibilityToggle).click();
        return this;
    }

    public String getPasswordInputType() {
        return WaitUtils.waitForVisible(driver, passwordInput).getAttribute("type");
    }

    public RegistrationPage setTermsAccepted(boolean accept) {
        WebElement cb = WaitUtils.waitForClickable(driver, termsCheckbox);
        if (cb.isSelected() != accept) {
            cb.click();
        }
        return this;
    }

    public boolean isTermsAccepted() {
        return WaitUtils.waitForVisible(driver, termsCheckbox).isSelected();
    }

    /**
     * Enters all Step 1 user details without clicking Continue.
     */
    public RegistrationPage enterBasicDetails(String name, String email, String orgName, String password,
            boolean acceptTerms) {
        enterName(name);
        enterEmail(email);
        enterOrgName(orgName);
        enterPassword(password);
        setTermsAccepted(acceptTerms);
        return this;
    }

    public RegistrationPage clickContinue() {
        WebElement btn = WaitUtils.waitForVisible(driver, continueButton);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", btn);
        if (isContinueButtonEnabled()) {
            btn.click();
        } else {
            // Disabled button uses pointer-events: none; click at coordinates without
            // triggering ElementClickInterceptedException
            new Actions(driver).moveToElement(btn).click().perform();
        }
        return this;
    }

    public boolean isContinueButtonEnabled() {
        String classes = WaitUtils.waitForVisible(driver, continueButton).getAttribute("class");
        return classes == null || !classes.contains("disabled");
    }

    public boolean isStep1Visible() {
        String classes = step1Container.getAttribute("class");
        return classes != null && classes.contains("active") && !classes.contains("hidden");
    }

    public boolean isStep2Visible() {
        String classes = step2Container.getAttribute("class");
        return classes != null && classes.contains("active") && !classes.contains("hidden");
    }

    public void waitForStep2() {
        WaitUtils.waitForVisible(driver, phoneInput);
        WaitUtils.waitForVisible(driver, registerButton);
        WaitUtils.waitForSelectOptionsLoaded(driver, COUNTRY_SELECT);
    }

    // ==================== Step 2 Actions ====================

    public RegistrationPage selectCountry(String countryName) {
        WaitUtils.waitForSelectOptionsLoaded(driver, COUNTRY_SELECT);
        WaitUtils.waitForClickable(driver, countryDropdownTrigger).click();

        WebElement searchBox = WaitUtils.waitForVisible(driver, SELECT2_SEARCH_INPUT);
        searchBox.clear();
        searchBox.sendKeys(countryName);

        selectExactSelect2Option(countryName);
        WaitUtils.getWait(driver).until(d -> selectedCountryText.getText().trim().equalsIgnoreCase(countryName));
        WaitUtils.waitForSelectOptionsLoaded(driver, STATE_SELECT);
        return this;
    }

    public String getSelectedCountry() {
        return WaitUtils.waitForVisible(driver, selectedCountryText).getText().trim();
    }

    public String getDialCode() {
        return WaitUtils.waitForVisible(driver, dialCodeDisplay).getAttribute("value");
    }

    public RegistrationPage enterPhoneNumber(String phone) {
        WebElement el = WaitUtils.waitForVisible(driver, phoneInput);
        el.clear();
        if (phone != null && !phone.isEmpty()) {
            el.sendKeys(phone);
        }
        return this;
    }

    public RegistrationPage selectState(String stateName) {
        WaitUtils.waitForSelectOptionsLoaded(driver, STATE_SELECT);
        WaitUtils.waitForClickable(driver, stateDropdownTrigger).click();

        WebElement searchBox = WaitUtils.waitForVisible(driver, SELECT2_SEARCH_INPUT);
        searchBox.clear();
        searchBox.sendKeys(stateName);

        selectExactSelect2Option(stateName);
        WaitUtils.getWait(driver).until(d -> selectedStateText.getText().trim().equalsIgnoreCase(stateName));
        return this;
    }

    public String getSelectedState() {
        return WaitUtils.waitForVisible(driver, selectedStateText).getText().trim();
    }

    public RegistrationPage setSmsOptIn(boolean optIn) {
        WebElement cb = WaitUtils.waitForClickable(driver, smsOptInCheckbox);
        if (cb.isSelected() != optIn) {
            cb.click();
        }
        return this;
    }

    public RegistrationPage clickGoBack() {
        WaitUtils.waitForClickable(driver, goBackButton).click();
        WaitUtils.waitForVisible(driver, nameInput);
        return this;
    }

    public RegistrationPage submitRegistration() {
        WebElement btn = WaitUtils.waitForClickable(driver, registerButton);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", btn);
        btn.click();
        return this;
    }

    /**
     * Completes Step 1 and Step 2 details and submits the registration form.
     */
    public RegistrationPage registerUser(
            String name,
            String email,
            String orgName,
            String password,
            boolean acceptTerms,
            String country,
            String phone,
            String state,
            boolean smsOptIn) {
        enterBasicDetails(name, email, orgName, password, acceptTerms);
        clickContinue();
        waitForStep2();
        if (country != null && !country.isEmpty()) {
            selectCountry(country);
        }
        enterPhoneNumber(phone);
        if (state != null && !state.isEmpty()) {
            selectState(state);
        }
        setSmsOptIn(smsOptIn);
        submitRegistration();
        return this;
    }

    // ==================== Error Message Helpers ====================

    public String getNameError() {
        return readErrorText(nameError);
    }

    public String getEmailError() {
        return readErrorText(emailError);
    }

    /**
     * Reads textContent of #email-error even when Bootstrap d-none keeps it hidden
     * after blur.
     */
    public String getEmailErrorDomText() {
        String text = emailError.getAttribute("textContent");
        return text != null ? text.trim() : "";
    }

    public String getOrganizationError() {
        return readErrorText(organizationError);
    }

    public String getPasswordError() {
        return readErrorText(passwordError);
    }

    public String getTermsError() {
        return readErrorText(termsError);
    }

    public String getCountryError() {
        return readErrorText(countryError);
    }

    public String getPhoneError() {
        return readErrorText(phoneError);
    }

    public String getStateError() {
        return readErrorText(stateError);
    }

    public String getUserError() {
        return readErrorText(userError);
    }

    /**
     * Returns all currently non-empty validation error messages keyed by field ID.
     */
    public Map<String, String> getAllVisibleErrors() {
        Map<String, String> errors = new LinkedHashMap<>();
        collectError(errors, "username-error", nameError);
        collectError(errors, "email-error", emailError);
        collectError(errors, "organization-error", organizationError);
        collectError(errors, "password-error", passwordError);
        collectError(errors, "terms-error", termsError);
        collectError(errors, "country-error", countryError);
        collectError(errors, "phone-error", phoneError);
        collectError(errors, "state-error", stateError);
        collectError(errors, "user-error", userError);
        return errors;
    }

    private void selectExactSelect2Option(String expectedText) {
        List<WebElement> options = WaitUtils.waitForAllVisible(driver, SELECT2_RESULT_OPTIONS);
        for (WebElement option : options) {
            if (option.getText().trim().equalsIgnoreCase(expectedText)) {
                option.click();
                return;
            }
        }
        options.get(0).click();
    }

    private String readErrorText(WebElement errorElement) {
        try {
            if (!errorElement.isDisplayed()) {
                return "";
            }
            return errorElement.getText().trim();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return "";
        }
    }

    private void collectError(Map<String, String> target, String key, WebElement element) {
        String text = readErrorText(element);
        if (!text.isEmpty()) {
            target.put(key, text);
        }
    }
}
