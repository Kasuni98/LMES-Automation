# ⚡ Quick Start Checklist

**Goal:** Get your Selenium tests running in 30 minutes!

## ✅ Phase 1: Installation (10 minutes)

### 1.1 Install Java JDK ☐
- [ ] Download from: https://www.oracle.com/java/technologies/javase-downloads.html
- [ ] Install JDK 11 or higher
- [ ] Verify: Open Command Prompt/Terminal and type: `java -version`
- [ ] ✅ Success if you see Java version number

### 1.2 Install Maven ☐
- [ ] Download from: https://maven.apache.org/download.cgi
- [ ] Extract to: `C:\Program Files\Maven` (Windows) or `/opt/maven` (Mac/Linux)
- [ ] Add to PATH environment variable
- [ ] Verify: Open NEW Command Prompt/Terminal and type: `mvn -version`
- [ ] ✅ Success if you see Maven version number

### 1.3 Install IntelliJ IDEA ☐
- [ ] Download from: https://www.jetbrains.com/idea/download/
- [ ] Install Community Edition (Free)
- [ ] Launch IntelliJ IDEA
- [ ] ✅ Success if IntelliJ opens

---

## ✅ Phase 2: Project Setup (5 minutes)

### 2.1 Create Project Folder ☐
- [ ] Create folder: `selenium-login-automation`
- [ ] Copy ALL provided files to this folder
- [ ] ✅ Success if folder structure matches README

### 2.2 Open in IntelliJ ☐
- [ ] IntelliJ → File → Open
- [ ] Select `selenium-login-automation` folder
- [ ] Click OK
- [ ] Wait for "Import Maven Project" popup
- [ ] Click "Import"
- [ ] ✅ Success if no import errors

### 2.3 Download Dependencies ☐
- [ ] Wait for Maven to download dependencies (progress bar at bottom)
- [ ] Or manually: Right-click `pom.xml` → Maven → Reload Project
- [ ] Wait 5-10 minutes for all downloads
- [ ] ✅ Success if Maven tab shows all dependencies

---

## ✅ Phase 3: Configuration (10 minutes)

### 3.1 Update config.properties ☐
**File:** `src/main/resources/config.properties`

- [ ] Open the file
- [ ] Find: `app.url=YOUR_APPLICATION_URL_HERE`
- [ ] Replace with your actual URL: `app.url=https://your-app.com/login`
- [ ] Save file
- [ ] ✅ Success if URL is updated

### 3.2 Find Email Field Locator ☐
- [ ] Open your application in Chrome
- [ ] Press F12 (DevTools)
- [ ] Click Element Selector (arrow icon)
- [ ] Click on Email field
- [ ] Look for `id="..."` in highlighted HTML
- [ ] Copy the ID value (e.g., "userEmail")
- [ ] ✅ Success if you have the ID

### 3.3 Update Email Field in LoginPage ☐
**File:** `src/main/java/pages/LoginPage.java`

- [ ] Find line: `private By emailField = By.id("email");`
- [ ] Replace "email" with your actual ID
- [ ] Example: `private By emailField = By.id("userEmail");`
- [ ] Save file
- [ ] ✅ Success if locator is updated

### 3.4 Find Password Field Locator ☐
- [ ] In Chrome DevTools, click on Password field
- [ ] Look for `id="..."` in highlighted HTML
- [ ] Copy the ID value
- [ ] ✅ Success if you have the ID

### 3.5 Update Password Field in LoginPage ☐
**File:** `src/main/java/pages/LoginPage.java`

- [ ] Find line: `private By passwordField = By.id("password");`
- [ ] Replace "password" with your actual ID
- [ ] Save file
- [ ] ✅ Success if locator is updated

### 3.6 Find Login Button Locator ☐
- [ ] In Chrome DevTools, click on Login button
- [ ] Look for `id="..."` or `class="..."` in highlighted HTML
- [ ] Copy the ID or class value
- [ ] ✅ Success if you have the locator

### 3.7 Update Login Button in LoginPage ☐
**File:** `src/main/java/pages/LoginPage.java`

- [ ] Find line: `private By loginButton = By.id("loginButton");`
- [ ] Replace with your actual locator
- [ ] Example: `private By loginButton = By.id("btnLogin");`
- [ ] Or: `private By loginButton = By.className("btn-login");`
- [ ] Save file
- [ ] ✅ Success if locator is updated

### 3.8 Repeat for OTP Elements ☐
- [ ] Find and update: `otpField`
- [ ] Find and update: `verifyOtpButton`
- [ ] Save file
- [ ] ✅ Success if all OTP locators updated

---

## ✅ Phase 4: Run First Test (5 minutes)

