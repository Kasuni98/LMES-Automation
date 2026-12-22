package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

/**
 * DoctorProfilePage - Page Object for Doctor Profile management
 *
 * URL: https://lmes-fe.onrender.com/dashboard/doctor/profile
 *
 * Flow:
 * 1. View profile details
 * 2. Click Edit Profile button
 * 3. Update fields (Registration No, NIC/Passport, Specialty)
 * 4. Click Save and verify updates
 * 5. Click Cancel and verify no changes
 */
public class DoctorProfilePage {

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    public DoctorProfilePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.js = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== Profile View Page Elements ====================

    @FindBy(xpath = "//button[contains(text(), 'Edit Profile')]")
    private WebElement editProfileButton;

    @FindBy(xpath = "//div[contains(@class, 'lg:col-span-1')]//h1[contains(text(), 'Dr.')]")
    private WebElement doctorName;

    @FindBy(xpath = "//div[contains(@class, 'lg:col-span-1')]//p[contains(text(), '@')]")
    private WebElement doctorEmail;

    // Profile Information display fields
    @FindBy(xpath = "//div[contains(@class, 'lg:col-span-2')]//div[contains(@class, 'space-y-6')]//div[contains(@class, 'grid')][1]//p[2]")
    private WebElement fullNameDisplay;

    @FindBy(xpath = "//div[contains(@class, 'lg:col-span-2')]//div[contains(@class, 'space-y-6')]//div[contains(@class, 'grid')][1]//div[2]//p[2]")
    private WebElement nicDisplay;

    @FindBy(xpath = "//div[contains(@class, 'lg:col-span-2')]//div[contains(@class, 'space-y-6')]//div[contains(@class, 'grid')][2]//div[1]//p[2]")
    private WebElement registrationNoDisplay;

    @FindBy(xpath = "//div[contains(@class, 'lg:col-span-2')]//div[contains(@class, 'space-y-6')]//div[contains(@class, 'grid')][2]//div[2]//span")
    private WebElement specialtyDisplay;

    // ==================== Edit Profile Form Elements ====================

    @FindBy(name = "firstName")
    private WebElement firstNameInput;

    @FindBy(name = "lastName")
    private WebElement lastNameInput;

    @FindBy(name = "regNo")
    private WebElement registrationNoInput;

    @FindBy(name = "nicPassport")
    private WebElement nicPassportInput;

    @FindBy(name = "specialty")
    private WebElement specialtyDropdown;

    @FindBy(xpath = "//button[@type='submit' and contains(text(), 'Save')]")
    private WebElement saveButton;

    @FindBy(xpath = "//button[contains(text(), 'Cancel') and contains(@class, 'bg-red-500')]")
    private WebElement cancelButton;

    // Success/Error messages
    @FindBy(xpath = "//div[contains(@class, 'Toastify__toast--success')]")
    private WebElement successToast;

    @FindBy(xpath = "//div[contains(@class, 'Toastify__toast--error')]")
    private WebElement errorToast;

    // ==================== Action Methods ====================

