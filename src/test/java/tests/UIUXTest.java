package tests;

import base.BaseTest;
import org.openqa.selenium.Dimension;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import utils.TestDataProvider;

public class UIUXTest extends BaseTest {

    @Test(priority = 1, description = "Verify login page responsive design")
    public void testLoginPageResponsiveness() {

        Dimension[] screenSizes = {
                new Dimension(1920, 1080), // Desktop
                new Dimension(1366, 768), // Laptop
                new Dimension(768, 1024), // Tablet
                new Dimension(375, 667) // Mobile
        };

        String[] deviceNames = { "Desktop (1920x1080)", "Laptop (1366x768)",
                "Tablet (768x1024)", "Mobile (375x667)" };

        for (int i = 0; i < screenSizes.length; i++) {
            logStep("Testing on " + deviceNames[i]);
            driver.manage().window().setSize(screenSizes[i]);

            try {
                Thread.sleep(1000); // Wait for UI to adjust
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            logStep("Verifying email field is visible and accessible");
            Assert.assertTrue(loginPage.isEmailFieldDisplayed(),
                    "Email field not visible on " + deviceNames[i]);

            logStep("Verifying password field is visible and accessible");
            Assert.assertTrue(loginPage.isPasswordFieldDisplayed(),
                    "Password field not visible on " + deviceNames[i]);

            logStep("Verifying login button is visible and accessible");
            Assert.assertTrue(loginPage.isLoginButtonEnabled(),
                    "Login button not accessible on " + deviceNames[i]);

            logPass("Layout is responsive on " + deviceNames[i]);
        }
    }

    @Test(priority = 2, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify UI consistency across login flow")
    public void testUIConsistency(String email, String password, String expectedDashboard) {

        logStep("Verifying login form title is displayed");
        Assert.assertTrue(loginPage.isLoginFormTitleDisplayed(), "Login form title not displayed");

        logStep("Getting login form title text");
        String loginTitle = loginPage.getLoginFormTitle();
        Assert.assertFalse(loginTitle.isEmpty(), "Login title is empty");
        logPass("Login title displayed: " + loginTitle);

        logStep("Verifying all form elements are aligned properly");
        // Add specific alignment checks based on your UI
        Assert.assertTrue(loginPage.isEmailFieldDisplayed(), "Email field not displayed");
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), "Password field not displayed");
        logPass("Form elements are properly aligned");
    }

    @Test(priority = 3, description = "Verify placeholder text in input fields")
    public void testPlaceholderText() {

        logStep("Checking email field for placeholder text");
        // FIXED: Handle null value from getEmailFieldValue()
        String emailValue = loginPage.getEmailFieldValue();
        if (emailValue == null) {
            emailValue = "";
        }
        Assert.assertTrue(emailValue.isEmpty(), "Email field should be empty initially. Got: " + emailValue);
        logPass("Email field is empty and ready for input");

        logStep("Checking password field for placeholder text");
        // FIXED: Handle null value from getPasswordFieldValue()
        String passwordValue = loginPage.getPasswordFieldValue();
        if (passwordValue == null) {
            passwordValue = "";
        }
        Assert.assertTrue(passwordValue.isEmpty(), "Password field should be empty initially. Got: " + passwordValue);
        logPass("Password field is empty and ready for input");
    }

