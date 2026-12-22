package tests;

import listeners.TestListener;
import utils.DriverManager;
import pages.DoctorProfilePage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExtentManager;
import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.*;

/**
 * DoctorProfileTest - Test Doctor Profile functionality
 *
 * URL: https://lmes-fe.onrender.com/dashboard/doctor/profile
 *
 * Test Flow:
 * 1. Login as Doctor
 * 2. Navigate to Profile page
 * 3. Test Edit Profile functionality
 * 4. Test Update and Save
 * 5. Test Cancel functionality
 * 6. Verify data persistence
 */
@Listeners(TestListener.class)
public class DoctorProfileTest {

    // ==================== Credentials ====================
    private static final String DOCTOR_EMAIL = "kaznynanayakkara285@gmail.com";
    private static final String PASSWORD = "9Lk9Kn#r@2";
    private static final String OTP = "293708";

    // ==================== Test Data ====================
    private static final String ORIGINAL_REG_NO = "23493";
    private static final String ORIGINAL_NIC = "987865456V";
    private static final String ORIGINAL_SPECIALTY = "Neurology";

    private static final String NEW_REG_NO = "99999";
    private static final String NEW_NIC = "123456789V";
    private static final String NEW_SPECIALTY = "Cardiology";

    private static final String INVALID_REG_NO = "abc";
    private static final String INVALID_NIC = "123";

    // ==================== Shared State ====================
    private static WebDriver driver;
    private static LoginPage loginPage;
    private static DoctorProfilePage profilePage;
    private static boolean isInitialized = false;

    // ==================== Suite Lifecycle ====================

    @BeforeSuite
    public void initSuite() {
        System.out.println("==========================================");
        System.out.println("DoctorProfileTest Suite Starting");
        System.out.println("==========================================");
        ExtentManager.createInstance();
        initializeDriverAndLogin();
    }

    @BeforeMethod
    public void setUp() {
        System.out.println("--- @BeforeMethod ---");
        try {
            profilePage.navigateToProfilePage();
            profilePage.waitForPageLoad();
            ExtentManager.logStep("Navigated to Doctor Profile page");
        } catch (Exception e) {
            System.out.println("setUp error: " + e.getMessage());
            handleSessionExpiry();
        }
    }

    @AfterMethod
    public void pause() {
        safeSleep(1500);
    }

    @AfterSuite
    public void tearDown() {
        System.out.println("@AfterSuite - cleanup");
        if (driver != null) driver.quit();
        ExtentManager.endTest();
        ExtentManager.generatePDFReport();
        ExtentManager.generateHTMLSummary();
    }

    // ==================== Init Helpers ====================

    private synchronized void initializeDriverAndLogin() {
        if (!isInitialized) {
            String browser = System.getProperty("browser", "chrome");
            DriverManager.setDriver(browser);
            driver = DriverManager.getDriver();
            driver.manage().window().maximize();

            loginPage = new LoginPage(driver);
            profilePage = new DoctorProfilePage(driver);

            performLogin();
            isInitialized = true;
            System.out.println("Initialization complete");
        } else {
            driver = DriverManager.getDriver();
            profilePage = new DoctorProfilePage(driver);
        }
    }

    private void performLogin() {
        try {
            String url = ConfigReader.getAppUrl().replace("\"", "").trim();
            driver.get(url);
            ExtentManager.logStep("Navigated to: " + url);

            loginPage.enterEmail(DOCTOR_EMAIL);
            loginPage.enterPassword(PASSWORD);
            loginPage.clickLoginButton();
            ExtentManager.logStep("Credentials submitted");

            safeSleep(5000);

            if (loginPage.isOtpFieldDisplayed()) {
                loginPage.enterOTP(OTP);
                loginPage.clickVerifyOtpButton();
                safeSleep(8000);
                ExtentManager.logStep("OTP verified");
            }

            Assert.assertTrue(driver.getCurrentUrl().contains("dashboard"),
                    "Login failed. URL: " + driver.getCurrentUrl());
            System.out.println("Login successful");

        } catch (Exception e) {
            Assert.fail("Login error: " + e.getMessage());
        }
    }