### 4.1 Run Simple Test ☐
- [ ] Open: `src/test/java/tests/LoginTest.java`
- [ ] Find method: `testLoginPageElements()`
- [ ] Right-click on method name
- [ ] Select: "Run 'testLoginPageElements()'"
- [ ] Watch Chrome browser open automatically
- [ ] ✅ Success if test passes (green checkmark)

### 4.2 Check Results ☐
- [ ] Look at bottom panel (Run tab)
- [ ] Should see: "Tests passed: 1"
- [ ] Should see green bar
- [ ] ✅ Success if test passed

### 4.3 If Test Failed ☐
**Common Issues:**

**Issue: Element Not Found**
- [ ] Verify locators in LoginPage.java are correct
- [ ] Use Chrome DevTools to double-check IDs
- [ ] Make sure application URL is correct

**Issue: Timeout**
- [ ] Increase timeout in config.properties: `app.timeout=20`
- [ ] Check internet connection
- [ ] Make sure application is accessible

**Issue: Browser Not Opening**
- [ ] Check internet connection (first time downloads driver)
- [ ] Try: `mvn clean install -U`
- [ ] Restart IntelliJ

---

## ✅ Phase 5: Run Full Test (Optional)

### 5.1 Run All Login Tests ☐
- [ ] Right-click on `LoginTest.java` file
- [ ] Select: "Run 'LoginTest'"
- [ ] Watch all tests execute
- [ ] ✅ Success if most tests pass

### 5.2 View Report ☐
- [ ] Navigate to: `test-output/ExtentReport.html`
- [ ] Right-click → Open in Browser → Chrome
- [ ] View beautiful report
- [ ] ✅ Success if report opens

---

## 📊 Progress Tracker

**Mark your progress:**

- [ ] Phase 1: Installation Complete
- [ ] Phase 2: Project Setup Complete
- [ ] Phase 3: Configuration Complete
- [ ] Phase 4: First Test Running Successfully
- [ ] Phase 5: Full Tests Running

---

## 🎯 Critical Success Factors

**MUST HAVE:**
1. ✅ Java installed and verified
2. ✅ Maven installed and verified
3. ✅ IntelliJ IDEA installed
4. ✅ Application URL in config.properties
5. ✅ Email field locator updated
6. ✅ Password field locator updated
7. ✅ Login button locator updated

**If ANY of above is missing, tests WILL FAIL!**

---

## 🆘 Emergency Help

### Test Fails with "Element Not Found"
→ Open VISUAL_LOCATOR_GUIDE.md
→ Follow step-by-step to find correct locators
→ Update LoginPage.java

### Maven Dependencies Won't Download
→ Delete folder: `C:\Users\YourName\.m2\repository`
→ Run: `mvn clean install -U`
→ Wait 10 minutes

### Browser Won't Open
→ Check internet connection
→ Manually download ChromeDriver: https://chromedriver.chromium.org/
→ Restart IntelliJ

### "Cannot Resolve Symbol" Errors
→ Right-click pom.xml
→ Maven → Reload Project
→ File → Invalidate Caches → Invalidate and Restart

---

## 🎓 Next Steps After Success

Once first test passes:

1. **Update remaining locators:**
   - Open LOCATOR_GUIDE.md
   - Find all remaining elements
   - Update all locators in LoginPage.java and DashboardPage.java

2. **Run all test classes:**
   - Right-click on testng.xml
   - Run all tests
   - View comprehensive report

3. **Customize tests:**
   - Add your own test methods
   - Modify test data
   - Add new assertions

4. **Learn more:**
   - Read BEGINNER_GUIDE.md thoroughly
   - Understand Page Object Model
   - Learn TestNG DataProvider

---

## ✅ Final Verification

Before declaring victory:

- [ ] At least ONE test passes successfully
- [ ] Chrome browser opens and closes automatically
- [ ] Can see test results in IntelliJ Run tab
- [ ] ExtentReport.html is generated
- [ ] Understand how to find locators
- [ ] Know how to update LoginPage.java

**If ALL checked → CONGRATULATIONS! 🎉**

You now have a working Selenium automation framework!

---

## 📞 Quick Reference

**Open DevTools:** F12
**Find Element:** Ctrl+Shift+C
**Test CSS:** `$("#id")` in Console
**Test XPath:** `$x("//xpath")` in Console
**Run Single Test:** Right-click method → Run
**Run All Tests:** Right-click testng.xml → Run
**View Report:** test-output/ExtentReport.html

---

**Time Target:**
- Installation: 10 min
- Setup: 5 min
- Configuration: 10 min
- First Test: 5 min
**Total: 30 minutes to success! ⚡**
