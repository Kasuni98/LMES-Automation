package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;

public class DashboardPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private By dashboardTitle = By.xpath("//h1 | //div[contains(@class, 'text-2xl')] | //div[contains(text(), 'Good')]");
    private By logoutButton = By.id("logout");
    private By dashboardContainer = By.xpath("//div[contains(@class, 'overflow-y-scroll')] | //nav | //main");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        // Ensure ConfigReader.getTimeout() returns an int or long.
        long timeout;
        try {
            timeout = ConfigReader.getTimeout();
        } catch (Exception e) {
            timeout = 30; // Fallback if ConfigReader fails
        }

        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    public boolean isDashboardDisplayed() {
        try {
            // First, wait for the URL to change away from 'login' or 'otp'
            wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("login")));

            // Then wait for the container
            WebElement container = wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardContainer));
            return container.isDisplayed();
        } catch (Exception e) {
            System.out.println("Dashboard not found. Current URL: " + driver.getCurrentUrl());
            return false;
        }
    }

    public String getDashboardTitle() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardTitle)).getText();
        } catch (Exception e) {
            return "Title not found";
        }
    }

    public void clickLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }


    public boolean verifyDashboardType(String expectedDashboard) {
        try {
            // Wait for any text to appear in the title first
            WebElement titleElement = wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardTitle));
            String actualTitle = titleElement.getText().toLowerCase();
            String expected = expectedDashboard.toLowerCase();

            // Special mapping for Organization -> External
            if (expected.contains("organization")) {
                return actualTitle.contains("external") || actualTitle.contains("organization");
            }

            // Extract the role from the expected string (e.g., "Admin" from "Admin Dashboard")
            // This makes the test pass even if the UI says "Good Afternoon, Kasuni Admin"
            String role = expectedDashboard.split(" ")[0];

            boolean isMatch = actualTitle.toLowerCase().contains(role.toLowerCase());

            if (!isMatch) {
                System.out.println("Match Failed! Expected role: " + role + " | Actual UI text: " + actualTitle);
            }

            return isMatch;
        } catch (Exception e) {
            return false;
        }
    }

}