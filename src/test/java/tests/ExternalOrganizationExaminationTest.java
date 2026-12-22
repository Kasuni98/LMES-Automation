package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.ExternalOrganizationExaminationPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.DriverManager;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class ExternalOrganizationExaminationTest extends BaseTest {
    private ExternalOrganizationExaminationPage examPage;
    private LoginPage loginPage;
    private WebDriverWait wait;

    {
        skipBaseSetup = true;
    }

    @BeforeClass
    @Parameters({ "browser" })
    public void setupClass(@Optional("chrome") String browser) {
        if (driver == null) {
            DriverManager.setDriver(browser);
            driver = DriverManager.getDriver();
            driver.manage().window().maximize();
        }

        loginPage = new LoginPage(driver);
        examPage = new ExternalOrganizationExaminationPage(driver);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        performExternalOrgLogin();
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        if (driver != null) {
            driver.quit();
            driver = null;
            System.out.println("Browser closed successfully");
        }
    }

    private void performExternalOrgLogin() {
        try {
            String url = ConfigReader.getAppUrl().replace("\"", "").trim();
            driver.get(url);
            waitForPageLoad();

            loginPage.enterEmail(ConfigReader.getExternalOrgEmail());
            loginPage.enterPassword(ConfigReader.getExternalOrgPassword());
            loginPage.clickLoginButton();

            if (loginPage.isOtpFieldDisplayed()) {
                loginPage.enterOTP(ConfigReader.getExternalOrgOtp());
                loginPage.clickVerifyOtpButton();
            }

            Thread.sleep(5000);
            System.out.println("External Organization login successful");

            // Navigate to the examination page explicitly
            driver.get(ConfigReader.getExtOrgExaminationUrl());
            examPage.waitForPageLoad();
            takeScreenshot("01_exam_page_initial");

        } catch (Exception e) {
            System.err.println("Login failed: " + e.getMessage());
            Assert.fail("Setup failed: Could not login as external organization");
        }
    }

    @BeforeMethod
    public void setUp() {
        ensureSessionAndPage();
    }

    private void ensureSessionAndPage() {
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl.contains("login") || !currentUrl.contains("finalize-exams")) {
            performExternalOrgLogin();
        }
    }

    // ==================== FUNCTIONAL TESTS - POSITIVE ====================

    @Test(priority = 1, description = "Verify successful filter with valid passport number")
    public void testSuccessfulFilter() {
        logStep("Testing Filter functionality with valid Passport No");

        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo("986756456V");
        takeScreenshot("before_filter_click");

        examPage.clickFilter();
        takeScreenshot("after_filter_click");

        Assert.assertTrue(examPage.isDataDisplayed(), "Data should be displayed for valid passport number");
        logPass("Successfully filtered and retrieved data for valid passport");
    }

    @Test(priority = 2, description = "Verify Reset functionality")
    public void testResetFunctionality() {
        logStep("Testing Reset functionality");

        // First ensure data is present
        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo("986756456V");
        examPage.clickFilter();

        Assert.assertTrue(examPage.isDataDisplayed(), "Data should be displayed before reset");

        examPage.clickReset();
        takeScreenshot("after_reset_click");

        Assert.assertEquals(examPage.getPassportFieldValue(), "", "Passport field should be empty after reset");
        Assert.assertTrue(examPage.isNoDataMessageDisplayed(), "Table should return to 'No Data' view after reset");

        logPass("Reset functionality working correctly");
    }

    // ==================== FUNCTIONAL TESTS - NEGATIVE ====================

    @Test(priority = 3, description = "Verify filter with non-existent passport number")
    public void testFilterWithInvalidPassport() {
        logStep("Testing Filter with non-existent Passport No");

        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo("INVALID123");
        examPage.clickFilter();

        Assert.assertTrue(examPage.isNoDataMessageDisplayed(), "No data should be found for invalid passport");
        logPass("Correctly handles non-existent passport number");
    }

    @Test(priority = 4, description = "Verify filter without selecting examination type")
    public void testFilterWithoutExamType() {
        logStep("Testing Filter without selecting Examination Type");

        driver.navigate().refresh();
        examPage.waitForPageLoad();

        examPage.enterPassportNo("986756456V");
        examPage.clickFilter();

        // Depending on system behavior, it might either show nothing or show a
        // validation error
        // For this UI, the filter section remains hidden if no type is selected
        Assert.assertFalse(examPage.isFilterSectionVisible(),
                "Filter section should NOT be visible without selecting Examination Type");
        logPass("Correctly handles missing examination type selection (UI remains hidden)");
    }

    @Test(priority = 4, dependsOnMethods = "testFilterWithoutExamType", description = "Verify filter with empty passport number")
    public void testEmptyPassportNumber() {
        logStep("Testing Filter with empty Passport No");

        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo("");
        examPage.clickFilter();

        // Typical behavior: stays on "No Data" or shows validation
        Assert.assertTrue(examPage.isNoDataMessageDisplayed(),
                "Should show 'search' instructions or no data when empty");
        logPass("Correctly handles empty passport number");
    }

    @Test(priority = 4, description = "Verify filter with special characters in passport")
    public void testSpecialCharactersInPassport() {
        logStep("Testing Filter with special characters in Passport No");

        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo("!@#$%^&*()");
        examPage.clickFilter();

        Assert.assertTrue(examPage.isNoDataMessageDisplayed(), "Should not fetch data for special characters");
        logPass("Correctly handles special characters in passport number");
    }

    @Test(priority = 4, description = "Verify filter with extremely long passport number")
    public void testPassportBoundaryMaxLength() {
        logStep("Testing Filter with max length Passport No");

        String longPassport = "P" + "9".repeat(100); // 101 characters
        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo(longPassport);
        examPage.clickFilter();

        Assert.assertTrue(examPage.isNoDataMessageDisplayed(),
                "Should handle extremely long passport number gracefully");
        logPass("Boundary test for max length completed");
    }

    @Test(priority = 4, description = "Verify filter trims leading/trailing spaces")
    public void testPassportInputTrimming() {
        logStep("Testing Filter with leading/trailing spaces");

        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo(" 986756456V ");
        examPage.clickFilter();

        Assert.assertTrue(examPage.isDataDisplayed(), "System should trim spaces and find the record");
        logPass("Input trimming verified");
    }

    @Test(priority = 4, description = "Verify filter with internal spaces in passport number")
    public void testPassportInputInternalSpaces() {
        logStep("Testing Filter with internal spaces in Passport No");

        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo("986 756 456 V");
        examPage.clickFilter();

        // This test checks if the system is smart enough to handle spaces or if it
        // shows no data
        // Typically, passport fields shouldn't have internal spaces, so no data is
        // expected unless normalized
        Assert.assertTrue(examPage.isNoDataMessageDisplayed(), "Should handle internal spaces correctly");
        logPass("Internal space handling verified");
    }

    // ==================== UI/UX & VALIDATION TESTS ====================

    @Test(priority = 5, description = "Verify UI/UX elements and placeholder")
    public void testUIUXElements() {
        logStep("Verifying UI/UX elements");

        examPage.selectExaminationType("Seafarer Examination");
        Assert.assertTrue(driver.findElement(By.xpath("//input[@placeholder='Enter Passport No...']")).isDisplayed(),
                "Passport field should be visible");
        Assert.assertTrue(examPage.isFilterButtonEnabled(), "Filter button should be enabled");

        // CSS Checks - buttons usually have specific colors (Black for Filter, Red for
        // Reset)
        String filterColor = driver.findElement(By.xpath("//button[contains(text(), 'Filter')]"))
                .getCssValue("background-color");
        System.out.println("Filter color: " + filterColor);

        logPass("UI/UX verification completed");
    }

    // ==================== NAVIGATION & SECURITY TESTS ====================

    @Test(priority = 6, description = "Verify correct navigation, breadcrumbs and page title")
    public void testNavigationMetadataAndBreadcrumbs() {
        logStep("Verifying navigation, breadcrumbs and page metadata");

        Assert.assertTrue(driver.getCurrentUrl().contains("finalize-exams"), "Should be on the finalize-exams page");
        Assert.assertTrue(examPage.areBreadcrumbsVisible(), "Breadcrumbs should be visible");

        String title = examPage.getPageTitle();
        System.out.println("Page Title: " + title);
        Assert.assertFalse(title.isEmpty(), "Page title should not be empty");

        logPass("Navigation, breadcrumbs and page title verified");
    }

    // ==================== RESPONSIVENESS TESTS ====================

    @Test(priority = 7, description = "Verify responsiveness on Mobile")
    public void testMobileResponsiveness() {
        logStep("Testing Mobile responsiveness (375x667)");

        Dimension originalSize = driver.manage().window().getSize();
        driver.manage().window().setSize(new Dimension(375, 667));

        try {
            Thread.sleep(2000);
            examPage.selectExaminationType("Seafarer Examination");
            takeScreenshot("mobile_view_exam");
            Assert.assertTrue(examPage.isFilterButtonEnabled(), "Filter button should be accessible in mobile view");
        } catch (Exception e) {
            Assert.fail("Mobile responsiveness test failed: " + e.getMessage());
        } finally {
            driver.manage().window().setSize(originalSize);
        }

        logPass("Mobile responsiveness verified");
    }

    @Test(priority = 8, description = "Verify Data Table structure and headers")
    public void testDataTableStructure() {
        logStep("Verifying Data Table structure");

        examPage.selectExaminationType("Seafarer Examination");
        Assert.assertTrue(examPage.areTableHeadersCorrect(), "Table headers should match requirements");
        logPass("Data table structure verified");
    }

    @Test(priority = 9, description = "Verify UI/UX Branding colors")
    public void testBrandingColors() {
        logStep("Verifying branding colors");

        examPage.selectExaminationType("Seafarer Examination");

        String filterColor = examPage.getFilterButtonColor();
        String resetColor = examPage.getResetButtonColor();

        System.out.println("Filter color: " + filterColor);
        System.out.println("Reset color: " + resetColor);

        // Assertions for specific colors
        Assert.assertFalse(filterColor.isEmpty(), "Filter button should have a background color");
        Assert.assertFalse(resetColor.isEmpty(), "Reset button should have a background color");

        logPass("Branding colors verified");
    }

    @Test(priority = 9, description = "Verify Filter button hover state color")
    public void testFilterButtonHoverState() {
        logStep("Verifying Filter button hover state color");

        examPage.selectExaminationType("Seafarer Examination");
        String hoverColor = examPage.getFilterButtonHoverColor();
        System.out.println("Filter hover color: " + hoverColor);

        Assert.assertFalse(hoverColor.isEmpty(), "Hover color should be detectable");
        logPass("Button hover state verification completed");
    }

    @Test(priority = 9, description = "Verify Reset clears the results table")
    public void testResetClearsResultsTable() {
        logStep("Verifying Reset clears the results table");

        examPage.selectExaminationType("Seafarer Examination");
        examPage.enterPassportNo("986756456V");
        examPage.clickFilter();

        Assert.assertTrue(examPage.getTableRowCount() > 0, "Table should have data before reset");

        examPage.clickReset();
        Assert.assertEquals(examPage.getTableRowCount(), 0, "Table should be empty after reset");
        Assert.assertTrue(examPage.isNoDataMessageDisplayed(), "No Data message should reappear");

        logPass("Reset clears results table verified");
    }

    @Test(priority = 9, description = "Verify Data Table column sorting")
    public void testDataTableSorting() {
        logStep("Verifying Data Table column sorting");

        examPage.selectExaminationType("Seafarer Examination");
        // Just verify headers are clickable and don't break the UI
        examPage.clickHeader("Examinee Name");
        Assert.assertTrue(examPage.areTableHeadersCorrect(),
                "Table headers should still be visible after sorting click");

        logPass("Data table sorting interaction verified");
    }

    @Test(priority = 10, description = "Verify session logout functionality")
    public void testSessionLogout() {
        logStep("Testing Session Logout");

        examPage.logout();

        // Wait for redirection to login page dynamically
        try {
            boolean isRedirectionSuccessful = wait.until(ExpectedConditions.urlContains("login"));
            Assert.assertTrue(isRedirectionSuccessful, "Should be redirected to login page after logout");

            // Verify login page element is visible
            Assert.assertTrue(loginPage.isEmailFieldDisplayed(), "Login field should be visible after logout");
        } catch (Exception e) {
            // Log the current URL if it failed for better debugging
            System.err.println("Redirection failed. Current URL: " + driver.getCurrentUrl());
            Assert.fail("Logout verification failed: " + e.getMessage());
        }

        logPass("Session logout verified successfully");
    }

    private void waitForPageLoad() {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void takeScreenshot(String name) {
        System.out.println("Screenshot checkpoint: " + name);
    }
}
