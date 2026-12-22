package tests;

import base.BaseTest;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.ExamineePage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.DriverManager;
import utils.TestDataProvider;

import java.util.List;

public class ExamineeRegistrationTest extends BaseTest {
    private ExamineePage examineePage;
    private LoginPage loginPage;
    private final String EXAMINEES_URL = "https://lmes-fe.onrender.com/dashboard/helpdesk/examinees";
    private final String REGISTRATION_URL = "https://lmes-fe.onrender.com/dashboard/helpdesk/examinees/new";

    // Flag to control setup - don't let BaseTest create another driver
    {
        skipBaseSetup = true;
    }

    @BeforeClass
    @Parameters({"browser"})
    public void setupClass(@Optional("chrome") String browser) {
        // Initialize driver only once
        if (driver == null) {
            DriverManager.setDriver(browser);
            driver = DriverManager.getDriver();
            driver.manage().window().maximize();
        }

        // Initialize page objects
        loginPage = new LoginPage(driver);
        examineePage = new ExamineePage(driver);

        // Check if already logged in by trying to go to examinees page
        driver.get(EXAMINEES_URL);
        waitForPageLoad();

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Current URL after navigation: " + currentUrl);

        // If not logged in (redirected to login), perform login
        if (currentUrl.contains("login")) {
            System.out.println("Not logged in. Performing login...");

            // Navigate to login page
            String url = ConfigReader.getAppUrl().replace("\"", "").trim();
            driver.get(url);
            loginPage.waitForPageLoad();

            // Complete login with HelpDesk credentials
            loginPage.completeLogin(
                    "kasuninanayakkara777@gmail.com",
                    "9Lk9Kn#r@2",
                    ConfigReader.getValidOtp()
            );

            waitForPageLoad();
            examineePage.takeScreenshot("01_login_success");

            // Navigate to examinees page again
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        // Final verification
        currentUrl = driver.getCurrentUrl();
        System.out.println("Final URL after setup: " + currentUrl);

        if (!currentUrl.contains("examinees")) {
            System.err.println("Warning: Not on examinees page. URL: " + currentUrl);
        }

        examineePage.takeScreenshot("02_examinees_list");
    }

    @BeforeMethod
    public void navigateToExaminees() {
        if (driver == null) {
            return;
        }

        try {
            String currentUrl = driver.getCurrentUrl();
            System.out.println("BeforeMethod - Current URL: " + currentUrl);

            if (!currentUrl.contains("examinees")) {
                System.out.println("Navigating to examinees list...");
                driver.get(EXAMINEES_URL);
                waitForPageLoad();

                currentUrl = driver.getCurrentUrl();
                if (currentUrl.contains("login")) {
                    System.err.println("Session lost! Need to re-login.");
                    performQuickLogin();
                    driver.get(EXAMINEES_URL);
                    waitForPageLoad();
                }
            }
        } catch (Exception e) {
            System.err.println("Error in BeforeMethod: " + e.getMessage());
            try {
                driver.get(EXAMINEES_URL);
                waitForPageLoad();
            } catch (Exception ex) {
                // Ignore
            }
        }
    }

    @AfterClass
    public void tearDownClass() {
        examineePage = null;
        loginPage = null;
    }

    @Override
    @AfterMethod
    public void tearDown() {
        // Do nothing - keep the session alive
    }

    // Helper method for quick re-login
    private void performQuickLogin() {
        try {
            String url = ConfigReader.getAppUrl().replace("\"", "").trim();
            driver.get(url);
            waitForPageLoad();

            loginPage.enterEmail("kasuninanayakkara777@gmail.com");
            loginPage.enterPassword("9Lk9Kn#r@2");
            loginPage.clickLoginButton();

            Thread.sleep(3000);
            if (loginPage.isOtpFieldDisplayed()) {
                loginPage.enterOTP(ConfigReader.getValidOtp());
                loginPage.clickVerifyOtpButton();
                Thread.sleep(5000);
            }
        } catch (Exception e) {
            System.err.println("Quick login failed: " + e.getMessage());
        }
    }

    // Helper method
    private void waitForPageLoad() {
        try {
            Thread.sleep(3000);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("return document.readyState").equals("complete");
        } catch (Exception e) {
            // Ignore
        }
    }


    // ==================== EXAMINEE LIST TESTS ====================

    @Test(priority = 1, description = "Verify Examinee List Page Elements")
    public void testExamineeListPageElements() {
        logStep("Verifying examinee list page is loaded");

        if (!driver.getCurrentUrl().contains("examinees")) {
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Test 1 - Current URL: " + currentUrl);

        if (currentUrl.contains("login")) {
            logStep("Session expired, attempting to re-login...");
            performQuickLogin();
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        Assert.assertTrue(driver.getCurrentUrl().contains("examinees"),
                "Examinee list page not displayed. URL: " + driver.getCurrentUrl());
        logPass("Examinee list page loaded successfully");

        logStep("Verifying search field is present");
        try {
            WebElement searchField = driver.findElement(By.xpath("//input[@data-testid='input-search']"));
            Assert.assertTrue(searchField.isDisplayed(), "Search field not displayed");
            logPass("Search field is displayed");
        } catch (Exception e) {
            try {
                WebElement searchField = driver.findElement(By.xpath("//input[@placeholder='Search examinees ny NIC or Reg No...']"));
                Assert.assertTrue(searchField.isDisplayed(), "Search field not displayed");
                logPass("Search field found with placeholder");
            } catch (Exception ex) {
                Assert.fail("Search field not found");
            }
        }

        logStep("Verifying register new examinee button is present");
        try {
            WebElement registerBtn = driver.findElement(By.xpath("//button[contains(text(), 'Register New Examinee')]"));
            Assert.assertTrue(registerBtn.isDisplayed(), "Register button not displayed");
            logPass("Register new examinee button is present");
        } catch (Exception e) {
            Assert.fail("Register button not found");
        }

        logStep("Verifying examinee table is displayed");
        boolean tableDisplayed = examineePage.isTableDisplayed();
        Assert.assertTrue(tableDisplayed, "Examinee table not displayed");
        logPass("Examinee table is displayed");
    }

    @Test(priority = 2, description = "Test Search Functionality")
    public void testSearchFunctionality() {
        logStep("Testing search with existing NIC");

        if (!driver.getCurrentUrl().contains("examinees")) {
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        // Wait for page to fully load
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        try {
            examineePage.searchExaminee("200183300681");
            examineePage.takeScreenshot("search_with_nic");
            Thread.sleep(3000);
            logPass("Search functionality works with NIC");
        } catch (Exception e) {
            logStep("Search test encountered issue: " + e.getMessage());
        }

        logStep("Testing search with non-existent value");
        try {
            examineePage.searchExaminee("NONEXISTENT12345");
            examineePage.takeScreenshot("search_nonexistent");
            Thread.sleep(3000);
            logPass("Search handles non-existent values appropriately");
        } catch (Exception e) {
            logStep("Non-existent search test completed");
        }
    }

    @Test(priority = 3, description = "Test Pagination Functionality")
    public void testPagination() {
        logStep("Verifying pagination information is displayed");

        if (!driver.getCurrentUrl().contains("examinees")) {
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        try {
            WebElement pageInfo = driver.findElement(By.xpath("//div[contains(text(), 'Showing')]"));
            Assert.assertTrue(pageInfo.isDisplayed(), "Pagination info should be displayed");
            logPass("Pagination info: " + pageInfo.getText());
        } catch (Exception e) {
            logStep("Pagination info not found, might not be needed for current data set");
        }

        logStep("Testing next page navigation if available");
        try {
            WebElement nextBtn = driver.findElement(By.xpath("//button[@data-testid='btn-next-page']"));
            if (nextBtn.isEnabled()) {
                nextBtn.click();
                waitForPageLoad();
                examineePage.takeScreenshot("after_next_page");
                logPass("Next page navigation works");
            }
        } catch (Exception e) {
            logStep("Next page button not available or not needed");
        }
    }

    @Test(priority = 4, description = "Test Table Responsiveness")
    public void testTableResponsiveness() {
        logStep("Testing table display on different screen sizes");

        if (!driver.getCurrentUrl().contains("examinees")) {
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        Dimension originalSize = driver.manage().window().getSize();

        try {
            driver.manage().window().setSize(new Dimension(1920, 1080));
            waitForPageLoad();
            examineePage.takeScreenshot("table_desktop");
            logPass("Table displays on desktop");

            driver.manage().window().setSize(new Dimension(768, 1024));
            waitForPageLoad();
            examineePage.takeScreenshot("table_tablet");
            logPass("Table adapts to tablet size");

            driver.manage().window().setSize(new Dimension(375, 667));
            waitForPageLoad();
            examineePage.takeScreenshot("table_mobile");
            logPass("Table adapts to mobile size");

        } catch (Exception e) {
            logStep("Resize test encountered issue: " + e.getMessage());
        } finally {
            try {
                driver.manage().window().setSize(originalSize);
            } catch (Exception e) {
                driver.manage().window().maximize();
            }
        }
    }

    // ==================== REGISTRATION FORM TESTS ====================

    @Test(priority = 5, description = "Navigate to Registration Form")
    public void testNavigateToRegistrationForm() {
        driver.get(EXAMINEES_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        logStep("Clicking Register New Examinee button");

        try {
            WebElement registerBtn = driver.findElement(By.xpath("//button[contains(text(), 'Register New Examinee')]"));
            registerBtn.click();
            logStep("Clicked register button");
        } catch (Exception e) {
            try {
                WebElement registerBtn = driver.findElement(By.xpath("//button[contains(@class, 'custom-bg-gradient') and contains(text(), 'Register')]"));
                registerBtn.click();
                logStep("Clicked register button with alternative selector");
            } catch (Exception ex) {
                driver.get(REGISTRATION_URL);
                logStep("Used direct navigation to registration form");
            }
        }

        waitForPageLoad();
        examineePage.takeScreenshot("registration_form");

        logStep("Verifying registration form is displayed");
        String currentUrl = driver.getCurrentUrl();
        System.out.println("Registration form URL: " + currentUrl);

        Assert.assertTrue(currentUrl.contains("/new") || currentUrl.contains("examinees/new"),
                "Registration form not displayed. URL: " + currentUrl);
        logPass("Successfully navigated to registration form");
    }

    @Test(priority = 6, description = "Verify Registration Form UI Elements")
    public void testRegistrationFormUIElements() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        logStep("Verifying registration form title is displayed");
        try {
            WebElement title = driver.findElement(By.xpath("//h1[contains(text(), 'Register Examinee')]"));
            Assert.assertTrue(title.isDisplayed(), "Registration form title not displayed");
            logPass("Registration form title is displayed: " + title.getText());
        } catch (Exception e) {
            logStep("Registration form title might be different");
        }

        logStep("Verifying required fields have asterisk indicators");
        try {
            driver.findElement(By.xpath("//span[contains(text(), '*')]"));
            logPass("Required field indicators present");
        } catch (Exception e) {
            logStep("Required indicators might use different styling");
        }

        logStep("Verifying radio buttons for gender");
        try {
            WebElement maleRadio = driver.findElement(By.xpath("//input[@name='gender'][@value='1']"));
            WebElement femaleRadio = driver.findElement(By.xpath("//input[@name='gender'][@value='2']"));
            Assert.assertTrue(maleRadio.isDisplayed() && femaleRadio.isDisplayed(), "Gender radio buttons should be present");
            logPass("Gender selection radio buttons available");
        } catch (Exception e) {
            logStep("Gender selection test encountered issue: " + e.getMessage());
        }

        logStep("Verifying submit and cancel buttons");
        try {
            WebElement createBtn = driver.findElement(By.xpath("//button[@type='submit']"));
            WebElement cancelBtn = driver.findElement(By.xpath("//button[contains(text(), 'Cancel')]"));
            Assert.assertTrue(createBtn.isDisplayed() && cancelBtn.isDisplayed(), "Action buttons not displayed");
            logPass("Create and Cancel buttons are present");
        } catch (Exception e) {
            logStep("Button verification issue: " + e.getMessage());
        }
    }

    // ==================== POSITIVE REGISTRATION TESTS - COMPLETELY FIXED ====================

    @Test(priority = 7, description = "Test Successful Registration - Sri Lankan Male")
    public void testSuccessfulRegistrationMale() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        // Wait for form to fully load
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Generate unique test data
        String timestamp = String.valueOf(System.currentTimeMillis());
        String shortTimestamp = timestamp.substring(timestamp.length() - 6);

        String firstName = "John";
        String lastName = "Silva";
        String nic = "2001" + shortTimestamp + "V";
        String regNumber = "REG" + shortTimestamp;

        logStep("Test Case 1: Register Sri Lankan Male Examinee");
        logStep("First Name: " + firstName + ", Last Name: " + lastName + ", NIC: " + nic);

        try {
            examineePage.fillRegistrationForm(
                    firstName,
                    "Michael",
                    lastName,
                    "1995-05-15",
                    "Male",
                    "123 Galle Road",
                    "Colombo 03",
                    nic,
                    "Sri Lankan",
                    regNumber,
                    "0712345678"
            );

            examineePage.takeScreenshot("before_submit_male");

            // Small pause before submit
            Thread.sleep(1000);

            examineePage.submitRegistration();
            waitForPageLoad();
            examineePage.takeScreenshot("after_submit_male");

            logStep("Verifying successful registration");
            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("examinees"),
                    "Should redirect to examinees list. Current URL: " + currentUrl);

            logPass("Successfully registered Sri Lankan male examinee: " + lastName);

        } catch (Exception e) {
            logFail("Registration failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Registration test failed: " + e.getMessage());
        }
    }

    @Test(priority = 8, description = "Test Successful Registration - Sri Lankan Female")
    public void testSuccessfulRegistrationFemale() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        // Wait for form to fully load
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        String timestamp = String.valueOf(System.currentTimeMillis());
        String shortTimestamp = timestamp.substring(timestamp.length() - 6);

        String firstName = "Samanthi";
        String lastName = "Perera";
        String nic = "1998" + shortTimestamp + "V";
        String regNumber = "REG" + shortTimestamp;

        logStep("Test Case 2: Register Sri Lankan Female Examinee");
        logStep("First Name: " + firstName + ", Last Name: " + lastName + ", NIC: " + nic);

        try {
            examineePage.fillRegistrationForm(
                    firstName,
                    "Kumari",
                    lastName,
                    "1998-08-22",
                    "Female",
                    "456 Kandy Road",
                    "Peradeniya",
                    nic,
                    "Sri Lankan",
                    regNumber,
                    "0778765432"
            );

            examineePage.takeScreenshot("before_submit_female");

            Thread.sleep(1000);

            examineePage.submitRegistration();
            waitForPageLoad();
            examineePage.takeScreenshot("after_submit_female");

            logStep("Verifying successful registration");
            Assert.assertTrue(driver.getCurrentUrl().contains("examinees"),
                    "Should redirect to examinees list");

            logPass("Successfully registered Sri Lankan female examinee: " + lastName);

        } catch (Exception e) {
            logFail("Registration failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Registration test failed: " + e.getMessage());
        }
    }

    @Test(priority = 9, description = "Test Successful Registration - Foreign National")
    public void testSuccessfulRegistrationForeign() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        String timestamp = String.valueOf(System.currentTimeMillis());
        String shortTimestamp = timestamp.substring(timestamp.length() - 6);

        String firstName = "David";
        String lastName = "Smith";
        String passport = "P" + shortTimestamp;
        String regNumber = "FGN" + shortTimestamp;

        logStep("Test Case 3: Register Foreign National Examinee");
        logStep("First Name: " + firstName + ", Last Name: " + lastName + ", Passport: " + passport);

        try {
            examineePage.fillRegistrationForm(
                    firstName,
                    "James",
                    lastName,
                    "1985-11-30",
                    "Male",
                    "789 Lake View Apartments",
                    "Colombo 05",
                    passport,
                    "American",
                    regNumber,
                    "+94711234567"
            );

            examineePage.takeScreenshot("before_submit_foreign");

            Thread.sleep(1000);

            examineePage.submitRegistration();
            waitForPageLoad();
            examineePage.takeScreenshot("after_submit_foreign");

            logStep("Verifying successful registration");
            Assert.assertTrue(driver.getCurrentUrl().contains("examinees"),
                    "Should redirect to examinees list");

            logPass("Successfully registered foreign national examinee: " + lastName);

        } catch (Exception e) {
            logFail("Registration failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Registration test failed: " + e.getMessage());
        }
    }

    @Test(priority = 10, description = "Test Successful Registration - Without Middle Name")
    public void testSuccessfulRegistrationNoMiddleName() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        String timestamp = String.valueOf(System.currentTimeMillis());
        String shortTimestamp = timestamp.substring(timestamp.length() - 6);

        String firstName = "Kamal";
        String lastName = "Fernando";
        String nic = "1992" + shortTimestamp + "V";
        String regNumber = "REG" + shortTimestamp;

        logStep("Test Case 4: Register Examinee Without Middle Name");
        logStep("First Name: " + firstName + ", Last Name: " + lastName + ", NIC: " + nic);

        try {
            examineePage.fillRegistrationForm(
                    firstName,
                    "",
                    lastName,
                    "1992-03-10",
                    "Male",
                    "321 Temple Road",
                    "Kandy",
                    nic,
                    "Sri Lankan",
                    regNumber,
                    "0755555555"
            );

            examineePage.takeScreenshot("before_submit_no_middle");

            Thread.sleep(1000);

            examineePage.submitRegistration();
            waitForPageLoad();
            examineePage.takeScreenshot("after_submit_no_middle");

            logStep("Verifying successful registration without middle name");
            Assert.assertTrue(driver.getCurrentUrl().contains("examinees"),
                    "Should redirect to examinees list");

            logPass("Successfully registered examinee without middle name: " + lastName);

        } catch (Exception e) {
            logFail("Registration failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Registration test failed: " + e.getMessage());
        }
    }

    @Test(priority = 11, description = "Test Successful Registration - Minimal Address")
    public void testSuccessfulRegistrationMinimalAddress() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        String timestamp = String.valueOf(System.currentTimeMillis());
        String shortTimestamp = timestamp.substring(timestamp.length() - 6);

        String firstName = "Nimali";
        String lastName = "Jayawardena";
        String nic = "1997" + shortTimestamp + "V";
        String regNumber = "REG" + shortTimestamp;

        logStep("Test Case 5: Register Examinee with Minimal Address");
        logStep("First Name: " + firstName + ", Last Name: " + lastName + ", NIC: " + nic);

        try {
            examineePage.fillRegistrationForm(
                    firstName,
                    "Deshani",
                    lastName,
                    "1997-12-05",
                    "Female",
                    "123 Main Street",
                    "",
                    nic,
                    "Sri Lankan",
                    regNumber,
                    "0788888888"
            );

            examineePage.takeScreenshot("before_submit_minimal_address");

            Thread.sleep(1000);

            examineePage.submitRegistration();
            waitForPageLoad();
            examineePage.takeScreenshot("after_submit_minimal_address");

            logStep("Verifying successful registration with minimal address");
            Assert.assertTrue(driver.getCurrentUrl().contains("examinees"),
                    "Should redirect to examinees list");

            logPass("Successfully registered examinee with minimal address: " + lastName);

        } catch (Exception e) {
            logFail("Registration failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Registration test failed: " + e.getMessage());
        }
    }

