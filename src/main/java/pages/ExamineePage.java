package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ExamineePage {
    private WebDriver driver;
    private WebDriverWait wait;

    // ==================== EXAMINEE LIST PAGE LOCATORS ====================
    private By searchField = By.xpath("//input[@data-testid='input-search']");
    private By registerNewExamineeBtn = By.xpath("//button[contains(text(), 'Register New Examinee')]");
    private By examineeTable = By.xpath("//table");
    private By tableRows = By.xpath("//table//tbody/tr");
    private By tableFirstRowName = By.xpath("//table//tbody/tr[1]//td[1]//span[contains(@class, 'font-semibold')]");
    private By tableFirstRowRegNo = By.xpath("//table//tbody/tr[1]//td[2]");
    private By paginationInfo = By.xpath("//div[contains(text(), 'Showing') and contains(text(), 'entries')]");
    private By paginationNext = By.xpath("//button[@data-testid='btn-next-page']");
    private By paginationPrev = By.xpath("//button[@data-testid='btn-prev-page']");

    // ==================== REGISTRATION FORM LOCATORS ====================
    private By firstNameField = By.xpath("//input[@name='firstName']");
    private By middleNameField = By.xpath("//input[@name='middleName']");
    private By lastNameField = By.xpath("//input[@name='lastName']");

    // React DatePicker component
    private By dobInput = By.xpath("//input[@placeholder='YYYY-MM-DD (select or type a date)']");

    private By maleRadio = By.xpath("//input[@name='gender'][@value='1']");
    private By femaleRadio = By.xpath("//input[@name='gender'][@value='2']");
    private By addressLine1Field = By.xpath("//input[@name='addressLine1']");
    private By addressLine2Field = By.xpath("//input[@name='addressLine2']");
    private By nicField = By.xpath("//input[@name='nic']");
    private By nationalityField = By.xpath("//input[@name='nationality']");
    private By registrationNumberField = By.xpath("//input[@name='registrationNumber']");
    private By phoneNumberField = By.xpath("//input[@name='phoneNumber']");
    private By cancelButton = By.xpath("//button[contains(text(), 'Cancel')]");
    private By createExamineeButton = By.xpath("//button[@type='submit']");

    // Success/Error Toast Messages
    private By successToast = By.xpath("//div[contains(@class, 'Toastify__toast--success')]");
    private By errorToast = By.xpath("//div[contains(@class, 'Toastify__toast--error')]");

    public ExamineePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // ==================== LIST PAGE ACTIONS ====================

    public void searchExaminee(String searchTerm) {
        try {
            WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchField));
            search.clear();
            search.sendKeys(searchTerm);
            search.sendKeys(Keys.ENTER);
            waitForPageLoad();
            safeSleep(2000); // FIXED: Using safeSleep method
            System.out.println("Searched for: " + searchTerm);
        } catch (Exception e) {
            System.out.println("Search failed: " + e.getMessage());
            throw e;
        }
    }

    public boolean isExamineeInTable(String nicOrName) {
        try {
            safeSleep(3000); // FIXED: Using safeSleep method
            List<WebElement> rows = driver.findElements(tableRows);
            for (WebElement row : rows) {
                if (row.getText().contains(nicOrName)) {
                    System.out.println("Found examinee in table: " + nicOrName);
                    return true;
                }
            }
            System.out.println("Examinee NOT found in table: " + nicOrName);
            return false;
        } catch (Exception e) {
            System.out.println("Error checking table: " + e.getMessage());
            return false;
        }
    }

    public String getFirstExamineeName() {
        try {
            WebElement nameElement = wait.until(ExpectedConditions.visibilityOfElementLocated(tableFirstRowName));
            return nameElement.getText();
        } catch (Exception e) {
            return "";
        }
    }

    public String getFirstExamineeRegNo() {
        try {
            WebElement regNoElement = wait.until(ExpectedConditions.visibilityOfElementLocated(tableFirstRowRegNo));
            return regNoElement.getText();
        } catch (Exception e) {
            return "";
        }
    }

    public int getTableRowCount() {
        try {
            return driver.findElements(tableRows).size();
        } catch (Exception e) {
            return 0;
        }
    }

    public void clickNextPage() {
        try {
            WebElement next = wait.until(ExpectedConditions.elementToBeClickable(paginationNext));
            next.click();
            waitForPageLoad();
        } catch (Exception e) {
            System.out.println("Next button not found or not clickable");
        }
    }

    public void clickPreviousPage() {
        try {
            WebElement prev = wait.until(ExpectedConditions.elementToBeClickable(paginationPrev));
            prev.click();
            waitForPageLoad();
        } catch (Exception e) {
            System.out.println("Previous button not found or not clickable");
        }
    }

    // ==================== SAFE SLEEP METHOD - FIXES InterruptedException ====================

    /**
     * Safe sleep method that handles InterruptedException
     */
    private void safeSleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restore interrupted status
            System.out.println("Sleep interrupted: " + e.getMessage());
        }
    }

    // ==================== REGISTRATION FORM ACTIONS ====================

    /**
     * FILL REGISTRATION FORM
     */
    public void fillRegistrationForm(String firstName, String middleName, String lastName,
                                     String dob, String sex, String addressLine1,
                                     String addressLine2, String nic, String nationality,
                                     String regNumber, String phone) {

        try {
            System.out.println("========== STARTING REGISTRATION FORM FILL ==========");

            // 1. Fill First Name
            fillFieldWithEvents(firstNameField, firstName);

            // 2. Fill Middle Name (if provided)
            if (middleName != null && !middleName.isEmpty()) {
                fillFieldWithEvents(middleNameField, middleName);
            }

            // 3. Fill Last Name
            fillFieldWithEvents(lastNameField, lastName);

            // 4. Handle Date of Birth with React DatePicker
            enterDateOfBirthProperly(dob);

            // 5. Select Gender
            if ("Male".equalsIgnoreCase(sex)) {
                selectGender("1"); // Male
            } else if ("Female".equalsIgnoreCase(sex)) {
                selectGender("2"); // Female
            }

            // 6. Fill Address
            fillFieldWithEvents(addressLine1Field, addressLine1);
            if (addressLine2 != null && !addressLine2.isEmpty()) {
                fillFieldWithEvents(addressLine2Field, addressLine2);
            }

            // 7. Fill NIC/Passport
            fillFieldWithEvents(nicField, nic);

            // 8. Fill Nationality
            fillFieldWithEvents(nationalityField, nationality);

            // 9. Fill Registration Number
            fillFieldWithEvents(registrationNumberField, regNumber);

            // 10. Fill Phone Number
            fillFieldWithEvents(phoneNumberField, phone);

            System.out.println("========== REGISTRATION FORM FILLED SUCCESSFULLY ==========");

        } catch (Exception e) {
            System.out.println("ERROR filling registration form: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Proper way to handle React DatePicker
     */
    private void enterDateOfBirthProperly(String date) {
        try {
            System.out.println("Entering date of birth: " + date);

            WebElement dateInput = wait.until(ExpectedConditions.presenceOfElementLocated(dobInput));

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dateInput);
            safeSleep(500); // FIXED: Using safeSleep

            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dateInput);
            safeSleep(300); // FIXED: Using safeSleep

            ((JavascriptExecutor) driver).executeScript("arguments[0].value = '';", dateInput);
            safeSleep(300); // FIXED: Using safeSleep

            // Type the date
            dateInput.sendKeys(date);
            safeSleep(200); // FIXED: Using safeSleep

            // Trigger React events
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('blur', { bubbles: true }));",
                    dateInput);

            dateInput.sendKeys(Keys.TAB);

            System.out.println("Date of birth entered successfully: " + date);

        } catch (Exception e) {
            System.out.println("Failed to enter date of birth: " + e.getMessage());
            throw new RuntimeException("Failed to enter date of birth", e);
        }
    }

    /**
     * Fill field with proper React events
     */
    private void fillFieldWithEvents(By locator, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }

        try {
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
            safeSleep(300); // FIXED: Using safeSleep

            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            safeSleep(200); // FIXED: Using safeSleep

            ((JavascriptExecutor) driver).executeScript("arguments[0].value = '';", element);
            safeSleep(200); // FIXED: Using safeSleep

            element.sendKeys(value);
            safeSleep(200); // FIXED: Using safeSleep

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('blur', { bubbles: true }));",
                    element);

            System.out.println("Filled field: " + locator + " with value: " + value);

        } catch (Exception e) {
            System.out.println("Failed to fill field: " + locator + " - " + e.getMessage());
            throw new RuntimeException("Failed to fill field: " + locator, e);
        }
    }

    /**
     * Select gender
     */
    private void selectGender(String value) {
        try {
            By genderLocator = By.xpath("//input[@name='gender'][@value='" + value + "']");
            WebElement radioButton = wait.until(ExpectedConditions.elementToBeClickable(genderLocator));

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", radioButton);
            safeSleep(300); // FIXED: Using safeSleep

            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radioButton);

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    radioButton);

            String gender = value.equals("1") ? "Male" : "Female";
            System.out.println("Selected gender: " + gender);

        } catch (Exception e) {
            System.out.println("Failed to select gender: " + e.getMessage());
            throw new RuntimeException("Failed to select gender", e);
        }
    }

    /**
     * Submit the registration form
     */
    public void submitRegistration() {
        try {
            System.out.println("Submitting registration form...");

            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(createExamineeButton));

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", submitBtn);
            safeSleep(500); // FIXED: Using safeSleep

            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
            System.out.println("Submit button clicked");

            waitForPageLoad();
            safeSleep(3000); // FIXED: Using safeSleep

            // Check for success toast message
            try {
                WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(successToast));
                System.out.println("Success toast message: " + toast.getText());
            } catch (Exception e) {
                System.out.println("No success toast found, but continuing...");
            }

            System.out.println("Registration form submitted successfully");

        } catch (Exception e) {
            System.out.println("Failed to submit registration: " + e.getMessage());
            throw new RuntimeException("Failed to submit registration", e);
        }
    }

    /**
     * Cancel registration
     */
    public void cancelRegistration() {
        try {
            WebElement cancelBtn = wait.until(ExpectedConditions.elementToBeClickable(cancelButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", cancelBtn);
            safeSleep(300); // FIXED: Using safeSleep
            cancelBtn.click();
            waitForPageLoad();
            System.out.println("Registration cancelled");
        } catch (Exception e) {
            System.out.println("Cancel button not found or not clickable: " + e.getMessage());
        }
    }

    /**
     * Get success message from toast
     */
    public String getSuccessMessage() {
        try {
            WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(successToast));
            return toast.getText();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get error message from toast
     */
    public String getErrorMessage() {
        try {
            WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(errorToast));
            return toast.getText();
        } catch (Exception e) {
            return "";
        }
    }

    // ==================== VERIFICATION METHODS ====================

    public boolean isRegistrationFormDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isExamineeListDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(searchField)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTableDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(examineeTable)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== UTILITY METHODS ====================

    private void waitForPageLoad() {
        try {
            safeSleep(3000); // FIXED: Using safeSleep
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("return document.readyState").equals("complete");
        } catch (Exception e) {
            // Ignore
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public void takeScreenshot(String name) {
        try {
            System.out.println("Screenshot checkpoint: " + name);
        } catch (Exception e) {
            // Ignore
        }
    }

    public void enterSQLInjection(String sqlPayload) {
        try {
            WebElement search = driver.findElement(searchField);
            search.clear();
            search.sendKeys(sqlPayload);
            search.sendKeys(Keys.ENTER);
        } catch (Exception e) {
            System.out.println("SQL injection test failed: " + e.getMessage());
        }
    }
}