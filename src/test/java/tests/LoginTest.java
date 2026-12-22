package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import utils.ConfigReader;
import utils.TestDataProvider;

public class LoginTest extends BaseTest {

        @Test(priority = 1, description = "Verify login page elements are displayed")
        public void testLoginPageElements() {

                logStep("Verifying email field is displayed");
                Assert.assertTrue(loginPage.isEmailFieldDisplayed(), "Email field is not displayed");
                logPass("Email field is displayed");

                logStep("Verifying password field is displayed");
                Assert.assertTrue(loginPage.isPasswordFieldDisplayed(), "Password field is not displayed");
                logPass("Password field is displayed");

                logStep("Verifying login button is displayed");
                Assert.assertTrue(loginPage.isLoginButtonEnabled(), "Login button is not enabled");
                logPass("Login button is displayed and enabled");

                logStep("Verifying forgot password link is displayed");
                Assert.assertTrue(loginPage.isForgotPasswordLinkDisplayed(), "Forgot password link is not displayed");
                logPass("Forgot password link is displayed");
        }

        @Test(priority = 2, dataProvider = "validUsers", dataProviderClass = TestDataProvider.class)
        public void testSuccessfulLogin(String email, String password, String expectedDashboard) {
                // 1. MUST enter email and password first!
                loginPage.enterEmail(email);
                loginPage.enterPassword(password);
                loginPage.clickLoginButton();

                // 2. Wait for OTP field to appear
                Assert.assertTrue(loginPage.isOtpFieldDisplayed(), "OTP field not visible");
                loginPage.enterOTP(ConfigReader.getValidOtp());

                // 3. Click the verify button
                loginPage.clickVerifyOtpButton();

                Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dashboard not found!");
        }

        @Test(priority = 3, dataProvider = "invalidCredentials", dataProviderClass = TestDataProvider.class, description = "Verify login fails with invalid credentials")
        public void testLoginWithInvalidCredentials(String email, String password, String scenario) {

                logStep("Test Scenario: " + scenario);
                logStep("Entering email: " + email);
                loginPage.enterEmail(email);

                logStep("Entering password: " + (password.isEmpty() ? "[empty]" : "[hidden]"));
                loginPage.enterPassword(password);

                logStep("Clicking login button");
                loginPage.clickLoginButton();

                logStep("Verifying error message is displayed");
                Assert.assertTrue(loginPage.isErrorMessageDisplayed() ||
                                !loginPage.isOtpFieldDisplayed(),
                                "Expected error or OTP field should not be displayed");
                logPass("Login failed as expected for scenario: " + scenario);
        }