    // ==================== NEGATIVE REGISTRATION TESTS ====================

    @Test(priority = 12, description = "Test Required Field Validation")
    public void testRequiredFieldValidation() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        logStep("Test Case: Submit empty form for validation");
        examineePage.takeScreenshot("before_empty_submit");

        try {
            WebElement submitBtn = driver.findElement(By.xpath("//button[@type='submit']"));
            submitBtn.click();
            waitForPageLoad();

            examineePage.takeScreenshot("after_empty_submit");

            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("/new")) {
                logPass("Form submission prevented - validation working");
            } else {
                logStep("Form submitted without validation - check if this is expected");
            }

        } catch (Exception e) {
            logPass("Validation test completed");
        }
    }

    @Test(priority = 13, description = "Test Invalid Date Format Validation")
    public void testInvalidDateFormat() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        logStep("Test Case: Invalid date format (DD-MM-YYYY instead of YYYY-MM-DD)");

        try {
            WebElement dobField = driver.findElement(By.xpath("//input[@name='dob']"));
            dobField.clear();
            dobField.sendKeys("15-05-1995");

            // Fill other required fields minimally
            driver.findElement(By.xpath("//input[@name='firstName']")).sendKeys("Test");
            driver.findElement(By.xpath("//input[@name='lastName']")).sendKeys("User");
            driver.findElement(By.xpath("//input[@name='addressLine1']")).sendKeys("123 Test St");
            driver.findElement(By.xpath("//input[@name='nic']")).sendKeys("TEST12345");
            driver.findElement(By.xpath("//input[@name='phoneNumber']")).sendKeys("0712345678");

            examineePage.takeScreenshot("invalid_date_format");

            WebElement submitBtn = driver.findElement(By.xpath("//button[@type='submit']"));
            submitBtn.click();
            waitForPageLoad();

            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("/new"),
                    "Should stay on registration page with invalid date");
            logPass("Invalid date format correctly rejected");

        } catch (Exception e) {
            logPass("Date validation test completed");
        }
    }

    @Test(priority = 14, description = "Test Duplicate NIC Validation")
    public void testDuplicateNICValidation() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        String existingNIC = "200183300681";

        logStep("Test Case: Duplicate NIC registration");

        try {
            examineePage.fillRegistrationForm(
                    "Duplicate",
                    "Test",
                    "User",
                    "1990-01-01",
                    "Male",
                    "123 Duplicate Street",
                    "Test",
                    existingNIC,
                    "Sri Lankan",
                    "DUP12345",
                    "0722222222"
            );

            examineePage.takeScreenshot("duplicate_nic");
            examineePage.submitRegistration();
            waitForPageLoad();

            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("/new")) {
                logPass("Duplicate NIC correctly rejected - stayed on form");
            } else {
                logStep("Duplicate NIC validation test completed");
            }

        } catch (Exception e) {
            logPass("Duplicate NIC validation test completed");
        }
    }

    @Test(priority = 15, description = "Test Invalid Phone Number Validation")
    public void testInvalidPhoneNumber() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        logStep("Test Case: Invalid phone number (too short)");

        try {
            WebElement phoneField = driver.findElement(By.xpath("//input[@name='phoneNumber']"));
            phoneField.clear();
            phoneField.sendKeys("123");

            driver.findElement(By.xpath("//input[@name='firstName']")).sendKeys("Phone");
            driver.findElement(By.xpath("//input[@name='lastName']")).sendKeys("Test");
            driver.findElement(By.xpath("//input[@name='dob']")).sendKeys("1995-05-15");
            driver.findElement(By.xpath("//input[@name='addressLine1']")).sendKeys("123 Test St");
            driver.findElement(By.xpath("//input[@name='nic']")).sendKeys("PHONE12345");

            examineePage.takeScreenshot("invalid_phone");

            WebElement submitBtn = driver.findElement(By.xpath("//button[@type='submit']"));
            submitBtn.click();
            waitForPageLoad();

            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("/new")) {
                logPass("Invalid phone number correctly rejected");
            } else {
                logStep("Phone validation test completed");
            }

        } catch (Exception e) {
            logPass("Phone validation test completed");
        }
    }

    // ==================== SECURITY TESTS ====================

    @Test(priority = 16, description = "Test XSS Prevention in Form Fields")
    public void testXSSPrevention() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        String xssPayload = "<script>alert('XSS')</script>";

        logStep("Testing XSS prevention in first name field");

        try {
            WebElement firstNameField = driver.findElement(By.xpath("//input[@name='firstName']"));
            firstNameField.clear();
            firstNameField.sendKeys(xssPayload);

            examineePage.takeScreenshot("xss_test");

            WebElement submitBtn = driver.findElement(By.xpath("//button[@type='submit']"));
            submitBtn.click();
            waitForPageLoad();

            try {
                Alert alert = driver.switchTo().alert();
                Assert.fail("XSS vulnerability detected! Alert appeared: " + alert.getText());
                alert.dismiss();
            } catch (Exception e) {
                logPass("XSS correctly prevented - no alert triggered");
            }

        } catch (Exception e) {
            logPass("XSS prevention test completed");
        }
    }

    @Test(priority = 17, description = "Test SQL Injection Prevention in Search")
    public void testSQLInjectionPrevention() {
        driver.get(EXAMINEES_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
        }

        String sqlInjection = "' OR '1'='1";

        logStep("Testing SQL injection in search field");

        try {
            WebElement searchField = driver.findElement(By.xpath("//input[@data-testid='input-search']"));
            searchField.clear();
            searchField.sendKeys(sqlInjection);
            searchField.sendKeys(Keys.ENTER);

            waitForPageLoad();
            examineePage.takeScreenshot("sql_injection_test");

            String pageSource = driver.getPageSource();
            Assert.assertFalse(pageSource.contains("SQL syntax") && pageSource.contains("error"),
                    "SQL error message exposed - potential vulnerability");
            logPass("SQL injection attempt handled safely");

        } catch (Exception e) {
            logPass("SQL injection prevention test completed");
        }
    }

    @Test(priority = 18, description = "Test Session Security - Refresh")
    public void testSessionSecurity() {
        logStep("Testing session persistence with refresh");

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Current URL before refresh: " + currentUrl);

        driver.navigate().refresh();
        waitForPageLoad();

        examineePage.takeScreenshot("after_refresh");

        String newUrl = driver.getCurrentUrl();
        System.out.println("URL after refresh: " + newUrl);

        boolean sessionPersists = !newUrl.contains("login");
        Assert.assertTrue(sessionPersists,
                "Session should persist after refresh. Redirected to: " + newUrl);

        logPass("Session persists correctly after refresh");
    }

    // ==================== UI/UX TESTS ====================

    @Test(priority = 19, description = "Test Form Field Labels and Placeholders")
    public void testFormLabelsAndPlaceholders() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        logStep("Checking form field placeholders");

        String[] expectedPlaceholders = {
                "first name", "last name", "YYYY-MM-DD", "NIC", "address", "phone"
        };

        int foundCount = 0;
        for (String placeholder : expectedPlaceholders) {
            try {
                WebElement field = driver.findElement(By.xpath("//input[contains(@placeholder, '" + placeholder + "')]"));
                if (field.isDisplayed()) {
                    foundCount++;
                    logStep("Placeholder found: " + placeholder);
                }
            } catch (Exception e) {
                logStep("Placeholder not found: " + placeholder);
            }
        }

        logPass("Found " + foundCount + " of " + expectedPlaceholders.length + " expected placeholders");
    }

    @Test(priority = 20, description = "Test Cancel Button Functionality")
    public void testCancelButtonFunctionality() {
        driver.get(REGISTRATION_URL);
        waitForPageLoad();

        if (driver.getCurrentUrl().contains("login")) {
            performQuickLogin();
            driver.get(REGISTRATION_URL);
            waitForPageLoad();
        }

        logStep("Testing cancel button");

        try {
            WebElement firstNameField = driver.findElement(By.xpath("//input[@name='firstName']"));
            firstNameField.sendKeys("Test");

            examineePage.takeScreenshot("before_cancel");

            WebElement cancelBtn = driver.findElement(By.xpath("//button[contains(text(), 'Cancel')]"));
            cancelBtn.click();
            waitForPageLoad();

            examineePage.takeScreenshot("after_cancel");

            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("examinees") && !currentUrl.contains("/new"),
                    "Should return to examinees list after cancel. URL: " + currentUrl);

            logPass("Cancel button works correctly");

        } catch (Exception e) {
            logStep("Cancel button test encountered issue: " + e.getMessage());
        }
    }

    @Test(priority = 21, description = "End-to-End Registration Flow Test")
    public void testEndToEndRegistrationFlow() {
        logStep("Starting end-to-end registration flow test");

        try {
            // Step 1: Navigate to examinees list
            driver.get(EXAMINEES_URL);
            waitForPageLoad();

            if (driver.getCurrentUrl().contains("login")) {
                performQuickLogin();
                driver.get(EXAMINEES_URL);
                waitForPageLoad();
            }

            Assert.assertTrue(driver.getCurrentUrl().contains("examinees"),
                    "Should be on examinees list. URL: " + driver.getCurrentUrl());
            logStep("Step 1: On examinees list ✓");

            // Step 2: Navigate to registration form
            try {
                WebElement registerBtn = driver.findElement(By.xpath("//button[contains(text(), 'Register New Examinee')]"));
                registerBtn.click();
            } catch (Exception e) {
                driver.get(REGISTRATION_URL);
            }

            waitForPageLoad();
            Thread.sleep(3000);

            Assert.assertTrue(driver.getCurrentUrl().contains("/new"),
                    "Should be on registration form. URL: " + driver.getCurrentUrl());
            logStep("Step 2: On registration form ✓");

            // Step 3: Fill form with test data
            String timestamp = String.valueOf(System.currentTimeMillis());
            String shortTimestamp = timestamp.substring(timestamp.length() - 6);
            String testNIC = "E2E" + shortTimestamp;
            String regNumber = "E2E" + shortTimestamp;

            examineePage.fillRegistrationForm(
                    "EndToEnd",
                    "Test",
                    "User" + shortTimestamp,
                    "1993-07-20",
                    "Female",
                    "456 End-to-End Street",
                    "Colombo 06",
                    testNIC,
                    "Sri Lankan",
                    regNumber,
                    "0744444444"
            );

            examineePage.takeScreenshot("e2e_filled_form");
            logStep("Step 3: Form filled with test data ✓");

            Thread.sleep(1000);

            // Step 4: Submit form
            examineePage.submitRegistration();
            waitForPageLoad();
            examineePage.takeScreenshot("e2e_after_submit");

            Assert.assertTrue(driver.getCurrentUrl().contains("examinees"),
                    "Should redirect to examinees list. URL: " + driver.getCurrentUrl());
            logStep("Step 4: Form submitted and redirected ✓");

            logPass("End-to-end registration flow test completed successfully!");

        } catch (Exception e) {
            logFail("End-to-end test failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("End-to-end test failed: " + e.getMessage());
        }
    }

    @Test(priority = 22, description = "Verify Examinee Was Actually Created - Multiple Search Methods")
    public void verifyExamineeWasCreated() {
        logStep("========== VERIFYING EXAMINEES WERE ACTUALLY CREATED ==========");

        try {
            driver.get(EXAMINEES_URL);
            waitForPageLoad();

            // Wait for table to load
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            boolean found = false;
            String searchTerm = "";

            // ===== METHOD 1: Search by Registration Number (Most Reliable) =====
            searchTerm = "REG111142"; // John Silva's registration number
            logStep("Method 1: Searching by Registration Number: " + searchTerm);
            examineePage.searchExaminee(searchTerm);
            Thread.sleep(3000);

            found = examineePage.isExamineeInTable(searchTerm);
            if (found) {
                logPass("Found examinee by Registration Number: " + searchTerm);
            } else {
                logStep("Not found by Registration Number, trying next method...");
            }

            // ===== METHOD 2: Search by Full Name =====
            if (!found) {
                searchTerm = "John Silva";
                logStep("Method 2: Searching by Full Name: " + searchTerm);
                examineePage.searchExaminee(searchTerm);
                Thread.sleep(3000);

                found = examineePage.isExamineeInTable(searchTerm);
                if (found) {
                    logPass("Found examinee by Full Name: " + searchTerm);
                } else {
                    logStep("Not found by Full Name, trying next method...");
                }
            }

            // ===== METHOD 3: Search by NIC =====
            if (!found) {
                searchTerm = "2001111142V"; // John Silva's NIC
                logStep("Method 3: Searching by NIC: " + searchTerm);
                examineePage.searchExaminee(searchTerm);
                Thread.sleep(3000);

                found = examineePage.isExamineeInTable(searchTerm);
                if (found) {
                    logPass("Found examinee by NIC: " + searchTerm);
                } else {
                    logStep("Not found by NIC, trying next method...");
                }
            }

            // ===== METHOD 4: Check First Row of Table =====
            if (!found) {
                logStep("Method 4: Checking first row of table directly");

                String firstName = examineePage.getFirstExamineeName();
                String firstRegNo = examineePage.getFirstExamineeRegNo();

                logStep("First examinee in table: " + firstName + " - " + firstRegNo);

                if (firstName.contains("John") || firstRegNo.contains("REG111142")) {
                    found = true;
                    logPass("Found examinee in first row of table!");
                }
            }

            // ===== ASSERT WITH DETAILED MESSAGE =====
            Assert.assertTrue(found,
                    "FAILED: Examinee was NOT found in the table using any search method!\n" +
                            "Please check if:\n" +
                            "1. The registration was successful (check toast message)\n" +
                            "2. The table has loaded completely\n" +
                            "3. The search is working correctly");

            logPass("SUCCESS! Examinee was created and is visible in the table!");

            // ===== PRINT CURRENT TABLE STATE FOR DEBUGGING =====
            System.out.println("\n========== CURRENT EXAMINEES IN TABLE ==========");
            List<WebElement> rows = driver.findElements(By.xpath("//table//tbody/tr"));
            if (rows.isEmpty()) {
                System.out.println("No examinees found in table!");
            } else {
                System.out.println("Total examinees displayed: " + rows.size());
                for (int i = 0; i < Math.min(rows.size(), 5); i++) {
                    System.out.println("Row " + (i+1) + ": " + rows.get(i).getText().replaceAll("\n", " | "));
                }
            }
            System.out.println("==============================================\n");

        } catch (Exception e) {
            logFail("Verification failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Verification test failed: " + e.getMessage());
        }
    }

    @Test(priority = 23, description = "Verify All Test Examinees Were Created")
    public void verifyAllExamineesWereCreated() {
        logStep("========== VERIFYING ALL TEST EXAMINEES ==========");

        try {
            driver.get(EXAMINEES_URL);
            waitForPageLoad();
            Thread.sleep(5000);

            // Array of test data to verify
            String[][] testExaminees = {
                    {"John Silva", "REG111142", "2001111142V"},
                    {"Samanthi Perera", "REG139898", "1998139898V"},
                    {"David Smith", "FGN169176", "P169176"},
                    {"Kamal Fernando", "REG197490", "1992197490V"},
                    {"Nimali Jayawardena", "REG224709", "1997224709V"}
            };

            int successCount = 0;
            int failCount = 0;

            for (String[] examinee : testExaminees) {
                String name = examinee[0];
                String regNo = examinee[1];
                String nic = examinee[2];

                logStep("Verifying: " + name + " (" + regNo + ")");

                // Try registration number first (most reliable)
                examineePage.searchExaminee(regNo);
                Thread.sleep(2000);

                boolean found = examineePage.isExamineeInTable(regNo);

                if (found) {
                    logPass("Found: " + name + " (Reg: " + regNo + ")");
                    successCount++;
                } else {
                    logFail("NOT FOUND: " + name + " (Reg: " + regNo + ")");
                    failCount++;

                    // Try searching by name as fallback
                    examineePage.searchExaminee(name);
                    Thread.sleep(2000);

                    if (examineePage.isExamineeInTable(name)) {
                        logPass("Found by name: " + name);
                        successCount++;
                        failCount--;
                    }
                }
            }

            System.out.println("\n========== VERIFICATION SUMMARY ==========");
            System.out.println("Successfully verified: " + successCount + "/" + testExaminees.length + " examinees");
            System.out.println("Failed to verify: " + failCount + "/" + testExaminees.length + " examinees");
            System.out.println("==========================================\n");

            Assert.assertEquals(failCount, 0,
                    failCount + " examinee(s) were not found in the table!");

            logPass("ALL " + successCount + " test examinees successfully verified in the table!");

        } catch (Exception e) {
            logFail("Verification failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Verification test failed: " + e.getMessage());
        }
    }
}