    /**
     * Click Edit Profile button to enter edit mode
     */
    public void clickEditProfile() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(editProfileButton));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", editProfileButton);
            sleep(500);
            editProfileButton.click();
            System.out.println("Clicked Edit Profile button");
            waitForFormLoad();
        } catch (Exception e) {
            System.out.println("Failed to click Edit Profile: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Wait for edit form to load
     */
    private void waitForFormLoad() {
        try {
            wait.until(ExpectedConditions.visibilityOf(firstNameInput));
            sleep(1000);
            System.out.println("Edit form loaded");
        } catch (Exception e) {
            System.out.println("Edit form not loaded: " + e.getMessage());
        }
    }

    /**
     * Update Registration Number
     */
    public void updateRegistrationNumber(String newRegNo) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(registrationNoInput));
            registrationNoInput.clear();
            registrationNoInput.sendKeys(newRegNo);
            // Trigger React events
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    registrationNoInput);
            System.out.println("Updated Registration Number to: " + newRegNo);
            sleep(500);
        } catch (Exception e) {
            System.out.println("Failed to update Registration Number: " + e.getMessage());
        }
    }

    /**
     * Update NIC/Passport Number
     */
    public void updateNicPassport(String newNic) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(nicPassportInput));
            nicPassportInput.clear();
            nicPassportInput.sendKeys(newNic);
            // Trigger React events
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    nicPassportInput);
            System.out.println("Updated NIC/Passport to: " + newNic);
            sleep(500);
        } catch (Exception e) {
            System.out.println("Failed to update NIC/Passport: " + e.getMessage());
        }
    }

    /**
     * Select Specialty from dropdown
     */
    public void selectSpecialty(String specialty) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(specialtyDropdown));
            Select select = new Select(specialtyDropdown);

            // Try to select by visible text
            try {
                select.selectByVisibleText(specialty);
                System.out.println("Selected specialty: " + specialty);
            } catch (Exception e) {
                // If visible text fails, try by value or index
                List<WebElement> options = select.getOptions();
                for (WebElement option : options) {
                    if (option.getText().contains(specialty)) {
                        option.click();
                        System.out.println("Selected specialty (partial match): " + option.getText());
                        break;
                    }
                }
            }

            // Trigger change event
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    specialtyDropdown);
            sleep(500);
        } catch (Exception e) {
            System.out.println("Failed to select specialty: " + e.getMessage());
        }
    }

    /**
     * Click Save button
     */
    public void clickSave() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(saveButton));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", saveButton);
            sleep(500);
            saveButton.click();
            System.out.println("Clicked Save button");

            // Wait for success message
            try {
                wait.until(ExpectedConditions.visibilityOf(successToast));
                System.out.println("Success message: " + successToast.getText());
            } catch (Exception e) {
                System.out.println("No success toast displayed");
            }

            // Wait for page to return to view mode
            waitForViewMode();
        } catch (Exception e) {
            System.out.println("Failed to click Save: " + e.getMessage());
        }
    }

    /**
     * Click Cancel button
     */
    public void clickCancel() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(cancelButton));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", cancelButton);
            sleep(500);
            cancelButton.click();
            System.out.println("Clicked Cancel button");

            // Wait for page to return to view mode
            waitForViewMode();
        } catch (Exception e) {
            System.out.println("Failed to click Cancel: " + e.getMessage());
        }
    }

    /**
     * Complete profile update flow
     */
    public void updateProfile(String newRegNo, String newNic, String newSpecialty) {
        clickEditProfile();
        updateRegistrationNumber(newRegNo);
        updateNicPassport(newNic);
        selectSpecialty(newSpecialty);
        clickSave();
    }

    /**
     * Wait for view mode (after save or cancel)
     */
    private void waitForViewMode() {
        try {
            wait.until(ExpectedConditions.visibilityOf(editProfileButton));
            sleep(1000);
            System.out.println("Returned to view mode");
        } catch (Exception e) {
            System.out.println("Failed to return to view mode: " + e.getMessage());
        }
    }

    // ==================== Verification Methods ====================

    /**
     * Get displayed Registration Number
     */
    public String getDisplayedRegistrationNo() {
        try {
            return registrationNoDisplay.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get displayed NIC/Passport
     */
    public String getDisplayedNic() {
        try {
            return nicDisplay.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get displayed Specialty
     */
    public String getDisplayedSpecialty() {
        try {
            return specialtyDisplay.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get displayed Full Name
     */
    public String getDisplayedFullName() {
        try {
            return fullNameDisplay.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get Doctor Name from sidebar
     */
    public String getDoctorName() {
        try {
            return doctorName.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get Doctor Email
     */
    public String getDoctorEmail() {
        try {
            return doctorEmail.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get current value in Registration Number input field (edit mode)
     */
    public String getRegistrationNoInputValue() {
        try {
            return registrationNoInput.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get current value in NIC/Passport input field (edit mode)
     */
    public String getNicInputValue() {
        try {
            return nicPassportInput.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Get selected specialty from dropdown (edit mode)
     */
    public String getSelectedSpecialty() {
        try {
            Select select = new Select(specialtyDropdown);
            return select.getFirstSelectedOption().getText();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Check if success message is displayed
     */
    public boolean isSuccessMessageDisplayed() {
        try {
            return successToast.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get success message text
     */
    public String getSuccessMessage() {
        try {
            return successToast.getText();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Check if error message is displayed
     */
    public boolean isErrorMessageDisplayed() {
        try {
            return errorToast.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get error message text
     */
    public String getErrorMessage() {
        try {
            return errorToast.getText();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Check if we're in edit mode
     */
    public boolean isEditMode() {
        try {
            return saveButton.isDisplayed() && cancelButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if we're in view mode
     */
    public boolean isViewMode() {
        try {
            return editProfileButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verify profile page is loaded
     */
    public boolean isProfilePageLoaded() {
        try {
            wait.until(ExpectedConditions.visibilityOf(editProfileButton));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== Validation Methods ====================

    /**
     * Validate all required fields are present in edit mode
     */
    public boolean areAllFieldsPresent() {
        try {
            return firstNameInput.isDisplayed() &&
                    lastNameInput.isDisplayed() &&
                    registrationNoInput.isDisplayed() &&
                    nicPassportInput.isDisplayed() &&
                    specialtyDropdown.isDisplayed() &&
                    saveButton.isDisplayed() &&
                    cancelButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if any field has validation error
     */
    public boolean hasValidationErrors() {
        try {
            List<WebElement> errors = driver.findElements(By.xpath("//small[contains(@class, 'custom-error-text')]"));
            return !errors.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== Navigation Methods ====================

    /**
     * Navigate directly to profile page
     */
    public void navigateToProfilePage() {
        driver.get("https://lmes-fe.onrender.com/dashboard/doctor/profile");
        waitForPageLoad();
    }

    /**
     * Wait for page to load
     */
    public void waitForPageLoad() {
        try {
            wait.until(webDriver ->
                    "complete".equals(((JavascriptExecutor) webDriver)
                            .executeScript("return document.readyState")));
            sleep(2000);
            System.out.println("Page loaded");
        } catch (Exception e) {
            System.out.println("Page load wait error: " + e.getMessage());
        }
    }

    // ==================== Test Coverage Expand - NEW ================= //
    public void clearFirstName() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(firstNameInput));
            firstNameInput.clear();
            // Trigger events
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    firstNameInput);
            sleep(300);
        } catch (Exception e) {
            System.out.println("Failed to clear first name: " + e.getMessage());
        }
    }

    public void clearLastName() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(lastNameInput));
            lastNameInput.clear();
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    lastNameInput);
            sleep(300);
        } catch (Exception e) {
            System.out.println("Failed to clear last name: " + e.getMessage());
        }
    }

    public void clearRegistrationNo() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(registrationNoInput));
            registrationNoInput.clear();
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    registrationNoInput);
            sleep(300);
        } catch (Exception e) {
            System.out.println("Failed to clear registration number: " + e.getMessage());
        }
    }

    public void clearNicPassport() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(nicPassportInput));
            nicPassportInput.clear();
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    nicPassportInput);
            sleep(300);
        } catch (Exception e) {
            System.out.println("Failed to clear NIC/Passport: " + e.getMessage());
        }
    }

    public void updateFirstName(String firstName) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(firstNameInput));
            firstNameInput.clear();
            firstNameInput.sendKeys(firstName);
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    firstNameInput);
            System.out.println("Updated First Name to: " + firstName);
            sleep(300);
        } catch (Exception e) {
            System.out.println("Failed to update first name: " + e.getMessage());
        }
    }

    public void updateLastName(String lastName) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(lastNameInput));
            lastNameInput.clear();
            lastNameInput.sendKeys(lastName);
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    lastNameInput);
            System.out.println("Updated Last Name to: " + lastName);
            sleep(300);
        } catch (Exception e) {
            System.out.println("Failed to update last name: " + e.getMessage());
        }
    }

    public boolean hasFieldValidationError(String fieldName) {
        try {
            String pageSource = driver.getPageSource().toLowerCase();
            String errorText = fieldName.toLowerCase() + ".*required|" +
                    fieldName.toLowerCase() + ".*must be at least";
            return pageSource.matches(".*" + errorText + ".*");
        } catch (Exception e) {
            return false;
        }
    }

    public String getText() {
        try {
            return driver.getPageSource();
        } catch (Exception e) {
            return "";
        }
    }

    // ==================== Helper Methods ====================

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}