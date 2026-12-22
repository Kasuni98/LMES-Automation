# 🎓 Beginner's Step-by-Step Guide to Running Selenium Tests

This guide will walk you through every step needed to set up and run your Selenium automation tests.

## 📦 Part 1: Software Installation

### Step 1: Install Java JDK

1. Go to [Oracle Java Downloads](https://www.oracle.com/java/technologies/javase-downloads.html)
2. Download **Java SE Development Kit 11** or higher
3. Run the installer
4. Follow the installation wizard
5. **Verify installation:**
   - Open Command Prompt (Windows) or Terminal (Mac/Linux)
   - Type: `java -version`
   - You should see Java version information

### Step 2: Install Maven

1. Go to [Maven Downloads](https://maven.apache.org/download.cgi)
2. Download the **Binary zip archive**
3. Extract to a folder (e.g., `C:\Program Files\Maven` on Windows)
4. **Add Maven to PATH:**
   - **Windows:**
     - Right-click **This PC** → **Properties**
     - Click **Advanced system settings**
     - Click **Environment Variables**
     - Under **System Variables**, find **Path**, click **Edit**
     - Click **New** and add: `C:\Program Files\Maven\bin`
     - Click **OK** on all windows
   - **Mac/Linux:**
     - Edit `.bash_profile` or `.zshrc`
     - Add: `export PATH=/path/to/maven/bin:$PATH`
5. **Verify installation:**
   - Open a **new** Command Prompt/Terminal
   - Type: `mvn -version`
   - You should see Maven version information

### Step 3: Install IntelliJ IDEA

1. Go to [IntelliJ IDEA Downloads](https://www.jetbrains.com/idea/download/)
2. Download the **Community Edition** (free)
3. Run the installer
4. Follow the installation wizard
5. Launch IntelliJ IDEA

## 🏗️ Part 2: Setting Up the Project

### Step 1: Create Project Folder

1. Create a new folder named `selenium-login-automation` on your desktop or preferred location
2. Inside this folder, create the following structure:

```
selenium-login-automation/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│       └── java/
```

### Step 2: Copy All Project Files

1. Copy the `pom.xml` file to the root of `selenium-login-automation/`
2. Copy all Java files to their respective locations:
   - `LoginPage.java` → `src/main/java/pages/`
   - `DashboardPage.java` → `src/main/java/pages/`
   - `ConfigReader.java` → `src/main/java/utils/`
   - `DriverManager.java` → `src/main/java/utils/`
   - `TestDataProvider.java` → `src/main/java/utils/`
   - `BaseTest.java` → `src/test/java/base/`
   - `LoginTest.java` → `src/test/java/tests/`
   - `UIUXTest.java` → `src/test/java/tests/`
   - `SecurityTest.java` → `src/test/java/tests/`
3. Copy `config.properties` to `src/main/resources/`
4. Copy `testng.xml` to the root folder

### Step 3: Open Project in IntelliJ

1. Open IntelliJ IDEA
2. Click **File** → **Open**
3. Navigate to `selenium-login-automation` folder
4. Click **OK**
5. A popup will appear: "Maven build scripts found" → Click **Import**
6. Wait for IntelliJ to load the project

### Step 4: Download Dependencies

1. You'll see a progress bar at the bottom showing Maven downloading dependencies
2. This may take 5-10 minutes depending on your internet speed
3. **If auto-import doesn't work:**
   - Right-click on `pom.xml`
   - Select **Maven** → **Reload Project**
4. **Verify dependencies are downloaded:**
   - On the right side, click the **Maven** tab
   - You should see all dependencies listed under **Dependencies**

## ⚙️ Part 3: Configuring the Project

### Step 1: Update Application URL

1. In IntelliJ, navigate to: `src/main/resources/config.properties`
2. Find the line: `app.url=YOUR_APPLICATION_URL_HERE`
3. Replace with your actual application URL:
   ```properties
   app.url=https://your-actual-app.com/login
   ```

### Step 2: Update Element Locators (MOST IMPORTANT!)

**Why this step is critical:** Your application's HTML structure is unique. You must update the locators to match your application.

#### Finding Locators Using Chrome DevTools:

1. **Open your application** in Google Chrome
2. **Navigate to the login page**
3. **Open DevTools:**
   - Press `F12` OR
   - Right-click anywhere → Select **Inspect**

4. **Inspect an element (e.g., Email field):**
   - Click the **Select Element** icon (arrow in top-left of DevTools)
   - Click on the email input field in your page
   - The HTML for that element will be highlighted in DevTools

5. **Copy the locator:**
   - Right-click the highlighted HTML
   - Hover over **Copy**
   - Select **Copy selector** (this gives you the CSS selector)

**Example:**
Let's say your email field HTML looks like this:
```html
<input type="email" id="userEmail" class="form-control">
```

You can use any of these locators:
```java
By.id("userEmail")                    // Best option
By.className("form-control")
By.cssSelector("#userEmail")
By.cssSelector("input[type='email']")
```

#### Update LoginPage.java Locators:

1. Open: `src/main/java/pages/LoginPage.java`
2. Find the locator declarations (around line 15):

```java
// BEFORE (default values)
private By emailField = By.id("email");
private By passwordField = By.id("password");
private By loginButton = By.id("loginButton");
```

3. Replace with your actual locators:

```java
// AFTER (your actual locators)
private By emailField = By.id("userEmail");              // ← Change this
private By passwordField = By.id("userPassword");        // ← Change this
private By loginButton = By.className("btn-primary");    // ← Change this
private By otpField = By.id("otpInput");                 // ← Change this
private By verifyOtpButton = By.id("verifyButton");      // ← Change this
```

**Repeat for ALL locators in LoginPage.java**

#### Update DashboardPage.java Locators:

1. Open: `src/main/java/pages/DashboardPage.java`
2. Update locators based on your dashboard page elements

### Step 3: Verify Configuration

1. Open `config.properties` and verify all settings:
```properties
app.url=https://your-app.com/login    ✓ Your actual URL
browser=chrome                         ✓ Correct
valid.otp=293708                       ✓ Correct
app.timeout=10                         ✓ Can increase if needed
```

## 🚀 Part 4: Running Your First Test

### Option A: Run a Single Test Method (Recommended for first time)

1. Open `src/test/java/tests/LoginTest.java`
2. Find the method `testLoginPageElements()`
3. Right-click on the method name
4. Select **Run 'testLoginPageElements()'**
5. Watch the test execute! A Chrome browser will open automatically

**What should happen:**
- Chrome browser opens
- Navigates to your login page
- Checks if email field, password field, and login button exist
- Browser closes
- Test results appear in the **Run** tab at the bottom

### Option B: Run All Tests in One Class

1. Open `LoginTest.java`
2. Right-click anywhere in the file
3. Select **Run 'LoginTest'**
4. All tests in that class will run

### Option C: Run All Tests

1. Right-click on `testng.xml` in the project root
2. Select **Run 'testng.xml'**
3. All test classes will run sequentially

## 📊 Part 5: Viewing Test Results

### Viewing ExtentReports (Pretty HTML Report)

1. After tests finish, navigate to: `test-output/ExtentReport.html`
2. Right-click on the file
3. Select **Open in** → **Browser** → **Chrome**
4. You'll see a beautiful report with:
   - Dashboard with statistics
   - Individual test results
   - Screenshots of failures
   - Test steps
   - Execution time

### Viewing TestNG Reports

1. Navigate to: `test-output/index.html`
2. Right-click → **Open in** → **Browser**
3. View standard TestNG reports

### Viewing Screenshots

1. If any test fails, a screenshot is automatically captured
2. Navigate to: `screenshots/` folder
3. Open the PNG files to see what went wrong

## 🐛 Part 6: Common Issues and Solutions

### Issue 1: "Cannot resolve symbol" errors

**Cause:** Maven dependencies not imported

**Solution:**
1. Right-click on `pom.xml`
2. Select **Maven** → **Reload Project**
3. Wait for dependencies to download
4. If still not working:
   - Click **File** → **Invalidate Caches**
   - Check **Invalidate and Restart**

### Issue 2: Tests fail with "Element not found"

**Cause:** Locators in code don't match your application

**Solution:**
1. Verify you updated ALL locators in `LoginPage.java`
2. Use Chrome DevTools to inspect elements
3. Make sure locators are correct
4. Try increasing timeout in `config.properties`:
   ```properties
   app.timeout=20
   ```

### Issue 3: Browser doesn't open

**Cause:** WebDriver issue

**Solution:**
1. Check your internet connection (WebDriverManager needs it first time)
2. Try clearing Maven cache:
   - Delete folder: `C:\Users\YourName\.m2\repository` (Windows)
   - Delete folder: `~/.m2/repository` (Mac/Linux)
3. Run: `mvn clean install -U`

### Issue 4: Tests pass but nothing visible happened

**Cause:** Tests running in headless mode or too fast

**Solution:**
1. Verify `config.properties`:
   ```properties
   headless=false
   ```
2. Add sleep statements to slow down execution (for debugging):
   ```java
   Thread.sleep(2000); // Wait 2 seconds
   ```

### Issue 5: Application URL not configured

**Cause:** Forgot to update config.properties

**Solution:**
1. Open `src/main/resources/config.properties`
2. Update:
   ```properties
   app.url=https://your-actual-application.com/login
   ```

## 🎯 Part 7: Understanding the Code

### What is Page Object Model (POM)?

Instead of writing locators and actions in test methods, we separate them:

**LoginPage.java** = All login page elements and actions
```java
loginPage.enterEmail("test@email.com");
loginPage.clickLoginButton();
```

**LoginTest.java** = Test logic only
```java
@Test
public void testLogin() {
    loginPage.enterEmail("test@email.com");
    loginPage.enterPassword("password");
    loginPage.clickLoginButton();
    Assert.assertTrue(dashboardPage.isDisplayed());
}
```

### What is DataProvider?

Instead of writing same test multiple times, DataProvider provides different test data:

```java
@Test(dataProvider = "validUsers")
public void testLogin(String email, String password, String dashboard) {
    // This test runs 4 times with different users automatically!
}
```

### What are Assertions?

Assertions verify expected results:

```java
Assert.assertTrue(condition, "Error message if fails");
Assert.assertEquals(actual, expected, "Error message");
Assert.assertFalse(condition, "Error message");
```

## 📚 Part 8: Next Steps

### 1. Learn to Add New Tests

Create a new test method in `LoginTest.java`:

```java
@Test(priority = 99, description = "My custom test")
public void testMyCustomScenario() {
    extentTest = extentReports.createTest("My Test", "Test description");
    
    logStep("Step 1: Do something");
    loginPage.enterEmail("test@email.com");
    
    logStep("Step 2: Verify something");
    Assert.assertTrue(loginPage.isEmailFieldDisplayed());
    
    logPass("Test completed successfully");
}
```

### 2. Learn to Add New Page Objects

If you need to test a new page:

1. Create `NewPage.java` in `src/main/java/pages/`
2. Follow the same pattern as `LoginPage.java`
3. Initialize it in `BaseTest.java`:
   ```java
   protected NewPage newPage;
   newPage = new NewPage(driver);
   ```

### 3. Run Tests from Command Line

```bash
# Navigate to project folder
cd selenium-login-automation

# Run all tests
mvn clean test

# Run specific test class
mvn test -Dtest=LoginTest

# Run specific test method
mvn test -Dtest=LoginTest#testLoginPageElements
```

### 4. Learn Advanced Features

- **Parallel execution**: Update `testng.xml` with `parallel="tests"`
- **Data from Excel**: Add Apache POI code to read Excel files
- **Database validation**: Add JDBC code to verify database
- **API integration**: Add REST Assured for API testing

## 🎓 Learning Resources

1. **Selenium**
   - Official Docs: https://www.selenium.dev/documentation/
   - Tutorial: https://www.guru99.com/selenium-tutorial.html

2. **TestNG**
   - Official Docs: https://testng.org/doc/

3. **Java Basics**
   - W3Schools: https://www.w3schools.com/java/
   - Oracle Tutorials: https://docs.oracle.com/javase/tutorial/

4. **Maven**
   - Maven in 5 Minutes: https://maven.apache.org/guides/getting-started/maven-in-five-minutes.html

## ✅ Checklist Before Running Tests

- [ ] Java JDK installed and verified (`java -version`)
- [ ] Maven installed and verified (`mvn -version`)
- [ ] IntelliJ IDEA installed
- [ ] Project opened in IntelliJ
- [ ] Maven dependencies downloaded (check Maven tab)
- [ ] `config.properties` updated with your application URL
- [ ] ALL locators in `LoginPage.java` updated
- [ ] ALL locators in `DashboardPage.java` updated
- [ ] Chrome browser installed
- [ ] Internet connection active (for first run)

## 🤝 Getting Help

If you're stuck:
1. Check error messages carefully
2. Read the error in the **Run** tab at the bottom
3. Check if locators are correct using Chrome DevTools
4. Verify all configuration is correct
5. Try running just one simple test first

---

**You're all set! Good luck with your automation testing! 🚀**

Remember: Every expert was once a beginner. Take it one step at a time!
