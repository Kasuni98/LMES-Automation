# LMES-Automation
LMES is a QA automation project for Lanka Hospitals Corporation PLC’s Medical Examination Platform. It supports Admin, Help Desk, Doctor, and External Organization roles in managing patient registration, medical examinations, and dynamic forms. This repository contains Selenium scripts for automating key workflows and validating functionality.
# LMES Medical Examination Automation – Selenium WebDriver

A Java-based Selenium WebDriver automation framework for validating key workflows of the **Medical Examination Automation Platform (LMES)** developed for **Lanka Hospitals Corporation PLC**.

The platform supports the medical examination lifecycle, including examinee registration, examination setup and management, doctor-related workflows, external organization operations, and role-based access. This repository contains automated UI tests designed to validate important functional, usability, and security-related behaviours across the application.

The framework uses the **Page Object Model (POM)** with **TestNG** for test execution and **ExtentReports** for execution reporting.

> **Note:** This repository contains automation code for a specific application environment. A valid application URL, authorized test accounts, OTP configuration, and compatible test data are required to execute the tests. So, This repository does not contain any real user credentials, OTPs, patient information, or confidential application URLs. All sensitive information has been excluded to maintain data privacy, security, and confidentiality.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Technology Stack](#technology-stack)
- [Automation Coverage](#automation-coverage)
- [Framework Design](#framework-design)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [Running the Tests](#running-the-tests)
- [Test Reports and Screenshots](#test-reports-and-screenshots)
- [Browser Support](#browser-support)
- [Test Data and Security](#test-data-and-security)
- [Troubleshooting](#troubleshooting)
- [Future Improvements](#future-improvements)
- [Author](#author)

---

## Project Overview

The Medical Examination Automation Platform digitizes medical examination-related operations and provides role-specific functionality for different categories of users.

The automation framework is intended to verify important user journeys and application behaviour, including:

- Authentication and OTP verification.
- Role-based navigation and access.
- Examinee registration and record management.
- Examination creation, assignment, search, and filtering.
- Doctor profile and examination-related workflows.
- External organization management and examination lookup.
- Form validation, navigation, and responsive UI behaviour.
- Security-related input and session scenarios.

The tests are organized into reusable page classes and TestNG test classes to make the framework easier to maintain and extend.

---

## Technology Stack

| Technology / Tool | Purpose |
|---|---|
| Java 11+ | Programming language |
| Selenium WebDriver 4.28.0 | Browser automation |
| TestNG 7.8.0 | Test organization and execution |
| Apache Maven | Dependency and build management |
| WebDriverManager 5.6.3 | Browser driver setup |
| ExtentReports 5.1.1 | HTML test reporting |
| Apache POI 5.2.5 | Excel file handling support |
| Log4j 2.22.1 | Logging support |
| iText 5.5.13.3 | PDF report generation support |
| IntelliJ IDEA | Recommended development environment |
| Google Chrome / Firefox / Microsoft Edge | Supported browsers in the driver manager |

---

## Automation Coverage

The repository contains test classes covering the following application areas.

### 1. Authentication and Login

- Login page element validation.
- Successful login flow.
- Invalid credential handling.
- OTP verification, including invalid and empty OTP scenarios.
- Email field validation.
- Password masking.
- Forgot password link validation.
- Login form validation and flow transitions.

### 2. User Management

- User invitation and role selection.
- Resending and revoking invitations.
- Updating user roles.
- Email and name field validation.
- Search and tab behaviour.
- User count and list validation.
- Negative scenarios and access-control checks.

### 3. Examinee Registration

- Examinee list and registration form validation.
- Successful registration scenarios.
- Registration with different examinee details.
- Required field validation.
- Date of birth and phone number validation.
- Duplicate NIC validation.
- Search and pagination.
- Cancel and end-to-end registration flows.

### 4. Examination Management

- Examination list navigation.
- Examinee search and status filtering.
- Date filtering and clearing filters.
- Starting a new examination.
- Examination creation.
- Assigning doctors to examination sections.
- Required selection and validation scenarios.
- Table, navigation, and responsive UI checks.

### 5. Doctor Workflows

- Doctor examination list navigation.
- Examination type selection.
- Examination table and reference number validation.
- Search and combined filter scenarios.
- Examination status and date filtering.
- Doctor profile information validation.
- Profile editing and field validation.
- Data persistence checks.

### 6. External Organization Workflows

- External organization creation and management.
- Required field and duplicate name validation.
- Examination type selection.
- Search and list validation.
- External organization examination lookup.
- Passport number validation.
- Filter and reset functionality.
- Navigation, session, and responsive UI checks.

### 7. UI/UX Validation

- Page element and placeholder validation.
- Responsive layout checks.
- Button states and navigation.
- Error message visibility.
- Table and pagination behaviour.
- Page load checks.
- Keyboard navigation and accessibility-related checks.

### 8. Security-Oriented Checks

- SQL injection input scenarios.
- Cross-site scripting (XSS) input scenarios.
- Password masking.
- OTP validation and handling.
- Session management.
- Browser history behaviour after authentication.
- Cookie and HTTPS-related checks.
- CSRF and rate-limiting scenarios.

Security-related UI automation checks do not replace dedicated penetration testing or a professional security assessment.

---

## Framework Design

The project follows the **Page Object Model (POM)** design pattern.

- **Page classes:** Store page locators and reusable page-level actions.
- **Test classes:** Contain test scenarios and assertions for application workflows.
- **Base test:** Provides shared test setup and teardown.
- **Utilities:** Handle browser configuration, configuration properties, and reporting.
- **TestNG:** Organizes test methods and suite execution.
- **Test listener:** Supports test execution event handling and reporting.

This separation helps reduce duplicated code and makes test maintenance more manageable when the application UI changes.

---

## Project Structure

```text
lmes-lhp-selenium-automation/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── pages/
│   │   │   │   ├── DashboardPage.java
│   │   │   │   ├── DoctorExaminationPage.java
│   │   │   │   ├── DoctorProfilePage.java
│   │   │   │   ├── ExaminationPage.java
│   │   │   │   ├── ExamineePage.java
│   │   │   │   ├── ExternalOrganizationExaminationPage.java
│   │   │   │   ├── ExternalOrganizationPage.java
│   │   │   │   ├── LoginPage.java
│   │   │   │   └── UserManagementPage.java
│   │   │   │
│   │   │   └── utils/
│   │   │       ├── ConfigReader.java
│   │   │       ├── DriverManager.java
│   │   │       └── ExtentManager.java
│   │   │
│   │   └── resources/
│   │       └── config.properties
│   │
│   └── test/
│       └── java/
│           ├── base/
│           │   └── BaseTest.java
│           │
│           ├── listeners/
│           │   └── TestListener.java
│           │
│           ├── tests/
│           │   ├── DoctorExaminationTest.java
│           │   ├── DoctorProfileTest.java
│           │   ├── ExaminationTest.java
│           │   ├── ExamineeRegistrationTest.java
│           │   ├── ExternalOrganizationExaminationTest.java
│           │   ├── ExternalOrganizationTest.java
│           │   ├── LoginTest.java
│           │   ├── SecurityTest.java
│           │   ├── UIUXTest.java
│           │   └── UserManagementTest.java
│           │
│           └── utils/
│               └── TestDataProvider.java
│
├── screenshots/
├── test-output/
├── pom.xml
├── testng.xml
└── README.md
```

*Generated reports and screenshots may be created during test execution. The exact output depends on the configured reporting and listener implementation.*

---

## Prerequisites

Install the following before running the automation suite:

1. **Java Development Kit (JDK) 11 or later**
   - Verify installation:
   ```bash
   java -version
   ```

2. **Apache Maven**
   - Verify installation:
   ```bash
   mvn -version
   ```

3. **A supported browser**
   - Google Chrome
   - Mozilla Firefox
   - Microsoft Edge

4. **An IDE or code editor**
   - IntelliJ IDEA is recommended.

5. **Application access**
   - A valid test environment URL.
   - Authorized test user accounts and required OTP access.
   - Test data suitable for the selected test scenarios.

---

## Getting Started

### 1. Clone the Repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
```

Navigate to the project directory:

```bash
cd lmes-lhp-selenium-automation
```

Replace `<YOUR_GITHUB_REPOSITORY_URL>` with the repository URL.

### 2. Open the Project

Open the project folder in IntelliJ IDEA and allow Maven to import the dependencies defined in `pom.xml`.

### 3. Install Dependencies

Run:

```bash
mvn clean install
```

To compile the project without executing tests:

```bash
mvn clean test-compile
```

---

## Configuration

The framework reads application and browser settings from:

```text
src/main/resources/config.properties
```

Create this file locally if it is not included in the repository. Use the following as a template and adjust the values to match your authorized test environment:

```properties
# Application Configuration
app.url=https://your-test-environment-url
app.timeout=10

# Browser Configuration
browser=chrome
headless=false

# Test Data
valid.otp=YOUR_TEST_OTP

# Reporting
report.path=./test-output/reports/
screenshot.path=./screenshots/

# Window Size for Responsive Testing
desktop.width=1920
desktop.height=1080
tablet.width=768
tablet.height=1024
mobile.width=375
mobile.height=812

# Admin Credentials
admin.email=YOUR_ADMIN_TEST_EMAIL
admin.password=YOUR_ADMIN_TEST_PASSWORD

# External Organization Credentials
ext_org.email=YOUR_ORGANIZATION_TEST_EMAIL
ext_org.password=YOUR_ORGANIZATION_TEST_PASSWORD
ext_org.otp=YOUR_ORGANIZATION_TEST_OTP
ext_org.examination.url=https://your-test-environment-url
```

**Important configuration notes:**

- Use only authorized, non-production test accounts.
- Do not commit real usernames, passwords, OTPs, patient details, or private environment URLs.
- Keep `config.properties` out of version control if it contains environment-specific or sensitive values.
- Add a safe template such as `config.properties.example` to the repository instead.
- Ensure the configured OTP and test data are valid for the environment before execution.

---

## Running the Tests

### Run the Configured TestNG Suite

The project uses `testng.xml` to define the configured test suite.

```bash
mvn clean test
```

The suite XML specifies the test classes and methods included in that suite. Check `testng.xml` when adding new test classes or methods to suite execution.

### Run a Specific Test Class

Use Maven Surefire's `-Dtest` option. For example:

```bash
mvn -Dtest=LoginTest test
```

Other examples:

```bash
mvn -Dtest=ExamineeRegistrationTest test
mvn -Dtest=ExaminationTest test
mvn -Dtest=DoctorProfileTest test
mvn -Dtest=ExternalOrganizationTest test
mvn -Dtest=SecurityTest test
```

### Run Tests from IntelliJ IDEA

1. Open the required test class under `src/test/java/tests/`.
2. Right-click the class or an individual `@Test` method.
3. Select **Run**.
4. Review the execution results in the Run window.

### Headless Execution

The Chrome, Firefox, and Edge driver configuration reads the `headless` property from `config.properties`.

```properties
headless=true
```

Set it to `false` to run with a visible browser window.

---

## Test Reports and Screenshots

The framework integrates **ExtentReports** to generate HTML execution reports.

After test execution, check:

```text
test-output/
```

The ExtentReports implementation creates timestamped report directories under:

```text
test-output/reports/
```

The HTML report is named:

```text
Automation_Report.html
```

Open the generated HTML file in a browser to review the available test execution details.

Screenshots are also used by the reporting and test-support utilities. Check the configured screenshot directory and the generated report directory for available captures.

> Report and screenshot output can vary depending on the test listener, execution result, and current configuration.

---

## Browser Support

The WebDriver manager contains configuration for:

| Browser | Configuration value |
|---|---|
| Google Chrome | `chrome` |
| Mozilla Firefox | `firefox` |
| Microsoft Edge | `edge` |

Set the required browser in `config.properties`:

```properties
browser=chrome
```

WebDriverManager is used to help configure the corresponding browser driver. Browser versions and local environment compatibility can still affect execution.

---

## Test Data and Security

This project is intended for authorized QA testing only.

Before publishing or sharing the repository:

- Remove real credentials and OTP values from configuration files.
- Do not include real patient or medical information.
- Do not publish confidential application URLs or internal environment details.
- Review screenshots, HTML reports, logs, and test output for sensitive data.
- Use dedicated test accounts and synthetic test data.
- Keep local configuration files out of Git using `.gitignore`.

Suggested `.gitignore` entries:

```gitignore
# Local environment configuration
src/main/resources/config.properties

# Build output
target/

# Test reports and generated output
test-output/
screenshots/

# IDE files
.idea/
.vscode/

# Operating system files
.DS_Store
Thumbs.db
```

If credentials have already been committed to a Git repository, removing them from the latest commit is not sufficient. Rotate or invalidate the exposed credentials and review the repository history.

---

## Troubleshooting

### Maven dependency issues

Try:

```bash
mvn clean install -U
```

Check your internet connection and Maven configuration if dependencies cannot be downloaded.

### Browser driver issues

- Confirm that the browser is installed.
- Check that the installed browser version is supported by the available driver.
- Confirm that WebDriverManager can access the internet to resolve drivers.
- Review the console output for driver initialization errors.

### Element not found

- Confirm that the application is accessible.
- Verify the locator in the relevant page class.
- Inspect the current application DOM using browser Developer Tools.
- Check whether the element is inside an iframe or appears after an asynchronous operation.
- Review the configured timeout and wait strategy.

### Login or OTP failures

- Confirm that the test account is active and authorized.
- Check that the configured OTP mechanism and test data are valid.
- Ensure the application environment is available.
- Avoid reusing expired or environment-specific OTP values.

### Test data conflicts

Some scenarios create or update application records. Use suitable test data, check whether records already exist, and restore modified data when required.

---

## Future Improvements

Potential areas for extending the framework include:

- Centralized environment and secret management.
- More reusable explicit wait utilities.
- Expanded cross-browser execution.
- CI/CD integration.
- Parallel execution after test isolation is established.
- Improved test data creation and cleanup.
- Consolidated execution dashboards and trend reporting.
- Additional API-level and accessibility testing.

---

## Author

**Kasuni Nanayakkara**  
Software Quality Assurance Engineer

---

*Project: Medical Examination Automation Platform (LMES)*  
*Automation: Selenium WebDriver | Java | TestNG | Maven*

## Project Association

This project was developed as part of the QA automation activities associated with **Novestra (Pvt) Ltd**, for the Medical Examination Automation Platform developed for **Lanka Hospitals Corporation PLC**.
