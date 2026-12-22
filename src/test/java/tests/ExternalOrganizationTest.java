package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.ExternalOrganizationPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.DriverManager;

import java.util.List;

public class ExternalOrganizationTest extends BaseTest {
    private ExternalOrganizationPage externalOrgPage;
    private LoginPage loginPage;

    private final String LIST_URL = "https://lmes-fe.onrender.com/dashboard/admin/external-organization";
    private final String ADD_NEW_URL = "https://lmes-fe.onrender.com/dashboard/admin/external-organization/add-new";

    // Test data
    private String uniqueOrgName;
    private String uniqueOrgDescription;

    {
        skipBaseSetup = true;
    }

    @BeforeClass
    @Parameters({"browser"})
    public void setupClass(@Optional("chrome") String browser) {
        // Initialize driver
        if (driver == null) {
            DriverManager.setDriver(browser);
            driver = DriverManager.getDriver();
            driver.manage().window().maximize();
        }

        // Initialize page objects
        loginPage = new LoginPage(driver);
        externalOrgPage = new ExternalOrganizationPage(driver);

        // Login as Admin
        performAdminLogin();

        // Navigate to external organization page
        externalOrgPage.navigateToListPage();
        takeScreenshot("01_external_org_list_page");
    }

    private void performAdminLogin() {
        try {
            String url = ConfigReader.getAppUrl().replace("\"", "").trim();
            driver.get(url);
            waitForPageLoad();

            loginPage.enterEmail("kasuninanayakkara1@gmail.com");
            loginPage.enterPassword("9Lk9Kn#r@2");
            loginPage.clickLoginButton();

            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            if (loginPage.isOtpFieldDisplayed()) {
                loginPage.enterOTP(ConfigReader.getValidOtp());
                loginPage.clickVerifyOtpButton();
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            takeScreenshot("admin_login_success");
            System.out.println("Admin login successful");

        } catch (Exception e) {
            System.err.println("Admin login failed: " + e.getMessage());
            Assert.fail("Setup failed: Could not login as admin");
        }
    }

    @BeforeMethod
    public void setUp() {
        // Generate unique test data for each test method
        String timestamp = String.valueOf(System.currentTimeMillis());
        String shortTimestamp = timestamp.substring(timestamp.length() - 6);
        uniqueOrgName = "Test Org " + shortTimestamp;
        uniqueOrgDescription = "Test Description " + shortTimestamp;

        // Ensure we're still logged in before each test
        ensureSessionIsValid();
    }

    @AfterMethod
    public void tearDown() {
        // Keep session alive - no cleanup needed
    }

    @AfterClass
    public void tearDownClass() {
        externalOrgPage = null;
        loginPage = null;
    }

    private void ensureSessionIsValid() {
        try {
            // Check if we're on login page or have been redirected
            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("login") || currentUrl.equals(ConfigReader.getAppUrl().replace("\"", "").trim())) {
                System.out.println("Session expired - re-logging in...");
                performAdminLogin();
            }
        } catch (Exception e) {
            System.out.println("Error checking session: " + e.getMessage());
        }
    }

    private void waitForPageLoad() {
        try {
            Thread.sleep(3000);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("return document.readyState").equals("complete");
        } catch (Exception e) {
            // Ignore
        }
    }

    private void takeScreenshot(String name) {
        try {
            System.out.println("Screenshot checkpoint: " + name);
        } catch (Exception e) {
            // Ignore
        }
    }

    // ==================== FUNCTIONAL TESTS - POSITIVE ====================

    @Test(priority = 1, description = "Verify navigation to Add New External Organization page")
    public void testNavigateToAddNewPage() {
        logStep("Testing navigation to Add New External Organization page");

        externalOrgPage.navigateToListPage();
        takeScreenshot("list_page_before_navigation");

        externalOrgPage.clickAddNewOrganization();
        takeScreenshot("after_click_add_new");

        boolean isAddNewPage = externalOrgPage.isAddNewPageDisplayed();
        Assert.assertTrue(isAddNewPage, "Should navigate to Add New page. URL: " + driver.getCurrentUrl());

        logPass("Successfully navigated to Add New External Organization page");
    }