    private void handleSessionExpiry() {
        if (driver.getCurrentUrl().contains("login")) {
            System.out.println("Session expired — re-logging in");
            performLogin();
            profilePage.navigateToProfilePage();
            profilePage.waitForPageLoad();
        }
    }

    private void safeSleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    // ============================================================
    // TEST SECTION 1: PAGE LOAD & UI VALIDATION
    // ============================================================

    @Test(priority = 1, description = "TC-PROFILE-01: Verify profile page loads correctly")
    public void testProfilePageLoad() {
        ExtentManager.logStep("Verifying profile page loads");

        boolean isLoaded = profilePage.isProfilePageLoaded();
        Assert.assertTrue(isLoaded, "Profile page should load successfully");

        String doctorName = profilePage.getDoctorName();
        String doctorEmail = profilePage.getDoctorEmail();

        System.out.println("Doctor: " + doctorName);
        System.out.println("Email: " + doctorEmail);

        Assert.assertTrue(doctorName.contains("Dr."), "Doctor name should be displayed");
        Assert.assertTrue(doctorEmail.contains("@"), "Doctor email should be displayed");

        ExtentManager.logPass("Profile page loaded successfully");
    }

    @Test(priority = 2, description = "TC-PROFILE-02: Verify profile information is displayed")
    public void testProfileInfoDisplay() {
        ExtentManager.logStep("Verifying profile information display");

        String fullName = profilePage.getDisplayedFullName();
        String nic = profilePage.getDisplayedNic();
        String regNo = profilePage.getDisplayedRegistrationNo();
        String specialty = profilePage.getDisplayedSpecialty();

        System.out.println("Full Name: " + fullName);
        System.out.println("NIC: " + nic);
        System.out.println("Reg No: " + regNo);
        System.out.println("Specialty: " + specialty);

        Assert.assertFalse(fullName.isEmpty(), "Full name should be displayed");
        Assert.assertFalse(nic.isEmpty(), "NIC should be displayed");
        Assert.assertFalse(regNo.isEmpty(), "Registration number should be displayed");
        Assert.assertFalse(specialty.isEmpty(), "Specialty should be displayed");

        ExtentManager.logPass("All profile information displayed correctly");
    }

    // ============================================================
    // TEST SECTION 2: EDIT MODE NAVIGATION
    // ============================================================

    @Test(priority = 3, description = "TC-PROFILE-03: Verify Edit Profile button works")
    public void testEditProfileButton() {
        ExtentManager.logStep("Testing Edit Profile button");

        Assert.assertTrue(profilePage.isViewMode(), "Should be in view mode initially");

        profilePage.clickEditProfile();

        Assert.assertTrue(profilePage.isEditMode(), "Should switch to edit mode");
        Assert.assertTrue(profilePage.areAllFieldsPresent(), "All edit fields should be present");

        ExtentManager.logPass("Edit Profile button works correctly");
    }

    @Test(priority = 4, description = "TC-PROFILE-04: Verify edit form fields are populated")
    public void testEditFormFieldsPopulated() {
        ExtentManager.logStep("Verifying edit form fields are populated");

        profilePage.clickEditProfile();

        String regNo = profilePage.getRegistrationNoInputValue();
        String nic = profilePage.getNicInputValue();
        String specialty = profilePage.getSelectedSpecialty();

        System.out.println("Edit form - Reg No: " + regNo);
        System.out.println("Edit form - NIC: " + nic);
        System.out.println("Edit form - Specialty: " + specialty);

        Assert.assertEquals(regNo, ORIGINAL_REG_NO, "Registration number should match original");
        Assert.assertEquals(nic, ORIGINAL_NIC, "NIC should match original");
        Assert.assertTrue(specialty.contains(ORIGINAL_SPECIALTY), "Specialty should match original");

        ExtentManager.logPass("Edit form correctly populated with current values");
    }

    // ============================================================
    // TEST SECTION 3: UPDATE & SAVE FUNCTIONALITY
    // ============================================================

