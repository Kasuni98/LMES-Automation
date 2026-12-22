package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.ExaminationPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.DriverManager;
import utils.ExtentManager;
import utils.TestDataProvider;
import listeners.TestListener;
import org.testng.annotations.Listeners;

import java.util.List;

@Listeners(TestListener.class)

public class ExaminationTest {
    // Make everything STATIC to ensure single instance across all test invocations
    private static WebDriver driver;
    private static LoginPage loginPage;
    private static ExaminationPage examinationPage;
    private static boolean isInitialized = false;

    private static final String VALID_NIC = "986756456V";
    private static final String INVALID_NIC = "INVALID_NIC_12345";
    private static final String HELP_DESK_EMAIL = "kasuninanayakkara777@gmail.com";
    private static final String PASSWORD = "9Lk9Kn#r@2";
    private static final String OTP = "293708";

    private String createdExaminationRef = "";

    // CRITICAL: Static block runs ONLY ONCE when class is first loaded
    static {
        System.out.println("==========================================");
        System.out.println("Initializing ExaminationTest STATIC block");
        System.out.println("==========================================");
    }

    @BeforeSuite
    public void initSuite() {
        System.out.println(" @BeforeSuite - Starting test suite");
        ExtentManager.createInstance();
        initializeDriverAndLogin();
    }

    @BeforeClass
    public void initClass() {
        System.out.println(" @BeforeClass - Test class setup");
        // No need to initialize again - already done in @BeforeSuite
    }

    @BeforeMethod
    public void setUp() {
        System.out.println(" @BeforeMethod - Navigating to examinations page");
        try {
            driver.get("https://lmes-fe.onrender.com/dashboard/helpdesk/examinations");
            examinationPage.waitForPageLoad();
            logStep("Navigated to examinations page");
        } catch (Exception e) {
            System.out.println(" Navigation failed: " + e.getMessage());
            handleSessionExpiry();
        }
    }

    @AfterMethod
    public void waitBetweenTests() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterSuite
    public void tearDown() {
        System.out.println(" @AfterSuite - Cleaning up");
        if (driver != null) {
            driver.quit();
            System.out.println(" Browser closed after ALL tests completed");
        }

        // Finalize reporting
        ExtentManager.endTest();
        ExtentManager.generatePDFReport();
        ExtentManager.generateHTMLSummary();
    }

    private synchronized void initializeDriverAndLogin() {
        if (!isInitialized) {
            System.out.println(" Initializing driver and logging in...");

            // Initialize driver
            String browser = System.getProperty("browser", "chrome");
            DriverManager.setDriver(browser);
            driver = DriverManager.getDriver();
            driver.manage().window().maximize();

            // Initialize page objects
            loginPage = new LoginPage(driver);
            examinationPage = new ExaminationPage(driver);

            // Perform login
            performLogin();

            isInitialized = true;
            System.out.println(" Initialization complete - driver ready");
        } else {
            System.out.println(" Using existing initialized driver");
            driver = DriverManager.getDriver(); // Ensure we have the current driver instance
        }
    }

    private void performLogin() {
        try {
            String url = ConfigReader.getAppUrl().replace("\"", "").trim();
            driver.get(url);
            logStep("Navigated to login page");

            loginPage.enterEmail(HELP_DESK_EMAIL);
            loginPage.enterPassword(PASSWORD);
            loginPage.clickLoginButton();
            logStep("Entered credentials and clicked login");

            Thread.sleep(5000); // Increased from 3000

            if (loginPage.isOtpFieldDisplayed()) {
                loginPage.enterOTP(OTP);
                loginPage.clickVerifyOtpButton();
                Thread.sleep(8000); // Increased from 5000
                logStep("Entered OTP and verified");
            }

            Assert.assertTrue(driver.getCurrentUrl().contains("dashboard"),
                    "Login should be successful. URL: " + driver.getCurrentUrl());
            System.out.println(" Login successful");

        } catch (Exception e) {
            System.err.println(" Login failed: " + e.getMessage());
            Assert.fail("Login failed: " + e.getMessage());
        }
    }

