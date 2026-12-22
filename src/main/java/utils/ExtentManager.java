package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ExtentManager {
    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    private static String reportDirectory;
    private static String timestamp;

    static {
        timestamp = new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss").format(new Date());
        reportDirectory = System.getProperty("user.dir") + "/test-output/reports/" + timestamp + "/";
        new File(reportDirectory).mkdirs();
        new File(reportDirectory + "screenshots/").mkdirs();
    }

    public static ExtentReports getInstance() {
        if (extent == null) {
            createInstance();
        }
        return extent;
    }

    public static ExtentReports createInstance() {
        String htmlReportPath = reportDirectory + "Automation_Report.html";

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(htmlReportPath);

        sparkReporter.config().setDocumentTitle("Automation Test Report");
        sparkReporter.config().setReportName("User Management System");
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setEncoding("utf-8");
        sparkReporter.config().setTimeStampFormat("EEEE, MMMM dd, yyyy, hh:mm a '('zzz')'");

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // System Information
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("OS Version", System.getProperty("os.version"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        extent.setSystemInfo("Browser", ConfigReader.getBrowser());
        extent.setSystemInfo("Environment", "QA");
        extent.setSystemInfo("Tester", "Kasuni Nanayakkara");

        return extent;
    }

    public static void startTest(String testName, String description) {
        ExtentTest extentTest = getInstance().createTest(testName, description);
        test.set(extentTest);
    }

    public static ExtentTest getTest() {
        return test.get();
    }

    public static void endTest() {
        if (extent != null) {
            extent.flush();
        }
    }

    public static void logStep(String step) {
        if (getTest() != null) {
            getTest().info(step);
            System.out.println("STEP: " + step);
        }
    }

    public static void logPass(String message) {
        if (getTest() != null) {
            getTest().pass(message);
            System.out.println("PASS: " + message);
        }
    }

    public static void logFail(String message) {
        if (getTest() != null) {
            getTest().fail(message);
            System.out.println("FAIL: " + message);
        }
    }

    public static void logSkip(String message) {
        if (getTest() != null) {
            getTest().skip(message);
            System.out.println("SKIP: " + message);
        }
    }

    public static void attachScreenshot(String screenshotPath, String title) {
        if (getTest() != null && screenshotPath != null) {
            // Convert to relative path for HTML report
            File file = new File(screenshotPath);
            String relativePath = "screenshots/" + file.getName();
            getTest().addScreenCaptureFromPath(relativePath, title);
        }
    }

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            System.err.println("WebDriver is null, cannot capture screenshot");
            return null;
        }

        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String screenshotName = testName.replaceAll("[^a-zA-Z0-9_]", "_") + "_" + timestamp + ".png";
            String screenshotDir = getScreenshotDirectory();
            String screenshotPath = screenshotDir + screenshotName;

            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);
            File destination = new File(screenshotPath);
            FileUtils.copyFile(source, destination);

            System.out.println("Screenshot captured: " + screenshotPath);
            return screenshotPath;
        } catch (IOException e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Unexpected error capturing screenshot: " + e.getMessage());
            return null;
        }
    }

    public static String getReportDirectory() {
        return reportDirectory;
    }

    public static String getScreenshotDirectory() {
        return reportDirectory + "screenshots/";
    }

    public static String getTimestamp() {
        return timestamp;
    }

    // Generate PDF Report
    public static void generatePDFReport() {
        String pdfPath = reportDirectory + "Test_Report.pdf";

        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
            document.open();

            // Add title
            document.add(new Paragraph("AUTOMATION TEST REPORT"));
            document.add(new Paragraph("Generated on: " + new Date()));
            document.add(new Paragraph("\n"));

            // Add test summary (you can enhance this with actual test results)
            document.add(new Paragraph("Test Execution Summary:"));
            document.add(new Paragraph("• Login Tests: Completed"));
            document.add(new Paragraph("• Security Tests: Completed"));
            document.add(new Paragraph("• UI/UX Tests: Completed"));
            document.add(new Paragraph("• User Management Tests: Completed"));
            document.add(new Paragraph("\n"));

            document.add(new Paragraph("Environment Details:"));
            document.add(new Paragraph("• OS: " + System.getProperty("os.name")));
            document.add(new Paragraph("• Java Version: " + System.getProperty("java.version")));
            document.add(new Paragraph("• Browser: " + ConfigReader.getBrowser()));
            document.add(new Paragraph("• URL: " + ConfigReader.getAppUrl()));

            document.close();
            System.out.println("PDF report generated: " + pdfPath);
        } catch (Exception e) {
            System.err.println("Failed to generate PDF report: " + e.getMessage());
        }
    }

    // Generate HTML Report Summary
    public static void generateHTMLSummary() {
        String summaryPath = reportDirectory + "Test_Summary.html";

        try {
            FileOutputStream fos = new FileOutputStream(summaryPath);
            String htmlContent = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head>\n" +
                    "    <title>Test Execution Summary</title>\n" +
                    "    <style>\n" +
                    "        body { font-family: Arial, sans-serif; margin: 20px; }\n" +
                    "        h1 { color: #333; }\n" +
                    "        .summary { border: 1px solid #ddd; padding: 20px; margin: 10px 0; }\n" +
                    "        .passed { color: green; }\n" +
                    "        .failed { color: red; }\n" +
                    "        .timestamp { color: #666; font-size: 12px; }\n" +
                    "    </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "    <h1>Automation Test Execution Summary</h1>\n" +
                    "    <div class='timestamp'>Generated on: " + new Date() + "</div>\n" +
                    "    \n" +
                    "    <div class='summary'>\n" +
                    "        <h2>Test Suite Overview</h2>\n" +
                    "        <ul>\n" +
                    "            <li><strong>Login Functionality Tests</strong> - Multiple scenarios tested</li>\n" +
                    "            <li><strong>Security Tests</strong> - SQL Injection, XSS, etc.</li>\n" +
                    "            <li><strong>UI/UX Tests</strong> - Responsive design, accessibility</li>\n" +
                    "            <li><strong>User Management Tests</strong> - Invite, update, delete users</li>\n" +
                    "        </ul>\n" +
                    "    </div>\n" +
                    "    \n" +
                    "    <div class='summary'>\n" +
                    "        <h2>System Information</h2>\n" +
                    "        <table border='1' cellpadding='5'>\n" +
                    "            <tr><td><strong>OS</strong></td><td>" + System.getProperty("os.name") + "</td></tr>\n"
                    +
                    "            <tr><td><strong>Java Version</strong></td><td>" + System.getProperty("java.version")
                    + "</td></tr>\n" +
                    "            <tr><td><strong>Browser</strong></td><td>" + ConfigReader.getBrowser() + "</td></tr>\n"
                    +
                    "            <tr><td><strong>Application URL</strong></td><td>" + ConfigReader.getAppUrl()
                    + "</td></tr>\n" +
                    "            <tr><td><strong>Execution Time</strong></td><td>" + timestamp + "</td></tr>\n" +
                    "        </table>\n" +
                    "    </div>\n" +
                    "    \n" +
                    "    <div class='summary'>\n" +
                    "        <h2>Report Files</h2>\n" +
                    "        <ul>\n" +
                    "            <li><a href='Automation_Report.html'>Detailed HTML Report</a></li>\n" +
                    "            <li><a href='Test_Report.pdf'>PDF Report</a></li>\n" +
                    "            <li>Screenshots available in 'screenshots' folder</li>\n" +
                    "        </ul>\n" +
                    "    </div>\n" +
                    "</body>\n" +
                    "</html>";

            fos.write(htmlContent.getBytes());
            fos.close();
            System.out.println("HTML summary generated: " + summaryPath);
        } catch (Exception e) {
            System.err.println("Failed to generate HTML summary: " + e.getMessage());
        }
    }
}