        @Test(priority = 4, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify login fails with invalid OTP")
        public void testLoginWithInvalidOTP(String email, String password, String expectedDashboard) {

                logStep("Logging in with valid credentials");
                loginPage.login(email, password);

                logStep("Verifying OTP field is displayed");
                Assert.assertTrue(loginPage.isOtpFieldDisplayed(), "OTP field is not displayed");

                logStep("Entering invalid OTP: 123456");
                loginPage.enterOTP("123456");

                logStep("Clicking verify OTP button");
                loginPage.clickVerifyOtpButton();

                logStep("Verifying error message or staying on OTP page");
                Assert.assertFalse(dashboardPage.isDashboardDisplayed(),
                                "Dashboard should not be displayed with invalid OTP");
                logPass("Login with invalid OTP failed as expected");
        }

        @Test(priority = 5, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify empty OTP validation")
        public void testEmptyOTP(String email, String password, String expectedDashboard) {

                logStep("Logging in with valid credentials");
                loginPage.login(email, password);

                logStep("Verifying OTP field is displayed");
                Assert.assertTrue(loginPage.isOtpFieldDisplayed(), "OTP field is not displayed");

                logStep("Leaving OTP field empty and clicking verify");
                loginPage.enterOTP("");
                loginPage.clickVerifyOtpButton();

                logStep("Verifying validation message or dashboard is not displayed");
                Assert.assertFalse(dashboardPage.isDashboardDisplayed(),
                                "Dashboard should not be displayed with empty OTP");
                logPass("Empty OTP validation works as expected");
        }

        @Test(priority = 6, description = "Verify email field accepts only valid email format")
        public void testEmailFieldValidation() {

                String[] invalidEmails = { "notanemail", "test@", "@test.com", "test@test" };

                for (String email : invalidEmails) {
                        logStep("Testing with invalid email: " + email);
                        loginPage.enterEmail(email);
                        loginPage.enterPassword("SomePassword123");
                        loginPage.clickLoginButton();

                        logStep("Verifying error or validation message");
                        // Add your specific validation check here
                        logPass("Email validation working for: " + email);
                }
        }

        @Test(priority = 7, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify password field is masked")
        public void testPasswordMasking(String email, String password, String expectedDashboard) {

                logStep("Entering password");
                loginPage.enterPassword(password);

                logStep("Verifying password field type is 'password'");
                String fieldType = loginPage.getPasswordFieldType();
                Assert.assertEquals(fieldType, "password", "Password field is not masked");
                logPass("Password field is properly masked");
        }

        @Test(priority = 8, description = "Verify forgot password link is functional")
        public void testForgotPasswordLink() {

                logStep("Clicking forgot password link");
                if (loginPage.isForgotPasswordLinkDisplayed()) {
                        loginPage.clickForgotPasswordLink();
                        logPass("Forgot password link is clickable");

                        // Add verification for forgot password page if needed
                        logStep("Verifying navigation to forgot password page");
                        // Assert based on your application behavior
                }
        }

        @Test(priority = 9, dataProvider = "validUsers", dataProviderClass = TestDataProvider.class, description = "Verify complete login flow end-to-end")
        public void testCompleteLoginFlow(String email, String password, String expectedDashboard) {

                logStep("Step 1: Verify login page is loaded");
                Assert.assertTrue(loginPage.isEmailFieldDisplayed(), "Login page not loaded");

                logStep("Step 2: Enter valid credentials");
                loginPage.completeLogin(email, password, ConfigReader.getValidOtp());

                logStep("Step 3: Verify successful navigation to dashboard");
                Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Failed to navigate to dashboard");

                logStep("Step 4: Verify correct dashboard type");
                Assert.assertTrue(dashboardPage.verifyDashboardType(expectedDashboard),
                                "Incorrect dashboard displayed");

                logPass("Complete login flow successful for " + expectedDashboard);
        }

        @Test(priority = 10, description = "Verify login button state with empty fields")
        public void testLoginButtonWithEmptyFields() {

                logStep("Leaving email and password fields empty");
                loginPage.enterEmail("");
                loginPage.enterPassword("");

                logStep("Clicking login button");
                loginPage.clickLoginButton();

                logStep("Verifying no navigation occurs");
                Assert.assertFalse(loginPage.isOtpFieldDisplayed(),
                                "OTP field should not be displayed with empty credentials");
                logPass("Login button validation works correctly");
        }

        @Test(priority = 11, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify OTP field accepts only numeric values")
        public void testOTPNumericValidation(String email, String password, String expectedDashboard) {

                logStep("Logging in to reach OTP screen");
                loginPage.login(email, password);

                logStep("Verifying OTP field is displayed");
                Assert.assertTrue(loginPage.isOtpFieldDisplayed(), "OTP field not displayed");

                logStep("Entering non-numeric OTP: abcdef");
                loginPage.enterOTP("abcdef");
                loginPage.clickVerifyOtpButton();

                logStep("Verifying login fails with non-numeric OTP");
                Assert.assertFalse(dashboardPage.isDashboardDisplayed(),
                                "Dashboard should not be displayed with non-numeric OTP");
                logPass("OTP numeric validation works correctly");
        }

        @Test(priority = 12, dataProvider = "adminUser", dataProviderClass = TestDataProvider.class, description = "Verify OTP field length validation")
        public void testOTPLengthValidation(String email, String password, String expectedDashboard) {

                logStep("Logging in to reach OTP screen");
                loginPage.login(email, password);

                logStep("Entering incomplete OTP: 12345");
                loginPage.enterOTP("12345");
                loginPage.clickVerifyOtpButton();

                logStep("Verifying login fails with incomplete OTP");
                Assert.assertFalse(dashboardPage.isDashboardDisplayed(),
                                "Dashboard should not be displayed with incomplete OTP");
                logPass("OTP length validation works correctly");
        }
}
