package utils;

import org.testng.annotations.DataProvider;

public class TestDataProvider {

    // Valid user credentials
    @DataProvider(name = "validUsers")
    public static Object[][] getValidUsers() {
        return new Object[][]{
                {"kasuninanayakkara1@gmail.com", "9Lk9Kn#r@2", "Admin Dashboard"},
                {"kasuninanayakkara777@gmail.com", "9Lk9Kn#r@2", "Help Desk Dashboard"},
                {"kaznynanayakkara285@gmail.com", "9Lk9Kn#r@2", "Doctor Dashboard"},
                {"vidurangachathura@gmail.com", "9Lk9Kn#r@2", "Organization Dashboard"}
        };
    }

    // Individual user data for specific tests
    @DataProvider(name = "adminUser")
    public static Object[][] getAdminUser() {
        return new Object[][]{
                {"kasuninanayakkara1@gmail.com", "9Lk9Kn#r@2", "Admin Dashboard"}
        };
    }

    @DataProvider(name = "helpDeskUser")
    public static Object[][] getHelpDeskUser() {
        return new Object[][]{
                {"kasuninanayakkara777@gmail.com", "9Lk9Kn#r@2", "Help Desk Dashboard"}
        };
    }

    // Invalid credentials for negative testing
    @DataProvider(name = "invalidCredentials")
    public static Object[][] getInvalidCredentials() {
        return new Object[][]{
                {"invalid@email.com", "9Lk9Kn#r@2", "Invalid email"},
                {"kasuninanayakkara1@gmail.com", "wrongpassword", "Invalid password"},
                {"", "9Lk9Kn#r@2", "Empty email"},
                {"kasuninanayakkara1@gmail.com", "", "Empty password"},
                {"", "", "Empty email and password"},
                {"notanemail", "9Lk9Kn#r@2", "Invalid email format"},
                {"test@test", "9Lk9Kn#r@2", "Invalid email domain"}
        };
    }

    // Invalid OTP data
    @DataProvider(name = "invalidOTP")
    public static Object[][] getInvalidOTP() {
        return new Object[][]{
                {"123456", "Wrong OTP"},
                {"", "Empty OTP"},
                {"12345", "Incomplete OTP"},
                {"abcdef", "Non-numeric OTP"},
                {"000000", "Invalid OTP"}
        };
    }

    // SQL Injection attempts for security testing
    @DataProvider(name = "sqlInjectionAttempts")
    public static Object[][] getSqlInjectionAttempts() {
        return new Object[][]{
                {"admin' OR '1'='1", "password123"},
                {"admin'--", "password123"},
                {"admin' OR 1=1--", "password123"},
                {"' OR '1'='1' --", "' OR '1'='1' --"},
                {"1' OR '1' = '1", "1' OR '1' = '1"}
        };
    }

    // XSS attempts for security testing
    @DataProvider(name = "xssAttempts")
    public static Object[][] getXssAttempts() {
        return new Object[][]{
                {"<script>alert('XSS')</script>", "password123"},
                {"<img src=x onerror=alert('XSS')>", "password123"},
                {"javascript:alert('XSS')", "password123"}
        };
    }

    // Screen resolutions for responsive testing
    @DataProvider(name = "screenResolutions")
    public static Object[][] getScreenResolutions() {
        return new Object[][]{
                {1920, 1080, "Desktop"},
                {1366, 768, "Laptop"},
                {768, 1024, "Tablet"},
                {375, 667, "Mobile"}
        };
    }

    // User Management Roles
    @DataProvider(name = "userRoles")
    public static Object[][] getUserRoles() {
        return new Object[][]{
                {"Admin"},
                {"Doctor"},
                {"HelpDesk"},
                {"ExternalOrganization"}
        };
    }

    // User Management Negative Invites
    @DataProvider(name = "inviteNegativeData")
    public static Object[][] getInviteNegativeData() {
        return new Object[][]{
                {"", "Doe", "test@example.com", "Doctor", "First name is required"},
                {"John", "", "test@example.com", "Doctor", "Last name is required"},
                {"John", "Doe", "", "Doctor", "Email is required"},
                {"John", "Doe", "test@example.com", "Select user role", "Role is required"},
                {"John", "Doe", "kasuninanayakkara1@gmail.com", "Doctor", "Email already exists"}
        };
    }

    // Email Validation Scenarios
    @DataProvider(name = "emailValidationData")
    public static Object[][] getEmailValidationData() {
        return new Object[][]{
                {"no-at-sign.com"},
                {"missing-domain@"},
                {"multiple@@signs.com"},
                {"space in@email.com"},
                {"@example.com"}
        };
    }

    // Name Validation Scenarios
    @DataProvider(name = "nameValidationData")
    public static Object[][] getNameValidationData() {
        return new Object[][]{
                {"A".repeat(256), "Doe", "first name too long"},
                {"John123", "Doe", "numeric in name"}
        };
    }


