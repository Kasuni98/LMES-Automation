package listeners;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import base.BaseTest;
import utils.ExtentManager;

public class TestListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        System.out.println("Test Suite started: " + context.getName());
        System.out.println("Report directory: " + ExtentManager.getReportDirectory());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String testDescription = result.getMethod().getDescription();

        if (testDescription == null || testDescription.isEmpty()) {
            testDescription = testName;
        }

        ExtentManager.startTest(testName, testDescription);
        System.out.println("Test started: " + testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().log(Status.PASS, "Test passed successfully");
        System.out.println("Test passed: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        // Log the failure
        if (ExtentManager.getTest() != null) {
            ExtentManager.getTest().log(Status.FAIL, "Test failed: " + result.getThrowable());
        }

        // Capture screenshot on failure
        try {
            WebDriver driver = BaseTest.getDriver();
            if (driver != null) {
                String screenshotPath = ExtentManager.captureScreenshot(driver, testName + "_FAILURE");

                // Attach screenshot to report
                if (screenshotPath != null) {
                    ExtentManager.attachScreenshot(screenshotPath, "Failure Screenshot");
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
        }

        System.out.println("Test failed: " + testName);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (ExtentManager.getTest() != null) {
            ExtentManager.getTest().log(Status.SKIP, "Test skipped: " + result.getThrowable());
        }
        System.out.println("Test skipped: " + result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.endTest();

        // Generate PDF and HTML summary reports
        ExtentManager.generatePDFReport();
        ExtentManager.generateHTMLSummary();

        System.out.println("Test Suite finished: " + context.getName());
        System.out.println("Reports generated in: " + ExtentManager.getReportDirectory());

        // Print report paths
        System.out.println("\n=== REPORT PATHS ===");
        System.out.println("1. Detailed HTML Report: " + ExtentManager.getReportDirectory() + "Automation_Report.html");
        System.out.println("2. PDF Report: " + ExtentManager.getReportDirectory() + "Test_Report.pdf");
        System.out.println("3. HTML Summary: " + ExtentManager.getReportDirectory() + "Test_Summary.html");
        System.out.println("4. Screenshots: " + ExtentManager.getScreenshotDirectory());
        System.out.println("==================\n");
    }

    // Add getTest method to fix BaseTest errors
    public static com.aventstack.extentreports.ExtentTest getTest() {
        return ExtentManager.getTest();
    }
}