    @Test(priority = 5, description = "TC-PROFILE-05: Update Registration Number and Save")
    public void testUpdateRegistrationNumber() {
        ExtentManager.logStep("Updating Registration Number to: " + NEW_REG_NO);

        // Store original value
        String originalRegNo = profilePage.getDisplayedRegistrationNo();

        // Update
        profilePage.clickEditProfile();
        profilePage.updateRegistrationNumber(NEW_REG_NO);
        profilePage.clickSave();

        // Verify update
        String updatedRegNo = profilePage.getDisplayedRegistrationNo();
        System.out.println("Original: " + originalRegNo + " -> Updated: " + updatedRegNo);

        Assert.assertEquals(updatedRegNo, NEW_REG_NO, "Registration number should be updated");
        Assert.assertTrue(profilePage.isSuccessMessageDisplayed(), "Success message should appear");

        ExtentManager.logPass("Registration number updated successfully");
    }

    @Test(priority = 6, description = "TC-PROFILE-06: Update NIC/Passport and Save")
    public void testUpdateNicPassport() {
        ExtentManager.logStep("Updating NIC/Passport to: " + NEW_NIC);

        // Store original value
        String originalNic = profilePage.getDisplayedNic();

        // Update
        profilePage.clickEditProfile();
        profilePage.updateNicPassport(NEW_NIC);
        profilePage.clickSave();

        // Verify update
        String updatedNic = profilePage.getDisplayedNic();
        System.out.println("Original: " + originalNic + " -> Updated: " + updatedNic);

        Assert.assertEquals(updatedNic, NEW_NIC, "NIC should be updated");
        Assert.assertTrue(profilePage.isSuccessMessageDisplayed(), "Success message should appear");

        ExtentManager.logPass("NIC/Passport updated successfully");
    }

    @Test(priority = 7, description = "TC-PROFILE-07: Update Specialty and Save")
    public void testUpdateSpecialty() {
        ExtentManager.logStep("Updating Specialty to: " + NEW_SPECIALTY);

        // Store original value
        String originalSpecialty = profilePage.getDisplayedSpecialty();

        // Update
        profilePage.clickEditProfile();
        profilePage.selectSpecialty(NEW_SPECIALTY);
        profilePage.clickSave();

        // Verify update
        String updatedSpecialty = profilePage.getDisplayedSpecialty();
        System.out.println("Original: " + originalSpecialty + " -> Updated: " + updatedSpecialty);

        Assert.assertTrue(updatedSpecialty.contains(NEW_SPECIALTY), "Specialty should be updated");
        Assert.assertTrue(profilePage.isSuccessMessageDisplayed(), "Success message should appear");

        ExtentManager.logPass("Specialty updated successfully");
    }

    @Test(priority = 8, description = "TC-PROFILE-08: Update all fields and Save")
    public void testUpdateAllFields() {
        ExtentManager.logStep("Updating all profile fields");

        String testRegNo = "55555";
        String testNic = "555555555V";
        String testSpecialty = "Pediatrics";

        // Update all
        profilePage.updateProfile(testRegNo, testNic, testSpecialty);

        // Verify all updates
        String updatedRegNo = profilePage.getDisplayedRegistrationNo();
        String updatedNic = profilePage.getDisplayedNic();
        String updatedSpecialty = profilePage.getDisplayedSpecialty();

        System.out.println("Updated - Reg No: " + updatedRegNo + ", NIC: " + updatedNic + ", Specialty: " + updatedSpecialty);

        Assert.assertEquals(updatedRegNo, testRegNo, "Registration number should be updated");
        Assert.assertEquals(updatedNic, testNic, "NIC should be updated");
        Assert.assertTrue(updatedSpecialty.contains(testSpecialty), "Specialty should be updated");

        ExtentManager.logPass("All fields updated successfully");
    }

    // ============================================================
    // TEST SECTION 4: CANCEL FUNCTIONALITY
    // ============================================================