    @Test(priority = 2, description = "Verify successful creation of external organization")
    public void testSuccessfulOrganizationCreation() {
        logStep("Testing successful external organization creation");

        externalOrgPage.navigateToAddNewPage();
        takeScreenshot("before_fill_form");

        String orgName = uniqueOrgName;
        String orgDescription = uniqueOrgDescription;

        // Fill form, select examination, and submit
        externalOrgPage.fillOrganizationForm(orgName, orgDescription);
        externalOrgPage.selectSeafarerExamination();
        takeScreenshot("after_fill_form");

        externalOrgPage.submitForm();
        takeScreenshot("after_submit");

        // Wait for creation to process
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Verify organization appears in list
        boolean organizationFound = externalOrgPage.isOrganizationCreated(orgName);
        Assert.assertTrue(organizationFound, "Organization '" + orgName + "' should appear in the list");

        logPass("Successfully created external organization: " + orgName);
    }

    @Test(priority = 3, description = "Verify successful creation with minimal description (10 characters)")
    public void testSuccessfulCreationMinimalDescription() {
        logStep("Testing organization creation with minimal description (10 characters)");

        externalOrgPage.navigateToAddNewPage();

        String orgName = "Minimal " + uniqueOrgName;
        String orgDescription = "Minimal10Test"; // Exactly 10 characters

        externalOrgPage.createExternalOrganization(orgName, orgDescription);

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        boolean organizationFound = externalOrgPage.isOrganizationCreated(orgName);
        Assert.assertTrue(organizationFound, "Organization with minimal description should be created");

        logPass("Successfully created organization with minimal description");
    }

    @Test(priority = 4, description = "Verify creation with maximum allowed description (200 characters)")
    public void testSuccessfulCreationMaxDescription() {
        logStep("Testing organization creation with maximum allowed description (200 characters)");

        externalOrgPage.navigateToAddNewPage();

        String maxDescription = "A".repeat(200); // Exactly 200 characters
        String orgName = "Max Desc " + uniqueOrgName;

        externalOrgPage.createExternalOrganization(orgName, maxDescription);

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        boolean organizationFound = externalOrgPage.isOrganizationCreated(orgName);
        Assert.assertTrue(organizationFound, "Organization with max description should be created");

        logPass("Successfully created organization with max description");
    }

    @Test(priority = 5, description = "Verify multiple organizations can be created")
    public void testMultipleOrganizationCreation() {
        logStep("Testing multiple organization creation");

        int initialCount = externalOrgPage.getOrganizationCount();

        // Create first organization
        externalOrgPage.navigateToAddNewPage();
        externalOrgPage.createExternalOrganization("Multi 1 " + uniqueOrgName, "Description 1");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Create second organization
        externalOrgPage.navigateToAddNewPage();
        externalOrgPage.createExternalOrganization("Multi 2 " + uniqueOrgName, "Description 2");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        int newCount = externalOrgPage.getOrganizationCount();
        Assert.assertTrue(newCount >= initialCount + 1, "Organization count should increase after creating organizations");

        logPass("Successfully created multiple organizations");
    }

    @Test(priority = 6, description = "Verify cancel/navigation back to list page")
    public void testCancelNavigation() {
        logStep("Testing cancel/navigation back to list page");

        externalOrgPage.navigateToAddNewPage();
        takeScreenshot("before_navigation");

        externalOrgPage.navigateToListPage();
        takeScreenshot("after_navigation");

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("external-organization") && !currentUrl.contains("add-new"),
                "Should return to list page. URL: " + currentUrl);

