package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.List;

public class UserManagementPage {
    WebDriver driver;
    WebDriverWait wait;

    // --- Locators ---
    private final By inviteUserBtn = By.xpath("//button[contains(., 'Invite') or contains(., 'Invite User') or @data-testid='invite-user-btn']");

    // Invite Form
    private final By firstNameField = By.xpath("//input[@placeholder='Enter user first name' or @name='firstName' or @id='firstName' or @data-testid='first-name']");
    private final By lastNameField = By.xpath("//input[@placeholder='Enter user last name' or @name='lastName' or @id='lastName' or @data-testid='last-name']");
    private final By emailField = By.xpath("//input[@placeholder='Enter user email address' or @name='email' or @id='email' or @type='email' or @data-testid='email']");
    private final By roleDropdown = By.xpath("//select[@name='role' or @id='role' or contains(@class, 'role') or @data-testid='role']");
    private final By organizationDropdown = By.xpath("//select[@name='organizationId' or @id='organization' or contains(@name, 'organization') or @data-testid='organization']");
    private final By submitInviteBtn = By.xpath("//button[@type='submit' and (contains(., 'Invite') or contains(., 'Submit') or contains(., 'Send'))]");

    // Tabs
    private final By allUsersTab = By.xpath("//button[contains(text(), 'All Users') or contains(., 'All Users') or @data-testid='all-users-tab']");
    private final By pendingInvitesTab = By.xpath("//button[contains(text(), 'Pending Invites') or contains(., 'Pending') or @data-testid='pending-tab']");
    private final By activeUsersTab = By.xpath("//button[contains(text(), 'Active Users') or contains(., 'Active') or @data-testid='active-tab']");

    // List Actions
    private final String userCardByEmailXpath = "//tr[.//*[contains(text(), '%s')]] | //div[contains(@class, 'card')][.//*[contains(text(), '%s')]] | //div[@data-testid='user-card'][.//*[contains(text(), '%s')]]";
    private final By resendInviteBtn = By.xpath(".//button[contains(., 'Resend') or @data-testid='resend-btn']");
    private final By revokeInviteBtn = By.xpath(".//button[contains(., 'Revoke') or @data-testid='revoke-btn']");
    private final By userStatusLabel = By.xpath(".//span[contains(@class, 'badge') or contains(@class, 'status') or @data-testid='user-status']");

    // Breadcrumbs
    private final By breadcrumbDashboard = By.xpath("//a[contains(., 'Dashboard') or @href='/dashboard' or contains(@href, 'dashboard') or @data-testid='dashboard-link']");

    // Form Validation Errors - More flexible selectors
    private final By firstNameError = By.xpath("//input[@placeholder='Enter user first name']/following-sibling::*[contains(@class, 'error') or contains(@class, 'invalid') or contains(text(), 'required')] | //div[contains(text(), 'First name') and contains(text(), 'required')]");
    private final By lastNameError = By.xpath("//input[@placeholder='Enter user last name']/following-sibling::*[contains(@class, 'error') or contains(@class, 'invalid') or contains(text(), 'required')] | //div[contains(text(), 'Last name') and contains(text(), 'required')]");
    private final By emailError = By.xpath("//input[@placeholder='Enter user email address']/following-sibling::*[contains(@class, 'error') or contains(@class, 'invalid') or contains(text(), 'email') or contains(text(), 'required')] | //div[contains(text(), 'Email') and (contains(text(), 'required') or contains(text(), 'valid') or contains(text(), 'already'))]");
    private final By roleError = By.xpath("//select/following-sibling::*[contains(@class, 'error') or contains(@class, 'invalid')] | //div[contains(text(), 'Role') and contains(text(), 'required')]");

    // UI Elements
    private final By pageHeader = By.xpath("//h1 | //h2 | //h3[contains(text(), 'User')]");
    private final By userTable = By.xpath("//table | //div[contains(@class, 'MuiTableContainer')] | //div[@data-testid='users-table']");
    private final By tableHeaders = By.xpath("//th | //div[contains(@class, 'MuiTableCell-head')]");
    private final By emptyStateMessage = By.xpath("//div[contains(text(), 'No users') or contains(text(), 'No pending') or contains(text(), 'No data') or contains(text(), 'empty')]");