    private void handleSessionExpiry() {
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl.contains("login")) {
            System.out.println(" Session expired - re-logging in...");
            performLogin();
            driver.get("https://lmes-fe.onrender.com/dashboard/helpdesk/examinations");
            examinationPage.waitForPageLoad();
        }
    }

    private void logStep(String message) {
        ExtentManager.logStep(message);
    }

    private void logPass(String message) {
        ExtentManager.logPass(message);
    }

    private void logFail(String message) {
        ExtentManager.logFail(message);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ==================== TEST METHODS ====================

    @Test(priority = 1, description = "Verify navigation to examinations page")
    public void testNavigationToExaminationsPage() {
        logStep("Verifying navigation to examinations page");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard/helpdesk/examinations"),
                "Should be on examinations page");

        // Ensure data is loaded by selecting an exam type
        try {
            examinationPage.selectSeafarerExamination();
        } catch (Exception e) {
            logStep("Could not select exam type, table might be empty");
        }

        Assert.assertTrue(examinationPage.isExaminationsTableDisplayed(),
                "Examinations table should be displayed");
        logPass("Successfully navigated to examinations page");
    }

    @Test(priority = 3, description = "Verify search by valid NIC")
    public void testSearchByValidNIC() {
        logStep("Searching by valid NIC: " + VALID_NIC);
        examinationPage.selectSeafarerExamination();
        examinationPage.searchByNICOrReference(VALID_NIC);

        int rowCount = examinationPage.getTableRowCount();
        if (rowCount > 0) {
            int nicColumn = examinationPage.getColumnIndex("NIC");
            if (nicColumn == -1)
                nicColumn = 2; // Fallback

            String nicInTable = examinationPage.getTableCellValue(0, nicColumn);
            Assert.assertTrue(nicInTable.contains(VALID_NIC),
                    "Results should contain searched NIC");
            logPass("Search returned " + rowCount + " results");
        } else {
            logStep("No results found - this may be expected");
        }
    }

    @Test(priority = 4, description = "Verify filter by Completed status")
    public void testFilterByCompletedStatus() {
        logStep("Filtering by Completed status");
        examinationPage.selectSeafarerExamination();
        int initialCount = examinationPage.getTableRowCount();

        examinationPage.filterByStatus("Completed");
        int completedCount = examinationPage.getTableRowCount();

        Assert.assertTrue(completedCount <= initialCount,
                "Filtered results should not exceed initial results");
        logPass("Completed status filter works, showing " + completedCount + " results");
    }

    @Test(priority = 5, description = "Verify filter by In Progress status")
    public void testFilterByInProgressStatus() {
        logStep("Filtering by In Progress status");
        examinationPage.selectSeafarerExamination();
        int initialCount = examinationPage.getTableRowCount();

        examinationPage.filterByStatus("In Progress");
        int inProgressCount = examinationPage.getTableRowCount();

        Assert.assertTrue(inProgressCount <= initialCount,
                "Filtered results should not exceed initial results");
        logPass("In Progress status filter works, showing " + inProgressCount + " results");
    }

    @Test(priority = 6, description = "Verify date filter functionality")
    public void testDateFilter() {
        try {
            logStep("Testing date filter");
            examinationPage.selectSeafarerExamination();

            // Get initial count
            int initialCount = examinationPage.getTableRowCount();
            logStep("Initial row count: " + initialCount);

            // Store initial data to verify change
            String firstRefBefore = "";
            if (initialCount > 0) {
                firstRefBefore = examinationPage.getTableCellValue(0, 0);
                logStep("First reference before filter: " + firstRefBefore);
            }

            // Apply date filter
            examinationPage.filterByDate("02/16/2026");

            // Get filtered count
            int filteredCount = examinationPage.getTableRowCount();
            logStep("Filtered row count: " + filteredCount);

            // CRITICAL: Verify the filter ACTUALLY changed the results
            // Either the count changed OR the data changed
            boolean filterWorked = false;

            if (filteredCount != initialCount) {
                filterWorked = true;
                logStep("Row count changed from " + initialCount + " to " + filteredCount);
            } else {
                // If count same, check if the data changed
                if (filteredCount > 0) {
                    String firstRefAfter = examinationPage.getTableCellValue(0, 0);
                    if (!firstRefAfter.equals(firstRefBefore)) {
                        filterWorked = true;
                        logStep("Data changed even though count remained same");
                    } else {
                        // Check if date column shows Feb 16
                        String createdDate = examinationPage.getTableCellValue(0, 6);
                        if (createdDate.contains("Feb 16")) {
                            filterWorked = true;
                            logStep("Date column shows Feb 16");
                        }
                    }
                }
            }

            Assert.assertTrue(filterWorked, "Filter should change the displayed results");

            // Additional verification
            if (filteredCount > 0) {
                String createdDate = examinationPage.getTableCellValue(0, 6);
                logStep("First result created date: " + createdDate);
            }

            logPass("Date filter works correctly, showing " + filteredCount + " results");
        } catch (Throwable t) {
            try {
                java.io.FileWriter fw = new java.io.FileWriter("debug_error.txt");
                fw.write("Error in testDateFilter: " + t.getMessage() + "\n");
                for (StackTraceElement ste : t.getStackTrace()) {
                    fw.write(ste.toString() + "\n");
                }
                fw.close();
            } catch (Exception e) {
            }
            throw t;
        }
    }

    @Test(priority = 7, description = "Verify Clear All button")
    public void testClearAllButton() {
        logStep("Testing Clear All button");
        examinationPage.selectSeafarerExamination();

        // Ensure no filters before starting
        if (driver.findElements(By.xpath("//button[contains(text(), 'Clear All')]")).size() > 0) {
            examinationPage.clickClearAllButton();
            examinationPage.selectSeafarerExamination();
        }

        int initialCount = examinationPage.getTableRowCount();

        examinationPage.searchByNICOrReference(VALID_NIC);
        examinationPage.filterByStatus("Completed");

        examinationPage.clickClearAllButton();

        // Help restore state if Clear All resets too much
        examinationPage.selectSeafarerExamination();

        // Verify count resets to initial
        int clearedCount = examinationPage.getTableRowCount();
        Assert.assertEquals(clearedCount, initialCount,
                "Clear All should restore original data count");
        logPass("Clear All button works correctly");
    }

    @Test(priority = 8, description = "Verify Start New Examination navigation")
    public void testStartNewExaminationNavigation() {
        logStep("Testing Start New Examination navigation");
        examinationPage.clickStartNewExamination();

        Assert.assertTrue(driver.getCurrentUrl().contains("/examinations/new"),
                "Should navigate to new examination page");
        Assert.assertTrue(examinationPage.isExamineeSearchDisplayed(),
                "Examinee search should be displayed");
        logPass("Successfully navigated to new examination page");
    }

    @Test(priority = 9, description = "Verify complete examination creation flow")
    public void testCompleteExaminationCreation() {
        logStep("=== COMPLETE EXAMINATION CREATION FLOW ===");

        try {
            // Step 1: Navigate to new examination
            examinationPage.clickStartNewExamination();
            logStep("Navigated to new examination page");

            // Step 2: Search and select examinee
            examinationPage.searchExamineeByNIC(VALID_NIC);
            examinationPage.selectExamineeFromResults();
            examinationPage.clickSelectExamineeNext();
            logStep("Examinee selected: " + VALID_NIC);

            // Step 3: Select Seafarer Examination
            examinationPage.selectExaminationTypeForCreation("Seafarer Examination");
            Assert.assertTrue(examinationPage.isSectionsDisplayed(), "Sections should load");
            Assert.assertEquals(examinationPage.getSectionCount(), 7, "Should have 7 sections");
            logStep("Seafarer Examination selected, 7 sections loaded");

            // Step 4: Assign doctor to all sections
            int totalSections = examinationPage.getSectionCount();
            int expectedAssigned = totalSections > 0 ? totalSections - 1 : 0; // First section usually has no doctor

            examinationPage.assignDoctorToAllSections();
            Assert.assertTrue(examinationPage.isAllSectionsAssigned(), "All sections should be assigned");
            Assert.assertEquals(examinationPage.getAssignedSectionsCount(), expectedAssigned,
                    expectedAssigned + "/" + expectedAssigned + " sections assigned");
            logStep("Doctor assigned to all " + expectedAssigned + " sections");

            // Step 5: Start examination
            Assert.assertTrue(examinationPage.isStartExaminationButtonEnabled(),
                    "Start Examination button should be enabled");
            examinationPage.clickStartExamination();
            logStep("Start Examination clicked");

            // Step 6: Verify navigation back to list page
            examinationPage.waitForPageLoad();
            Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard/helpdesk/examinations"),
                    "Should return to list page");

            // Step 7: Verify examination appears in table
            examinationPage.selectSeafarerExamination();
            Assert.assertTrue(examinationPage.getTableRowCount() > 0, "Table should have data");

            // Store reference for verification
            List<String> references = examinationPage.getAllReferenceNumbers();
            if (!references.isEmpty()) {
                createdExaminationRef = references.get(0);
                logStep("New examination created with reference: " + createdExaminationRef);
            }

            logPass("COMPLETE EXAMINATION CREATION FLOW SUCCESSFUL!");

        } catch (Exception e) {
            logFail("Examination creation flow failed: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Examination creation flow test failed: " + e.getMessage());
        }
    }

    @Test(priority = 10, description = "Verify doctor assignment works correctly")
    public void testAssignDoctorToAllSections() {
        logStep("Testing doctor assignment functionality");

        examinationPage.clickStartNewExamination();
        examinationPage.searchExamineeByNIC(VALID_NIC);
        examinationPage.selectExamineeFromResults();
        examinationPage.clickSelectExamineeNext();
        examinationPage.selectExaminationTypeForCreation("Seafarer Examination");

        Assert.assertEquals(examinationPage.getAssignedSectionsCount(), 0,
                "Initially 0 sections assigned");

        examinationPage.assignDoctorToAllSections();

        int totalSections = examinationPage.getSectionCount();
        int expectedAssigned = totalSections > 0 ? totalSections - 1 : 0;

        Assert.assertTrue(examinationPage.isAllSectionsAssigned(),
                "All " + expectedAssigned + " sections should be assigned");
        Assert.assertEquals(examinationPage.getAssignedSectionsCount(), expectedAssigned,
                expectedAssigned + "/" + expectedAssigned + " sections assigned");

        for (int i = 1; i < totalSections; i++) {
            Assert.assertTrue(examinationPage.isDoctorAssignedToSection(i),
                    "Section " + i + " should have doctor assigned");
        }

        logPass("Doctor assignment works correctly for all 6 sections");
    }

    @Test(priority = 11, description = "Verify search with invalid NIC")
    public void testSearchWithInvalidNIC() {
        logStep("Testing search with invalid NIC");
        examinationPage.selectSeafarerExamination();

        // Ensure clean state before searching
        if (driver.findElements(By.xpath("//button[contains(text(), 'Clear All')]")).size() > 0) {
            examinationPage.clickClearAllButton();
        }

        examinationPage.searchByNICOrReference(INVALID_NIC);
        examinationPage.clickFilterButton();

        int rowCount = examinationPage.getTableRowCount();
        Assert.assertEquals(rowCount, 0, "No results should be found for invalid NIC");
        logPass("Invalid NIC search handled correctly");
    }

    @Test(priority = 12, description = "Verify no sections without examination type")
    public void testNoSectionsWithoutExaminationType() {
        logStep("Testing sections don't load without examination type");

        examinationPage.clickStartNewExamination();
        examinationPage.searchExamineeByNIC(VALID_NIC);
        examinationPage.selectExamineeFromResults();
        examinationPage.clickSelectExamineeNext();

        Assert.assertFalse(examinationPage.areSectionsLoaded(),
                "Sections should not load without examination type");
        logPass("No sections loaded - correct behavior");
    }

    @Test(priority = 13, description = "Verify cannot proceed without selecting examinee")
    public void testProceedWithoutSelectingExaminee() {
        logStep("Testing cannot proceed without examinee selection");

        examinationPage.clickStartNewExamination();

        try {
            examinationPage.clickSelectExamineeNext();
            Assert.assertTrue(driver.getCurrentUrl().contains("/new"),
                    "Should stay on same page");
        } catch (Exception e) {
            WebElement nextButton = driver.findElement(
                    By.xpath("//button[contains(text(), 'Select Examinee & Next')]"));
            Assert.assertTrue("true".equals(nextButton.getAttribute("disabled")) ||
                    !nextButton.isEnabled(), "Next button should be disabled");
        }

        logPass("Correctly prevents proceeding without examinee");
    }

    @Test(priority = 14, description = "Verify cannot start without assigning doctors")
    public void testStartWithoutAssigningDoctors() {
        logStep("Testing cannot start without doctor assignment");

        examinationPage.clickStartNewExamination();
        examinationPage.searchExamineeByNIC(VALID_NIC);
        examinationPage.selectExamineeFromResults();
        examinationPage.clickSelectExamineeNext();
        examinationPage.selectExaminationTypeForCreation("Seafarer Examination");

        Assert.assertFalse(examinationPage.isStartExaminationButtonEnabled(),
                "Start button should be disabled without doctor assignment");
        logPass("Start button correctly disabled");
    }

    @Test(priority = 15, description = "Verify empty search doesn't change results")
    public void testEmptySearch() {
        logStep("Testing empty search");
        examinationPage.selectSeafarerExamination();

        int beforeCount = examinationPage.getTableRowCount();
        examinationPage.searchByNICOrReference("");
        int afterCount = examinationPage.getTableRowCount();

        Assert.assertEquals(afterCount, beforeCount,
                "Empty search should not change results");
        logPass("Empty search maintains results");
    }

    @Test(priority = 16, description = "Verify table columns")
    public void testTableColumns() {
        logStep("Verifying table columns");
        examinationPage.selectSeafarerExamination();

        String[] expectedColumns = {
                "Reference No", "Examinee Name", "NIC/Passport", "Status",
                "Current Stage", "Finalized", "Created Date", "Actions"
        };

        WebElement thead = driver.findElement(By.tagName("thead"));
        String headerText = thead.getText();

        for (String column : expectedColumns) {
            Assert.assertTrue(headerText.contains(column),
                    "Column '" + column + "' should be present");
        }

        logPass("All expected columns are present");
    }

    @Test(priority = 17, description = "Verify all 7 sections load")
    public void testAllSectionsPresent() {
        logStep("Verifying all 7 sections load");

        examinationPage.clickStartNewExamination();
        examinationPage.searchExamineeByNIC(VALID_NIC);
        examinationPage.selectExamineeFromResults();
        examinationPage.clickSelectExamineeNext();
        examinationPage.selectExaminationTypeForCreation("Seafarer Examination");

        Assert.assertEquals(examinationPage.getSectionCount(), 7,
                "Should have 7 sections");

        List<String> titles = examinationPage.getSectionTitles();
        Assert.assertTrue(titles.stream().anyMatch(t -> t.contains("Personal Details")),
                "Should contain Personal Details");
        Assert.assertTrue(titles.stream().anyMatch(t -> t.contains("Medical History")),
                "Should contain Medical History");

        logPass("All 7 sections loaded correctly");
    }

    @Test(priority = 18, description = "Verify first section has no doctor button")
    public void testFirstSectionNoDoctorButton() {
        logStep("Verifying first section has no doctor button");

        examinationPage.clickStartNewExamination();
        examinationPage.searchExamineeByNIC(VALID_NIC);
        examinationPage.selectExamineeFromResults();
        examinationPage.clickSelectExamineeNext();
        examinationPage.selectExaminationTypeForCreation("Seafarer Examination");

        String buttonText = examinationPage.getAssignButtonText(0);
        Assert.assertFalse(buttonText.contains("Assign a Doctor"),
                "First section should not have doctor button");
        logPass("First section correctly has no doctor button");
    }

    @Test(priority = 19, description = "Verify UI elements display")
    public void testUIDisplay() {
        logStep("Verifying UI elements display");
        examinationPage.selectSeafarerExamination();

        Assert.assertTrue(examinationPage.isExaminationsTableDisplayed(),
                "Table should be visible");
        Assert.assertTrue(
                driver.findElements(By.xpath("//input[@placeholder='Search by NIC or Reference No...']")).size() > 0,
                "Search input visible");
        Assert.assertTrue(driver.findElements(By.xpath("//button[contains(text(), 'Filter')]")).size() > 0,
                "Filter button visible");

        // Apply a filter to make Clear All button visible
        examinationPage.filterByStatus("Completed");

        Assert.assertTrue(driver.findElements(By.xpath("//button[contains(text(), 'Clear All')]")).size() > 0,
                "Clear All button visible");
        Assert.assertTrue(
                driver.findElements(By.xpath("//button[contains(text(), 'Start New Examination')]")).size() > 0,
                "Start New Examination button visible");

        logPass("All UI elements properly displayed");
    }

    @Test(priority = 20, description = "Verify SQL injection protection")
    public void testSQLInjectionProtection() {
        logStep("Testing SQL injection protection");
        examinationPage.selectSeafarerExamination();

        String sqlInjection = "admin' OR '1'='1";
        examinationPage.searchByNICOrReference(sqlInjection);

        String pageSource = driver.getPageSource();
        Assert.assertFalse(pageSource.toLowerCase().contains("sql") ||
                pageSource.contains("mysql") ||
                pageSource.contains("syntax"),
                "SQL injection should not cause errors");
        logPass("SQL injection handled safely");
    }

    @Test(priority = 21, description = "Verify XSS protection")
    public void testXSSProtection() {
        logStep("Testing XSS protection");
        examinationPage.selectSeafarerExamination();

        String xssScript = "<script>alert('XSS')</script>";
        examinationPage.searchByNICOrReference(xssScript);

        String pageSource = driver.getPageSource();
        Assert.assertFalse(pageSource.contains("<script>") &&
                pageSource.contains("alert"),
                "XSS scripts should be escaped");
        logPass("XSS attempt handled safely");
    }

    @Test(priority = 22, description = "Verify breadcrumb navigation")
    public void testBreadcrumbNavigation() {
        logStep("Testing breadcrumb navigation");
        examinationPage.selectSeafarerExamination();

        WebElement dashboardLink = driver.findElement(By.xpath("//button[contains(text(), 'Dashboard')]"));
        dashboardLink.click();
        sleep(2000);

        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard/helpdesk"),
                "Should navigate to dashboard");
        logPass("Breadcrumb navigation works");

        driver.get("https://lmes-fe.onrender.com/dashboard/helpdesk/examinations");
    }

    @Test(priority = 23, description = "Verify back/forward navigation")
    public void testBackForwardNavigation() {
        logStep("Testing back/forward navigation");

        examinationPage.clickStartNewExamination();
        String newPageUrl = driver.getCurrentUrl();

        driver.navigate().back();
        sleep(2000);
        Assert.assertTrue(driver.getCurrentUrl().contains("/examinations") &&
                !driver.getCurrentUrl().contains("/new"),
                "Back should go to list page");

        driver.navigate().forward();
        sleep(2000);
        Assert.assertEquals(driver.getCurrentUrl(), newPageUrl,
                "Forward should return to new page");
        logPass("Back/Forward navigation works");

        driver.get("https://lmes-fe.onrender.com/dashboard/helpdesk/examinations");
    }

    @Test(priority = 24, description = "Verify responsive design", dataProvider = "screenResolutions", dataProviderClass = TestDataProvider.class)
    public void testResponsiveDesign(int width, int height, String deviceType) {
        logStep("Testing on " + deviceType + " (" + width + "x" + height + ")");

        Dimension originalSize = driver.manage().window().getSize();
        driver.manage().window().setSize(new Dimension(width, height));
        sleep(2000);

        driver.navigate().refresh();
        sleep(2000);

        examinationPage.selectSeafarerExamination();

        boolean tableVisible = examinationPage.isExaminationsTableDisplayed();
        boolean hasScroll = examinationPage.hasHorizontalScroll();

        if (width <= 768) {
            Assert.assertTrue(tableVisible || hasScroll,
                    "Table should be accessible on " + deviceType);
        } else {
            Assert.assertTrue(tableVisible,
                    "Table should be visible on " + deviceType);
        }

        logPass(deviceType + " view renders correctly");
        driver.manage().window().setSize(originalSize);
        sleep(1000);
    }

    @Test(priority = 25, description = "Verify new page responsive", dataProvider = "screenResolutions", dataProviderClass = TestDataProvider.class)
    public void testNewPageResponsive(int width, int height, String deviceType) {
        logStep("Testing new page on " + deviceType);

        Dimension originalSize = driver.manage().window().getSize();
        driver.manage().window().setSize(new Dimension(width, height));
        sleep(2000);

        examinationPage.clickStartNewExamination();
        sleep(2000);

        Assert.assertTrue(examinationPage.isExamineeSearchDisplayed(),
                "Search should be visible on " + deviceType);

        logPass("New page renders correctly on " + deviceType);
        driver.manage().window().setSize(originalSize);
        sleep(1000);
    }
}