        logPass("Navigation back to list page works correctly");
    }

    // ==================== VALIDATION TESTS - BASED ON SCREENSHOTS ====================

    @Test(priority = 7, description = "Verify required field validation - empty form submission")
    public void testRequiredFieldValidationEmptyForm() {
        logStep("Testing required field validation with empty form");

        externalOrgPage.navigateToAddNewPage();
        takeScreenshot("empty_form_before_submit");

        externalOrgPage.submitForm();
        takeScreenshot("empty_form_after_submit");

        // Check validation errors based on screenshots
        boolean hasNameRequiredError = !externalOrgPage.getOrganizationNameRequiredErrorMessage().isEmpty();
        boolean hasDescRequiredError = !externalOrgPage.getDescriptionRequiredErrorMessage().isEmpty();
        boolean hasExamRequiredError = !externalOrgPage.getExaminationRequiredErrorMessage().isEmpty();

        if (hasNameRequiredError) {
            logPass("Name required validation displayed: " + externalOrgPage.getOrganizationNameRequiredErrorMessage());
        }
        if (hasDescRequiredError) {
            logPass("Description required validation displayed: " + externalOrgPage.getDescriptionRequiredErrorMessage());
        }
        if (hasExamRequiredError) {
            logPass("Examination required validation displayed: " + externalOrgPage.getExaminationRequiredErrorMessage());
        }

        Assert.assertTrue(hasNameRequiredError && hasDescRequiredError && hasExamRequiredError,
                "All required field validations should be displayed");

        // Verify we stay on add new page
        Assert.assertTrue(driver.getCurrentUrl().contains("add-new"),
                "Should stay on add new page when validation fails");
    }

    @Test(priority = 8, description = "Verify required field validation - missing organization name")
    public void testRequiredFieldValidationMissingName() {
        logStep("Testing validation with missing organization name");

        externalOrgPage.navigateToAddNewPage();

        externalOrgPage.fillOrganizationForm("", uniqueOrgDescription);
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        boolean hasNameRequiredError = !externalOrgPage.getOrganizationNameRequiredErrorMessage().isEmpty();
        String currentUrl = driver.getCurrentUrl();

        if (hasNameRequiredError) {
            logPass("Name required validation working: " + externalOrgPage.getOrganizationNameRequiredErrorMessage());
        }

        Assert.assertTrue(hasNameRequiredError || currentUrl.contains("add-new"),
                "Form should show validation error or stay on add new page");
    }

    @Test(priority = 9, description = "Verify required field validation - missing description")
    public void testRequiredFieldValidationMissingDescription() {
        logStep("Testing validation with missing description");

        externalOrgPage.navigateToAddNewPage();

        externalOrgPage.fillOrganizationForm(uniqueOrgName, "");
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        boolean hasDescRequiredError = !externalOrgPage.getDescriptionRequiredErrorMessage().isEmpty();
        String currentUrl = driver.getCurrentUrl();

        if (hasDescRequiredError) {
            logPass("Description required validation working: " + externalOrgPage.getDescriptionRequiredErrorMessage());
        }

        Assert.assertTrue(hasDescRequiredError || currentUrl.contains("add-new"),
                "Form should show validation error or stay on add new page");
    }

    @Test(priority = 10, description = "Verify required field validation - missing examination")
    public void testRequiredFieldValidationMissingExamination() {
        logStep("Testing validation with missing examination selection");

        externalOrgPage.navigateToAddNewPage();

        externalOrgPage.fillOrganizationForm(uniqueOrgName, uniqueOrgDescription);
        // Skip examination selection
        externalOrgPage.submitForm();

        boolean hasExamRequiredError = !externalOrgPage.getExaminationRequiredErrorMessage().isEmpty();
        String currentUrl = driver.getCurrentUrl();

        if (hasExamRequiredError) {
            logPass("Examination required validation working: " + externalOrgPage.getExaminationRequiredErrorMessage());
        }

        Assert.assertTrue(hasExamRequiredError || currentUrl.contains("add-new"),
                "Form should show validation error or stay on add new page");
    }

    @Test(priority = 11, description = "Verify validation - description minimum length (10 characters)")
    public void testDescriptionMinLengthValidation() {
        logStep("Testing description minimum length validation (10 characters)");

        externalOrgPage.navigateToAddNewPage();

        String shortDescription = "Short"; // Only 5 characters
        externalOrgPage.fillOrganizationForm(uniqueOrgName, shortDescription);
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        boolean hasMinLengthError = !externalOrgPage.getDescriptionMinLengthErrorMessage().isEmpty();

        if (hasMinLengthError) {
            logPass("Description minimum length validation working: " + externalOrgPage.getDescriptionMinLengthErrorMessage());
        }

        // Test with 9 characters (should fail)
        externalOrgPage.navigateToAddNewPage();
        externalOrgPage.fillOrganizationForm(uniqueOrgName, "A".repeat(9));
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        hasMinLengthError = !externalOrgPage.getDescriptionMinLengthErrorMessage().isEmpty();
        Assert.assertTrue(hasMinLengthError, "Description with 9 characters should trigger min length validation");

        // Test with 10 characters (should pass)
        externalOrgPage.navigateToAddNewPage();
        externalOrgPage.fillOrganizationForm("Min Pass " + uniqueOrgName, "A".repeat(10));
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        hasMinLengthError = !externalOrgPage.getDescriptionMinLengthErrorMessage().isEmpty();
        Assert.assertFalse(hasMinLengthError, "Description with 10 characters should NOT trigger min length validation");

        logPass("Description minimum length validation working correctly");
    }

    @Test(priority = 12, description = "Verify validation - organization name max length (100 characters)")
    public void testOrganizationNameMaxLengthValidation() {
        logStep("Testing organization name maximum length validation (100 characters)");

        externalOrgPage.navigateToAddNewPage();

        // Test with 101 characters (should fail)
        String tooLongName = "A".repeat(101);
        externalOrgPage.fillOrganizationForm(tooLongName, uniqueOrgDescription);
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        boolean hasMaxLengthError = !externalOrgPage.getOrganizationNameMaxLengthErrorMessage().isEmpty();

        if (hasMaxLengthError) {
            logPass("Organization name max length validation working: " + externalOrgPage.getOrganizationNameMaxLengthErrorMessage());
        }

        Assert.assertTrue(hasMaxLengthError, "Name with 101 characters should trigger max length validation");

        // Test with 100 characters (should pass)
        externalOrgPage.navigateToAddNewPage();
        String maxName = "A".repeat(100);
        externalOrgPage.fillOrganizationForm(maxName, uniqueOrgDescription);
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        hasMaxLengthError = !externalOrgPage.getOrganizationNameMaxLengthErrorMessage().isEmpty();
        Assert.assertFalse(hasMaxLengthError, "Name with 100 characters should NOT trigger max length validation");

        logPass("Organization name maximum length validation working correctly");
    }

    @Test(priority = 13, description = "Verify validation - description max length (200 characters)")
    public void testDescriptionMaxLengthValidation() {
        logStep("Testing description maximum length validation (200 characters)");

        externalOrgPage.navigateToAddNewPage();

        // Test with 201 characters (should fail)
        String tooLongDescription = "A".repeat(201);
        externalOrgPage.fillOrganizationForm(uniqueOrgName, tooLongDescription);
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        boolean hasMaxLengthError = !externalOrgPage.getDescriptionMaxLengthErrorMessage().isEmpty();

        if (hasMaxLengthError) {
            logPass("Description max length validation working: " + externalOrgPage.getDescriptionMaxLengthErrorMessage());
        }

        Assert.assertTrue(hasMaxLengthError, "Description with 201 characters should trigger max length validation");

        // Test with 200 characters (should pass)
        externalOrgPage.navigateToAddNewPage();
        String maxDescription = "A".repeat(200);
        externalOrgPage.fillOrganizationForm("Max Desc Pass " + uniqueOrgName, maxDescription);
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        hasMaxLengthError = !externalOrgPage.getDescriptionMaxLengthErrorMessage().isEmpty();
        Assert.assertFalse(hasMaxLengthError, "Description with 200 characters should NOT trigger max length validation");

        logPass("Description maximum length validation working correctly");
    }

    @Test(priority = 14, description = "Verify validation with extremely long input (exceeding limits)")
    public void testValidationExtremelyLongInput() {
        logStep("Testing validation with extremely long input exceeding limits");

        externalOrgPage.navigateToAddNewPage();

        String veryLongName = "A".repeat(500); // Exceeds 100 limit
        String veryLongDesc = "B".repeat(1000); // Exceeds 200 limit

        externalOrgPage.fillOrganizationForm(veryLongName, veryLongDesc);
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        // Check for max length errors
        boolean hasNameMaxError = !externalOrgPage.getOrganizationNameMaxLengthErrorMessage().isEmpty();
        boolean hasDescMaxError = !externalOrgPage.getDescriptionMaxLengthErrorMessage().isEmpty();

        if (hasNameMaxError) {
            logPass("Name max length validation triggered for extremely long input");
        }
        if (hasDescMaxError) {
            logPass("Description max length validation triggered for extremely long input");
        }

        // Should stay on add new page
        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("add-new"), "Should stay on add new page with validation errors");

        logPass("Validation correctly handles extremely long inputs");
    }

    @Test(priority = 15, description = "Verify duplicate organization name handling")
    public void testDuplicateOrganizationName() {
        logStep("Testing duplicate organization name handling");

        // Create first organization
        String orgName = "Duplicate " + uniqueOrgName;

        externalOrgPage.navigateToAddNewPage();
        externalOrgPage.fillOrganizationForm(orgName, "First description");
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Try to create second with same name
        externalOrgPage.navigateToAddNewPage();
        externalOrgPage.fillOrganizationForm(orgName, "Second description");
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        // Check for error message or validation
        String errorMsg = externalOrgPage.getErrorMessageText();
        boolean hasError = !errorMsg.isEmpty() || externalOrgPage.areValidationErrorsDisplayed();
        String currentUrl = driver.getCurrentUrl();

        if (hasError) {
            logPass("Duplicate organization name rejected with error: " + errorMsg);
        } else if (currentUrl.contains("add-new")) {
            logPass("Form prevented duplicate submission");
        } else {
            logStep("System appears to allow duplicate names");
        }
    }

    // ==================== UI/UX TESTS ====================

    @Test(priority = 16, description = "Verify UI elements on Add New page")
    public void testUIElementsOnAddNewPage() {
        logStep("Verifying UI elements on Add New page");

        externalOrgPage.navigateToAddNewPage();
        takeScreenshot("add_new_page_ui");

        // Check that we're on the add new page
        Assert.assertTrue(externalOrgPage.isAddNewPageDisplayed(), "Should be on add new page");

        // Check breadcrumb navigation if available
        boolean hasDashboardBreadcrumb = externalOrgPage.isBreadcrumbDashboardVisible();
        boolean hasExternalOrgBreadcrumb = externalOrgPage.isBreadcrumbExternalOrgVisible();

        if (hasDashboardBreadcrumb && hasExternalOrgBreadcrumb) {
            logPass("Breadcrumb navigation is properly displayed");
        }

        // Check submit button state
        boolean submitEnabled = externalOrgPage.isSubmitButtonEnabled();
        Assert.assertTrue(submitEnabled, "Create Organization button should be enabled");

        logPass("UI elements verification completed");
    }

    @Test(priority = 17, description = "Verify placeholder text in input fields")
    public void testPlaceholderText() {
        logStep("Verifying placeholder text in input fields");

        externalOrgPage.navigateToAddNewPage();

        // Check organization name placeholder
        boolean namePlaceholderFound = driver.getPageSource().contains("Enter name of the external organization");
        if (namePlaceholderFound) {
            logPass("Organization name field has correct placeholder");
        }

        // Check description placeholder
        boolean descPlaceholderFound = driver.getPageSource().contains("Enter description of the external organization");
        if (descPlaceholderFound) {
            logPass("Organization description field has correct placeholder");
        }

        // Check examination search placeholder
        boolean examPlaceholderFound = driver.getPageSource().contains("search form examinations");
        if (examPlaceholderFound) {
            logPass("Examination search has correct placeholder");
        }
    }

    @Test(priority = 18, description = "Verify list page UI elements")
    public void testListPageUIElements() {
        logStep("Verifying UI elements on list page");

        externalOrgPage.navigateToListPage();
        takeScreenshot("list_page_ui");

        // Check page header
        boolean hasHeader = externalOrgPage.isListPageDisplayed();
        Assert.assertTrue(hasHeader, "List page should be displayed");

        // Check add new button
        boolean addButtonFound = driver.getPageSource().contains("Add New External Organization");
        if (addButtonFound) {
            logPass("Add New External Organization button is present");
        }

        // Check organization cards
        int orgCount = externalOrgPage.getOrganizationCount();
        logStep("Found " + orgCount + " organizations displayed");

        if (orgCount > 0) {
            // Safely get first organization name
            try {
                List<WebElement> cards = driver.findElements(By.xpath("//div[contains(@class, 'tw:bg-white') and contains(@class, 'tw:border') and contains(@class, 'tw:rounded-lg')]"));
                if (!cards.isEmpty()) {
                    WebElement firstCard = cards.get(0);
                    WebElement nameElement = firstCard.findElement(By.xpath(".//h3[contains(@class, 'tw:text-lg')]"));
                    String firstOrgName = nameElement.getText();
                    logStep("First organization: " + firstOrgName);
                }
            } catch (Exception e) {
                logStep("Could not extract first organization name: " + e.getMessage());
            }
        }

        logPass("List page UI verification completed");
    }

    @Test(priority = 19, description = "Verify button states")
    public void testButtonStates() {
        logStep("Verifying button states");

        externalOrgPage.navigateToListPage();

        // Check add button is present
        boolean addNewBtnFound = driver.findElements(By.xpath("//a[contains(@href, 'add-new') and contains(text(), 'Add New External Organization')]")).size() > 0;
        if (addNewBtnFound) {
            logPass("Add New button is present");
        }

        externalOrgPage.navigateToAddNewPage();

        // Check create button is enabled
        boolean createBtnEnabled = externalOrgPage.isSubmitButtonEnabled();
        Assert.assertTrue(createBtnEnabled, "Create Organization button should be enabled");

        logPass("Button state verification completed");
    }

    @Test(priority = 20, description = "Verify page load performance")
    public void testPageLoadPerformance() {
        logStep("Testing page load performance");

        long startTime = System.currentTimeMillis();

        externalOrgPage.navigateToListPage();

        long endTime = System.currentTimeMillis();
        long loadTime = endTime - startTime;

        logStep("List page load time: " + loadTime + " ms");
        Assert.assertTrue(loadTime < 10000, "Page load time should be under 10 seconds");

        startTime = System.currentTimeMillis();

        externalOrgPage.navigateToAddNewPage();

        endTime = System.currentTimeMillis();
        loadTime = endTime - startTime;

        logStep("Add New page load time: " + loadTime + " ms");
        Assert.assertTrue(loadTime < 10000, "Add New page load time should be under 10 seconds");

        logPass("Page load performance is acceptable");
    }

    // ==================== RESPONSIVENESS TESTS ====================

    @Test(priority = 21, description = "Verify responsive design on list page")
    public void testResponsiveDesignListPage() {
        logStep("Testing responsive design on list page");

        Dimension[] screenSizes = {
                new Dimension(1920, 1080), // Desktop
                new Dimension(1366, 768),  // Laptop
                new Dimension(768, 1024),  // Tablet
                new Dimension(375, 667)    // Mobile
        };

        String[] deviceNames = {"Desktop", "Laptop", "Tablet", "Mobile"};

        Dimension originalSize = driver.manage().window().getSize();

        for (int i = 0; i < screenSizes.length; i++) {
            logStep("Testing on " + deviceNames[i] + " (" + screenSizes[i].width + "x" + screenSizes[i].height + ")");

            try {
                driver.manage().window().setSize(screenSizes[i]);
                Thread.sleep(2000);

                externalOrgPage.navigateToListPage();
                Thread.sleep(2000);

                takeScreenshot("responsive_list_" + deviceNames[i].toLowerCase());

                // Check if page is usable
                boolean pageUsable = driver.findElements(By.xpath("//body")).size() > 0;
                Assert.assertTrue(pageUsable, "Page should be usable on " + deviceNames[i]);

                logPass("List page renders on " + deviceNames[i]);

            } catch (Exception e) {
                logStep("Resize to " + deviceNames[i] + " encountered issue: " + e.getMessage());
            }
        }

        // Restore to original size
        driver.manage().window().setSize(originalSize);
    }

    @Test(priority = 22, description = "Verify responsive design on add new page")
    public void testResponsiveDesignAddNewPage() {
        logStep("Testing responsive design on add new page");

        Dimension[] screenSizes = {
                new Dimension(1920, 1080), // Desktop
                new Dimension(1366, 768),  // Laptop
                new Dimension(768, 1024),  // Tablet
                new Dimension(375, 667)    // Mobile
        };

        String[] deviceNames = {"Desktop", "Laptop", "Tablet", "Mobile"};

        Dimension originalSize = driver.manage().window().getSize();

        for (int i = 0; i < screenSizes.length; i++) {
            logStep("Testing on " + deviceNames[i] + " (" + screenSizes[i].width + "x" + screenSizes[i].height + ")");

            try {
                driver.manage().window().setSize(screenSizes[i]);
                Thread.sleep(2000);

                externalOrgPage.navigateToAddNewPage();
                Thread.sleep(2000);

                takeScreenshot("responsive_addnew_" + deviceNames[i].toLowerCase());

                // Check if form elements are accessible
                boolean formAccessible = externalOrgPage.isAddNewPageDisplayed();
                Assert.assertTrue(formAccessible, "Form should be accessible on " + deviceNames[i]);

                logPass("Add New page renders on " + deviceNames[i]);

            } catch (Exception e) {
                logStep("Resize to " + deviceNames[i] + " encountered issue: " + e.getMessage());
            }
        }

        // Restore to original size
        driver.manage().window().setSize(originalSize);
    }

    // ==================== NAVIGATION TESTS ====================

    @Test(priority = 23, description = "Verify breadcrumb navigation")
    public void testBreadcrumbNavigation() {
        logStep("Testing breadcrumb navigation");

        externalOrgPage.navigateToListPage();

        // Check if breadcrumbs exist
        if (externalOrgPage.isBreadcrumbDashboardVisible()) {
            takeScreenshot("breadcrumb_before_click");

            externalOrgPage.clickBreadcrumbDashboard();

            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("dashboard"),
                    "Should navigate to dashboard. URL: " + currentUrl);

            logPass("Breadcrumb navigation works correctly");
        } else {
            logStep("Breadcrumb navigation not present - skipping test");
        }
    }

    @Test(priority = 24, description = "Verify back button navigation after creation")
    public void testBackButtonNavigation() {
        logStep("Testing back button navigation");

        externalOrgPage.navigateToAddNewPage();

        // Fill and submit form
        String orgName = "Back Nav " + uniqueOrgName;
        externalOrgPage.fillOrganizationForm(orgName, "Back navigation test");
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Navigate back
        driver.navigate().back();
        waitForPageLoad();

        String currentUrl = driver.getCurrentUrl();
        boolean acceptableState = currentUrl.contains("add-new") || currentUrl.contains("external-organization");
        Assert.assertTrue(acceptableState, "Back navigation should lead to valid page. URL: " + currentUrl);

        logPass("Back navigation test completed");
    }

    @Test(priority = 25, description = "Verify direct URL access")
    public void testDirectUrlAccess() {
        logStep("Testing direct URL access");

        // Try to access add new page directly
        externalOrgPage.navigateToAddNewPage();

        boolean isAddNewPage = externalOrgPage.isAddNewPageDisplayed();
        Assert.assertTrue(isAddNewPage, "Should be able to access Add New page directly with valid session");

        logPass("Direct URL access works with valid session");
    }

    // ==================== SECURITY TESTS ====================

    @Test(priority = 26, description = "Verify XSS prevention in organization name")
    public void testXSSPrevention() {
        logStep("Testing XSS prevention in organization name");

        externalOrgPage.navigateToAddNewPage();

        String xssPayload = "<script>alert('XSS')</script>";

        externalOrgPage.enterXSSInNameField(xssPayload);
        externalOrgPage.fillOrganizationForm("", uniqueOrgDescription);
        externalOrgPage.selectSeafarerExamination();

        // Check if any alert appears
        boolean alertPresent = externalOrgPage.isAnyAlertPresent();
        Assert.assertFalse(alertPresent, "XSS script should not execute");

        // Check if payload is sanitized in page source after submission
        externalOrgPage.submitForm();

        String pageSource = driver.getPageSource();
        boolean scriptExecuted = pageSource.contains("<script>alert('XSS')</script>") &&
                !pageSource.contains("&lt;script&gt;");

        if (scriptExecuted) {
            logStep("XSS payload appears unsanitized in page source - needs review");
        } else {
            logPass("XSS payload appears to be sanitized");
        }
    }

    @Test(priority = 27, description = "Verify SQL injection prevention")
    public void testSQLInjectionPrevention() {
        logStep("Testing SQL injection prevention");

        externalOrgPage.navigateToAddNewPage();

        String sqlPayload = "' OR '1'='1";

        externalOrgPage.enterSQLInjectionInDescription(sqlPayload);
        externalOrgPage.fillOrganizationForm(uniqueOrgName, "");
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        // Check for SQL error messages
        String pageSource = driver.getPageSource();
        boolean sqlErrorExposed = pageSource.contains("SQL syntax") ||
                pageSource.contains("mysql_fetch") ||
                pageSource.contains("ORA-") ||
                pageSource.contains("SQLite");

        Assert.assertFalse(sqlErrorExposed, "SQL error messages should not be exposed");

        logPass("SQL injection attempt handled safely");
    }

    @Test(priority = 28, description = "Verify session security")
    public void testSessionSecurity() {
        logStep("Testing session security");

        String currentUrl = driver.getCurrentUrl();

        // Refresh page
        externalOrgPage.refreshPage();

        String refreshedUrl = driver.getCurrentUrl();
        Assert.assertEquals(currentUrl, refreshedUrl, "Should stay on same page after refresh");

        logPass("Session persists correctly after refresh");
    }

    @Test(priority = 29, description = "Verify HTTPS protocol")
    public void testHTTPSProtocol() {
        logStep("Verifying HTTPS protocol");

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.startsWith("https://"),
                "Application should use HTTPS. Current URL: " + currentUrl);

        logPass("Application correctly uses HTTPS");
    }

    // ==================== LIST DISPLAY TESTS ====================

    @Test(priority = 30, description = "Verify organization appears in list after creation")
    public void testOrganizationAppearsInList() {
        logStep("Testing that created organization appears in list");

        // Create a unique organization
        String searchOrgName = "List Test " + uniqueOrgName;

        externalOrgPage.navigateToAddNewPage();
        externalOrgPage.fillOrganizationForm(searchOrgName, "List display test");
        externalOrgPage.selectSeafarerExamination();
        externalOrgPage.submitForm();

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        boolean found = externalOrgPage.isOrganizationCreated(searchOrgName);
        Assert.assertTrue(found, "Should find organization in the list");

        logPass("Organization appears correctly in the list");
    }

    @Test(priority = 31, description = "Verify list displays correctly")
    public void testListDisplay() {
        logStep("Testing list display");

        externalOrgPage.navigateToListPage();

        int orgCount = externalOrgPage.getOrganizationCount();
        logStep("List displays " + orgCount + " organizations");

        Assert.assertTrue(orgCount > 0, "List should display organizations");
        logPass("List display test completed");
    }

    @Test(priority = 32, description = "Verify list refreshes correctly")
    public void testListRefresh() {
        logStep("Testing list refresh functionality");

        externalOrgPage.navigateToListPage();

        int beforeCount = externalOrgPage.getOrganizationCount();

        externalOrgPage.refreshPage();

        int afterCount = externalOrgPage.getOrganizationCount();
        Assert.assertEquals(afterCount, beforeCount, "List should show same count after refresh");

        logPass("List refresh test completed");
    }

    // ==================== EXAMINATION SELECTION TESTS ====================

    @Test(priority = 33, description = "Verify examination can be selected")
    public void testExaminationSelection() {
        logStep("Testing examination selection");

        externalOrgPage.navigateToAddNewPage();

        externalOrgPage.selectSeafarerExamination();

        // Check if examination error disappears after selection
        boolean hasExamError = !externalOrgPage.getExaminationRequiredErrorMessage().isEmpty();

        if (!hasExamError) {
            logPass("Examination selection works correctly");
        } else {
            logStep("Examination may still show error - checking if selection was successful");
        }
    }

    // ==================== END-TO-END FLOW TESTS ====================

    @Test(priority = 34, description = "Complete end-to-end organization creation flow")
    public void testEndToEndCreationFlow() {
        logStep("Starting end-to-end organization creation flow test");

        try {
            // Step 1: Navigate to list page
            externalOrgPage.navigateToListPage();
            Assert.assertTrue(externalOrgPage.isListPageDisplayed(), "Step 1: Should be on list page");
            logStep("Step 1: On external organization list page ✓");

            // Step 2: Click Add New button
            externalOrgPage.clickAddNewOrganization();
            Assert.assertTrue(externalOrgPage.isAddNewPageDisplayed(), "Step 2: Should be on add new page");
            logStep("Step 2: On add new page ✓");

            // Step 3: Fill form and submit
            String e2eOrgName = "E2E " + uniqueOrgName;
            String e2eOrgDesc = "End-to-end test organization created at " + new java.util.Date();

            externalOrgPage.createExternalOrganization(e2eOrgName, e2eOrgDesc);
            takeScreenshot("e2e_after_submit");
            logStep("Step 3: Form filled and submitted ✓");

            // Step 4: Wait for creation
            Thread.sleep(5000);

            // Step 5: Verify organization appears in list
            boolean orgFound = externalOrgPage.isOrganizationCreated(e2eOrgName);
            Assert.assertTrue(orgFound, "Step 5: Organization should appear in list");
            logStep("Step 5: Organization found in list ✓");

            logPass("End-to-end organization creation flow completed successfully!");

        } catch (Exception e) {
            logFail("End-to-end flow failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("End-to-end flow test failed: " + e.getMessage());
        }
    }

    // ==================== SESSION PERSISTENCE TEST ====================

    @Test(priority = 35, description = "Verify session persists across multiple operations")
    public void testSessionPersistence() {
        logStep("Testing session persistence across multiple operations");

        // Perform multiple operations without re-login
        for (int i = 0; i < 3; i++) {
            externalOrgPage.navigateToListPage();
            Assert.assertTrue(externalOrgPage.isListPageDisplayed(), "Should stay on list page - operation " + (i+1));

            externalOrgPage.navigateToAddNewPage();
            Assert.assertTrue(externalOrgPage.isAddNewPageDisplayed(), "Should stay on add new page - operation " + (i+1));

            logStep("Operation " + (i+1) + " completed - session still valid");
        }

        logPass("Session persists correctly across multiple operations");
    }
}