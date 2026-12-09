package com.ayush.tests;

import com.ayush.base.BaseTest;
import com.ayush.pages.RegistrationPage;
import com.ayush.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Functional, UI, and negative validation tests for https://datadog.xtenav.com/register.
 */
public class RegistrationTests extends BaseTest {

    private RegistrationPage registrationPage;

    @BeforeMethod(alwaysRun = true)
    public void openRegistrationPage() {
        registrationPage = new RegistrationPage(getDriver()).open(BASE_URL);
    }

    @Test(priority = 1, description = "Verify initial Step 1 UI state and password visibility toggle")
    public void testInitialUiAndPasswordVisibilityToggle() {
        Assert.assertTrue(registrationPage.isStep1Visible(), "Step 1 should be visible on load.");
        Assert.assertFalse(registrationPage.isStep2Visible(), "Step 2 should be hidden initially.");
        Assert.assertFalse(registrationPage.isContinueButtonEnabled(), "Continue button should start disabled.");

        registrationPage.enterPassword("StrongPass@123");
        Assert.assertEquals(registrationPage.getPasswordInputType(), "password");

        registrationPage.togglePasswordVisibility();
        Assert.assertEquals(registrationPage.getPasswordInputType(), "text");

        registrationPage.togglePasswordVisibility();
        Assert.assertEquals(registrationPage.getPasswordInputType(), "password");
    }

    @Test(priority = 2, description = "Verify empty mandatory fields prevent proceeding past Step 1")
    public void testEmptyFormSubmissionStaysOnStep1() {
        Assert.assertFalse(registrationPage.isContinueButtonEnabled(), "Continue button must stay disabled when fields are empty.");
        registrationPage.clickContinue();

        Assert.assertTrue(registrationPage.isStep1Visible(), "Empty submission must remain on Step 1.");
        Assert.assertFalse(registrationPage.isStep2Visible(), "Step 2 must not appear for empty form.");
    }

    @Test(priority = 3, description = "Verify invalid email format shows validation error on Continue")
    public void testInvalidEmailValidation() {
        registrationPage.enterBasicDetails(
                "QA Automation",
                "invalid-email-format",
                "QA Test Org",
                "StrongPass@123",
                true
        );

        Assert.assertTrue(registrationPage.isContinueButtonEnabled(), "Continue enables after field blur so nextStep runs format check.");
        registrationPage.clickContinue();

        Assert.assertEquals(registrationPage.getEmailErrorDomText(), "Please enter a valid email address");
        Assert.assertTrue(registrationPage.isStep1Visible(), "Invalid email must keep user on Step 1.");
    }

    @Test(priority = 4, description = "Verify weak password shows strength requirement error")
    public void testWeakPasswordValidation() {
        registrationPage.enterBasicDetails(
                "QA Automation",
                "qa.weakpw@example.com",
                "QA Test Org",
                "weak123",
                true
        );
        registrationPage.clickContinue();

        Assert.assertEquals(
                registrationPage.getPasswordError(),
                "Password must be 8–20 chars and include uppercase, lowercase, number & special character."
        );
        Assert.assertTrue(registrationPage.isStep1Visible(), "Weak password must keep user on Step 1.");
    }

    @Test(priority = 5, description = "Verify empty password shows required error")
    public void testEmptyPasswordValidation() {
        registrationPage.enterBasicDetails(
                "QA Automation",
                "qa.emptypw@example.com",
                "QA Test Org",
                "",
                true
        );
        registrationPage.clickContinue();

        Assert.assertEquals(registrationPage.getPasswordError(), "Password is required");
        Assert.assertTrue(registrationPage.isStep1Visible(), "Empty password must keep user on Step 1.");
    }

    @Test(priority = 6, description = "Verify URL or domain in Name field shows inline validation error")
    public void testNameUrlRejectionValidation() {
        registrationPage.enterName("https://example.com");

        Assert.assertEquals(
                registrationPage.getNameError(),
                "URLs and domain extensions (like .com) are not allowed."
        );
        Assert.assertFalse(registrationPage.isContinueButtonEnabled(), "Continue must remain disabled when Name is invalid.");
    }