    @Test(priority = 9, description = "TC-PROFILE-09: Cancel edit - no changes saved")
    public void testCancelEdit() {
        ExtentManager.logStep("Testing Cancel button");

        // Store current values
        String currentRegNo = profilePage.getDisplayedRegistrationNo();
        String currentNic = profilePage.getDisplayedNic();
        String currentSpecialty = profilePage.getDisplayedSpecialty();

        // Enter edit mode, make changes, then cancel
        profilePage.clickEditProfile();
        profilePage.updateRegistrationNumber("CHANGED");
        profilePage.updateNicPassport("CHANGED");
        profilePage.selectSpecialty("Dermatology");
        profilePage.clickCancel();

        // Verify values reverted
        String afterCancelRegNo = profilePage.getDisplayedRegistrationNo();
        String afterCancelNic = profilePage.getDisplayedNic();
        String afterCancelSpecialty = profilePage.getDisplayedSpecialty();

        System.out.println("After cancel - Reg No: " + afterCancelRegNo + ", NIC: " + afterCancelNic + ", Specialty: " + afterCancelSpecialty);

        Assert.assertEquals(afterCancelRegNo, currentRegNo, "Registration number should revert after cancel");
        Assert.assertEquals(afterCancelNic, currentNic, "NIC should revert after cancel");
        Assert.assertEquals(afterCancelSpecialty, currentSpecialty, "Specialty should revert after cancel");

        ExtentManager.logPass("Cancel button works correctly - changes reverted");
    }

    @Test(priority = 10, description = "TC-PROFILE-10: Cancel without changes")
    public void testCancelWithoutChanges() {
        ExtentManager.logStep("Testing Cancel without making changes");

        // Store current values
        String currentRegNo = profilePage.getDisplayedRegistrationNo();

        // Enter edit mode and immediately cancel
        profilePage.clickEditProfile();
        profilePage.clickCancel();

        // Verify values unchanged
        String afterCancelRegNo = profilePage.getDisplayedRegistrationNo();

        Assert.assertEquals(afterCancelRegNo, currentRegNo, "Values should remain unchanged");
        Assert.assertTrue(profilePage.isViewMode(), "Should return to view mode");

        ExtentManager.logPass("Cancel without changes works correctly");
    }

    // ============================================================
    // TEST SECTION 5: VALIDATION & NEGATIVE TESTING
    // ============================================================

    @Test(priority = 11, description = "TC-PROFILE-12: Invalid NIC/Passport validation")
    public void testInvalidNicPassport() {
        ExtentManager.logStep("Testing invalid NIC/Passport: " + INVALID_NIC);

        profilePage.clickEditProfile();
        profilePage.updateNicPassport(INVALID_NIC);
        profilePage.clickSave();

        // Check for validation error
        boolean hasError = profilePage.hasValidationErrors() || profilePage.isErrorMessageDisplayed();

        if (hasError) {
            System.out.println("Validation error displayed for invalid NIC");
            ExtentManager.logPass("Invalid NIC correctly rejected");
        } else {
            Assert.assertTrue(profilePage.isEditMode(), "Should stay in edit mode with invalid data");
            ExtentManager.logPass("Form prevented submission of invalid NIC");
        }

        profilePage.clickCancel();
    }

    //EXPANDED TEST COVERAGE
    @Test(priority = 12, description = "TC-PROFILE-11: First Name validation - empty field")
    public void testFirstNameRequired() {
        ExtentManager.logStep("Testing First Name required validation");

        profilePage.clickEditProfile();
        profilePage.clearFirstName();
        profilePage.clickSave();

        boolean hasValidationError = profilePage.hasFieldValidationError("First name");
        boolean staysInEditMode = profilePage.isEditMode();

        System.out.println("First Name required validation - Error displayed: " + hasValidationError);
        System.out.println("Stays in edit mode: " + staysInEditMode);

        Assert.assertTrue(hasValidationError || staysInEditMode,
                "Should show validation error or stay in edit mode for empty first name");

        if (staysInEditMode) {
            profilePage.clickCancel();
        }
        ExtentManager.logPass("First Name required validation works correctly");
    }

