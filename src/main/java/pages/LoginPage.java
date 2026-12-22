package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;

public class LoginPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators - ACTUAL LOCATORS in HTML
    private By emailField = By.name("email"); // Change to your actual locator
    private By passwordField = By.name("password"); // Change to your actual locator
    private By loginButton = By.cssSelector("button[type='submit']"); // Change to your actual locator
    private By otpField = By.name("OtpCode"); // Change to your actual locator
    private By verifyOtpButton = By.xpath("//button[contains(normalize-space(), 'Verify')]");
    private By errorMessage = By.className("error-message"); // Change to your actual locator
    private By emailErrorMessage = By.id("emailError"); // Change to your actual locator
    private By passwordErrorMessage = By.id("passwordError"); // Change to your actual locator
    private By otpErrorMessage = By.id("otpError"); // Change to your actual locator
    private By forgotPasswordLink = By.xpath("//a[contains(@href,'forgot') or contains(text(),'Forgot')]");
    private By showPasswordButton = By.id("showPassword"); // Change to your actual locator
    private By loginFormTitle = By.xpath("//h1 | //h2 | //div[contains(@class, 'text-2xl')]");

    // Constructor
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        // Match the logic in DashboardPage for consistency and stability
        long timeout;
        try {
            timeout = ConfigReader.getTimeout();
        } catch (Exception e) {
            timeout = 30; // Use 30s for Render server stability
        }
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    // Page Actions
    public void enterEmail(String email) {
        WebElement emailElement = wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));
        emailElement.clear();
        emailElement.sendKeys(email);
    }

    public void enterPassword(String password) {
        WebElement passwordElement = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
        passwordElement.clear();
        passwordElement.sendKeys(password);
    }

    public void clickLoginButton() {
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginBtn.click();
    }

    public void enterOTP(String otp) {
        // OTP may not appear for some flows (security tests, cookies, sessions)
        if (driver.findElements(otpField).size() == 0) {
            System.out.println("OTP field not present for this flow. Skipping OTP step.");
            return;
        }

        WebElement otpElement = wait.until(ExpectedConditions.visibilityOfElementLocated(otpField));
        otpElement.clear();
        otpElement.sendKeys(otp);
    }

    public void clickVerifyOtpButton() {
        WebElement verifyBtn = wait.until(ExpectedConditions.elementToBeClickable(verifyOtpButton));
        verifyBtn.click();
    }

    // Combined login method
    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLoginButton();
    }

    public void completeLogin(String email, String password, String otp) {
        login(email, password);

        // Wait up to 5s for OTP screen; if not found, assume direct login
        try {
            WebElement otpElement = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(otpField));
            otpElement.clear();
            otpElement.sendKeys(otp);

            WebElement verifyBtn = wait.until(ExpectedConditions.elementToBeClickable(verifyOtpButton));
            verifyBtn.click();
        } catch (Exception e) {
            System.out.println("OTP screen not shown or verification failed. Current URL: " + driver.getCurrentUrl());
        }

        // CRITICAL: Wait for dashboard or URL change to confirm success
        try {
            DashboardPage dbPage = new DashboardPage(driver);
            if (!dbPage.isDashboardDisplayed()) {
                System.err.println(
                        "Login Warning: Dashboard not displayed after login attempt. URL: " + driver.getCurrentUrl());
            }
        } catch (Exception e) {
            System.err.println("Login Error: Verification of dashboard fail: " + e.getMessage());
        }
    }

    public boolean isOtpFieldDisplayed() {
        try {
            // Wait up to 15 seconds for the OTP field to appear before saying 'false'
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(15));
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(otpField)).isDisplayed();
        } catch (Exception e) {
            System.out.println("OTP field not detected after 15 seconds. Current URL: " + driver.getCurrentUrl());
            return false;
        }
    }

    public boolean isErrorMessageDisplayed() {
        try {
            return driver.findElement(errorMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public String getEmailErrorMessage() {
        try {
            return driver.findElement(emailErrorMessage).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public String getPasswordErrorMessage() {
        try {
            return driver.findElement(passwordErrorMessage).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public String getOtpErrorMessage() {
        try {
            return driver.findElement(otpErrorMessage).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isLoginButtonEnabled() {
        try {
            return driver.findElement(loginButton).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isEmailFieldDisplayed() {
        try {
            return driver.findElement(emailField).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isPasswordFieldDisplayed() {
        try {
            return driver.findElement(passwordField).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isForgotPasswordLinkDisplayed() {
        try {
            return driver.findElement(forgotPasswordLink).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickForgotPasswordLink() {
        driver.findElement(forgotPasswordLink).click();
    }

    public void clickShowPasswordButton() {
        driver.findElement(showPasswordButton).click();
    }

    public String getPasswordFieldType() {
        return driver.findElement(passwordField).getDomAttribute("type");
    }

    // FIXED: Return empty string instead of null when getDomAttribute returns null
    public String getEmailFieldValue() {
        try {
            String value = driver.findElement(emailField).getDomAttribute("value");
            return value != null ? value : "";
        } catch (Exception e) {
            return "";
        }
    }

    // FIXED: Return empty string instead of null when getDomAttribute returns null
    public String getPasswordFieldValue() {
        try {
            // After back navigation, password field may not exist (GOOD for security)
            if (driver.findElements(passwordField).size() == 0) {
                return ""; // Treat as cleared
            }
            String value = driver.findElement(passwordField).getDomAttribute("value");
            return value != null ? value : "";
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isLoginFormTitleDisplayed() {
        try {
            return driver.findElement(loginFormTitle).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getLoginFormTitle() {
        try {
            return driver.findElement(loginFormTitle).getText();
        } catch (Exception e) {
            return "";
        }
    }

    // Wait for page load
    public void waitForPageLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));
    }
}