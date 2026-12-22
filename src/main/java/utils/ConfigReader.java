package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {
    private static Properties properties;
    private static final String CONFIG_FILE_PATH = "src/main/resources/config.properties";

    static {
        try {
            FileInputStream fileInputStream = new FileInputStream(CONFIG_FILE_PATH);
            properties = new Properties();
            properties.load(fileInputStream);
            fileInputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load config.properties file");
        }
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    public static String getAppUrl() {
        return properties.getProperty("app.url");
    }

    public static String getBrowser() {
        return properties.getProperty("browser");
    }

    public static int getTimeout() {
        return Integer.parseInt(properties.getProperty("app.timeout"));
    }

    public static String getValidOtp() {
        return properties.getProperty("valid.otp");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(properties.getProperty("headless"));
    }

    public static String getReportPath() {
        return properties.getProperty("report.path");
    }

    public static String getScreenshotPath() {
        return properties.getProperty("screenshot.path");
    }

    public static String getExternalOrgEmail() {
        return properties.getProperty("ext_org.email");
    }

    public static String getExternalOrgPassword() {
        return properties.getProperty("ext_org.password");
    }

    public static String getExternalOrgOtp() {
        return properties.getProperty("ext_org.otp");
    }

    public static String getExtOrgExaminationUrl() {
        return properties.getProperty("ext_org.examination.url");
    }
}