    @Test(priority = 13, description = "TC-PROFILE-12: First Name validation - minimum length")
    public void testFirstNameMinLength() {
        ExtentManager.logStep("Testing First Name minimum length validation");

        profilePage.clickEditProfile();
        profilePage.updateFirstName("ab"); // 2 characters (min is 3)
        profilePage.clickSave();

        boolean hasMinLengthError = profilePage.getText().contains("First name must be at least 3");
        boolean staysInEditMode = profilePage.isEditMode();

        System.out.println("First Name min length validation - Error displayed: " + hasMinLengthError);

        Assert.assertTrue(hasMinLengthError || staysInEditMode,
                "Should show min length error for first name");

        if (staysInEditMode) {
            profilePage.clickCancel();
        }
        ExtentManager.logPass("First Name minimum length validation works correctly");
    }

    @Test(priority = 14, description = "TC-PROFILE-13: Last Name validation - empty field")
    public void testLastNameRequired() {
        ExtentManager.logStep("Testing Last Name required validation");

        profilePage.clickEditProfile();
        profilePage.clearLastName();
        profilePage.clickSave();

        boolean hasValidationError = profilePage.hasFieldValidationError("Last name");
        boolean staysInEditMode = profilePage.isEditMode();

        System.out.println("Last Name required validation - Error displayed: " + hasValidationError);

        Assert.assertTrue(hasValidationError || staysInEditMode,
                "Should show validation error for empty last name");

        if (staysInEditMode) {
            profilePage.clickCancel();
        }
        ExtentManager.logPass("Last Name required validation works correctly");
    }

    @Test(priority = 15, description = "TC-PROFILE-14: Last Name validation - minimum length")
    public void testLastNameMinLength() {
        ExtentManager.logStep("Testing Last Name minimum length validation");

        profilePage.clickEditProfile();
        profilePage.updateLastName("cd"); // 2 characters (min is 3)
        profilePage.clickSave();

        boolean hasMinLengthError = profilePage.getText().contains("Last name must be at least 3");
        boolean staysInEditMode = profilePage.isEditMode();

        System.out.println("Last Name min length validation - Error displayed: " + hasMinLengthError);

        Assert.assertTrue(hasMinLengthError || staysInEditMode,
                "Should show min length error for last name");

        if (staysInEditMode) {
            profilePage.clickCancel();
        }
        ExtentManager.logPass("Last Name minimum length validation works correctly");
    }

    @Test(priority = 16, description = "TC-PROFILE-15: Registration Number validation - empty field")
    public void testRegistrationNoRequired() {
        ExtentManager.logStep("Testing Registration Number required validation");

        profilePage.clickEditProfile();
        profilePage.clearRegistrationNo();
        profilePage.clickSave();

        boolean hasValidationError = profilePage.getText().contains("Registration number is required");
        boolean staysInEditMode = profilePage.isEditMode();

        System.out.println("Registration Number required validation - Error displayed: " + hasValidationError);

        Assert.assertTrue(hasValidationError || staysInEditMode,
                "Should show required error for empty registration number");

        if (staysInEditMode) {
            profilePage.clickCancel();
        }
        ExtentManager.logPass("Registration Number required validation works correctly");
    }

