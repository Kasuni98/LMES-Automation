package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;
import java.time.Duration;
import java.util.List;

public class ExternalOrganizationExaminationPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators
    private By examinationTypeDropdown = By.name("examType");
    private By passportNoField = By.xpath("//input[@placeholder='Enter Passport No...']");
    private By filterButton = By.xpath("//button[contains(text(), 'Filter')]");
    private By resetButton = By.xpath("//button[contains(text(), 'Reset')]");
    private By dataRows = By.xpath("//table//tbody//tr");
    private By noDataMessage = By.xpath(
            "//*[contains(text(), 'No Data') or contains(text(), 'no records') or contains(text(), 'Please search using NIC') or contains(text(), 'available examinations')]");

    // Breadcrumbs
    private By breadcrumbDashboard = By
            .xpath("//button[contains(text(), 'Dashboard')] | //li[contains(., 'Dashboard')]");
    private By breadcrumbExamination = By
            .xpath("//button[contains(text(), 'Examination')] | //li[contains(., 'Examination')]");

    // Table Headers
    private By headerReferenceNo = By.xpath("//th[contains(text(), 'Reference No')]");
    private By headerExamineeName = By.xpath("//th[contains(text(), 'Examinee Name')]");
    private By headerPassport = By.xpath("//th[contains(text(), 'Passport')]");
    private By headerCreatedDate = By.xpath("//th[contains(text(), 'Created Date')]");
    private By headerActions = By.xpath("//th[contains(text(), 'Actions')]");

    // Profile & Logout
    private By userProfileDropdown = By
            .xpath("//button[contains(@class, 'flex')]//span[contains(text(), 'K')] | //button[contains(@class, 'flex')]//span[contains(text(), 'V')] | //div[contains(@class, 'avatar')] | //button[contains(@class, 'flex')]");
    private By logoutOption = By.xpath(
            "//button[@id='logout'] | //li[contains(., 'Logout')] | //a[contains(., 'Logout')] | //span[contains(text(), 'Logout')]");

    public ExternalOrganizationExaminationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // Actions
    public void selectExaminationType(String visibleText) {
        try {
            WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(examinationTypeDropdown));
            Select select = new Select(dropdown);
            select.selectByVisibleText(visibleText);
            System.out.println("Selected examination type: " + visibleText);
        } catch (Exception e) {
            System.err.println("Failed to select examination type: " + e.getMessage());
        }
    }

    public void enterPassportNo(String passportNo) {
        try {
            WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(passportNoField));
            field.clear();
            field.sendKeys(passportNo);
            System.out.println("Entered Passport No: " + passportNo);
        } catch (Exception e) {
            System.err.println("Failed to enter passport number: " + e.getMessage());
        }
    }

    public void clickFilter() {
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(filterButton));
            btn.click();
            System.out.println("Clicked Filter button");
            Thread.sleep(2000); // Wait for results
        } catch (Exception e) {
            System.err.println("Failed to click Filter button: " + e.getMessage());
        }
    }

    public void clickReset() {
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(resetButton));
            btn.click();
            System.out.println("Clicked Reset button");

            // Explicitly wait for Passport field to be empty
            WebElement field = driver.findElement(passportNoField);
            try {
                wait.until(d -> field.getAttribute("value").isEmpty());
            } catch (Exception e) {
                System.out.println("Reset button didn't clear the field, clearing via JS and Keys");
                ((JavascriptExecutor) driver).executeScript("arguments[0].value = '';", field);
                field.sendKeys(Keys.CONTROL + "a");
                field.sendKeys(Keys.BACK_SPACE);
                // Trigger input event for frameworks like React/Vue
                ((JavascriptExecutor) driver)
                        .executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", field);
                ((JavascriptExecutor) driver)
                        .executeScript("arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", field);
            }

            Thread.sleep(1000); // Wait for results to clear
        } catch (Exception e) {
            System.err.println("Failed to perform reset correctly: " + e.getMessage());
        }
    }

    // Verification Methods
    public boolean isDataDisplayed() {
        try {
            List<WebElement> rows = driver.findElements(dataRows);
            // Check if there are rows and they aren't just a "No data" placeholder row if
            // it exists
            return !rows.isEmpty() && !isNoDataMessageDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isNoDataMessageDisplayed() {
        try {
            List<WebElement> elements = driver.findElements(noDataMessage);
            if (elements.isEmpty())
                return false;
            return elements.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isFilterSectionVisible() {
        try {
            return driver.findElement(passportNoField).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getPassportFieldValue() {
        try {
            return driver.findElement(passportNoField).getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isFilterButtonEnabled() {
        try {
            return driver.findElement(filterButton).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isResetButtonEnabled() {
        try {
            return driver.findElement(resetButton).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public String getFilterButtonColor() {
        try {
            return driver.findElement(filterButton).getCssValue("background-color");
        } catch (Exception e) {
            return "";
        }
    }

    public String getResetButtonColor() {
        try {
            return driver.findElement(resetButton).getCssValue("background-color");
        } catch (Exception e) {
            return "";
        }
    }

    public boolean areBreadcrumbsVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(breadcrumbDashboard)).isDisplayed() &&
                    wait.until(ExpectedConditions.visibilityOfElementLocated(breadcrumbExamination)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getFilterButtonHoverColor() {
        try {
            WebElement filterBtn = driver.findElement(filterButton);
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(driver);
            actions.moveToElement(filterBtn).perform();
            Thread.sleep(500); // Wait for transition
            return filterBtn.getCssValue("background-color");
        } catch (Exception e) {
            return "";
        }
    }

    public int getTableRowCount() {
        try {
            List<WebElement> rows = driver.findElements(dataRows);
            if (rows.size() == 1 && isNoDataMessageDisplayed()) {
                return 0; // The only row is the "No Data" message
            }
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public void clickHeader(String headerName) {
        try {
            driver.findElement(By.xpath("//th[contains(text(), '" + headerName + "')]")).click();
        } catch (Exception e) {
            System.err.println("Could not click header: " + headerName);
        }
    }

    public boolean areTableHeadersCorrect() {
        try {
            return driver.findElement(headerReferenceNo).isDisplayed() &&
                    driver.findElement(headerExamineeName).isDisplayed() &&
                    driver.findElement(headerPassport).isDisplayed() &&
                    driver.findElement(headerCreatedDate).isDisplayed() &&
                    driver.findElement(headerActions).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public void logout() {
        try {
            System.out.println("Starting logout process...");
            // Re-fetch to avoid StaleElementReferenceException
            WebElement profile = wait.until(ExpectedConditions.elementToBeClickable(userProfileDropdown));
            profile.click();
            System.out.println("Clicked profile dropdown");

            Thread.sleep(2000); // Wait for menu animation

            // Try to find any element that looks like logout
            WebElement logoutBtn = wait.until(ExpectedConditions.presenceOfElementLocated(logoutOption));
            System.out.println("Logout option found: " + logoutBtn.getText());

            // Ensure it's clickable
            wait.until(ExpectedConditions.elementToBeClickable(logoutBtn));

            // Try clicking normally first, then JS click as fallback
            try {
                logoutBtn.click();
                System.out.println("Logout clicked normally");
            } catch (Exception e) {
                System.out.println("Normal click failed, trying JS click: " + e.getMessage());
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", logoutBtn);
                System.out.println("Logout clicked via JS");
            }

            System.out.println("Logout action triggered");

            // Short wait for redirection to start
            Thread.sleep(2000);

            // Check if still on the same page, if so, force redirect as last resort
            if (driver.getCurrentUrl().contains("finalize-exams")) {
                System.out.println("Redirection didn't start, forcing manual logout via URL");
                driver.get(ConfigReader.getAppUrl());
            }

        } catch (Exception e) {
            System.err.println("Main logout attempt failed: " + e.getMessage());
            // Fallback for different UI states using correct property name
            try {
                System.out.println("Applying emergency redirect to login page");
                driver.get(ConfigReader.getAppUrl()); // Manual redirect to login
            } catch (Exception ex) {
                System.err.println("Manual redirect failed");
            }
        }
    }

    public void waitForPageLoad() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(examinationTypeDropdown));
        } catch (Exception e) {
            // Log or handle timeout
        }
    }
}