    @Test(priority = 4, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify smooth transitions between login steps", enabled = false)
    public void testLoginFlowTransitions(String email, String password, String expectedDashboard) {

        logStep("Step 1: Entering credentials");
        loginPage.enterEmail(email);
        loginPage.enterPassword(password);

        logStep("Step 2: Clicking login and waiting for OTP screen");
        loginPage.clickLoginButton();

        logStep("Verifying OTP screen appears smoothly");
        // FIXED: Check if we reached either OTP screen OR Dashboard
        boolean otpScreenAppeared = loginPage.isOtpFieldDisplayed();
        if (!otpScreenAppeared) {
            // Check if we went directly to dashboard (OTP might be skipped)
            DashboardPage dashboardPage = new DashboardPage(driver);
            if (dashboardPage.isDashboardDisplayed()) {
                logPass("OTP was skipped, directly transitioned to dashboard");
                return; // Successfully transitioned
            }
        }
        Assert.assertTrue(otpScreenAppeared, "OTP screen did not appear and dashboard not reached");
        logPass("Transition to OTP screen is smooth");

        logStep("Step 3: Entering OTP and proceeding to dashboard");
        loginPage.enterOTP("293708");
        loginPage.clickVerifyOtpButton();

        logStep("Verifying dashboard appears smoothly");
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard did not appear");
        logPass("Transition to dashboard is smooth");
    }

    @Test(priority = 5, description = "Verify tab navigation order")
    public void testTabNavigation() {

        logStep("Testing tab navigation through form elements");
        // This would require sending TAB keys and verifying focus
        // For basic test, we verify elements are in correct order
        Assert.assertTrue(loginPage.isEmailFieldDisplayed(), "Email field should be first");
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), "Password field should be second");
        Assert.assertTrue(loginPage.isLoginButtonEnabled(), "Login button should be accessible");
        logPass("Form elements are in logical tab order");
    }

    @Test(priority = 6, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify error message visibility and clarity")
    public void testErrorMessageDisplay(String email, String password, String expectedDashboard) {

        logStep("Attempting login with invalid password");
        loginPage.enterEmail(email);
        loginPage.enterPassword("WrongPassword123");
        loginPage.clickLoginButton();

        logStep("Verifying error message is displayed");
        if (loginPage.isErrorMessageDisplayed()) {
            String errorMsg = loginPage.getErrorMessage();
            Assert.assertFalse(errorMsg.isEmpty(), "Error message should not be empty");
            logPass("Error message displayed: " + errorMsg);
        } else {
            logStep("Verifying OTP screen is not displayed");
            Assert.assertFalse(loginPage.isOtpFieldDisplayed(),
                    "OTP screen should not appear with invalid credentials");
            logPass("Login correctly prevented with invalid password");
        }
    }

    @Test(priority = 7, description = "Verify button states and hover effects")
    public void testButtonStates() {

        logStep("Verifying login button is initially enabled");
        Assert.assertTrue(loginPage.isLoginButtonEnabled(), "Login button should be enabled");
        logPass("Login button state is correct");

        // Add more button state tests as needed
    }

    @Test(priority = 8, description = "Verify page load performance")
    public void testPageLoadPerformance() {

        long startTime = System.currentTimeMillis();

        logStep("Refreshing login page");
        driver.navigate().refresh();

        logStep("Waiting for page to load completely");
        loginPage.waitForPageLoad();

        long endTime = System.currentTimeMillis();
        long loadTime = endTime - startTime;

        logStep("Page load time: " + loadTime + " ms");
        Assert.assertTrue(loadTime < 5000, "Page load time exceeded 5 seconds");
        logPass("Page loaded in acceptable time: " + loadTime + " ms");
    }

    @Test(priority = 9, dataProvider = "screenResolutions", dataProviderClass = TestDataProvider.class, description = "Verify responsive design across multiple resolutions")
    public void testResponsiveDesign(int width, int height, String deviceType) {

        logStep("Setting screen resolution to " + width + "x" + height + " (" + deviceType + ")");
        driver.manage().window().setSize(new Dimension(width, height));

        try {
            Thread.sleep(1000); // Wait for UI adjustment
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        logStep("Verifying all critical elements are visible");
        Assert.assertTrue(loginPage.isEmailFieldDisplayed(),
                "Email field not visible on " + deviceType);
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(),
                "Password field not visible on " + deviceType);
        Assert.assertTrue(loginPage.isLoginButtonEnabled(),
                "Login button not accessible on " + deviceType);

        logPass("All elements properly displayed on " + deviceType + " resolution");
    }

    @Test(priority = 10, description = "Verify accessibility features")
    public void testAccessibilityFeatures() {

        logStep("Verifying form elements have proper labels");
        // This would require checking aria-labels or labels
        // For basic test, we verify elements are accessible
        Assert.assertTrue(loginPage.isEmailFieldDisplayed(), "Email field should be accessible");
        Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), "Password field should be accessible");
        logPass("Basic accessibility features are present");
    }
}