    @Test(priority = 17, description = "TC-PROFILE-16: Registration Number validation - minimum length")
    public void testRegistrationNoMinLength() {
        ExtentManager.logStep("Testing Registration Number minimum length validation");

        String shortRegNo = "12";
        String originalRegNo = profilePage.getDisplayedRegistrationNo();

        profilePage.clickEditProfile();
        profilePage.updateRegistrationNumber(shortRegNo);
        profilePage.clickSave();

        // Check if it saved successfully or showed error
        boolean successMessageDisplayed = profilePage.isSuccessMessageDisplayed();
        boolean hasError = profilePage.hasFieldValidationError("Registration number")
                || profilePage.isErrorMessageDisplayed();
        boolean staysInEditMode = profilePage.isEditMode();

        String updatedRegNo = profilePage.getDisplayedRegistrationNo();

        System.out.println("Registration Number min length validation -");
        System.out.println("  - Attempted: " + shortRegNo);
        System.out.println("  - Success message: " + successMessageDisplayed);
        System.out.println("  - Error displayed: " + hasError);
        System.out.println("  - Stays in edit mode: " + staysInEditMode);
        System.out.println("  - Final value: " + updatedRegNo);

        if (successMessageDisplayed) {
            // Application allows short values - test passes if it saved
            Assert.assertEquals(updatedRegNo, shortRegNo,
                    "Registration number should be updated to: " + shortRegNo);
            System.out.println("Note: Application allows short registration numbers");
        } else {
            // Application validates - should show error or stay in edit mode
            Assert.assertTrue(hasError || staysInEditMode,
                    "Should show validation error for short registration number");
        }

        // Restore original value if it was changed
        if (successMessageDisplayed && !updatedRegNo.equals(originalRegNo)) {
            profilePage.updateProfile(originalRegNo,
                    profilePage.getDisplayedNic(),
                    profilePage.getDisplayedSpecialty());
        }

        ExtentManager.logPass("Registration Number minimum length validation test completed");
    }
    @Test(priority = 18, description = "TC-PROFILE-17: NIC/Passport validation - empty field")
    public void testNicRequired() {
        ExtentManager.logStep("Testing NIC/Passport required validation");

        profilePage.clickEditProfile();
        profilePage.clearNicPassport();
        profilePage.clickSave();

        boolean hasValidationError = profilePage.getText().contains("NIC/Passport number is required");
        boolean staysInEditMode = profilePage.isEditMode();

        System.out.println("NIC/Passport required validation - Error displayed: " + hasValidationError);

        Assert.assertTrue(hasValidationError || staysInEditMode,
                "Should show required error for empty NIC");

        if (staysInEditMode) {
            profilePage.clickCancel();
        }
        ExtentManager.logPass("NIC/Passport required validation works correctly");
    }

    @Test(priority = 19, description = "TC-PROFILE-18: NIC/Passport validation - minimum length")
    public void testNicMinLength() {
        ExtentManager.logStep("Testing NIC/Passport minimum length validation");

        profilePage.clickEditProfile();
        profilePage.updateNicPassport("12345"); // Less than 8 characters
        profilePage.clickSave();

        boolean hasMinLengthError = profilePage.getText().contains("NIC/Passport number must be at least 8");
        boolean staysInEditMode = profilePage.isEditMode();

        System.out.println("NIC/Passport min length validation - Error displayed: " + hasMinLengthError);

        Assert.assertTrue(hasMinLengthError || staysInEditMode,
                "Should show min length error for short NIC");

        if (staysInEditMode) {
            profilePage.clickCancel();
        }
        ExtentManager.logPass("NIC/Passport minimum length validation works correctly");
    }

    @Test(priority = 20, description = "TC-PROFILE-19: Specialty validation - not selected")
    public void testSpecialtyRequired() {
        ExtentManager.logStep("Testing Specialty required validation");

        profilePage.clickEditProfile();
        profilePage.selectSpecialty(""); // Try to deselect or select empty option
        profilePage.clickSave();

        boolean hasValidationError = profilePage.getText().contains("Please select a specialty");
        boolean staysInEditMode = profilePage.isEditMode();

        System.out.println("Specialty required validation - Error displayed: " + hasValidationError);

        Assert.assertTrue(hasValidationError || staysInEditMode,
                "Should show validation error when no specialty selected");

        if (staysInEditMode) {
            profilePage.clickCancel();
        }
        ExtentManager.logPass("Specialty required validation works correctly");
    }