    // ==================== Examinee Registration ====================

    // Positive Registration Test Data
    @DataProvider(name = "positiveExamineeData")
    public static Object[][] getPositiveExamineeData() {
        return new Object[][]{
                // firstName, middleName, lastName, dob, sex, address1, address2, nic, nationality, regNo, phone
                {"John", "Michael", "Silva", "1995-05-15", "Male",
                        "123 Galle Road", "Colombo 03", "200112345678V", "Sri Lankan",
                        "REG2026001", "0712345678"},

                {"Samanthi", "Kumari", "Perera", "1998-08-22", "Female",
                        "456 Kandy Road", "Peradeniya", "199876543210V", "Sri Lankan",
                        "REG2026002", "0778765432"},

                {"David", "James", "Smith", "1985-11-30", "Male",
                        "789 Lake View", "Colombo 05", "P123456789", "American",
                        "FGN2026001", "+94711234567"},

                {"Kamal", "", "Fernando", "1992-03-10", "Male",
                        "321 Temple Road", "Kandy", "199212345678V", "Sri Lankan",
                        "REG2026003", "0755555555"},

                {"Nimali", "Deshani", "Jayawardena", "1997-12-05", "Female",
                        "123 Main Street", "", "199712345678V", "Sri Lankan",
                        "REG2026004", "0788888888"}
        };
    }

    // Negative Registration Test Data
    @DataProvider(name = "negativeExamineeData")
    public static Object[][] getNegativeExamineeData() {
        return new Object[][]{
                // Scenario: Empty first name
                {"", "Test", "User", "1990-01-01", "Male",
                        "123 Test St", "City", "200112345678V", "Sri Lankan",
                        "TEST001", "0711111111", "First name required"},

                // Scenario: Invalid date format
                {"Test", "User", "InvalidDate", "01-01-1990", "Male",
                        "123 Test St", "City", "200112345679V", "Sri Lankan",
                        "TEST002", "0722222222", "Invalid date format"},

                // Scenario: NIC too short
                {"Test", "User", "ShortNIC", "1990-01-01", "Male",
                        "123 Test St", "City", "12345", "Sri Lankan",
                        "TEST003", "0733333333", "Invalid NIC"},

                // Scenario: Phone too short
                {"Test", "User", "ShortPhone", "1990-01-01", "Male",
                        "123 Test St", "City", "200112345680V", "Sri Lankan",
                        "TEST004", "123", "Invalid phone"}
        };
    }

    // Search Test Data
    @DataProvider(name = "searchTestData")
    public static Object[][] getSearchTestData() {
        return new Object[][]{
                {"200183380683", "Search by existing NIC"},
                {"RG-00011223", "Search by registration number"},
                {"Ranugi", "Search by first name"},
                {"NONEXISTENT123", "Search non-existent value"}
        };
    }

    // ==================== External Organization Test Data ====================

    @DataProvider(name = "externalOrgPositiveData")
    public static Object[][] getExternalOrgPositiveData() {
        return new Object[][]{
                // orgName, description, examination
                {"AB Medicals", "Seafarer Examination processing and reporting", "Seafarer Examination"},
                {"ABC Medical Services", "External partner organization handling medical examinations", "Seafarer Examination"},
                {"ICMM", "The global voice for merchant mariners", "Seafarer Examination"},
                {"Global Seafarer Medical Services", "External organization for seafarer medical services", "Seafarer Examination"}
        };
    }

    @DataProvider(name = "externalOrgNegativeData")
    public static Object[][] getExternalOrgNegativeData() {
        return new Object[][]{
                {"", "Valid description", "Seafarer Examination", "Organization name required"},
                {"Valid Name", "", "Seafarer Examination", "Description required"},
                {"", "", "Seafarer Examination", "Name and description required"},
                {"A", "Valid description", "Seafarer Examination", "Name too short"},
                {"Valid Name", "A", "Seafarer Examination", "Description too short"},
                {"<script>alert('xss')</script>", "XSS test", "Seafarer Examination", "XSS should be sanitized"},
                {"SQL Injection", "' OR '1'='1", "Seafarer Examination", "SQL injection should be handled"}
        };
    }

    @DataProvider(name = "externalOrgValidationData")
    public static Object[][] getExternalOrgValidationData() {
        return new Object[][]{
                {"", "Description", "Missing name"},
                {"Name", "", "Missing description"},
                {"Name", "Desc", "Missing examination"},
                {"", "", "Both name and description missing"}
        };
    }

    @DataProvider(name = "externalOrgSearchData")
    public static Object[][] getExternalOrgSearchData() {
        return new Object[][]{
                {"AB Medicals", "Search by exact name"},
                {"Medical", "Search by partial name"},
                {"seafarer", "Search by keyword"},
                {"NONEXISTENT123456", "Search non-existent"}
        };
    }

}
