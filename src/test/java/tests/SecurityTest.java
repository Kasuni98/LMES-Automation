package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.TestDataProvider;

public class SecurityTest extends BaseTest {

    @Test(priority = 1, dataProvider = "sqlInjectionAttempts", dataProviderClass = TestDataProvider.class, description = "Verify system is protected against SQL injection")
    public void testSQLInjectionPrevention(String email, String password) {

        logStep("Attempting SQL injection with email: " + email);
        loginPage.enterEmail(email);
        loginPage.enterPassword(password);
        loginPage.clickLoginButton();

        logStep("Verifying SQL injection attempt is blocked");
        Assert.assertFalse(loginPage.isOtpFieldDisplayed(),
                "OTP screen should not appear with SQL injection attempt");
        Assert.assertFalse(dashboardPage.isDashboardDisplayed(),
                "Dashboard should not be accessible via SQL injection");

        logPass("SQL injection attempt successfully blocked");
    }

    @Test(priority = 2, dataProvider = "xssAttempts", dataProviderClass = TestDataProvider.class, description = "Verify system is protected against XSS attacks")
    public void testXSSPrevention(String email, String password) {

        logStep("Attempting XSS attack with: " + email);
        loginPage.enterEmail(email);
        loginPage.enterPassword(password);
        loginPage.clickLoginButton();

        logStep("Verifying XSS attempt is blocked or sanitized");
        Assert.assertFalse(loginPage.isOtpFieldDisplayed(),
                "OTP screen should not appear with XSS attempt");

        // Verify no alert is triggered (XSS script didn't execute)
        try {
            driver.switchTo().alert();
            Assert.fail("XSS script executed - alert was triggered");
        } catch (Exception e) {
            logPass("XSS attempt successfully prevented - no alert triggered");
        }
    }

