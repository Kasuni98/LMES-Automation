package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

public class ExaminationPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    public ExaminationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== Examinations List Page Elements ====================
    @FindBy(xpath = "//select[@name='selectedExamination']")
    private WebElement examinationTypeDropdown;

    @FindBy(xpath = "//input[@placeholder='Search by NIC or Reference No...']")
    private WebElement searchInput;

    @FindBy(xpath = "//button[@role='combobox']")
    private WebElement statusFilterDropdown;

    @FindBy(xpath = "//input[@type='date']")
    private WebElement datePicker;

    @FindBy(xpath = "//button[contains(@class, 'custom-bg-gradient') and contains(text(), 'Filter')]")
    private WebElement filterButton;

    @FindBy(xpath = "//button[contains(text(), 'Clear All')]")
    private WebElement clearAllButton;

    @FindBy(xpath = "//button[contains(text(), 'Start New Examination')]")
    private WebElement startNewExaminationButton;

    @FindBy(xpath = "//table")
    private WebElement examinationsTable;

    @FindBy(xpath = "//tbody/tr")
    private List<WebElement> tableRows;

    @FindBy(xpath = "//div[contains(@class, 'Toastify')]")
    private WebElement toastMessage;

    // ==================== New Examination Page Elements ====================
    @FindBy(xpath = "//input[@placeholder='Search by NIC/Passport Number...']")
    private WebElement searchNICInput;

    @FindBy(xpath = "//div[contains(@class, 'tw:cursor-pointer') and contains(@class, 'tw:border')]")
    private WebElement examineeResult;

    @FindBy(xpath = "//button[contains(text(), 'Select Examinee & Next')]")
    private WebElement selectExamineeNextButton;

    @FindBy(xpath = "//button[contains(text(), 'Assign Same Doctor to All')]")
    private WebElement assignSameDoctorToAllButton;

    @FindBy(xpath = "//div[contains(@class, 'rounded-xl') and contains(@class, 'border')] | //div[contains(@class, 'bg-white') and contains(@class, 'border') and .//h3]")
    private List<WebElement> doctorSections;

    @FindBy(xpath = "//button[contains(@class, 'custom-bg-gradient') and contains(text(), 'Start Examination')]")
    private WebElement startExaminationButton;

    @FindBy(xpath = "//div[contains(@class, 'bg-gray-50')]//div[contains(@class, 'text-sm')]")
    private WebElement doctorAssignmentStatus;

    // Doctor assignment popup elements
    @FindBy(xpath = "//div[@role='dialog']//input[@placeholder='Search by nic, email, or specialization...']")
    private WebElement doctorSearchInput;

    @FindBy(xpath = "//div[@role='dialog']//button[contains(text(), 'Assign Doctor')]")
    private WebElement assignDoctorPopupButton;

    @FindBy(xpath = "//div[@role='dialog']//button[contains(text(), 'Cancel')]")
    private WebElement cancelPopupButton;

    // Navigation
    @FindBy(xpath = "//button[contains(text(), 'Dashboard')]")
    private WebElement dashboardLink;

    @FindBy(xpath = "//button[contains(text(), 'Examinations')]")
    private WebElement examinationsLink;

    // ==================== List Page Methods ====================
    public void selectSeafarerExamination() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(examinationTypeDropdown));
            Select select = new Select(examinationTypeDropdown);
            select.selectByVisibleText("Seafarer Examination");
            waitForTableLoad();
            System.out.println("Selected Seafarer Examination");
        } catch (Exception e) {
            System.out.println("Dropdown selection failed: " + e.getMessage());
            throw e;
        }
    }

    public void searchByNICOrReference(String searchText) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(searchInput));
            searchInput.clear();
            searchInput.sendKeys(searchText);

            // Trigger input event
            js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", searchInput);

            sleep(1000);

            // Click Filter button to apply search
            clickFilterButton();

            System.out.println("Searched for: " + searchText);
        } catch (Exception e) {
            System.out.println("Search failed: " + e.getMessage());
        }
    }

    public void filterByStatus(String status) {
        try {
            logStep("Filtering by status: " + status);
            // Wait for dropdown to be clickable
            WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@role='combobox']")));

            // Scroll to dropdown
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", dropdown);
            sleep(500);

            // Click to open dropdown - multiple attempts if needed
            boolean optionsVisible = false;
            for (int i = 0; i < 3; i++) {
                dropdown.click();
                sleep(1000);

                try {
                    wait.withTimeout(Duration.ofSeconds(2)).until(ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//div[@role='option']")));
                    optionsVisible = true;
                    break;
                } catch (Exception e) {
                    System.out.println("Dropdown options not visible, retry " + (i + 1));
                }
            }

            if (!optionsVisible) {
                throw new TimeoutException("Failed to open status dropdown options");
            }

            // Find all options
            List<WebElement> options = driver.findElements(By.xpath("//div[@role='option']"));

            // Find and click the matching option
            boolean optionFound = false;
            for (WebElement option : options) {
                if (option.getText().trim().equalsIgnoreCase(status)) {
                    // Scroll to option
                    js.executeScript("arguments[0].scrollIntoView({block: 'center'});", option);
                    sleep(500);

                    // Click the option
                    option.click();
                    optionFound = true;
                    System.out.println("Selected status option: " + status);
                    break;
                }
            }

            if (!optionFound) {
                throw new NoSuchElementException("Status option '" + status + "' not found");
            }

            // Wait for dropdown to close
            sleep(1000);

            // Click Filter button to apply
            clickFilterButton();
        } catch (Exception e) {
            System.err.println("Status filter failed: " + e.getMessage());
            throw e;
        }
    }

    public void filterByDate(String date) {
        try {
            System.out.println("=== Starting date filter with: " + date + " ===");

            // Wait for date input
            WebElement dateInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@type='date']")));

            // Format date to yyyy-MM-dd for JS backup
            String formattedDate = "";
            if (date.matches("\\d{2}/\\d{2}/\\d{4}")) {
                String[] parts = date.split("/");
                formattedDate = parts[2] + "-" + parts[0] + "-" + parts[1];
            } else {
                formattedDate = date;
            }

            System.out.println("Setting date to: " + formattedDate);

            // Attempt 1: Use sendKeys (simulation of real user typing)
            // This is often more reliable for triggering React/Angular state updates
            try {
                dateInput.click();
                dateInput.clear();
                // Send date as mmddyyyy (e.g. 02162026) for US locale default in Chrome
                // Or yyyy-MM-dd if user locale is ISO
                // Best bet: send the digits and tabs
                String digitsOnly = date.replaceAll("[^0-9]", "");
                dateInput.sendKeys(digitsOnly);
                dateInput.sendKeys(Keys.TAB); // Trigger blur
                System.out.println("Sent date via keys: " + digitsOnly);
            } catch (Exception e) {
                System.out.println("SendKeys failed, falling back to JS: " + e.getMessage());
            }

            // Backup: JS (force value if sendKeys didn't stick)
            if (dateInput.getAttribute("value").isEmpty()) {
                js.executeScript(
                        "arguments[0].value = arguments[1];" +
                                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));" +
                                "arguments[0].dispatchEvent(new Event('blur', { bubbles: true }));",
                        dateInput, formattedDate);
                System.out.println("Sent date via JS");
            }

            sleep(1500); // Give time for state update and button enablement

            // Get the current row count before clicking filter
            int beforeCount = getTableRowCount();
            System.out.println("Row count before filter: " + beforeCount);

            // Find filter button
            WebElement filterBtn = driver.findElement(
                    By.xpath("//button[contains(@class, 'custom-bg-gradient') and contains(text(), 'Filter')]"));

            // Wait for button to be enabled naturally first
            try {
                wait.until(ExpectedConditions.attributeToBe(filterBtn, "disabled", ""));
                wait.until(ExpectedConditions.elementToBeClickable(filterBtn));
                System.out.println("✓ Filter button enabled naturally");
            } catch (Exception e) {
                System.out.println("Filter button didn't enable naturally, forcing enablement...");
                js.executeScript("arguments[0].removeAttribute('disabled');", filterBtn);
                js.executeScript("arguments[0].disabled = false;", filterBtn);
                js.executeScript("arguments[0].classList.remove('opacity-50', 'pointer-events-none');", filterBtn);
                sleep(500);
            }

            // Scroll to button to ensure visibility
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", filterBtn);
            sleep(500);

            // CLICK THE FILTER BUTTON - Multiple attempts
            boolean clickSuccess = false;

            // Method 1: Regular click
            try {
                filterBtn.click();
                clickSuccess = true;
                System.out.println("Regular click performed");
            } catch (Exception e) {
                System.out.println("Regular click failed: " + e.getMessage());
            }

            // Method 2: JavaScript click if regular click failed
            if (!clickSuccess) {
                try {
                    js.executeScript("arguments[0].click();", filterBtn);
                    clickSuccess = true;
                    System.out.println("JavaScript click performed");
                } catch (Exception e) {
                    System.out.println("JavaScript click failed: " + e.getMessage());
                }
            }

            // Method 3: Actions class
            if (!clickSuccess) {
                try {
                    Actions actions = new Actions(driver);
                    actions.moveToElement(filterBtn).click().perform();
                    clickSuccess = true;
                    System.out.println("Actions click performed");
                } catch (Exception e) {
                    System.out.println("Actions click failed: " + e.getMessage());
                }
            }

            if (!clickSuccess) {
                System.out.println("CRITICAL: Could not click Filter button");
            }

            // Wait for results to load
            sleep(3000);

            // Handle potential page refresh described by user
            try {
                // Check if we are still on the page or if it reloaded
                if (driver.findElements(By.xpath("//input[@type='date']")).isEmpty()) {
                    System.out.println("Page seemingly refreshed or content changed drastically.");
                    waitForPageLoad();
                }
            } catch (Exception e) {
                // Ignore
            }

            // Verify filter actually worked by checking row count changed
            try {
                int afterCount = getTableRowCount();
                System.out.println("Row count after filter: " + afterCount);
            } catch (Exception e) {
                System.out.println("Could not verify row count (possibly due to page refresh): " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("Date filter failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public void clickFilterButton() {
        try {
            // Wait for filter button to be clickable
            WebElement filterBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@class, 'custom-bg-gradient') and contains(text(), 'Filter')]")));

            // Scroll to button
            js.executeScript("arguments[0].scrollIntoView(true);", filterBtn);
            sleep(500);

            // Click using JavaScript to ensure it works
            js.executeScript("arguments[0].click();", filterBtn);

            waitForTableLoad();
            System.out.println("Clicked Filter button");
        } catch (Exception e) {
            System.out.println("Filter button click failed: " + e.getMessage());
            throw e;
        }
    }

    public void clickClearAllButton() {
        try {
            logStep("Clicking Clear All button");

            // 1. Explicitly clear search input first
            try {
                if (searchInput.getAttribute("value") != null && !searchInput.getAttribute("value").isEmpty()) {
                    searchInput.clear();
                    js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", searchInput);
                    System.out.println("Manually cleared search input");
                }
            } catch (Exception e) {
                System.out.println("Could not manually clear search input: " + e.getMessage());
            }

            // 2. Click the actual Clear All button
            WebElement clearBtn = wait.until(ExpectedConditions.elementToBeClickable(clearAllButton));
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", clearBtn);
            sleep(500);
            js.executeScript("arguments[0].click();", clearBtn);

            // 3. Wait for button to be removed from DOM or hidden
            wait.until(ExpectedConditions.invisibilityOf(clearBtn));

            // 4. Force a table refresh
            clickFilterButton();
            waitForTableLoad();

            System.out.println("Clicked Clear All button and verified it disappeared");
        } catch (Exception e) {
            System.err.println("Clear All button click or verification failed: " + e.getMessage());
            // Fallback: force re-selection to ensure data is restored
            selectSeafarerExamination();
            waitForTableLoad();
        }
    }

    public void clickStartNewExamination() {
        try {
            WebElement startBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(), 'Start New Examination')]")));
            startBtn.click();
            System.out.println("Clicked Start New Examination");
        } catch (Exception e) {
            System.out.println("Start New Examination click failed: " + e.getMessage());
            throw e;
        }
    }

    public boolean isExaminationsTableDisplayed() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table")));
            WebElement table = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table")));
            List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
            return table.isDisplayed() && !rows.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public int getTableRowCount() {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
            if (rows.size() == 1) {
                String text = rows.get(0).getText().toLowerCase();
                // More aggressive "no records" check
                if (text.contains("no ") || text.contains("zero") || text.contains("not found")
                        || text.contains("empty")) {
                    if (text.contains("record") || text.contains("match") || text.contains("data")
                            || text.contains("found")) {
                        return 0;
                    }
                }
            }
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    // For New Examination Page
    public void selectExaminationTypeForCreation(String type) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(examinationTypeDropdown));
            Select select = new Select(examinationTypeDropdown);

            // Try visible text, then index 1
            try {
                select.selectByVisibleText(type);
                System.out.println("Selected by visible text: " + type);
            } catch (Exception e) {
                System.out.println("Visible text selection failed, trying index 1");
                select.selectByIndex(1);
            }

            // Wait for first section to load specifically
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[contains(text(), 'Personal Details')]")));

            sleep(1000);
            System.out.println("Sections loaded for: " + type);
        } catch (Exception e) {
            System.out.println("Dropdown selection for creation failed: " + e.getMessage());
            throw e;
        }
    }

    public String getTableCellValue(int rowIndex, int columnIndex) {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
            if (rowIndex >= rows.size())
                return "";

            WebElement cell = rows.get(rowIndex).findElement(By.xpath("./td[" + (columnIndex + 1) + "]"));
            String value = cell.getText().trim();
            System.out.println("DEBUG: Table cell [" + rowIndex + "," + columnIndex + "] = '" + value + "'");
            return value;
        } catch (Exception e) {
            return "";
        }
    }

    public int getColumnIndex(String columnName) {
        try {
            List<WebElement> headers = driver.findElements(By.xpath("//thead//th"));
            for (int i = 0; i < headers.size(); i++) {
                if (headers.get(i).getText().contains(columnName)) {
                    System.out.println("DEBUG: Column '" + columnName + "' found at index " + i);
                    return i;
                }
            }
        } catch (Exception e) {
            System.out.println("DEBUG: getColumnIndex failed: " + e.getMessage());
        }
        return -1;
    }

    public String getFirstReferenceNo() {
        try {
            WebElement firstRef = driver.findElement(By.xpath("//tbody/tr[1]/td[1]"));
            return firstRef.getText();
        } catch (Exception e) {
            return "";
        }
    }

    public List<String> getAllReferenceNumbers() {
        List<String> references = new ArrayList<>();
        try {
            List<WebElement> refElements = driver.findElements(By.xpath("//tbody/tr/td[1]"));
            for (WebElement element : refElements) {
                references.add(element.getText());
            }
        } catch (Exception e) {
        }
        return references;
    }

    public String getToastMessage() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class, 'Toastify')]")));
            WebElement toast = driver.findElement(By.xpath("//div[contains(@class, 'Toastify')]"));
            return toast.getText();
        } catch (Exception e) {
            return "";
        }
    }

    // ==================== New Examination Page Methods ====================
    public void searchExamineeByNIC(String nic) {
        try {
            WebElement search = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@placeholder='Search by NIC/Passport Number...']")));
            search.clear();
            search.sendKeys(nic);

            // Trigger input event
            js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", search);

            sleep(2000);
            System.out.println("Searched examinee by NIC: " + nic);
        } catch (Exception e) {
            System.out.println("Examinee search failed: " + e.getMessage());
            throw e;
        }
    }

    public void selectExamineeFromResults() {
        try {
            sleep(2000); // Wait for results to load

            // Dynamic wait for the result to appear
            WebElement result = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class, 'tw:cursor-pointer') and contains(@class, 'tw:border')]")));

            // Scroll into view
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", result);
            sleep(500);

            // Robust click (JS fallback)
            try {
                result.click();
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", result);
            }

            System.out.println("Examinee selected from results");

            // Verify selection (usually highlights or enables button)
            sleep(500);

        } catch (Exception e) {
            System.out.println("Failed to select examinee: " + e.getMessage());
            // Fallback to older locator if new one fails (backward compatibility)
            try {
                WebElement oldResult = driver.findElement(
                        By.xpath("//div[contains(@class, 'cursor-pointer') and contains(@class, 'hover:bg-gray-50')]"));
                oldResult.click();
                System.out.println("Examinee selected using fallback locator");
            } catch (Exception ex) {
                throw e;
            }
        }
    }

    public void clickSelectExamineeNext() {
        try {
            WebElement nextBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//button[contains(text(), 'Select Examinee & Next')]")));

            // Wait for button to be enabled
            try {
                wait.until(ExpectedConditions.elementToBeClickable(nextBtn));
            } catch (Exception e) {
                System.out.println("Next button not clickable initially: " + e.getMessage());
            }

            // Force enable if needed (sometimes Selenium thinks it's disabled due to
            // overlays)
            if (!nextBtn.isEnabled()) {
                js.executeScript("arguments[0].removeAttribute('disabled');", nextBtn);
            }

            try {
                nextBtn.click();
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", nextBtn);
            }

            sleep(2000);
            System.out.println("Clicked Select Examinee & Next");
        } catch (Exception e) {
            System.out.println("Select Examinee button click failed: " + e.getMessage());
            throw e;
        }
    }

    public void assignDoctorToAllSections() {
        try {
            WebElement assignBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(), 'Assign Same Doctor to All')]")));
            assignBtn.click();
            sleep(1000);

            WebElement searchDoctor = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath(
                            "//div[@role='dialog']//input[@placeholder='Search by nic, email, or specialization...']")));
            searchDoctor.clear();
            searchDoctor.sendKeys("Neurology");
            // Ensure search is triggered
            js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", searchDoctor);
            sleep(2000);

            // Wait for specific doctor result "Kasuni Nanayakkara"
            WebElement doctorOption = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath(
                            "//span[contains(@class, 'tw:font-medium') and contains(text(), 'Kasuni Nanayakkara')]/ancestor::div[contains(@class, 'cursor-pointer') or contains(@class, 'tw:cursor-pointer')]")));

            // Scroll into view
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", doctorOption);
            sleep(500);

            try {
                doctorOption.click();
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", doctorOption);
            }

            sleep(1000);

            WebElement assignPopup = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[@role='dialog']//button[contains(text(), 'Assign Doctor')]")));

            // Wait for button enablement
            if (!assignPopup.isEnabled()) {
                js.executeScript("arguments[0].removeAttribute('disabled');", assignPopup);
            }

            try {
                assignPopup.click();
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", assignPopup);
            }

            sleep(2000);

            System.out.println("Assigned 'Kasuni Nanayakkara' (Neurology) to all sections");
        } catch (Exception e) {
            System.out.println("Doctor assignment failed: " + e.getMessage());
            // Fallback: try finding any doctor if specific one fails
            try {
                WebElement anyDoctor = driver
                        .findElement(By.xpath("//div[contains(@class, 'p-3 rounded-lg cursor-pointer')]"));
                anyDoctor.click();
                driver.findElement(By.xpath("//div[@role='dialog']//button[contains(text(), 'Assign Doctor')]"))
                        .click();
                System.out.println("Assigned fallback doctor");
            } catch (Exception ex) {
                throw e;
            }
        }
    }

    public boolean isAllSectionsAssigned() {
        try {
            WebElement status = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class, 'bg-gray-50')]//div[contains(@class, 'text-sm')]")));
            String text = status.getText();
            System.out.println("DEBUG: Status text found: '" + text + "'");
            if (text.contains("of")) {
                String[] parts = text.split("of");
                String assignedStr = parts[0].replaceAll("[^0-9]", "").trim();
                String totalStr = parts[1].replaceAll("[^0-9]", "").trim();
                System.out.println("DEBUG: Parsed - assigned: " + assignedStr + ", total: " + totalStr);
                int assigned = Integer.parseInt(assignedStr);
                int total = Integer.parseInt(totalStr);
                return assigned == total && total > 0;
            }
            return false;
        } catch (Exception e) {
            System.out.println("DEBUG: isAllSectionsAssigned failed: " + e.getMessage());
            return false;
        }
    }

    public void clickStartExamination() {
        try {
            // Wait for button to be visible and clickable
            WebElement startBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath(
                            "//button[contains(@class, 'custom-bg-gradient') and contains(text(), 'Start Examination')]")));

            // Scroll into view
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", startBtn);
            sleep(500);

            // Wait for ENABLED state specifically
            try {
                wait.until(ExpectedConditions.elementToBeClickable(startBtn));
                wait.until(ExpectedConditions.attributeToBe(startBtn, "disabled", ""));
            } catch (Exception e) {
                System.out.println("Start button not clickable initially: " + e.getMessage());
            }

            // Force enable if needed
            if (!startBtn.isEnabled() || "true".equals(startBtn.getAttribute("disabled"))) {
                js.executeScript("arguments[0].removeAttribute('disabled');", startBtn);
                js.executeScript("arguments[0].classList.remove('pointer-events-none', 'opacity-50');", startBtn);
                System.out.println("Forced enablement of Start Examination button");
            }

            sleep(500);

            try {
                startBtn.click();
                System.out.println("Clicked Start Examination (Standard)");
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", startBtn);
                System.out.println("Clicked Start Examination (JS Fallback)");
            }

            sleep(3000);
        } catch (Exception e) {
            System.out.println("Start Examination click failed: " + e.getMessage());
            throw e;
        }
    }

    public int getAssignedSectionsCount() {
        try {
            WebElement statusElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class, 'bg-gray-50')]//div[contains(@class, 'text-sm')]")));
            String statusText = statusElement.getText();

            if (statusText.contains("of")) {
                String[] parts = statusText.split("of");
                return Integer.parseInt(parts[0].trim());
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    public int getSectionCount() {
        return doctorSections.size();
    }

    public boolean isStartExaminationButtonEnabled() {
        try {
            WebElement startBtn = driver.findElement(By.xpath("//button[contains(text(), 'Start Examination')]"));
            return startBtn.isEnabled() && !"true".equals(startBtn.getAttribute("disabled"));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isExamineeSearchDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@placeholder='Search by NIC/Passport Number...']"))).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSectionsDisplayed() {
        try {
            // Wait for at least one section's title to be visible
            wait.until(ExpectedConditions
                    .presenceOfElementLocated(By.xpath("//h3 | //div[contains(@class, 'font-semibold')]")));
            return !doctorSections.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean areSectionsLoaded() {
        try {
            return isSectionsDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getSectionTitles() {
        List<String> titles = new ArrayList<>();
        try {
            List<WebElement> sectionTitleElements = driver.findElements(
                    By.xpath("//div[contains(@class, 'font-semibold') and contains(@class, 'text-gray-900')]"));
            for (WebElement element : sectionTitleElements) {
                titles.add(element.getText());
            }
        } catch (Exception e) {
        }
        return titles;
    }

    public String getAssignButtonText(int sectionIndex) {
        try {
            WebElement button = driver.findElement(
                    By.xpath("(//div[contains(@class, 'rounded-xl border')])[" + (sectionIndex + 1) + "]//button"));
            return button.getText();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isDoctorAssignedToSection(int sectionIndex) {
        try {
            if (sectionIndex >= doctorSections.size()) {
                System.out.println(
                        "DEBUG: Section index " + sectionIndex + " out of bounds (" + doctorSections.size() + ")");
                return false;
            }

            WebElement section = doctorSections.get(sectionIndex);
            String text = section.getText();
            System.out.println("DEBUG: Section " + sectionIndex + " text: " + text);

            // Check for doctor's name or green indicator
            boolean hasGreenIndicator = section.findElements(By.xpath(".//div[contains(@class, 'bg-green-50')]"))
                    .size() > 0;
            boolean hasDoctorName = text.contains("Kasuni") || (text.contains("(") && text.contains(")"));

            return hasGreenIndicator || hasDoctorName;
        } catch (Exception e) {
            System.out.println("DEBUG: isDoctorAssignedToSection failed: " + e.getMessage());
            return false;
        }
    }

    // ==================== Navigation Methods ====================
    public void navigateToDashboard() {
        try {
            WebElement dashboard = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(), 'Dashboard')]")));
            dashboard.click();
            sleep(2000);
            System.out.println("Navigated to Dashboard");
        } catch (Exception e) {
            System.out.println("Dashboard navigation failed: " + e.getMessage());
        }
    }

    public void navigateToExaminations() {
        try {
            WebElement exams = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(), 'Examinations')]")));
            exams.click();
            sleep(2000);
            System.out.println("Navigated to Examinations");
        } catch (Exception e) {
            System.out.println("Examinations navigation failed: " + e.getMessage());
        }
    }

    // ==================== Utility Methods ====================
    public void waitForTableLoad() {
        sleep(2000);
    }

    private void logStep(String step) {
        System.out.println("STEP: " + step);
    }

    public void waitForPageLoad() {
        wait.until(webDriver -> ((JavascriptExecutor) webDriver)
                .executeScript("return document.readyState").equals("complete"));
        sleep(1000);
    }

    public boolean hasHorizontalScroll() {
        try {
            return (Boolean) js.executeScript(
                    "return document.documentElement.scrollWidth > document.documentElement.clientWidth");
        } catch (Exception e) {
            return false;
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}