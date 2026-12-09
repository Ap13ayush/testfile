# XTEN-AV Registration Page Test Automation

Automated UI and validation test suite for the multi-step Registration Page at `https://datadog.xtenav.com/register`, built with **Java**, **Selenium WebDriver**, **TestNG**, **WebDriverManager**, and **Maven** using the **Page Object Model (POM)** pattern.

## Tech Stack

- **Language**: Java (compiled with `maven.compiler.release` `21`, verified on OpenJDK `25.0.5.1`)
- **Automation**: Selenium `4.54.0`
- **Test Framework**: TestNG `7.12.0`
- **Driver Management**: WebDriverManager `6.4.1` (Chrome)
- **Build Tool**: Apache Maven `3.9.16`
- **Design Pattern**: Page Object Model (POM)

## Project Structure

```text
.
├── pom.xml
├── testng.xml
├── .gitignore
└── src
    └── test
        └── java
            └── com
                └── ayush
                    ├── base
                    │   └── BaseTest.java          # WebDriver lifecycle, ChromeOptions, headless toggle
                    ├── pages
                    │   └── RegistrationPage.java  # Step 1 & Step 2 locators, actions, error getters
                    ├── tests
                    │   ├── RegistrationTests.java # Functional, UI, and negative validation tests
                    │   └── SampleSeleniumTest.java
                    └── utils
                        ├── ScreenshotUtils.java   # Captures PNG screenshots on test pass/failure
                        ├── TestListener.java      # TestNG listener generating HTML report + screenshots
                        └── WaitUtils.java         # Explicit WebDriverWait helpers (no Thread.sleep)
```

## Covered Test Scenarios (`RegistrationTests`)

1. **Initial UI & Password Toggle** (`testInitialUiAndPasswordVisibilityToggle`) — verifies Step 1 is active, Step 2 is hidden, `Continue` starts disabled, and password eye icon toggles input `type` between `password` and `text`.
2. **Empty Form Submission** (`testEmptyFormSubmissionStaysOnStep1`) — verifies `Continue` stays disabled and user remains on Step 1.
3. **Invalid Email Validation** (`testInvalidEmailValidation`) — verifies invalid email format triggers `"Please enter a valid email address"` and prevents advancing to Step 2.
4. **Weak Password Validation** (`testWeakPasswordValidation`) — verifies password complexity error (`8–20` chars, uppercase, lowercase, digit, special character).
5. **Empty Password Validation** (`testEmptyPasswordValidation`) — verifies `"Password is required"`.
6. **Name URL Rejection** (`testNameUrlRejectionValidation`) — verifies domain/URL input triggers `"URLs and domain extensions (like .com) are not allowed."`.
7. **Terms & Conditions Unchecked** (`testTermsNotAcceptedPreventsProceeding`) — verifies `Continue` remains disabled and user stays on Step 1.
8. **Step 2 Phone Number Validation** (`testPhoneNumberValidationOnStep2`) — verifies empty phone (`"Please enter contact number"`), short phone `< 6` digits (`"Please enter a valid contact number"`), and sequential digits (`"1234567890"`).
9. **Country, Dial Code, State & Go Back** (`testStep2CountryStateSelectionAndGoBack`) — verifies Select2 Country/State selection, dial code update (`+91` for India), SMS opt-in checkbox, and `Go back` navigation to Step 1.
10. **Positive Registration Flow** (`testValidRegistrationFlow`) — submits valid Step 1 and Step 2 details and verifies post-submit redirect or confirmation modal.

> **AUT notes:** The live page at `https://datadog.xtenav.com/register` does not include Gender or Confirm Password fields. Step 1 validates Name, Email, Organization name, Password, and Terms & Conditions; Step 2 validates Country, Phone Number (`6–15` non-sequential digits client-side), State, and optional SMS opt-in.

## Running the Tests

Run all commands from the repository root (`/home/ayush/Desktop/testfile`). If `mvn` is not on your `PATH`, use `/home/ayush/.local/bin/mvn` (or run `export PATH="$HOME/.local/bin:$PATH"`).

### Headless Mode (Default)
```bash
/home/ayush/.local/bin/mvn clean test
```

### Headed Mode (Visible Chrome Window)
```bash
/home/ayush/.local/bin/mvn clean test -Dheadless=false
```

### Single Test Method
```bash
/home/ayush/.local/bin/mvn test -Dtest=RegistrationTests#testValidRegistrationFlow -Dheadless=false
```

## Viewing HTML Reports & Screenshots

After running `mvn test`, reports and screenshots are generated under `target/`:

- **Custom HTML Report** (with pass & failure screenshot links): `target/reports/test-report.html`
- **TestNG Emailable Summary**: `target/surefire-reports/emailable-report.html`
- **TestNG Full Suite Report**: `target/surefire-reports/index.html`
- **Passed Test Screenshots**: `target/screenshots/passed/`
- **Failed Test Screenshots**: `target/screenshots/failed/`

Open directly in a browser:
```bash
xdg-open target/reports/test-report.html
```

Or serve `target/` locally:
```bash
python3 -m http.server 8000 --directory target
```
Then open `http://localhost:8000/reports/test-report.html` or `http://localhost:8000/surefire-reports/emailable-report.html`.