    @Test(priority = 7, description = "Verify Terms & Conditions unchecked keeps Continue disabled")
    public void testTermsNotAcceptedPreventsProceeding() {
        registrationPage.enterBasicDetails(
                "QA Automation",
                "qa.noterms@example.com",
                "QA Test Org",
                "StrongPass@123",
                false
        );

        Assert.assertFalse(registrationPage.isContinueButtonEnabled(), "Continue button must stay disabled when Terms are unchecked.");
        registrationPage.clickContinue();

        Assert.assertTrue(registrationPage.isStep1Visible(), "Unchecked terms must keep user on Step 1.");
    }

    @Test(priority = 8, description = "Verify Step 2 phone validation for empty, short (<6 digits), and sequential numbers")
    public void testPhoneNumberValidationOnStep2() {
        registrationPage.enterBasicDetails(
                "QA Automation",
                "qa.phoneval@example.com",
                "QA Test Org",
                "StrongPass@123",
                true
        );
        registrationPage.clickContinue();
        registrationPage.waitForStep2();

        Assert.assertTrue(registrationPage.isStep2Visible(), "Valid Step 1 details should transition to Step 2.");

        registrationPage.selectCountry("United States");
        Assert.assertEquals(registrationPage.getDialCode(), "+1");
        registrationPage.selectState("California");

        // Empty phone
        registrationPage.enterPhoneNumber("");
        registrationPage.submitRegistration();
        Assert.assertEquals(registrationPage.getPhoneError(), "Please enter contact number");

        // Too short (< 6 digits)
        registrationPage.enterPhoneNumber("12345");
        registrationPage.submitRegistration();
        Assert.assertEquals(registrationPage.getPhoneError(), "Please enter a valid contact number");

        // Sequential digits
        registrationPage.enterPhoneNumber("1234567890");
        registrationPage.submitRegistration();
        Assert.assertEquals(registrationPage.getPhoneError(), "Please enter a valid contact number");
    }

    @Test(priority = 9, description = "Verify Step 2 Country, Dial Code, State selection and Go Back navigation")
    public void testStep2CountryStateSelectionAndGoBack() {
        registrationPage.enterBasicDetails(
                "QA Automation",
                "qa.nav@example.com",
                "QA Test Org",
                "StrongPass@123",
                true
        );
        registrationPage.clickContinue();
        registrationPage.waitForStep2();

        registrationPage.selectCountry("India");
        Assert.assertEquals(registrationPage.getSelectedCountry(), "India");
        Assert.assertEquals(registrationPage.getDialCode(), "+91");

        registrationPage.selectState("Maharashtra");
        Assert.assertEquals(registrationPage.getSelectedState(), "Maharashtra");

        registrationPage.setSmsOptIn(true);
        registrationPage.clickGoBack();
        Assert.assertTrue(registrationPage.isStep1Visible(), "Go Back should return to Step 1.");
    }

    @Test(priority = 10, description = "Verify positive registration flow passes client-side and email-existence validation")
    public void testValidRegistrationFlow() {
        String uniqueEmail = "qa.auto." + System.currentTimeMillis() + "@example.com";

        registrationPage.registerUser(
                "QA Automation",
                uniqueEmail,
                "QA Test Org",
                "StrongPass@123!",
                true,
                "United States",
                "4155552671",
                "California",
                true
        );

        // Wait for async reCAPTCHA + checking_email_existence + submission redirect or confirmation modal
        WaitUtils.getWait(getDriver()).until(d ->
                !d.getCurrentUrl().endsWith("/register")
                        || !registrationPage.getUserError().isEmpty()
                        || !d.findElements(org.openqa.selenium.By.cssSelector(".swal-modal")).isEmpty()
        );

        String postSubmitUrl = getDriver().getCurrentUrl();
        boolean navigatedAway = !postSubmitUrl.endsWith("/register");
        boolean hasLoaderModal = !getDriver().findElements(org.openqa.selenium.By.cssSelector(".swal-modal")).isEmpty();

        Assert.assertTrue(navigatedAway || hasLoaderModal,
                "Expected redirect or confirmation after valid submission, stayed at: " + postSubmitUrl
                        + " with errors: " + registrationPage.getAllVisibleErrors());
    }
}
