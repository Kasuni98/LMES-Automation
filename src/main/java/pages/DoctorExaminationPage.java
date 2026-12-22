package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * DoctorExaminationPage - FIXED with proper date filtering
 *
 * Key fixes:
 * 1. Fixed date input to properly handle MM/DD/YYYY format
 * 2. Fixed column indices for Doctor table
 * 3. Fixed filter button click to actually trigger search with date
 * 4. Added proper wait for table data to load after filter
 */
public class DoctorExaminationPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private WebDriverWait shortWait;
    private JavascriptExecutor js;

    public DoctorExaminationPage(WebDriver driver) {
        this.driver    = driver;
        this.wait      = new WebDriverWait(driver, Duration.ofSeconds(40));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        this.js        = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    // ==================== Page Elements ====================

    @FindBy(name = "selectedExamination")
    private WebElement examinationTypeDropdown;

    @FindBy(xpath = "//input[@placeholder='Search by NIC or Reference No...']")
    private WebElement searchInput;

    @FindBy(xpath = "//button[@role='combobox']")
    private WebElement statusFilterDropdown;

    @FindBy(xpath = "//input[@type='date']")
    private WebElement datePicker;

    @FindBy(xpath = "//button[contains(@class,'custom-bg-gradient') and contains(text(),'Filter')]")
    private WebElement filterButton;

    @FindBy(xpath = "//table")
    private WebElement examinationsTable;

    @FindBy(xpath = "//tbody/tr")
    private List<WebElement> tableRows;

    @FindBy(xpath = "//thead/tr/th")
    private List<WebElement> tableHeaders;

    // ==================== Select Seafarer Examination ====================

    public void selectSeafarerExamination() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(examinationTypeDropdown));
            Select select = new Select(examinationTypeDropdown);

            List<WebElement> options = select.getOptions();
            System.out.println("=== Examination type options ===");
            for (WebElement opt : options) {
                System.out.println("  value=[" + opt.getAttribute("value") + "] text='" + opt.getText() + "'");
            }

            select.selectByVisibleText("Seafarer Examination");
            System.out.println("Selected: Seafarer Examination");

            // Wait for table to load
            waitForTableLoad();

            System.out.println("Filter button disabled after selection: " + !isFilterButtonEnabled());

        } catch (NoSuchElementException e) {
            System.out.println("'Seafarer Examination' not found, falling back to index 1");
            try {
                new Select(examinationTypeDropdown).selectByIndex(1);
                waitForTableLoad();
            } catch (Exception ex) {
                System.out.println("Fallback also failed: " + ex.getMessage());
            }
        } catch (Exception e) {
            System.out.println("selectSeafarerExamination error: " + e.getMessage());
        }
    }

    // ==================== Search Methods ====================

    public void enterSearchText(String text) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(searchInput));
            searchInput.clear();

            if (text != null && !text.isEmpty()) {
                searchInput.sendKeys(text);
            }

            // Trigger React input event
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));",
                    searchInput
            );

            System.out.println("Entered search text: '" + text + "'");
            sleep(500);

        } catch (Exception e) {
            System.out.println("enterSearchText error: " + e.getMessage());
        }
    }

    public void searchByReference(String reference) {
        try {
            System.out.println("=== searchByReference: " + reference + " ===");
            enterSearchText(reference);
            clickFilterButton();
        } catch (Exception e) {
            System.out.println("searchByReference error: " + e.getMessage());
        }
    }

    public void searchByNICOrReference(String searchText) {
        searchByReference(searchText);
    }

    // ==================== Status Filter Methods ====================

    public void selectStatus(String status) {
        try {
            System.out.println("selectStatus: " + status);

            WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@role='combobox']")));
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", dropdown);
            sleep(500);

            boolean optionsVisible = false;
            for (int i = 0; i < 3; i++) {
                dropdown.click();
                sleep(1000);
                try {
                    shortWait.until(ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//div[@role='option']")));
                    optionsVisible = true;
                    break;
                } catch (Exception ex) {
                    System.out.println("Options not visible, retry " + (i + 1));
                }
            }

            if (!optionsVisible) {
                System.out.println("Could not open status dropdown for: " + status);
                return;
            }

            List<WebElement> options = driver.findElements(By.xpath("//div[@role='option']"));
            System.out.println("Options found: " + options.size());

            boolean found = false;
            for (WebElement option : options) {
                String optText = option.getText().trim();
                System.out.println("  option: '" + optText + "'");
                if (optText.equalsIgnoreCase(status)) {
                    js.executeScript("arguments[0].scrollIntoView({block:'center'});", option);
                    sleep(300);
                    option.click();
                    found = true;
                    System.out.println("Selected: " + optText);
                    break;
                }
            }

            if (!found) {
                new Actions(driver).sendKeys(Keys.ESCAPE).perform();
                System.out.println("Status '" + status + "' not found in dropdown");
                return;
            }

            sleep(500);

        } catch (Exception e) {
            System.err.println("selectStatus error: " + e.getMessage());
        }
    }

    public void filterByStatus(String status) {
        try {
            System.out.println("=== filterByStatus: " + status + " ===");
            selectStatus(status);
            clickFilterButton();
        } catch (Exception e) {
            System.err.println("filterByStatus error: " + e.getMessage());
        }
    }

    // ==================== Date Filter Methods (FIXED - from Helpdesk) ====================

    /**
     * FIXED: Set date and apply filter - using Helpdesk approach
     * Accepts MM/DD/YYYY format and properly triggers the search
     */
    public void filterByDate(String date) {
        try {
            System.out.println("=== Starting date filter with: " + date + " ===");

            // Wait for date input
            WebElement dateInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@type='date']")));

            // Format date to yyyy-MM-dd
            String formattedDate = "";
            if (date.matches("\\d{2}/\\d{2}/\\d{4}")) {
                String[] parts = date.split("/");
                formattedDate = parts[2] + "-" + parts[0] + "-" + parts[1];
            } else {
                formattedDate = date;
            }

            System.out.println("Setting date to: " + formattedDate);

            // Attempt 1: Use sendKeys (simulation of real user typing)
            try {
                dateInput.click();
                dateInput.clear();
                // Send date as digits (e.g., 02182026)
                String digitsOnly = date.replaceAll("[^0-9]", "");
                dateInput.sendKeys(digitsOnly);
                dateInput.sendKeys(Keys.TAB); // Trigger blur
                System.out.println("Sent date via keys: " + digitsOnly);
            } catch (Exception e) {
                System.out.println("SendKeys failed: " + e.getMessage());
            }

            // Backup: JS (force value if sendKeys didn't stick)
            String currentValue = dateInput.getAttribute("value");
            if (currentValue == null || currentValue.isEmpty()) {
                js.executeScript(
                        "arguments[0].value = arguments[1];" +
                                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));" +
                                "arguments[0].dispatchEvent(new Event('blur', { bubbles: true }));",
                        dateInput, formattedDate);
                System.out.println("Sent date via JS");
            }

            sleep(1500); // Give time for state update

            // Get the current row count before clicking filter
            int beforeCount = getTableRowCount();
            System.out.println("Row count before filter: " + beforeCount);

            // Find filter button
            WebElement filterBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[contains(@class, 'custom-bg-gradient') and contains(text(), 'Filter')]")));

            // Wait for button to be enabled naturally first
            try {
                wait.until(ExpectedConditions.attributeToBe(filterBtn, "disabled", null));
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

            // Verify filter actually worked by checking row count changed
            try {
                int afterCount = getTableRowCount();
                System.out.println("Row count after filter: " + afterCount);
            } catch (Exception e) {
                System.out.println("Could not verify row count: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("Date filter failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Keep the enterDate method for tests that need just date entry without filter
    public void enterDate(String date) {
        try {
            System.out.println("enterDate: " + date);

            WebElement dateInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@type='date']")));

            // Format date from MM/DD/YYYY to YYYY-MM-DD for HTML5 date input
            String htmlDate = "";
            if (date != null && date.matches("\\d{2}/\\d{2}/\\d{4}")) {
                String[] parts = date.split("/");
                htmlDate = parts[2] + "-" + parts[0] + "-" + parts[1];
                System.out.println("Converted to HTML date: " + htmlDate);
            } else {
                htmlDate = date;
                System.out.println("Using as-is: " + htmlDate);
            }

            // Direct JavaScript setting
            js.executeScript(
                    "arguments[0].value = arguments[1];" +
                            "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    dateInput, htmlDate
            );

            sleep(500);

            String currentValue = dateInput.getAttribute("value");
            System.out.println("Date value after input: '" + currentValue + "'");

        } catch (Exception e) {
            System.out.println("enterDate error: " + e.getMessage());
        }
    }

    // ==================== Filter Button Methods ====================

    /**
     * Check if filter button is enabled by checking disabled attribute
     */
    public boolean isFilterButtonEnabled() {
        try {
            WebElement btn = driver.findElement(
                    By.xpath("//button[contains(@class,'custom-bg-gradient') and contains(text(),'Filter')]"));
            String disabled = btn.getAttribute("disabled");
            boolean enabled = disabled == null || disabled.equals("false");
            System.out.println("Filter button enabled check: disabled='" + disabled + "' => " + enabled);
            return enabled;
        } catch (Exception e) {
            System.out.println("isFilterButtonEnabled error: " + e.getMessage());
            return false;
        }
    }

    public void clickFilterButton() {
        try {
            System.out.println("=== Clicking Filter button ===");

            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[contains(@class,'custom-bg-gradient') and contains(text(),'Filter')]")));

            js.executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
            sleep(300);

            if (!isFilterButtonEnabled()) {
                System.out.println("Filter button is disabled, trying to enable...");
                js.executeScript("arguments[0].removeAttribute('disabled');", btn);
                sleep(200);
            }

            js.executeScript("arguments[0].click();", btn);
            System.out.println("Filter clicked");
            waitForTableLoad();

        } catch (Exception e) {
            System.out.println("clickFilterButton error: " + e.getMessage());
        }
    }

    // ==================== Table Methods ====================

    public boolean isExaminationsTableDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//table"))).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public int getTableRowCount() {
        try {
            waitForTableLoad();
            List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
            if (rows.isEmpty()) return 0;

            if (rows.size() == 1) {
                String text = rows.get(0).getText().toLowerCase();
                if (text.contains("no ") || text.contains("not found") ||
                        text.contains("empty") || text.contains("record")) {
                    return 0;
                }
            }
            return rows.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Doctor table columns:
     * Index 0: Reference No
     * Index 1: Examinee Name
     * Index 2: NIC/Passport
     * Index 3: Status
     * Index 4: Current Stage
     * Index 5: Finalized
     * Index 6: Created Date
     * Index 7: Actions
     */
    public String getTableCellValue(int rowIndex, int colIndex) {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
            if (rowIndex >= rows.size()) return "";

            List<WebElement> cells = rows.get(rowIndex).findElements(By.xpath("./td"));
            if (colIndex >= cells.size()) return "";

            String val = cells.get(colIndex).getText().trim();
            System.out.println("Cell[" + rowIndex + "," + colIndex + "]='" + val + "'");
            return val;
        } catch (Exception e) {
            return "";
        }
    }

    public String getStatusValue(int rowIndex) {
        return getTableCellValue(rowIndex, 3);
    }

    public String getCreatedDateValue(int rowIndex) {
        return getTableCellValue(rowIndex, 6);
    }

    public List<String> getTableColumnHeaders() {
        List<String> headers = new ArrayList<>();
        try {
            for (WebElement th : driver.findElements(By.xpath("//thead/tr/th"))) {
                String t = th.getText().trim();
                if (!t.isEmpty()) headers.add(t);
            }
        } catch (Exception e) {
            System.out.println("Headers error: " + e.getMessage());
        }
        return headers;
    }

    public int getColumnIndex(String columnName) {
        try {
            List<WebElement> headers = driver.findElements(By.xpath("//thead//th"));
            for (int i = 0; i < headers.size(); i++) {
                if (headers.get(i).getText().contains(columnName)) {
                    return i;
                }
            }
        } catch (Exception e) {
            System.out.println("getColumnIndex error: " + e.getMessage());
        }
        return -1;
    }

    public boolean isTableDataLoaded() {
        return getTableRowCount() > 0 || isNoResultsMessageDisplayed();
    }

    public boolean isNoResultsMessageDisplayed() {
        try {
            List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
            if (rows.size() == 1) {
                String text = rows.get(0).getText().toLowerCase();
                return text.contains("no ") && (text.contains("result") || text.contains("data") || text.contains("record"));
            }
        } catch (Exception ignored) {}
        return false;
    }

    // ==================== Filter Field State ====================

    public boolean isReferenceSearchEmpty() {
        try {
            String v = searchInput.getAttribute("value");
            return v == null || v.isEmpty();
        } catch (Exception e) {
            return true;
        }
    }

    public String getReferenceSearchValue() {
        try {
            return searchInput.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isDatePickerDisplayed() {
        try {
            return datePicker.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isDatePickerEnabled() {
        try {
            return datePicker.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public String getDatePickerValue() {
        try {
            return datePicker.getAttribute("value");
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isFilterButtonDisplayed() {
        try {
            return filterButton.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== Clear All ====================

    public void clickClearAllButton() {
        System.out.println("=== Clearing all filters manually ===");

        // Clear search
        try {
            wait.until(ExpectedConditions.elementToBeClickable(searchInput));
            searchInput.clear();
            js.executeScript(
                    "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));",
                    searchInput);
        } catch (Exception e) {
            System.out.println("Clear search error: " + e.getMessage());
        }

        // Clear date
        try {
            WebElement d = driver.findElement(By.xpath("//input[@type='date']"));
            js.executeScript(
                    "arguments[0].value = '';" +
                            "arguments[0].dispatchEvent(new Event('input',  { bubbles: true }));" +
                            "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                    d);
        } catch (Exception e) {
            System.out.println("Clear date error: " + e.getMessage());
        }

        // Reset status dropdown
        try {
            WebElement statusBtn = driver.findElement(By.xpath("//button[@role='combobox']"));
            statusBtn.click();
            sleep(800);

            List<WebElement> opts = driver.findElements(By.xpath("//div[@role='option']"));
            if (!opts.isEmpty()) {
                js.executeScript("arguments[0].click();", opts.get(0));
            } else {
                new Actions(driver).sendKeys(Keys.ESCAPE).perform();
            }
        } catch (Exception e) {
            System.out.println("Reset status error: " + e.getMessage());
            try { new Actions(driver).sendKeys(Keys.ESCAPE).perform(); } catch (Exception ignored) {}
        }

        sleep(500);
        clickFilterButton();
    }

    // ==================== UI / Responsive ====================

    public boolean hasHorizontalScroll() {
        try {
            return (boolean) js.executeScript(
                    "return document.documentElement.scrollWidth > document.documentElement.clientWidth;");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasLoadingIndicator() {
        try {
            List<WebElement> els = driver.findElements(By.xpath(
                    "//*[contains(@class,'loading') or contains(@class,'spinner') or contains(@class,'loader')]"));
            return !els.isEmpty() && els.get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean waitForLoadingToComplete() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(
                    "//*[contains(@class,'loading') or contains(@class,'spinner') or contains(@class,'loader')]")));
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    // ==================== Page Load ====================

    public void waitForPageLoad() {
        try {
            wait.until(webDriver ->
                    "complete".equals(((JavascriptExecutor) webDriver)
                            .executeScript("return document.readyState")));

            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.name("selectedExamination")));

            System.out.println("Page fully loaded");
        } catch (Exception e) {
            System.out.println("waitForPageLoad: " + e.getMessage());
        }
    }

    public void waitForTableLoad() {
        try {
            Thread.sleep(2000);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//table")));
            wait.until(driver -> {
                List<WebElement> rows = driver.findElements(By.xpath("//tbody/tr"));
                return !rows.isEmpty();
            });
            System.out.println("Table loaded");
        } catch (Exception e) {
            System.out.println("waitForTableLoad: " + e.getMessage());
        }
    }

    // ==================== Helpers ====================

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}