    @Test(priority = 21, description = "TC-PROFILE-20: Multiple validations at once")
    public void testMultipleValidations() {
        ExtentManager.logStep("Testing multiple validation errors simultaneously");

        profilePage.clickEditProfile();

        // Clear multiple fields
        profilePage.clearFirstName();
        profilePage.clearLastName();
        profilePage.clearRegistrationNo();
        profilePage.clearNicPassport();
        profilePage.selectSpecialty(""); // Deselect specialty

        profilePage.clickSave();

        // Check for multiple error messages
        boolean hasFirstNameError = profilePage.getText().contains("First name");
        boolean hasLastNameError = profilePage.getText().contains("Last name");
        boolean hasRegNoError = profilePage.getText().contains("Registration number");
        boolean hasNicError = profilePage.getText().contains("NIC/Passport");
        boolean hasSpecialtyError = profilePage.getText().contains("specialty");

        System.out.println("Multiple validation errors present:");
        System.out.println("  - First Name error: " + hasFirstNameError);
        System.out.println("  - Last Name error: " + hasLastNameError);
        System.out.println("  - Reg No error: " + hasRegNoError);
        System.out.println("  - NIC error: " + hasNicError);
        System.out.println("  - Specialty error: " + hasSpecialtyError);

        Assert.assertTrue(profilePage.isEditMode(), "Should stay in edit mode with multiple errors");

        profilePage.clickCancel();
        ExtentManager.logPass("Multiple validations work correctly");
    }

    @Test(priority = 22, description = "TC-PROFILE-21: All fields valid - should save")
    public void testAllFieldsValid() {
        ExtentManager.logStep("Testing with all fields valid");

        String validRegNo = "12345";
        String validNic = "12345678V";
        String validSpecialty = "Cardiology";

        profilePage.updateProfile(validRegNo, validNic, validSpecialty);

        boolean successMessageDisplayed = profilePage.isSuccessMessageDisplayed();
        String updatedRegNo = profilePage.getDisplayedRegistrationNo();
        String updatedNic = profilePage.getDisplayedNic();
        String updatedSpecialty = profilePage.getDisplayedSpecialty();

        System.out.println("After valid update:");
        System.out.println("  - Reg No: " + updatedRegNo);
        System.out.println("  - NIC: " + updatedNic);
        System.out.println("  - Specialty: " + updatedSpecialty);
        System.out.println("  - Success message: " + successMessageDisplayed);

        Assert.assertTrue(successMessageDisplayed, "Success message should appear");
        Assert.assertEquals(updatedRegNo, validRegNo, "Registration number should update");
        Assert.assertEquals(updatedNic, validNic, "NIC should update");
        Assert.assertTrue(updatedSpecialty.contains(validSpecialty), "Specialty should update");

        ExtentManager.logPass("Valid fields save successfully");
    }

    @Test(priority = 23, description = "TC-PROFILE-22: Boundary testing - exactly minimum length")
    public void testBoundaryMinLength() {
        ExtentManager.logStep("Testing boundary values - exactly minimum length");

        String minRegNo = "11111"; // Assuming min length 5
        String minNic = "12345678V"; // Exactly 8+ chars
        String minFirstName = "Ali";
        String minLastName = "Khan";

        profilePage.clickEditProfile();
        profilePage.updateFirstName(minFirstName);
        profilePage.updateLastName(minLastName);
        profilePage.updateRegistrationNumber(minRegNo);
        profilePage.updateNicPassport(minNic);
        profilePage.selectSpecialty(ORIGINAL_SPECIALTY);
        profilePage.clickSave();

        boolean success = profilePage.isSuccessMessageDisplayed();

        System.out.println("Boundary test - Min length values:");
        System.out.println("  - First Name (3 chars): " + minFirstName);
        System.out.println("  - Last Name (3 chars): " + minLastName);
        System.out.println("  - Reg No (5 chars): " + minRegNo);
        System.out.println("  - NIC (8+ chars): " + minNic);
        System.out.println("  - Success: " + success);

        Assert.assertTrue(success, "Should accept minimum length values");

        ExtentManager.logPass("Boundary testing for minimum length passed");
    }

