# Selenium Login Automation Framework

A comprehensive Selenium automation framework for testing login functionality with support for multiple user types, OTP verification, and extensive test coverage.

## 📋 Table of Contents
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [Configuration](#configuration)
- [Updating Locators](#updating-locators)
- [Running Tests](#running-tests)
- [Test Coverage](#test-coverage)
- [Viewing Reports](#viewing-reports)
- [Troubleshooting](#troubleshooting)

## 🔧 Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK) 11 or higher**
   - Download from: https://www.oracle.com/java/technologies/javase-downloads.html
   - Verify installation: `java -version`

2. **Apache Maven**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **IntelliJ IDEA** (or any Java IDE)
   - Download from: https://www.jetbrains.com/idea/download/

4. **Google Chrome Browser** (or Firefox/Edge)

## 📁 Project Structure

```
selenium-login-automation/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── pages/
│   │   │   │   ├── LoginPage.java          # Login page object
│   │   │   │   └── DashboardPage.java      # Dashboard page object
│   │   │   └── utils/
│   │   │       ├── ConfigReader.java       # Configuration reader
│   │   │       ├── DriverManager.java      # WebDriver manager
│   │   │       └── TestDataProvider.java   # Test data provider
│   │   └── resources/
│   │       └── config.properties           # Configuration file
│   └── test/
│       └── java/
│           ├── base/
│           │   └── BaseTest.java           # Base test class
│           └── tests/
│               ├── LoginTest.java          # Functional tests
│               ├── UIUXTest.java           # UI/UX tests
│               └── SecurityTest.java       # Security tests
├── test-output/                            # Test reports
├── screenshots/                            # Failure screenshots
├── pom.xml                                 # Maven configuration
├── testng.xml                              # TestNG suite configuration
└── README.md                               # This file
```

## 🚀 Setup Instructions

### Step 1: Clone or Download the Project

1. Save all the project files in a directory named `selenium-login-automation`

### Step 2: Open Project in IntelliJ IDEA

1. Open IntelliJ IDEA
2. Click **File** → **Open**
3. Navigate to the `selenium-login-automation` folder
4. Click **OK**
5. Wait for IntelliJ to import the Maven project

### Step 3: Download Dependencies

1. IntelliJ will automatically detect the `pom.xml` file
2. A popup will appear asking to import Maven project - click **Import**
3. Wait for Maven to download all dependencies (this may take a few minutes)
4. You can also manually trigger this by right-clicking `pom.xml` → **Maven** → **Reload Project**

### Step 4: Verify Project Setup

1. Right-click on `pom.xml`
2. Select **Maven** → **Reload Project**
3. Wait for all dependencies to download
4. Check that no errors appear in the **Maven** tab

## ⚙️ Configuration

### Update config.properties

Navigate to `src/main/resources/config.properties` and update:

```properties
# IMPORTANT: Update this with your actual application URL
app.url=YOUR_APPLICATION_URL_HERE

# Browser configuration
browser=chrome
headless=false

# Test Data
valid.otp=293708

# Timeout settings
app.timeout=10
```

### Update Test Locators

⚠️ **CRITICAL STEP**: You must update the element locators in the page objects to match your application.

#### 1. Update LoginPage.java

Open `src/main/java/pages/LoginPage.java` and update these locators:

```java
// Find the actual locators from your application using Chrome DevTools
private By emailField = By.id("email");              // Change this
private By passwordField = By.id("password");        // Change this
private By loginButton = By.id("loginButton");       // Change this
private By otpField = By.id("otp");                  // Change this
private By verifyOtpButton = By.id("verifyOtp");     // Change this
private By errorMessage = By.className("error-message"); // Change this
```

**How to find locators:**
1. Open your application in Chrome
2. Right-click on an element (e.g., email field) → **Inspect**
3. In DevTools, right-click the highlighted HTML → **Copy** → **Copy selector**
4. Update the locator in the code

**Example:**
```java
// If your email field has id="userEmail"
private By emailField = By.id("userEmail");

// If your login button has class="btn-login"
private By loginButton = By.className("btn-login");

// If your element doesn't have id or class, use CSS selector or XPath
private By loginButton = By.cssSelector("button[type='submit']");
private By loginButton = By.xpath("//button[text()='Login']");
```

#### 2. Update DashboardPage.java

Open `src/main/java/pages/DashboardPage.java` and update:

```java
private By dashboardTitle = By.className("dashboard-title");
private By dashboardContainer = By.className("dashboard-container");
// Update these based on your dashboard elements
```

## 🏃 Running Tests

### Option 1: Run All Tests via TestNG XML

1. Right-click on `testng.xml`
2. Select **Run 'testng.xml'**

### Option 2: Run Individual Test Classes

1. Navigate to `src/test/java/tests/`
2. Right-click on a test class (e.g., `LoginTest.java`)
3. Select **Run 'LoginTest'**

### Option 3: Run Specific Test Methods

1. Open a test class
2. Right-click on a specific `@Test` method
3. Select **Run '[method name]'**

### Option 4: Run via Maven Command

Open Terminal in IntelliJ and run:

```bash
mvn clean test
```

## 📊 Test Coverage

### 1. Functional Tests (LoginTest.java)
- ✅ Verify login page elements
- ✅ Successful login for all 4 user types
- ✅ Invalid credentials (7 scenarios)
- ✅ Invalid OTP
- ✅ Empty OTP
- ✅ Email format validation
- ✅ Password masking
- ✅ Forgot password link
- ✅ Complete login flow
- ✅ Empty fields validation
- ✅ OTP numeric validation
- ✅ OTP length validation

### 2. UI/UX Tests (UIUXTest.java)
- ✅ Responsive design (Desktop, Laptop, Tablet, Mobile)
- ✅ UI consistency
- ✅ Placeholder text
- ✅ Login flow transitions
- ✅ Tab navigation
- ✅ Error message display
- ✅ Button states
- ✅ Page load performance
- ✅ Multiple screen resolutions
- ✅ Accessibility features

### 3. Security Tests (SecurityTest.java)
- ✅ SQL Injection prevention
- ✅ XSS attack prevention
- ✅ Password masking
- ✅ OTP security
- ✅ HTTPS protocol
- ✅ Account lockout
- ✅ Session management
- ✅ Browser history security
- ✅ CSRF protection
- ✅ Input validation
- ✅ Cookie security
- ✅ Rate limiting

## 📈 Viewing Reports

### ExtentReports

After test execution:

1. Navigate to `test-output/ExtentReport.html`
2. Right-click → **Open in Browser**
3. View detailed test results with:
   - Test execution summary
   - Pass/Fail status
   - Screenshots for failed tests
   - Execution time
   - Test steps

### TestNG Reports

1. Navigate to `test-output/index.html`
2. Right-click → **Open in Browser**
3. View TestNG HTML report

### Failed Test Screenshots

Failed test screenshots are saved in: `screenshots/`

## 🛠️ Troubleshooting

### Issue 1: Dependencies Not Downloaded

**Solution:**
```bash
mvn clean install -U
```

### Issue 2: WebDriver Error

**Error:** `WebDriver executable not found`

**Solution:**
- The framework uses WebDriverManager which auto-downloads drivers
- Ensure you have internet connection
- If issue persists, manually download ChromeDriver from: https://chromedriver.chromium.org/

### Issue 3: Element Not Found

**Error:** `NoSuchElementException`

**Solution:**
1. Verify locators in LoginPage.java and DashboardPage.java match your application
2. Use Chrome DevTools to inspect elements
3. Increase timeout in config.properties: `app.timeout=20`

### Issue 4: Tests Running in Wrong Browser

**Solution:**
Update `config.properties`:
```properties
browser=chrome  # or firefox, edge
```

### Issue 5: Application URL Not Set

**Error:** Tests fail to navigate to application

**Solution:**
Update `config.properties`:
```properties
app.url=https://your-actual-application-url.com
```

## 🔍 Finding Element Locators

### Using Chrome DevTools:

1. Open your application in Chrome
2. Press `F12` or right-click → **Inspect**
3. Click the **Select Element** tool (top-left of DevTools)
4. Click on the element you want to locate
5. In the Elements tab, the HTML will be highlighted
6. Right-click the highlighted HTML → **Copy** → Choose:
   - **Copy selector** (for CSS selector)
   - **Copy XPath** (for XPath)

### Common Locator Strategies:

```java
// By ID (Best - if available)
By.id("email")

// By Name
By.name("username")

// By Class Name
By.className("login-btn")

// By CSS Selector
By.cssSelector("input[type='email']")
By.cssSelector(".form-control.email-input")

// By XPath
By.xpath("//input[@id='email']")
By.xpath("//button[contains(text(), 'Login')]")

// By Link Text
By.linkText("Forgot Password?")

// By Partial Link Text
By.partialLinkText("Forgot")
```

## 📝 Test Data

### User Credentials:

```java
1. Admin User:
   Email: kasuninanayakkara1@gmail.com
   Password: 9Lk9Kn#r@2
   Dashboard: Admin Dashboard

2. Help Desk User:
   Email: kasuninanayakkara777@gmail.com
   Password: 9Lk9Kn#r@2
   Dashboard: Help Desk Dashboard

3. Doctor User:
   Email: kaznynanayakkara285@gmail.com
   Password: 9Lk9Kn#r@2
   Dashboard: Doctor Dashboard

4. Organization User:
   Email: vidurangachathura@gmail.com
   Password: 9Lk9Kn#r@2
   Dashboard: Organization Dashboard
```

### Valid OTP: `293708`

## 🎯 Best Practices Used

1. **Page Object Model (POM)**: Separates page elements and actions
2. **Data-Driven Testing**: Uses TestNG DataProvider
3. **Reusable Components**: BaseTest class with common setup
4. **Explicit Waits**: WebDriverWait for better synchronization
5. **ExtentReports**: Beautiful HTML reports with screenshots
6. **Configuration Management**: Properties file for easy configuration
7. **Screenshot on Failure**: Automatic screenshot capture
8. **Parallel Execution Ready**: TestNG XML supports parallel execution

## 📚 Additional Resources

- [Selenium Documentation](https://www.selenium.dev/documentation/)
- [TestNG Documentation](https://testng.org/doc/documentation-main.html)
- [ExtentReports Documentation](https://www.extentreports.com/)
- [Maven Documentation](https://maven.apache.org/guides/)

## 🤝 Support

If you encounter any issues:
1. Check the Troubleshooting section
2. Verify all locators are correctly updated
3. Ensure config.properties has the correct application URL
4. Check that all Maven dependencies are downloaded

---

**Happy Testing! 🚀**
