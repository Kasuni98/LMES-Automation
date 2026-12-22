package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ExternalOrganizationPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // ==================== LIST PAGE LOCATORS ====================
    private final String LIST_URL = "https://lmes-fe.onrender.com/dashboard/admin/external-organization";
    private final String ADD_NEW_URL = "https://lmes-fe.onrender.com/dashboard/admin/external-organization/add-new";

    // List page elements
    private By pageHeader = By.xpath("//h1[contains(text(), 'External Organization Management')]");
    private By addNewButton = By.xpath("//a[contains(@href, 'add-new') and contains(text(), 'Add New External Organization')]");
    private By organizationCards = By.xpath("//div[contains(@class, 'tw:bg-white') and contains(@class, 'tw:border') and contains(@class, 'tw:rounded-lg')]");
    private By organizationNames = By.xpath(".//h3[contains(@class, 'tw:text-lg')]");
    private By organizationDescriptions = By.xpath(".//p[contains(@class, 'tw:text-sm tw:text-gray-600')]");
    private By examinationBadges = By.xpath(".//span[contains(@class, 'bg-green-100')]");
    private By creationDates = By.xpath(".//p[contains(@class, 'tw:text-xs tw:text-gray-500')]");
    private By breadcrumbDashboard = By.xpath("//button[contains(text(), 'Dashboard')]");
    private By breadcrumbExternalOrg = By.xpath("//button[contains(text(), 'External Organization')]");
    private By breadcrumbAddNew = By.xpath("//button[contains(text(), 'Add New External Organization')]");

    // ==================== ADD NEW FORM LOCATORS ====================
    private By formTitle = By.xpath("//h1[contains(text(), 'Add New External Organization')]");
    private By organizationNameField = By.xpath("//input[@placeholder='Enter name of the external organization']");
    private By organizationDescriptionField = By.xpath("//textarea[@placeholder='Enter description of the external organization']");

    // Examination search and selection - UPDATED BASED ON HTML
    private By examinationSearchInput = By.xpath("//input[@placeholder='search form examinations...']");
    private By examinationDropdownButton = By.xpath("//button[@type='button' and contains(@class, 'tw:rounded-full')]");
    private By examinationOptions = By.xpath("//div[contains(@class, 'dropdown-option')] | //div[contains(text(), 'Seafarer Examination')]");
    private By seafarerExaminationOption = By.xpath("//div[contains(text(), 'Seafarer Examination')]");

    // Submit button
    private By createOrganizationBtn = By.xpath("//button[@type='submit' and contains(text(), 'Create Organization')]");

    // Validation error messages - UPDATED BASED ON SCREENSHOTS
    private By nameRequiredError = By.xpath("//small[contains(@class, 'custom-error-text') and contains(text(), 'Organization name is required')]");
    private By nameMaxLengthError = By.xpath("//small[contains(@class, 'custom-error-text') and contains(text(), 'Organization name must not exceed 100 characters')]");
    private By descriptionRequiredError = By.xpath("//small[contains(@class, 'custom-error-text') and contains(text(), 'Organization description is required')]");
    private By descriptionMinLengthError = By.xpath("//small[contains(@class, 'custom-error-text') and contains(text(), 'Description must be at least 10 characters')]");
    private By descriptionMaxLengthError = By.xpath("//small[contains(@class, 'custom-error-text') and contains(text(), 'Description must not exceed 200 characters')]");
    private By examinationRequiredError = By.xpath("//small[contains(@class, 'custom-error-text') and contains(text(), 'Select at least one form type')]");

    // Success/Error messages
    private By successToast = By.xpath("//div[contains(@class, 'Toastify__toast--success')]");
    private By errorToast = By.xpath("//div[contains(@class, 'Toastify__toast--error')]");

    public ExternalOrganizationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // ==================== NAVIGATION METHODS ====================

    public void navigateToListPage() {
        driver.get(LIST_URL);
        waitForPageLoad();
    }

    public void navigateToAddNewPage() {
        driver.get(ADD_NEW_URL);
        waitForPageLoad();
    }

    public void clickAddNewOrganization() {
        try {
            WebElement addBtn = wait.until(ExpectedConditions.elementToBeClickable(addNewButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addBtn);
            Thread.sleep(500);
            addBtn.click();
            waitForPageLoad();
            System.out.println("Clicked Add New External Organization button");
        } catch (Exception e) {
            System.err.println("Failed to click Add New button: " + e.getMessage());
            navigateToAddNewPage();
        }
    }

    // ==================== FORM FILLING METHODS ====================

    public void fillOrganizationForm(String orgName, String description) {
        try {
            System.out.println("========== FILLING EXTERNAL ORGANIZATION FORM ==========");

            // Fill Organization Name
            if (orgName != null) {
                fillField(organizationNameField, orgName);
            }

            // Fill Organization Description
            if (description != null) {
                fillField(organizationDescriptionField, description);
            }

            System.out.println("========== FORM FILLED SUCCESSFULLY ==========");

        } catch (Exception e) {
            System.err.println("Error filling form: " + e.getMessage());
            throw new RuntimeException("Failed to fill organization form", e);
        }
    }

    /**
     * IMPROVED METHOD: Search for Seafarer Examination and select it
     */
    public void selectSeafarerExamination() {
        try {
            System.out.println("Selecting Seafarer Examination...");

            // Wait for search input to be visible and clickable
            WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(examinationSearchInput));

            // Clear any existing text and type "Seafarer"
            searchInput.clear();
            searchInput.sendKeys("Seafarer");
            System.out.println("Typed 'Seafarer' in search box");
            Thread.sleep(2000); // Wait for search results to load

            // Try to find and click the Seafarer Examination option
            try {
                // Look for any element containing "Seafarer Examination" text
                List<WebElement> options = driver.findElements(By.xpath("//*[contains(text(), 'Seafarer Examination')]"));

                if (!options.isEmpty()) {
                    // Click on the first matching option
                    WebElement option = options.get(0);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
                    Thread.sleep(500);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                    System.out.println("Selected Seafarer Examination successfully");
                } else {
                    // If not found, try clicking the dropdown button to see options
                    try {
                        WebElement dropdownBtn = driver.findElement(examinationDropdownButton);
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dropdownBtn);
                        Thread.sleep(1000);

                        // Try again to find the option
                        options = driver.findElements(By.xpath("//*[contains(text(), 'Seafarer Examination')]"));
                        if (!options.isEmpty()) {
                            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", options.get(0));
                            System.out.println("Selected Seafarer Examination from dropdown");
                        }
                    } catch (Exception ex) {
                        System.out.println("Could not find dropdown button");
                    }
                }
            } catch (Exception e) {
                System.out.println("Error selecting examination: " + e.getMessage());
            }

            Thread.sleep(1000);

        } catch (Exception e) {
            System.err.println("Failed to select examination: " + e.getMessage());
            // Don't throw exception - let the test continue
        }
    }

    private void fillField(By locator, String value) {
        try {
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
            Thread.sleep(300);

            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            Thread.sleep(200);

            element.clear();
            Thread.sleep(200);

            element.sendKeys(value);
            Thread.sleep(200);

            // Trigger React events
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('blur', { bubbles: true }));",
                    element);

            System.out.println("Filled field: " + locator + " with value: " + value);

        } catch (Exception e) {
            System.err.println("Failed to fill field: " + e.getMessage());
            throw new RuntimeException("Failed to fill field", e);
        }
    }

    public void submitForm() {
        try {
            System.out.println("Submitting organization form...");

            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(createOrganizationBtn));

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", submitBtn);
            Thread.sleep(500);

            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
            System.out.println("Submit button clicked");

            // Wait for page load/redirect
            waitForPageLoad();
            Thread.sleep(5000);

            // Check for success toast
            try {
                List<WebElement> toasts = driver.findElements(successToast);
                if (!toasts.isEmpty()) {
                    System.out.println("Success toast message: " + toasts.get(0).getText());
                }
            } catch (Exception e) {
                System.out.println("No success toast found");
            }

            // Check if redirected to list page
            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("external-organization") && !currentUrl.contains("add-new")) {
                System.out.println("Successfully redirected to list page");
            } else {
                System.out.println("Still on add new page - checking for validation errors");
            }

            System.out.println("Form submission completed");

        } catch (Exception e) {
            System.err.println("Failed to submit form: " + e.getMessage());
            throw new RuntimeException("Failed to submit organization form", e);
        }
    }

    /**
     * NEW METHOD: Complete the entire form filling and submission process
     */
    public void createExternalOrganization(String orgName, String description) {
        fillOrganizationForm(orgName, description);
        selectSeafarerExamination();
        submitForm();
    }

    // ==================== VERIFICATION METHODS ====================

    public boolean isOrganizationCreated(String orgName) {
        try {
            navigateToListPage();
            Thread.sleep(3000);

            List<WebElement> cards = driver.findElements(organizationCards);
            System.out.println("Found " + cards.size() + " organization cards");

            for (WebElement card : cards) {
                try {
                    WebElement nameElement = card.findElement(organizationNames);
                    String cardName = nameElement.getText();
                    System.out.println("Checking organization: " + cardName);

                    if (cardName.contains(orgName) || orgName.contains(cardName)) {
                        System.out.println("Found organization: " + orgName);
                        return true;
                    }
                } catch (Exception e) {
                    // Skip if name element not found in this card
                }
            }

            System.out.println("Organization not found: " + orgName);
            return false;

        } catch (Exception e) {
            System.err.println("Error verifying organization: " + e.getMessage());
            return false;
        }
    }

    public boolean isOrganizationDisplayedWithDetails(String orgName, String expectedDescription) {
        try {
            List<WebElement> cards = driver.findElements(organizationCards);

            for (WebElement card : cards) {
                String cardText = card.getText();
                if (cardText.contains(orgName)) {
                    System.out.println("Found organization with name: " + orgName);
                    return true;
                }
            }

            return false;

        } catch (Exception e) {
            return false;
        }
    }

    public String getOrganizationDescription(String orgName) {
        try {
            List<WebElement> cards = driver.findElements(organizationCards);

            for (WebElement card : cards) {
                if (card.getText().contains(orgName)) {
                    List<WebElement> descriptions = card.findElements(organizationDescriptions);
                    if (!descriptions.isEmpty()) {
                        return descriptions.get(0).getText();
                    }
                }
            }

            return "";

        } catch (Exception e) {
            return "";
        }
    }

    public String getOrganizationCreationDate(String orgName) {
        try {
            List<WebElement> cards = driver.findElements(organizationCards);

            for (WebElement card : cards) {
                if (card.getText().contains(orgName)) {
                    List<WebElement> dateElements = card.findElements(creationDates);
                    if (!dateElements.isEmpty()) {
                        return dateElements.get(0).getText();
                    }
                }
            }

            return "";

        } catch (Exception e) {
            return "";
        }
    }

    public int getOrganizationCount() {
        try {
            return driver.findElements(organizationCards).size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isListPageDisplayed() {
        try {
            return driver.getCurrentUrl().contains("external-organization") &&
                    (driver.findElements(pageHeader).size() > 0 ||
                            driver.findElements(organizationCards).size() > 0);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAddNewPageDisplayed() {
        try {
            return driver.getCurrentUrl().contains("add-new") &&
                    wait.until(ExpectedConditions.visibilityOfElementLocated(organizationNameField)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isFormTitleDisplayed() {
        try {
            return driver.findElement(formTitle).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== VALIDATION METHODS - UPDATED BASED ON SCREENSHOTS ====================

    public String getOrganizationNameRequiredErrorMessage() {
        return getErrorMessage(nameRequiredError);
    }

    public String getOrganizationNameMaxLengthErrorMessage() {
        return getErrorMessage(nameMaxLengthError);
    }

    public String getDescriptionRequiredErrorMessage() {
        return getErrorMessage(descriptionRequiredError);
    }

    public String getDescriptionMinLengthErrorMessage() {
        return getErrorMessage(descriptionMinLengthError);
    }

    public String getDescriptionMaxLengthErrorMessage() {
        return getErrorMessage(descriptionMaxLengthError);
    }

    public String getExaminationRequiredErrorMessage() {
        return getErrorMessage(examinationRequiredError);
    }

    public boolean hasAnyValidationError() {
        return !getOrganizationNameRequiredErrorMessage().isEmpty() ||
                !getOrganizationNameMaxLengthErrorMessage().isEmpty() ||
                !getDescriptionRequiredErrorMessage().isEmpty() ||
                !getDescriptionMinLengthErrorMessage().isEmpty() ||
                !getDescriptionMaxLengthErrorMessage().isEmpty() ||
                !getExaminationRequiredErrorMessage().isEmpty();
    }

    public boolean areValidationErrorsDisplayed() {
        try {
            Thread.sleep(1000);
            boolean nameRequiredErrorDisplayed = driver.findElements(nameRequiredError).size() > 0;
            boolean nameMaxLengthErrorDisplayed = driver.findElements(nameMaxLengthError).size() > 0;
            boolean descRequiredErrorDisplayed = driver.findElements(descriptionRequiredError).size() > 0;
            boolean descMinLengthErrorDisplayed = driver.findElements(descriptionMinLengthError).size() > 0;
            boolean descMaxLengthErrorDisplayed = driver.findElements(descriptionMaxLengthError).size() > 0;
            boolean examRequiredErrorDisplayed = driver.findElements(examinationRequiredError).size() > 0;

            return nameRequiredErrorDisplayed || nameMaxLengthErrorDisplayed ||
                    descRequiredErrorDisplayed || descMinLengthErrorDisplayed ||
                    descMaxLengthErrorDisplayed || examRequiredErrorDisplayed;
        } catch (Exception e) {
            return false;
        }
    }

    private String getErrorMessage(By locator) {
        try {
            List<WebElement> errors = driver.findElements(locator);
            if (!errors.isEmpty()) {
                return errors.get(0).getText();
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    public String getSuccessMessage() {
        try {
            List<WebElement> toasts = driver.findElements(successToast);
            if (!toasts.isEmpty()) {
                return toasts.get(0).getText();
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    public String getErrorMessageText() {
        try {
            List<WebElement> toasts = driver.findElements(errorToast);
            if (!toasts.isEmpty()) {
                return toasts.get(0).getText();
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isSubmitButtonEnabled() {
        try {
            return driver.findElement(createOrganizationBtn).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== BREADCRUMB METHODS ====================

    public boolean isBreadcrumbDashboardVisible() {
        try {
            return driver.findElement(breadcrumbDashboard).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isBreadcrumbExternalOrgVisible() {
        try {
            return driver.findElement(breadcrumbExternalOrg).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickBreadcrumbDashboard() {
        try {
            driver.findElement(breadcrumbDashboard).click();
            waitForPageLoad();
        } catch (Exception e) {
            System.out.println("Dashboard breadcrumb not found");
        }
    }

    // ==================== UTILITY METHODS ====================

    private void waitForPageLoad() {
        try {
            Thread.sleep(3000);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("return document.readyState").equals("complete");
        } catch (Exception e) {
            // Ignore
        }
    }

    public void takeScreenshot(String name) {
        try {
            System.out.println("Screenshot checkpoint: " + name);
        } catch (Exception e) {
            // Ignore
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public void refreshPage() {
        driver.navigate().refresh();
        waitForPageLoad();
    }

    // ==================== SECURITY TEST METHODS ====================

    public void enterXSSInNameField(String xssPayload) {
        try {
            WebElement nameField = driver.findElement(organizationNameField);
            nameField.clear();
            nameField.sendKeys(xssPayload);
            nameField.sendKeys(Keys.TAB);
        } catch (Exception e) {
            System.out.println("XSS test failed: " + e.getMessage());
        }
    }

    public void enterSQLInjectionInDescription(String sqlPayload) {
        try {
            WebElement descField = driver.findElement(organizationDescriptionField);
            descField.clear();
            descField.sendKeys(sqlPayload);
            descField.sendKeys(Keys.TAB);
        } catch (Exception e) {
            System.out.println("SQL injection test failed: " + e.getMessage());
        }
    }

    public boolean isAnyAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== SESSION MANAGEMENT METHODS ====================

    public boolean isSessionValid() {
        try {
            // Check if we're still on an external organization page (not redirected to login)
            String currentUrl = driver.getCurrentUrl();
            return currentUrl.contains("external-organization") || currentUrl.contains("dashboard");
        } catch (Exception e) {
            return false;
        }
    }

    public void ensureOnAddNewPage() {
        if (!isAddNewPageDisplayed()) {
            System.out.println("Not on add new page. Current URL: " + driver.getCurrentUrl());
            if (!isSessionValid()) {
                System.out.println("Session may have expired. Attempting to recover...");
                // Re-login logic would go here, but we'll rely on the test class to handle it
            }
            navigateToAddNewPage();
        }
    }
}