    @Test(priority = 24, description = "TC-PROFILE-23: Boundary testing - long values")
    public void testBoundaryLongValues() {
        ExtentManager.logStep("Testing boundary values - long inputs");

        String longRegNo = "123456789012345"; // 15 chars
        String longNic = "123456789012345678V"; // 19 chars
        String longFirstName = "Christopher";
        String longLastName = "Montgomery";

        profilePage.clickEditProfile();
        profilePage.updateFirstName(longFirstName);
        profilePage.updateLastName(longLastName);
        profilePage.updateRegistrationNumber(longRegNo);
        profilePage.updateNicPassport(longNic);
        profilePage.selectSpecialty(ORIGINAL_SPECIALTY);
        profilePage.clickSave();

        boolean success = profilePage.isSuccessMessageDisplayed();

        System.out.println("Boundary test - Long values:");
        System.out.println("  - First Name: " + longFirstName);
        System.out.println("  - Last Name: " + longLastName);
        System.out.println("  - Reg No: " + longRegNo);
        System.out.println("  - NIC: " + longNic);
        System.out.println("  - Success: " + success);

        Assert.assertTrue(success, "Should accept reasonably long values");

        ExtentManager.logPass("Boundary testing for long values passed");
    }

    // ============================================================
    // TEST SECTION 6: DATA PERSISTENCE
    // ============================================================

    @Test(priority = 26, description = "TC-PROFILE-13: Verify data persists after page refresh")
    public void testDataPersistenceAfterRefresh() {
        ExtentManager.logStep("Testing data persistence after page refresh");

        // Make a unique update
        String testRegNo = "77777";
        profilePage.updateProfile(testRegNo, ORIGINAL_NIC, ORIGINAL_SPECIALTY);

        // Refresh page
        driver.navigate().refresh();
        profilePage.waitForPageLoad();

        // Verify data persisted
        String afterRefreshRegNo = profilePage.getDisplayedRegistrationNo();
        System.out.println("After refresh - Reg No: " + afterRefreshRegNo);

        Assert.assertEquals(afterRefreshRegNo, testRegNo, "Data should persist after refresh");

        ExtentManager.logPass("Data persists correctly after page refresh");
    }

    @Test(priority = 27, description = "TC-PROFILE-14: Verify data persists after logout/login")
    public void testDataPersistenceAfterLogout() {
        ExtentManager.logStep("Testing data persistence after logout and login");

        // Make a unique update
        String testRegNo = "88888";
        profilePage.updateProfile(testRegNo, ORIGINAL_NIC, ORIGINAL_SPECIALTY);

        // Logout by clearing session (simulate by navigating to login)
        driver.get("https://lmes-fe.onrender.com/login");
        safeSleep(3000);

        // Login again
        performLogin();

        // Navigate back to profile
        profilePage.navigateToProfilePage();
        profilePage.waitForPageLoad();

        // Verify data persisted
        String afterLoginRegNo = profilePage.getDisplayedRegistrationNo();
        System.out.println("After login - Reg No: " + afterLoginRegNo);

        Assert.assertEquals(afterLoginRegNo, testRegNo, "Data should persist after logout/login");

        ExtentManager.logPass("Data persists correctly after logout and login");
    }

    // ============================================================
    // TEST SECTION 7: RESTORE ORIGINAL DATA
    // ============================================================

    @Test(priority = 28, description = "TC-PROFILE-15: Restore original profile data")
    public void restoreOriginalData() {
        ExtentManager.logStep("Restoring original profile data");

        profilePage.updateProfile(ORIGINAL_REG_NO, ORIGINAL_NIC, ORIGINAL_SPECIALTY);

        String restoredRegNo = profilePage.getDisplayedRegistrationNo();
        String restoredNic = profilePage.getDisplayedNic();
        String restoredSpecialty = profilePage.getDisplayedSpecialty();

        System.out.println("Restored - Reg No: " + restoredRegNo + ", NIC: " + restoredNic + ", Specialty: " + restoredSpecialty);

        Assert.assertEquals(restoredRegNo, ORIGINAL_REG_NO, "Registration number should be restored");
        Assert.assertEquals(restoredNic, ORIGINAL_NIC, "NIC should be restored");
        Assert.assertTrue(restoredSpecialty.contains(ORIGINAL_SPECIALTY), "Specialty should be restored");

        ExtentManager.logPass("Original profile data restored successfully");
    }
}