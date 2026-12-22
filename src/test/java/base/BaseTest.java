package base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;
import org.testng.annotations.Listeners;
import listeners.TestListener;
import pages.DashboardPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.DriverManager;
import utils.ExtentManager;

@Listeners(TestListener.class)
public class BaseTest {
    // Static driver allows the TestListener to capture screenshots easily
    protected static WebDriver driver;
    // protected WebDriver driver;
    protected LoginPage loginPage;
    protected DashboardPage dashboardPage;

    // Flag to allow sub-classes to manage their own driver lifecycle
    protected boolean skipBaseSetup = false;

    /**
     * Getter for WebDriver instance
     */
    public static WebDriver getDriver() {
        return driver;
    }

    @BeforeSuite
    public void setUpReport() {
        // Report initialization is handled by ExtentManager's static block or
        // getInstance()
        ExtentManager.createInstance();
    }

    @BeforeMethod
    @Parameters({ "browser" })
    public void setUp(@Optional("chrome") String browser) {
        if (skipBaseSetup) {
            return;
        }
        // Initialize driver using your DriverManager
        DriverManager.setDriver(browser);
        driver = DriverManager.getDriver();

        // Window Management
        driver.manage().window().maximize();

        // Navigate to application
        // Clean the URL from ConfigReader and navigate
        String url = ConfigReader.getAppUrl().replace("\"", "").trim();
        driver.get(url);

        // Initialize page objects
        loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        dashboardPage = new DashboardPage(driver);
    }

    @AfterMethod
    public void tearDown() {
        if (skipBaseSetup) {
            return;
        }
        // Driver cleanup
        if (driver != null) {
            DriverManager.quitDriver();
        }
    }

    @AfterSuite
    public void tearDownReport() {
        // Write report
        ExtentManager.endTest();
    }

    // Helper method to log test steps - Updated to use ExtentManager directly
    protected void logStep(String message) {
        ExtentManager.logStep(message);
    }

    // Helper method to log pass - Updated to use ExtentManager directly
    protected void logPass(String message) {
        ExtentManager.logPass(message);
    }

    // Helper method to log fail - Updated to use ExtentManager directly
    protected void logFail(String message) {
        ExtentManager.logFail(message);
    }
}