    private final By editUserBtn = By.xpath(".//button[contains(., 'Edit') or contains(., 'Update') or @aria-label='Edit']");

    // Success/Error messages
    private final By successMessage = By.xpath("//div[contains(@class, 'success') or contains(@class, 'alert-success') or contains(text(), 'Success')]");
    private final By errorMessage = By.xpath("//div[contains(@class, 'error') or contains(@class, 'alert-danger') or contains(text(), 'Error')]");

    public UserManagementPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15)); // Increased timeout
    }

    // --- Actions ---
    public void clickInviteUser() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(inviteUserBtn)).click();
            waitForPageLoad();
        } catch (Exception e) {
            // If already on invite page, do nothing
            if (!driver.getCurrentUrl().contains("invite")) {
                System.err.println("Failed to click invite button: " + e.getMessage());
            }
        }
    }

    public void fillInviteForm(String fName, String lName, String email, String role) {
        // Clear all fields first
        clearField(firstNameField);
        clearField(lastNameField);
        clearField(emailField);

        // Fill first name
        if (fName != null && !fName.isEmpty()) {
            driver.findElement(firstNameField).sendKeys(fName);
        }

        // Fill last name
        if (lName != null && !lName.isEmpty()) {
            driver.findElement(lastNameField).sendKeys(lName);
        }

        // Fill email
        if (email != null && !email.isEmpty()) {
            driver.findElement(emailField).sendKeys(email);
        }

        // Select role
        if (role != null && !role.isEmpty() && !role.equals("Select user role")) {
            try {
                WebElement roleElement = wait.until(ExpectedConditions.elementToBeClickable(roleDropdown));
                Select selectRole = new Select(roleElement);

                // Try to select by visible text
                try {
                    selectRole.selectByVisibleText(role);
                } catch (Exception e) {
                    // If that fails, try by value or index
                    List<WebElement> options = selectRole.getOptions();
                    for (WebElement option : options) {
                        if (option.getText().contains(role) || option.getAttribute("value").contains(role)) {
                            option.click();
                            break;
                        }
                    }
                }

                // Wait for any dynamic content to load
                Thread.sleep(2000);

                // Special handling for ExternalOrganization
                if (role.equals("ExternalOrganization") || role.contains("External")) {
                    handleOrganizationDropdown();
                }
            } catch (Exception e) {
                System.err.println("Error selecting role '" + role + "': " + e.getMessage());
            }
        }
    }

    private void clearField(By locator) {
        try {
            WebElement element = driver.findElement(locator);
            element.clear();
            // Sometimes clear() doesn't work, so we use keyboard shortcuts
            element.sendKeys(Keys.CONTROL + "a");
            element.sendKeys(Keys.DELETE);
        } catch (Exception e) {
            // Ignore if field doesn't exist
        }
    }

    private void handleOrganizationDropdown() {
        try {
            System.out.println("Looking for organization dropdown for ExternalOrganization role...");

            // Wait a bit for dropdown to appear
            Thread.sleep(3000);

            // Try multiple selectors for organization dropdown
            By[] orgSelectors = {
                    By.xpath("//select[@name='organizationId']"),
                    By.xpath("//select[@id='organization']"),
                    By.xpath("//select[contains(@name, 'organization')]"),
                    By.xpath("//div[contains(text(), 'Organization')]/following::select[1]"),
                    By.xpath("//label[contains(text(), 'Organization')]/following::select[1]")
            };

            WebElement orgDropdown = null;
            for (By selector : orgSelectors) {
                try {
                    List<WebElement> elements = driver.findElements(selector);
                    if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                        orgDropdown = elements.get(0);
                        System.out.println("Found organization dropdown with selector: " + selector);
                        break;
                    }
                } catch (Exception e) {
                    continue;
                }
            }

            if (orgDropdown != null && orgDropdown.isDisplayed()) {
                Select orgSelect = new Select(orgDropdown);
                List<WebElement> options = orgSelect.getOptions();

                if (options.size() > 1) {
                    // Skip the first option if it's a placeholder
                    int startIndex = options.get(0).getText().contains("Select") ? 1 : 0;

                    for (int i = startIndex; i < options.size(); i++) {
                        try {
                            String orgName = options.get(i).getText();
                            if (!orgName.trim().isEmpty() && !orgName.contains("Select")) {
                                orgSelect.selectByIndex(i);
                                System.out.println("Selected organization: " + orgName);
                                break;
                            }
                        } catch (Exception e) {
                            continue;
                        }
                    }
                }
            } else {
                System.out.println("Organization dropdown not found or not visible. This might be expected for some configurations.");
            }
        } catch (Exception e) {
            System.err.println("Failed to handle organization dropdown: " + e.getMessage());
        }
    }

    public void submitInvite() {
        try {
            // Scroll to submit button
            WebElement submitBtn = driver.findElement(submitInviteBtn);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", submitBtn);
            Thread.sleep(500);

            wait.until(ExpectedConditions.elementToBeClickable(submitBtn)).click();

            // Wait for submission to process
            Thread.sleep(3000);
        } catch (Exception e) {
            System.err.println("Error submitting invite: " + e.getMessage());
            // Try alternative submit methods
            try {
                driver.findElement(submitInviteBtn).sendKeys(Keys.ENTER);
            } catch (Exception ex) {
                // Last resort - click via JavaScript
                WebElement submitBtn = driver.findElement(submitInviteBtn);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
            }
        }
    }

    // Tab Navigation
    public void goToAllUsers() {
        clickTab(allUsersTab, "All Users");
    }

    public void goToPendingInvites() {
        clickTab(pendingInvitesTab, "Pending Invites");
    }

    public void goToActiveUsers() {
        clickTab(activeUsersTab, "Active Users");
    }

    private void clickTab(By tabLocator, String tabName) {
        try {
            WebElement tab = wait.until(ExpectedConditions.elementToBeClickable(tabLocator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", tab);
            Thread.sleep(500);
            tab.click();
            waitForPageLoad();
            System.out.println("Clicked " + tabName + " tab");
        } catch (Exception e) {
            System.err.println("Failed to click " + tabName + " tab: " + e.getMessage());
        }
    }

    // --- Verifications ---

    public String getPageHeaderText() {
        try {
            WebElement header = wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeader));
            return header.getText();
        } catch (Exception e) {
            return "Header not found";
        }
    }

    public boolean isBreadcrumbDashboardVisible() {
        try {
            return driver.findElement(breadcrumbDashboard).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickBreadcrumbDashboard() {
        try {
            driver.findElement(breadcrumbDashboard).click();
            waitForPageLoad();
        } catch (Exception e) {
            System.out.println("Dashboard breadcrumb not found: " + e.getMessage());
        }
    }

    // Validation error checking
    public String getEmailErrorMessage() {
        return getErrorMessage(emailError);
    }

    public String getFirstNameErrorMessage() {
        return getErrorMessage(firstNameError);
    }

    public String getLastNameErrorMessage() {
        return getErrorMessage(lastNameError);
    }

    public String getRoleErrorMessage() {
        return getErrorMessage(roleError);
    }

    private String getErrorMessage(By locator) {
        try {
            // Wait for error to appear
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement errorElement = shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return errorElement.getText();
        } catch (TimeoutException e) {
            // Also check for any error message on the page
            try {
                List<WebElement> errorElements = driver.findElements(By.xpath("//*[contains(@class, 'error') or contains(@class, 'invalid') or contains(@class, 'text-red')]"));
                for (WebElement element : errorElements) {
                    if (element.isDisplayed() && !element.getText().isEmpty()) {
                        return element.getText();
                    }
                }
            } catch (Exception ex) {
                // Ignore
            }
            return "";
        }
    }

    // Check if any validation error exists on the page
    public boolean hasAnyValidationError() {
        return !getFirstNameErrorMessage().isEmpty() ||
                !getLastNameErrorMessage().isEmpty() ||
                !getEmailErrorMessage().isEmpty() ||
                !getRoleErrorMessage().isEmpty();
    }

    public boolean isInviteButtonEnabled() {
        try {
            return driver.findElement(inviteUserBtn).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public String getInviteButtonColor() {
        try {
            return driver.findElement(inviteUserBtn).getCssValue("background-color");
        } catch (Exception e) {
            return "rgba(0, 0, 0, 0)";
        }
    }

    // --- List Actions ---
    public void resendInviteForUser(String email) {
        try {
            WebElement userCard = findUserCardByEmail(email);
            userCard.findElement(resendInviteBtn).click();
        } catch (Exception e) {
            System.out.println("Could not resend invite for user: " + email);
        }
    }

    public void revokeInviteForUser(String email) {
        try {
            WebElement userCard = findUserCardByEmail(email);
            userCard.findElement(revokeInviteBtn).click();
        } catch (Exception e) {
            System.out.println("Could not revoke invite for user: " + email);
        }
    }

    public void clickEditForUser(String email) {
        try {
            WebElement userCard = findUserCardByEmail(email);
            userCard.findElement(editUserBtn).click();
        } catch (Exception e) {
            System.out.println("Could not edit user: " + email);
        }
    }

    private WebElement findUserCardByEmail(String email) {
        String xpath = String.format(userCardByEmailXpath, email, email, email);
        try {
            return wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(xpath)));
        } catch (Exception e) {
            throw new NoSuchElementException("User card not found for email: " + email);
        }
    }

    public boolean isUserInList(String email) {
        try {
            findUserCardByEmail(email);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getUserStatus(String email) {
        try {
            WebElement userCard = findUserCardByEmail(email);
            return userCard.findElement(userStatusLabel).getText();
        } catch (Exception e) {
            return "Status not found";
        }
    }

    public boolean isTableDisplayed() {
        try {
            List<WebElement> tables = driver.findElements(userTable);
            for (WebElement table : tables) {
                if (table.isDisplayed()) {
                    return true;
                }
            }

            // Also check for any user cards/rows
            List<WebElement> userRows = driver.findElements(By.xpath("//tr[contains(@class, 'user')] | //div[contains(@class, 'user-card')]"));
            return !userRows.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public int getTableHeaderCount() {
        try {
            return driver.findElements(tableHeaders).size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isEmptyStateDisplayed() {
        try {
            List<WebElement> emptyStates = driver.findElements(emptyStateMessage);
            for (WebElement element : emptyStates) {
                if (element.isDisplayed()) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // New method to check if organization dropdown is visible
    public boolean isOrganizationDropdownVisible() {
        try {
            // Try multiple selectors
            By[] selectors = {
                    By.xpath("//select[@name='organizationId']"),
                    By.xpath("//select[@id='organization']"),
                    By.xpath("//select[contains(@name, 'organization')]"),
                    By.xpath("//label[contains(text(), 'Organization')]/following::select[1]")
            };

            for (By selector : selectors) {
                try {
                    WebElement element = driver.findElement(selector);
                    if (element.isDisplayed()) {
                        return true;
                    }
                } catch (Exception e) {
                    continue;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    // Method to select organization by name
    public void selectOrganizationByName(String orgName) {
        try {
            WebElement orgDropdown = driver.findElement(organizationDropdown);
            Select orgSelect = new Select(orgDropdown);
            orgSelect.selectByVisibleText(orgName);
        } catch (Exception e) {
            System.err.println("Failed to select organization by name: " + e.getMessage());
        }
    }

    // Check for success/error messages
    public String getSuccessMessage() {
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage));
            return element.getText();
        } catch (Exception e) {
            return "";
        }
    }

    public String getErrorMessageText() {
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage));
            return element.getText();
        } catch (Exception e) {
            return "";
        }
    }

    // Wait for page to load
    private void waitForPageLoad() {
        try {
            Thread.sleep(2000);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("return document.readyState").equals("complete");
        } catch (Exception e) {
            // Ignore
        }
    }
}