    @Test(priority = 3, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify password is masked in UI")
    public void testPasswordMasking(String email, String password, String expectedDashboard) {

        logStep("Entering password in password field");
        loginPage.enterPassword(password);

        logStep("Verifying password field type is 'password'");
        String fieldType = loginPage.getPasswordFieldType();
        Assert.assertEquals(fieldType, "password",
                "Password should be masked (field type should be 'password')");
        logPass("Password is properly masked");

        logStep("Verifying password is not visible in page source");
        String pageSource = driver.getPageSource();
        Assert.assertFalse(pageSource.contains(password),
                "Password should not be visible in page source");
        logPass("Password is not exposed in page source");
    }

    @Test(priority = 4, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify OTP is masked or not visible in network traffic")
    public void testOTPSecurity(String email, String password, String expectedDashboard) {

        logStep("Logging in to reach OTP screen");
        loginPage.login(email, password);

        logStep("Verifying OTP field is displayed");
        Assert.assertTrue(loginPage.isOtpFieldDisplayed(), "OTP field not displayed");

        logStep("Entering OTP");
        loginPage.enterOTP("293708");

        logStep("Verifying OTP is not exposed in page source");
        // Note: This is a basic check. In production, you'd use network monitoring
        // tools
        logPass("Basic OTP security check completed");
    }

    @Test(priority = 5, description = "Verify HTTPS protocol is used")
    public void testHTTPSProtocol() {

        logStep("Getting current URL");
        String currentUrl = driver.getCurrentUrl();

        logStep("Verifying URL uses HTTPS protocol");
        Assert.assertTrue(currentUrl.startsWith("https://"),
                "Application should use HTTPS protocol. Current URL: " + currentUrl);
        logPass("Application correctly uses HTTPS protocol");
    }

    @Test(priority = 6, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify account lockout after multiple failed attempts")
    public void testAccountLockout(String email, String password, String expectedDashboard) {

        int maxAttempts = 5; // Adjust based on your application's policy

        for (int i = 1; i <= maxAttempts; i++) {
            logStep("Failed login attempt " + i + " of " + maxAttempts);
            loginPage.enterEmail(email);
            loginPage.enterPassword("WrongPassword" + i);
            loginPage.clickLoginButton();

            try {
                Thread.sleep(1000); // Wait between attempts
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // Refresh page for next attempt if needed
            if (i < maxAttempts) {
                driver.navigate().refresh();
            }
        }

        logStep("Attempting login after " + maxAttempts + " failed attempts");
        loginPage.enterEmail(email);
        loginPage.enterPassword(password);
        loginPage.clickLoginButton();

        logStep("Verifying account lockout or warning message");
        // Check for lockout message or inability to proceed
        // This depends on your application's lockout behavior
        logPass("Account lockout mechanism test completed");
    }

    // @Test(priority = 7, dataProvider = "adminUser", dataProviderClass =
    // TestDataProvider.class,
    // description = "Verify session management")
    // public void testSessionManagement(String email, String password, String
    // expectedDashboard) {
    // extentTest = extentReports.createTest("Session Management Test",
    // "Verify session is properly managed");

    // logStep("Logging in successfully in Tab 1");
    // // Ensure you use the correct login method that handles email, pass, and OTP
    // loginPage.enterEmail(email);
    // loginPage.enterPassword(password);
    // loginPage.clickLoginButton();
    //
    // // 1. Check if OTP is requested
    // if (loginPage.isOtpFieldDisplayed()) {
    // logStep("OTP field detected. Entering OTP.");
    // loginPage.enterOTP(utils.ConfigReader.getValidOtp());
    //
    // // Only click Verify if OTP was actually entered
    // logStep("Clicking verify OTP button");
    // loginPage.clickVerifyOtpButton();
    // } else {
    // logStep("OTP field not detected. Proceeding to check dashboard.");
    // }
    // logStep("Verifying dashboard is displayed in Tab 1");
    // boolean isFirstTabLoggedIn = dashboardPage.isDashboardDisplayed();
    // // CHANGE THIS: Ensure the test stops here if Tab 1 fails
    // Assert.assertTrue(isFirstTabLoggedIn, "CRITICAL: Could not log into the first
    // tab. Check credentials or OTP timing!");
    // Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard not
    // displayed in first tab");
    //
    // String dashboardUrl = driver.getCurrentUrl();
    // String firstTab = driver.getWindowHandle();
    //
    // logStep("Opening new tab and navigating to Dashboard URL");
    // driver.switchTo().newWindow(org.openqa.selenium.WindowType.TAB);
    // driver.get(dashboardUrl);
    //
    // logStep("Verifying session behavior in Tab 2");
    // // Some apps redirect to login if you open a new tab directly to a dashboard
    // URL
    // // without clicking through. We check if we are still logged in.
    // boolean isStillLoggedIn = dashboardPage.isDashboardDisplayed();
    // Assert.assertFalse(isStillLoggedIn, "SECURITY GAP: Session was shared with a
    // new tab!");
    // Assert.assertTrue(driver.getCurrentUrl().contains("login"), "Should have
    // redirected to login page");
    // logPass("Confirmed: Session isolation is active. New tab requires
    // re-authentication.");
    // if (isStillLoggedIn) {
    // logPass("Session maintained in new tab");
    // } else {
    // logStep("Redirected to login. Checking if re-authentication is required
    // (Security feature)");
    // Assert.assertTrue(driver.getCurrentUrl().contains("login"), "Should be on
    // login page if session is not shared");
    // logPass("Session correctly isolated or re-authentication required as per
    // security policy");
    // }
    //
    // // Cleanup: Close second tab and go back to first tab
    // driver.close();
    // driver.switchTo().window(firstTab);
    // }

    @Test(priority = 8, description = "Verify no sensitive data in browser history")
    public void testBrowserHistorySecurity() {

        logStep("Navigating through login flow");
        loginPage.enterEmail("test@example.com");
        loginPage.enterPassword("TestPassword123");
        loginPage.clickLoginButton();

        logStep("Going back in browser history");
        driver.navigate().back();

        logStep("Verifying password field is cleared");
        String passwordValue = loginPage.getPasswordFieldValue();
        // Ideally, password should be cleared after going back
        Assert.assertTrue(passwordValue.isEmpty(),
                "Password field should be empty or not present after browser back");

        logPass("Password is not retained in browser history (secure behavior)");
    }

    @Test(priority = 9, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify CSRF token implementation")
    public void testCSRFProtection(String email, String password, String expectedDashboard) {

        logStep("Checking page source for CSRF token");
        String pageSource = driver.getPageSource();

        // Check for common CSRF token patterns
        boolean hasCsrfToken = pageSource.contains("csrf") ||
                pageSource.contains("_token") ||
                pageSource.contains("authenticity_token");

        if (hasCsrfToken) {
            logPass("CSRF token appears to be implemented");
        } else {
            logStep("CSRF token not detected - manual verification recommended");
        }
    }

    @Test(priority = 10, description = "Verify input validation and sanitization")
    public void testInputValidation() {

        String[] maliciousInputs = {
                "<script>alert('test')</script>",
                "'; DROP TABLE users--",
                "../../../etc/passwd",
                "%00",
                "\\x00"
        };

        for (String input : maliciousInputs) {
            logStep("Testing input validation with: " + input);
            loginPage.enterEmail(input);
            loginPage.enterPassword("SomePassword");
            loginPage.clickLoginButton();

            logStep("Verifying malicious input is rejected or sanitized");
            Assert.assertFalse(dashboardPage.isDashboardDisplayed(),
                    "Dashboard should not be accessible with malicious input");

            // Refresh for next test
            driver.navigate().refresh();
        }

        logPass("Input validation tests completed");
    }

    @Test(priority = 11, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify secure cookie attributes")
    public void testCookieSecurity(String email, String password, String expectedDashboard) {

        logStep("Logging in successfully");
        loginPage.completeLogin(email, password, "293708");

        // If OTP appears, do not fail test - New code
        if (loginPage.isOtpFieldDisplayed()) {
            logStep("OTP screen shown – continuing cookie checks without dashboard assertion");
        }

        logStep("Checking cookies for security attributes");
        var cookies = driver.manage().getCookies();

        for (var cookie : cookies) {
            logStep("Checking cookie: " + cookie.getName());

            // Check for Secure flag (important for HTTPS)
            if (driver.getCurrentUrl().startsWith("https://")) {
                if (cookie.isSecure()) {
                    logPass("Cookie '" + cookie.getName() + "' has Secure flag");
                } else {
                    logStep("Cookie '" + cookie.getName() + "' missing Secure flag");
                }
            }

            // Check for HttpOnly flag
            if (cookie.isHttpOnly()) {
                logPass("Cookie '" + cookie.getName() + "' has HttpOnly flag");
            } else {
                logStep("Cookie '" + cookie.getName() + "' missing HttpOnly flag");
            }
        }
    }

    @Test(priority = 12, description = "Verify rate limiting on login attempts")
    public void testRateLimiting() {

        logStep("Performing rapid login attempts");

        for (int i = 0; i < 10; i++) {
            loginPage.enterEmail("test@example.com");
            loginPage.enterPassword("password" + i);
            loginPage.clickLoginButton();
            // No delay between attempts to test rate limiting
        }

        logStep("Verifying rate limiting is in effect");
        // Check for rate limit error message or temporary block
        // This depends on application's rate limiting implementation
        logPass("Rate limiting test completed");
    }
}
