package eu.europa.eudi.pages;

import com.google.common.collect.ImmutableMap;
import eu.europa.eudi.data.Literals;
import eu.europa.eudi.data.yml.FormYml;
import eu.europa.eudi.elements.android.IssuerElements;
import eu.europa.eudi.elements.android.WalletElements;
import eu.europa.eudi.utils.MobileActionsUtils;
import eu.europa.eudi.utils.TestSetup;
import eu.europa.eudi.utils.WaitsActionsUtils;
import eu.europa.eudi.utils.yaml.YmlLoader;
import eu.europa.eudi.utils.config.EnvDataConfig;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.ios.IOSDriver;
import org.junit.Assert;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

public class Issuer {
    public String issuerType;
    public String credential;
    public String issuanceMethod;
    TestSetup test;
    EnvDataConfig envDataConfig;

    public Issuer(TestSetup test) {
        this.test = test;
    }

    public void issuerService() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.runAppInBackground(Duration.ofSeconds(10));
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
            test.envDataConfig();
            String url = test.envDataConfig().getPythonUrl();
            String env = test.envDataConfig().getExecutionEnvironment();
            if ("browserstack".equalsIgnoreCase(env)) {
                Map<String, Object> deepLinkArgs = new HashMap<>();
                deepLinkArgs.put("url", url);
                deepLinkArgs.put("package", "com.android.chrome");

                driver.executeScript("mobile:deepLink", deepLinkArgs);

                System.out.println("CONTEXTS = " + driver.getContextHandles());
            } else {
                Map<String, Object> args = new HashMap<>();
                args.put("command", "am");
                args.put("args", new String[]{"start", "-a", "android.intent.action.VIEW", "-d", url});
                driver.executeScript("mobile:shell", args);
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
//            driver.runAppInBackground(Duration.ofSeconds(10));
            driver.activateApp("com.apple.mobilesafari");
            String url = test.envDataConfig().getPythonUrl();
            driver.get(url);
            Map<String, Object> args = new HashMap<>();
            args.put("bundleId", "com.apple.mobilesafari");
            driver.executeScript("mobile: launchApp", args);
        }
    }

    public void launchSafari() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            test.envDataConfig();
            String url = test.envDataConfig().getPythonUrl();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            try {
                try {
                    driver.terminateApp("eu.europa.ec.euidi");
                } catch (Exception e) {
                }

                driver.activateApp("com.apple.mobilesafari");

                wait.until(d -> d.getWindowHandles().size() > 0);

                driver.get(url);

                wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("body")));

                driver.context("NATIVE_APP");

                if (!driver.getContext().equals("NATIVE_APP")) {
                    throw new RuntimeException("Failed to switch to NATIVE_APP context. Current: " + driver.getContext());
                }

            } catch (Exception e) {
                throw new RuntimeException("Failed to launch Safari or navigate to URL: " + e.getMessage(), e);
            }
        }
    }

    public void requestCredentialsPageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.requestCredentialsPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Issuer.CREDENTIAL_PAGE.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.requestCredentialsPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Issuer.CREDENTIAL_PAGE_IOS.label, pageHeader);
        }
    }

    public void clickPersonalIdentificationData() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.checkPID)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickPID)).click();
        }
    }

    public void clickSubmitButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickSubmitButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickSubmitButton)).click();
        }
    }

    public void clickSubmitButtonIssuer() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(IssuerElements.clickSubmitButtonIssuer)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickSubmitButton)).click();
        }
    }

    public void qrCodeIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebDriverWait waitNativeAppTransition = new WebDriverWait(driver, Duration.ofSeconds(2000));
            waitNativeAppTransition.until(d -> driver.getContextHandles().contains("NATIVE_APP"));

            boolean found = false;

            try {
                driver.context("NATIVE_APP");

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

                WebElement nativeQr = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        eu.europa.eudi.elements.android.IssuerElements.qrCodeIsDisplayed
                ));

                Assert.assertTrue(nativeQr.getText().trim()
                        .contains(Literals.Issuer.QR_CODE.label));

                found = true;

                System.out.println("QR found in NATIVE");

            } catch (Exception e) {
                System.out.println("QR not found in NATIVE");
            }

            if (!found) {
                for (String context : driver.getContextHandles()) {
                    System.out.println("Context: " + context);
                    if (context.contains("WEBVIEW")) {
                        driver.context(context);
                        break;
                    }
                }

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));

                WebElement webQr = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//img | //canvas | //*[contains(@class,'qr')]")
                ));

                Assert.assertTrue(webQr.isDisplayed());

                System.out.println("QR found in WEBVIEW");

                driver.context("NATIVE_APP");
            }

        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.qrCodeIsDisplayed)).getText();
            Assert.assertEquals(Literals.Issuer.QR_CODE.label, pageHeader);
        }
    }

    public void qrCodeIsDisplayedKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            int maxAttempts = 5;
            int attempt = 0;
            boolean found = false;

            while (attempt < maxAttempts && !found) {
                attempt++;
                System.out.println("Attempt " + attempt + " to find QR. Refreshing...");

                // ADDED: Refresh functionality
                pullToRefresh(driver);

                // --- YOUR ORIGINAL CODE STARTS HERE ---
                new WebDriverWait(driver, Duration.ofSeconds(2000))
                        .until(d -> driver.getContextHandles().contains("NATIVE_APP"));

                try {
                    driver.context("NATIVE_APP");
                    WebElement nativeQr = new WebDriverWait(driver, Duration.ofSeconds(15))
                            .until(ExpectedConditions.visibilityOfElementLocated(
                                    eu.europa.eudi.elements.android.IssuerElements.qrCodeIsDisplayedKotlin
                            ));
                    Assert.assertTrue(nativeQr.isDisplayed());
                    found = true;
                    System.out.println("Kotlin QR found in NATIVE");
                } catch (Exception e) {
                    System.out.println("Kotlin QR not found in NATIVE");
                }

                if (!found) {
                    for (String context : driver.getContextHandles()) {
                        if (context.contains("WEBVIEW")) {
                            driver.context(context);
                            break;
                        }
                    }
                    try {
                        WebElement webQr = new WebDriverWait(driver, Duration.ofSeconds(25))
                                .until(ExpectedConditions.visibilityOfElementLocated(
                                        By.xpath("//img | //canvas | //*[contains(@class,'qr')]")
                                ));
                        Assert.assertTrue(webQr.isDisplayed());
                        System.out.println("Kotlin QR found in WEBVIEW");
                        found = true; // Added this so the loop knows to stop
                    } catch (Exception e) {
                        System.out.println("Kotlin QR not found in WEBVIEW");
                    }
                    driver.context("NATIVE_APP");
                }
                // --- YOUR ORIGINAL CODE ENDS HERE ---
            }

            if (!found) {
                throw new AssertionError("QR Code not found after " + maxAttempts + " refreshes.");
            }
        } else {
            WebElement el = test.mobileWebDriverFactory().getWait().until(
                    ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.qrCodeIsDisplayedKotlin)
            );
            Assert.assertTrue(el.isDisplayed());
        }
    }

    public void clickUseEudiw() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {

            String issuerUrl = test.envDataConfig().getPythonUrl().replaceAll("/+$", "");

            String deepLink = "haip-vci://credential_offer?credential_offer=%7B%22credential_issuer%22:%20%22" + issuerUrl + "%22%2C%20%22credential_configuration_ids%22:%20%5B%22eu.europa.ec.eudi.mdl_mdoc%22%5D%2C%20%22grants%22:%20%7B%22authorization_code%22:%20%7B%22issuer_state%22:%20%22ced958d4-c8c6-4763-9e7d-dd8c8b27b256%22%7D%7D%7D";

            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {

                AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

                driver.executeScript("mobile: deepLink", ImmutableMap.of(
                        "url", deepLink,
                        "package", test.envDataConfig().getAppiumAndroidAppPackage()
                ));

                System.out.println("Deep link executed on Android");

            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickEudiwButton)).click();
        }
    }

    public void authenticationPageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.authenticationPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Issuer.AUTHENTICATION_PAGE.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.authenticationPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Issuer.AUTHENTICATION_PAGE.label, pageHeader);
        }
    }

    public void clickCountrySelection() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickCountrySelection)).click();
        } else {
            WebElement button = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.clickCountrySelection));
            MobileActionsUtils.tapAction(button, false);
        }
    }

    public void clickFormEu() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

// Locators for YOUR specific elements
            By[] locators = {
                    AppiumBy.androidUIAutomator("resourceId(\"FC\")"),
                    AppiumBy.androidUIAutomator("className(\"android.widget.RadioButton\").resourceId(\"FC\")"),
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"FormEU\")"),
                    AppiumBy.androidUIAutomator("className(\"android.widget.TextView\").text(\"FormEU\")")
            };

            int maxAttempts = 5; // Max number of refreshes to try
            int attempt = 0;
            boolean elementClicked = false;

            while (attempt < maxAttempts && !elementClicked) {
                attempt++;
                System.out.println("Attempt " + attempt + " to find FormEU. Refreshing page...");

                // 1. Perform the refresh gesture
                pullToRefresh(driver);

                // 2. Pause to allow the app to process the refresh and reload data


                try {
                    // 3. Ensure we are in NATIVE_APP context
                    if (!"NATIVE_APP".equals(driver.getContext())) {
                        driver.context("NATIVE_APP");
                    }

                    // 4. Try all locators within a reasonable window for THIS attempt
                    // We use a shorter timeout (e.g., 15s) so we can refresh again if it's not there
                    WebElement element = new WebDriverWait(driver, Duration.ofSeconds(15))
                            .pollingEvery(Duration.ofMillis(500))
                            .ignoring(NoSuchElementException.class)
                            .ignoring(StaleElementReferenceException.class)
                            .until(d -> {
                                for (By locator : locators) {
                                    try {
                                        WebElement e = d.findElement(locator);
                                        if (e.isDisplayed() && e.isEnabled()) {
                                            System.out.println("SUCCESS: Found and ready to click using: " + locator);
                                            return e;
                                        }
                                    } catch (Exception ignored) {
                                        // Try the next locator in the list
                                    }
                                }
                                return null; // None of the locators found in this poll
                            });

                    if (element != null) {
                        element.click();
                        elementClicked = true;
                        System.out.println("Successfully clicked the element on attempt " + attempt);
                    }

                } catch (Exception e) {
                    System.out.println("Attempt " + attempt + " failed: " + e.getMessage());
                }
            }

// Final check: If the loop finished and we never clicked the element, throw the error
            if (!elementClicked) {
                throw new AssertionError("Click FormEu not found after " + maxAttempts + " refreshes and attempts.");
            }
            driver.context("NATIVE_APP");
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            boolean found = false;
            int maxAttempts = 5;
            int waitSeconds = 90;

            By locator = eu.europa.eudi.elements.ios.IssuerElements.clickFormEu;

            for (int attempt = 1; attempt <= maxAttempts && !found; attempt++) {
                try {
                    WebDriverWait waitNativeAppTransition = new WebDriverWait(driver, Duration.ofSeconds(3000));
                    waitNativeAppTransition.until(d -> driver.getContextHandles().contains("NATIVE_APP"));
                    driver.context("NATIVE_APP");
                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));

                    WebElement element = wait.until(
                            ExpectedConditions.refreshed(
                                    ExpectedConditions.visibilityOfElementLocated(locator)
                            )
                    );

                    wait.until(ExpectedConditions.elementToBeClickable(locator));
                    element.click();
                    System.out.println("Clicked FormEU in IOS on attempt " + attempt);
                    found = true;

                } catch (Exception e) {
                    System.out.println("FormEU not found in IOS on attempt " + attempt);
                }
            }

            if (!found) {
                throw new RuntimeException("FormEU element not found in IOS after retries.");
            }
        }
    }

    public void enterGivenName() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String givenName = getValueFromYml("testdata/PID/py_issuer_form.yml", "Given Name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.clickGivenName)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.clickGivenName);
            searchBar.clear();
            searchBar.sendKeys(givenName);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));        } else {
            String givenNameText = getValueFromYml("testdata/PID/py_issuer_form.yml", "Given Name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickGivenName)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement givenName = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.givenNameField);
            givenName.clear();
            givenName.sendKeys(givenNameText);
        }
    }

    public void enterFamilyName() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String familyName = getValueFromYml("testdata/PID/py_issuer_form.yml", "Family Name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.clickFamilyName)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.clickFamilyName);
            searchBar.clear();
            searchBar.sendKeys(familyName);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(IssuerElements.closeKeyboardForm)).click();
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String familyName = getValueFromYml("testdata/PID/py_issuer_form.yml", "Family Name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickFamilyName)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement givenFamily = (WebElement) driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.familyNameField);
            givenFamily.clear();
            givenFamily.sendKeys(familyName);
        }
    }

    private String getValueFromYml(String ymlPath, String fieldName) {
        // Load the YAML file based on the path passed to the method
        FormYml yml = YmlLoader.load(ymlPath, FormYml.class);

        if (!yml.fields.containsKey(fieldName)) {
            throw new RuntimeException("Field '" + fieldName + "' not found in YAML file: " + ymlPath);
        }

        return yml.fields.get(fieldName).value;
    }

    public void chooseBirthDate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            FormYml yml = YmlLoader.load("testdata/PID/py_issuer_form.yml", FormYml.class);
            String birthDate = yml.fields.get("Birth Date").value;
            driver.context("NATIVE_APP");

            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(IssuerElements.clickBirthDate))
                    .click();

            String[] p = birthDate.split("-");
            String year = p[0];
            int targetMonth = Integer.parseInt(p[1]);
            String day = String.valueOf(Integer.parseInt(p[2]));

// 1. Click the month/year toggle button (UPDATED LOCATOR)
            try {
                driver.findElement(By.id("com.android.chrome:id/month_navigation_fragment_toggle")).click();
            } catch (Exception e) {
                driver.findElement(By.xpath("//*[contains(@resource-id,'month_navigation_fragment_toggle')]")).click();
            }

            selectYearScrollUp(driver, year);

// 2. Next/Previous month buttons (UPDATED LOCATORS)
            By nextBtn = By.id("com.android.chrome:id/month_navigation_next");
            By prevBtn = By.id("com.android.chrome:id/month_navigation_previous");

            int currentMonth = LocalDate.now().getMonthValue();
            int diff = 3 - currentMonth;

            WebDriverWait calendarWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            for (int i = 0; i < Math.abs(diff); i++) {
                if (diff > 0) {
                    driver.findElement(nextBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(nextBtn));
                } else {
                    driver.findElement(prevBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(prevBtn));
                }
            }

// 3. Select the day (UPDATED LOCATOR: TextView instead of View)
            driver.findElement(By.xpath("//android.widget.TextView[@text='" + day + "']")).click();

// 4. Confirm selection (Optional: Click OK if needed)
            driver.findElement(By.id("com.android.chrome:id/confirm_button")).click();

        } else {
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();

            wait.until(ExpectedConditions.elementToBeClickable(
                    eu.europa.eudi.elements.ios.IssuerElements.clickBirthDate)).click();

            String day = "10";

            String dayXpath = String.format("//XCUIElementTypeStaticText[@name='%s']", day);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dayXpath))).click();

            By showYearPicker = AppiumBy.accessibilityId("DatePicker.Show");
            wait.until(ExpectedConditions.elementToBeClickable(showYearPicker)).click();

            List<WebElement> wheels = wait.until(driver ->
                    driver.findElements(By.className("XCUIElementTypePickerWheel"))
            );

            if (wheels.size() < 2) {
                throw new RuntimeException("Expected at least 2 picker wheels (month & year)");
            }

            WebElement monthWheel = wheels.get(0);
            WebElement yearWheel = wheels.get(1);

            String targetYear = "2020";
            String targetMonth = "March";


            monthWheel.sendKeys(targetMonth);
            yearWheel.sendKeys(targetYear);

            By doneBtn = AppiumBy.accessibilityId("Done");
            wait.until(ExpectedConditions.elementToBeClickable(doneBtn)).click();


        }
    }

    private void selectYearScrollUp(AndroidDriver driver, String year) {
        driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))" +
                        ".scrollBackward()" +
                        ".scrollIntoView(new UiSelector().text(\"" + year + "\"))"
        )).click();
    }

    public void enterDocumentNumber() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.enterDocumentNumber)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.enterDocumentNumber);
            searchBar.clear();
            searchBar.sendKeys("1234");
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.enterDocumentNumber)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement searchBar = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.documentNumberField);
            searchBar.clear();
            searchBar.sendKeys("1234");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.closeKeyboardBefore03)).click();
        }
    }

    public void chooseIssueDate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {

            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            FormYml yml = YmlLoader.load("testdata/PID/py_issuer_form.yml", FormYml.class);
            String birthDate = yml.fields.get("Birth Date").value;
            driver.context("NATIVE_APP");

            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(IssuerElements.clickIssueDate))
                    .click();

            String[] p = birthDate.split("-");
            String year = p[0];
            int targetMonth = Integer.parseInt(p[1]);
            String day = String.valueOf(Integer.parseInt(p[2]));

// 1. Click the month/year toggle button (UPDATED LOCATOR)
            try {
                driver.findElement(By.id("com.android.chrome:id/month_navigation_fragment_toggle")).click();
            } catch (Exception e) {
                driver.findElement(By.xpath("//*[contains(@resource-id,'month_navigation_fragment_toggle')]")).click();
            }

            selectYearScrollUp(driver, year);

// 2. Next/Previous month buttons (UPDATED LOCATORS)
            By nextBtn = By.id("com.android.chrome:id/month_navigation_next");
            By prevBtn = By.id("com.android.chrome:id/month_navigation_previous");

            int currentMonth = LocalDate.now().getMonthValue();
            int diff = 3 - currentMonth;

            WebDriverWait calendarWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            for (int i = 0; i < Math.abs(diff); i++) {
                if (diff > 0) {
                    driver.findElement(nextBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(nextBtn));
                } else {
                    driver.findElement(prevBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(prevBtn));
                }
            }

// 3. Select the day (UPDATED LOCATOR: TextView instead of View)
            driver.findElement(By.xpath("//android.widget.TextView[@text='" + day + "']")).click();

// 4. Confirm selection (Optional: Click OK if needed)
            driver.findElement(By.id("com.android.chrome:id/confirm_button")).click();

        } else {
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();

            FormYml yml = YmlLoader.load("testdata/mDL/py_issuer_authorization.yml", FormYml.class);
            wait.until(ExpectedConditions.elementToBeClickable(
                            eu.europa.eudi.elements.ios.IssuerElements.clickIssueDate))
                    .click();
            String day = "10";

            String dayXpath = String.format("//XCUIElementTypeStaticText[@name='%s']", day);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dayXpath))).click();

            By showYearPicker = AppiumBy.accessibilityId("DatePicker.Show");
            wait.until(ExpectedConditions.elementToBeClickable(showYearPicker)).click();

            List<WebElement> wheels = wait.until(driver ->
                    driver.findElements(By.className("XCUIElementTypePickerWheel"))
            );

            if (wheels.size() < 2) {
                throw new RuntimeException("Expected at least 2 picker wheels (month & year)");
            }

            WebElement monthWheel = wheels.get(0);
            WebElement yearWheel = wheels.get(1);

            String targetYear = "2020";
            String targetMonth = "March";

            monthWheel.sendKeys(targetMonth);
            yearWheel.sendKeys(targetYear);

            By doneBtn = AppiumBy.accessibilityId("Done");
            wait.until(ExpectedConditions.elementToBeClickable(doneBtn)).click();
        }
    }

    public void chooseExpiryDate() {

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            FormYml yml = YmlLoader.load("testdata/PID/py_issuer_form.yml", FormYml.class);
            String birthDate = yml.fields.get("Birth Date").value;
            driver.context("NATIVE_APP");

            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(IssuerElements.clickExpiryDate))
                    .click();

            String[] p = birthDate.split("-");
            String year = p[0];
            int targetMonth = Integer.parseInt(p[1]);
            String day = String.valueOf(Integer.parseInt(p[2]));

// 1. Click the month/year toggle button (UPDATED LOCATOR)
            try {
                driver.findElement(By.id("com.android.chrome:id/month_navigation_fragment_toggle")).click();
            } catch (Exception e) {
                driver.findElement(By.xpath("//*[contains(@resource-id,'month_navigation_fragment_toggle')]")).click();
            }

            selectYearScrollUp(driver, year);

// 2. Next/Previous month buttons (UPDATED LOCATORS)
            By nextBtn = By.id("com.android.chrome:id/month_navigation_next");
            By prevBtn = By.id("com.android.chrome:id/month_navigation_previous");

            int currentMonth = LocalDate.now().getMonthValue();
            int diff = 3 - currentMonth;

            WebDriverWait calendarWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            for (int i = 0; i < Math.abs(diff); i++) {
                if (diff > 0) {
                    driver.findElement(nextBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(nextBtn));
                } else {
                    driver.findElement(prevBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(prevBtn));
                }
            }

// 3. Select the day (UPDATED LOCATOR: TextView instead of View)
            driver.findElement(By.xpath("//android.widget.TextView[@text='" + day + "']")).click();

// 4. Confirm selection (Optional: Click OK if needed)
            driver.findElement(By.id("com.android.chrome:id/confirm_button")).click();
        } else {
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();
            wait.until(ExpectedConditions.elementToBeClickable(
                    eu.europa.eudi.elements.ios.IssuerElements.clickExpiryDate)).click();
            String day = "10";
            String dayXpath = String.format("//XCUIElementTypeStaticText[@name='%s']", day);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dayXpath))).click();

            By showYearPicker = AppiumBy.accessibilityId("DatePicker.Show");
            wait.until(ExpectedConditions.elementToBeClickable(showYearPicker)).click();

            List<WebElement> wheels = wait.until(driver ->
                    driver.findElements(By.className("XCUIElementTypePickerWheel"))
            );

            if (wheels.size() < 2) {
                throw new RuntimeException("Expected at least 2 picker wheels (month & year)");
            }

            WebElement monthWheel = wheels.get(0);
            WebElement yearWheel = wheels.get(1);

            String targetYear = "2020";
            String targetMonth = "March";


            monthWheel.sendKeys(targetMonth);
            yearWheel.sendKeys(targetYear);

            By doneBtn = AppiumBy.accessibilityId("Done");
            wait.until(ExpectedConditions.elementToBeClickable(doneBtn)).click();

        }
    }

    public void chooseEndingDate() {

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            FormYml yml = YmlLoader.load("testdata/PID/py_issuer_form.yml", FormYml.class);
            String birthDate = yml.fields.get("Birth Date").value;
            driver.context("NATIVE_APP");

            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(IssuerElements.clickExpiryDate))
                    .click();

            String[] p = birthDate.split("-");
            String year = p[0];
            int targetMonth = Integer.parseInt(p[1]);
            String day = String.valueOf(Integer.parseInt(p[2]));

// 1. Click the month/year toggle button (UPDATED LOCATOR)
            try {
                driver.findElement(By.id("com.android.chrome:id/month_navigation_fragment_toggle")).click();
            } catch (Exception e) {
                driver.findElement(By.xpath("//*[contains(@resource-id,'month_navigation_fragment_toggle')]")).click();
            }

            selectYearScrollUp(driver, year);

// 2. Next/Previous month buttons (UPDATED LOCATORS)
            By nextBtn = By.id("com.android.chrome:id/month_navigation_next");
            By prevBtn = By.id("com.android.chrome:id/month_navigation_previous");

            int currentMonth = LocalDate.now().getMonthValue();
            int diff = 3 - currentMonth;

            WebDriverWait calendarWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            for (int i = 0; i < Math.abs(diff); i++) {
                if (diff > 0) {
                    driver.findElement(nextBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(nextBtn));
                } else {
                    driver.findElement(prevBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(prevBtn));
                }
            }

// 3. Select the day (UPDATED LOCATOR: TextView instead of View)
            driver.findElement(By.xpath("//android.widget.TextView[@text='" + day + "']")).click();

// 4. Confirm selection (Optional: Click OK if needed)
            driver.findElement(By.id("com.android.chrome:id/confirm_button")).click();
        } else {
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();
            wait.until(ExpectedConditions.elementToBeClickable(
                    eu.europa.eudi.elements.ios.IssuerElements.clickExpiryDate)).click();
            String day = "10";
            String dayXpath = String.format("//XCUIElementTypeStaticText[@name='%s']", day);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dayXpath))).click();

            By showYearPicker = AppiumBy.accessibilityId("DatePicker.Show");
            wait.until(ExpectedConditions.elementToBeClickable(showYearPicker)).click();

            List<WebElement> wheels = wait.until(driver ->
                    driver.findElements(By.className("XCUIElementTypePickerWheel"))
            );

            if (wheels.size() < 2) {
                throw new RuntimeException("Expected at least 2 picker wheels (month & year)");
            }

            WebElement monthWheel = wheels.get(0);
            WebElement yearWheel = wheels.get(1);

            String targetYear = "2020";
            String targetMonth = "March";


            monthWheel.sendKeys(targetMonth);
            yearWheel.sendKeys(targetYear);

            By doneBtn = AppiumBy.accessibilityId("Done");
            wait.until(ExpectedConditions.elementToBeClickable(doneBtn)).click();

        }
    }

    public void chooseStartingDate() {

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            FormYml yml = YmlLoader.load("testdata/PID/py_issuer_form.yml", FormYml.class);
            String birthDate = yml.fields.get("Birth Date").value;
            driver.context("NATIVE_APP");

            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(IssuerElements.clickExpiryDate))
                    .click();

            String[] p = birthDate.split("-");
            String year = p[0];
            int targetMonth = Integer.parseInt(p[1]);
            String day = String.valueOf(Integer.parseInt(p[2]));

// 1. Click the month/year toggle button (UPDATED LOCATOR)
            try {
                driver.findElement(By.id("com.android.chrome:id/month_navigation_fragment_toggle")).click();
            } catch (Exception e) {
                driver.findElement(By.xpath("//*[contains(@resource-id,'month_navigation_fragment_toggle')]")).click();
            }

            selectYearScrollUp(driver, year);

// 2. Next/Previous month buttons (UPDATED LOCATORS)
            By nextBtn = By.id("com.android.chrome:id/month_navigation_next");
            By prevBtn = By.id("com.android.chrome:id/month_navigation_previous");

            int currentMonth = LocalDate.now().getMonthValue();
            int diff = 3 - currentMonth;

            WebDriverWait calendarWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            for (int i = 0; i < Math.abs(diff); i++) {
                if (diff > 0) {
                    driver.findElement(nextBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(nextBtn));
                } else {
                    driver.findElement(prevBtn).click();
                    calendarWait.until(ExpectedConditions.elementToBeClickable(prevBtn));
                }
            }

// 3. Select the day (UPDATED LOCATOR: TextView instead of View)
            driver.findElement(By.xpath("//android.widget.TextView[@text='" + day + "']")).click();

// 4. Confirm selection (Optional: Click OK if needed)
            driver.findElement(By.id("com.android.chrome:id/confirm_button")).click();
        } else {
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();
            wait.until(ExpectedConditions.elementToBeClickable(
                    eu.europa.eudi.elements.ios.IssuerElements.clickExpiryDate)).click();
            String day = "10";
            String dayXpath = String.format("//XCUIElementTypeStaticText[@name='%s']", day);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dayXpath))).click();

            By showYearPicker = AppiumBy.accessibilityId("DatePicker.Show");
            wait.until(ExpectedConditions.elementToBeClickable(showYearPicker)).click();

            List<WebElement> wheels = wait.until(driver ->
                    driver.findElements(By.className("XCUIElementTypePickerWheel"))
            );

            if (wheels.size() < 2) {
                throw new RuntimeException("Expected at least 2 picker wheels (month & year)");
            }

            WebElement monthWheel = wheels.get(0);
            WebElement yearWheel = wheels.get(1);

            String targetYear = "2020";
            String targetMonth = "March";


            monthWheel.sendKeys(targetMonth);
            yearWheel.sendKeys(targetYear);

            By doneBtn = AppiumBy.accessibilityId("Done");
            wait.until(ExpectedConditions.elementToBeClickable(doneBtn)).click();

        }
    }

    public void clickSubmit() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            if (!"NATIVE_APP".equals(driver.getContext())) {
                driver.context("NATIVE_APP");
            }

            By locator = eu.europa.eudi.elements.android.IssuerElements.clickSubmit;
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

            for (int i = 0; i < 5; i++) {
                try {
                    WebElement el = driver.findElement(locator);
                    if (el.isDisplayed() && el.isEnabled()) {
                        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
                        test.mobileWebDriverFactory().getWait()
                                .until(ExpectedConditions.elementToBeClickable(locator))
                                .click();
                        return;
                    }
                } catch (Exception ignored) {
                    // not present yet — scroll and retry
                }
                try {
                    MobileActionsUtils.slowScroll();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(locator))
                    .click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickSubmit)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        }
    }

    public void clickScreen() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickScreen)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickScreen)).click();
        }
    }

    public void scrollUntilFindDate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            for (int i = 0; i < 3; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(200)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(100), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(swipe));
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 3; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void scrollUntilFindSubmit() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

            By submitLocator = eu.europa.eudi.elements.android.IssuerElements.clickSubmit;

            for (int i = 0; i < 5; i++) {
                try {
                    WebElement submitElement = driver.findElement(submitLocator);
                    if (submitElement.isDisplayed()) {
                        break;
                    }
                } catch (Exception e) {
                    // not present yet — scroll and retry
                }
                MobileActionsUtils.slowScroll();
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            int i = 1;
            while (i < 5) {
                WebElement scrollView = driver.findElement(AppiumBy.className("XCUIElementTypeScrollView"));
                String elementId = ((RemoteWebElement) scrollView).getId();
                Map<String, Object> params = new HashMap<>();
                params.put("direction", "up");
                params.put("element", elementId);
                driver.executeScript("mobile: swipe", params);
                i++;
            }
        }
    }

    public void scrollUntilFindConfirm() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

            for (int i = 0; i < 2; i++) {
                try {
                    WebElement pidElement = driver.findElement(WalletElements.clickConfirm);
                    if (pidElement.isDisplayed()) break;
                } catch (Exception e) {
                    MobileActionsUtils.slowScroll();
                }
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            int i = 1;
            while (i < 5) {
                WebElement scrollView = driver.findElement(AppiumBy.className("XCUIElementTypeScrollView"));
                String elementId = ((RemoteWebElement) scrollView).getId();
                Map<String, Object> params = new HashMap<>();
                params.put("direction", "up");
                params.put("element", elementId);
                driver.executeScript("mobile: swipe", params);
                i++;
            }
        }
    }


    public void scrollUntilAuthorize() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            for (int i = 0; i < 7; i++) {
                try {
                    WebElement pidElement = driver.findElement(IssuerElements.authorize);
                    if (pidElement.isDisplayed()) break;
                } catch (Exception e) {
                    MobileActionsUtils.slowScroll();
                }
            }
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));

        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            int i = 1;
            while (i < 10) {
                WebElement scrollView = driver.findElement(AppiumBy.className("XCUIElementTypeScrollView"));
                String elementId = ((RemoteWebElement) scrollView).getId();
                Map<String, Object> params = new HashMap<>();
                params.put("direction", "up");
                params.put("element", elementId);
                driver.executeScript("mobile: swipe", params);
                i++;
            }
        }
    }

    public void clickAuthorize() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            // Switch to WEBVIEW
            for (String context : driver.getContextHandles()) {
                if (context.contains("WEBVIEW")) {
                    driver.context(context);
                    break;
                }
            }

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(100));

            wait.until(d ->
                    ((JavascriptExecutor) d)
                            .executeScript("return document.readyState")
                            .equals("complete"));

// Switch back if you need to click a native element
            driver.context("NATIVE_APP");


            By authorizeButton = By.xpath("//android.widget.Button[@text='Authorize']");

// Wait until visible
            wait.until(ExpectedConditions.visibilityOfElementLocated(authorizeButton));

// Wait until clickable
            wait.until(ExpectedConditions.elementToBeClickable(authorizeButton));

// Click
            driver.findElement(authorizeButton).click();
            Thread.sleep(5000); // 3-second delay

        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.context("NATIVE_APP");
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(350));
            By theButtonToClick = By.xpath("//XCUIElementTypeButton[@name=\"Authorize\"]");
            wait.until(ExpectedConditions.elementToBeClickable(theButtonToClick)).click();
            driver.context("NATIVE_APP");
        }
    }

    public void formIsDisplayed() {

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {

            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            By[] locators = {
                    AppiumBy.androidUIAutomator("resourceId(\"content\")"),
                    AppiumBy.androidUIAutomator("new UiSelector().text(\"Mandatory Information\")")
            };


            int maxAttempts = 5;
            int attempt = 0;
            WebElement element = null;

            while (attempt < maxAttempts) {

                attempt++;
                System.out.println("Attempt " + attempt + " to find element.");

                try {
                    // Ensure we are in NATIVE_APP
                    if (!"NATIVE_APP".equals(driver.getContext())) {
                        driver.context("NATIVE_APP");
                    }

                    // Pull to refresh BEFORE checking
                    System.out.println("Refreshing page before checking...");
                    pullToRefresh(driver);

                    element = new WebDriverWait(driver, Duration.ofSeconds(15))
                            .pollingEvery(Duration.ofMillis(500))
                            .ignoring(NoSuchElementException.class)
                            .ignoring(StaleElementReferenceException.class)
                            .until(d -> {

                                for (By locator : locators) {
                                    try {
                                        WebElement e = d.findElement(locator);

                                        if (e.isDisplayed()) {
                                            System.out.println(
                                                    "SUCCESS: Found using " + locator
                                            );
                                            return e;
                                        }

                                    } catch (Exception ignored) {
                                    }
                                }

                                return null;
                            });

                    if (element != null) {
                        break;
                    }

                } catch (Exception e) {

                    System.out.println(
                            "Element not found on attempt " + attempt
                    );

                    // Do not refresh here.
                    // The next iteration will refresh BEFORE checking again.
                }
            }

            if (element != null) {
                element.click();
            } else {
                throw new AssertionError(
                        "Element was not displayed even after "
                                + maxAttempts + " attempts."
                );
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            By locator = eu.europa.eudi.elements.ios.IssuerElements.formIsDisplayed;
            boolean found = false;
            int maxAttempts = 8;
            int waitSeconds = 90;

            for (int attempt = 1; attempt <= maxAttempts && !found; attempt++) {
                try {
                    WebDriverWait waitNativeAppTransition = new WebDriverWait(driver, Duration.ofSeconds(3000));
                    waitNativeAppTransition.until(d -> driver.getContextHandles().contains("NATIVE_APP"));
                    driver.context("NATIVE_APP");
                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));

                    WebElement element = wait.until(
                            ExpectedConditions.refreshed(
                                    ExpectedConditions.visibilityOfElementLocated(locator)
                            )
                    );

                    String text = element.getText().trim();

                    if (text.contains(Literals.Issuer.FORM_IOS.label)) {
                        System.out.println("Element visible on attempt " + attempt);
                        found = true;
                    } else {
                        throw new RuntimeException("Text mismatch: " + text);
                    }

                } catch (Exception e) {
                    System.out.println("Attempt " + attempt + " failed - retrying...");

                    if (attempt == maxAttempts) {
                        throw new RuntimeException("Form iOS element not found after retries", e);
                    }
                }
            }

            Assert.assertTrue("Form not displayed correctly", found);
        }
    }

    public void pullToRefresh(AndroidDriver driver) {

        Dimension size = driver.manage().window().getSize();

        int centerX = size.width / 2;

        int startY = (int) (size.height * 0.25);
        int endY = (int) (size.height * 0.70);

        PointerInput finger = new PointerInput(
                PointerInput.Kind.TOUCH,
                "finger"
        );

        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(
                finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        centerX,
                        startY
                )
        );

        swipe.addAction(
                finger.createPointerDown(
                        PointerInput.MouseButton.LEFT.asArg()
                )
        );

        swipe.addAction(
                finger.createPointerMove(
                        Duration.ofMillis(800),
                        PointerInput.Origin.viewport(),
                        centerX,
                        endY
                )
        );

        swipe.addAction(
                finger.createPointerUp(
                        PointerInput.MouseButton.LEFT.asArg()
                )
        );

        driver.perform(Collections.singletonList(swipe));

        System.out.println("Pull-to-refresh executed.");

        try {
            List<WebElement> continueButtons = driver.findElements(
                    AppiumBy.id("com.android.chrome:id/positive_button")
            );

            if (!continueButtons.isEmpty()
                    && continueButtons.get(0).isDisplayed()) {

                continueButtons.get(0).click();
                System.out.println("Continue button is visible. Clicked Continue.");

            } else {
                System.out.println(
                        "Continue button is not visible. Nothing to do."
                );
            }

        } catch (WebDriverException e) {
            System.out.println(
                    "Could not check Chrome Continue button: " + e.getMessage()
            );
        }
    }

    private boolean refreshViaChromeJs(AndroidDriver driver) {
        String originalContext = driver.getContext();
        try {
            if (!driver.getContextHandles().contains("WEBVIEW_chrome")) {
                return false;
            }

            driver.context("WEBVIEW_chrome");

            Object href = ((JavascriptExecutor) driver).executeScript("return location.href");
            String url = href == null ? "" : href.toString();

            if (url.isEmpty() || url.startsWith("chrome-native://")) {
                return false;
            }

            ((JavascriptExecutor) driver).executeScript("location.reload();");
            return true;

        } catch (Exception e) {
            System.out.println("JS reload attempt failed, falling back to native swipe: " + e.getMessage());
            return false;
        } finally {
            try {
                driver.context(originalContext);
            } catch (Exception ignored) {
            }
        }
    }

    private void performNativeSwipeRefresh(AndroidDriver driver) {
        Dimension size = driver.manage().window().getSize();

        int centerX = size.width / 2;

        int startY = (int) (size.height * 0.25);
        int endY = (int) (size.height * 0.70);

        PointerInput finger = new PointerInput(
                PointerInput.Kind.TOUCH,
                "finger"
        );

        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(
                finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        centerX,
                        startY
                )
        );

        swipe.addAction(
                finger.createPointerDown(
                        PointerInput.MouseButton.LEFT.asArg()
                )
        );

        swipe.addAction(
                finger.createPointerMove(
                        Duration.ofMillis(800),
                        PointerInput.Origin.viewport(),
                        centerX,
                        endY
                )
        );

        swipe.addAction(
                finger.createPointerUp(
                        PointerInput.MouseButton.LEFT.asArg()
                )
        );

        driver.perform(Collections.singletonList(swipe));
    }

    public void issuePID(String credential) throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
        }
        if ("credential offer".equalsIgnoreCase(issuanceMethod)) {
        selectCountryOfOrigin();
        clickFormEu();
        scrollUntilFindSubmit();
        clickSubmit();
        }
        formIsDisplayed();
        chooseBirthDate();
        enterFamilyName();
        enterGivenName();
        scrollUntilCountryCodePid();
        enterCountryCode();
        scrollUntilCountry();
        enterCountry();
        scrollUntilFindConfirm();
        clickConfirm();
        authorizeIsDisplayed();
        if ("PID (SD-JWT)".equalsIgnoreCase(credential)) {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization_sd_jwt_android.yml");
            } else {
                verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization_sd_jwt.yml");
            }
        } else {
            verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization.yml");
        }
        scrollUntilAuthorize();
        clickAuthorize();
    }

    public void issueEHIC() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
        }
        scrollUntilCountryCode();
        enterCountryCode();
        scrollUntilInstitutionId();
        enterInstitutionId();
        chooseBirthDate();
        enterFamilyName();
        enterGivenName();
        scrollUntilInstitutionId();
        enterDocumentId();
        chooseEndingDate();
        enterSocialSecurityPin();
        chooseStartingDate();
        chooseBirthDate();
        enterFamilyName();
        enterGivenName();
        scrollUntilFindConfirm();
        clickConfirm();
        authorizeIsDisplayed();
        if ("PID (SD-JWT)".equalsIgnoreCase(credential)) {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization_sd_jwt_android.yml");
            } else {
                verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization_sd_jwt.yml");
            }
        } else {
            verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization.yml");
        }
        scrollUntilAuthorize();
        clickAuthorize();
    }

    public void issuePIDFromCross(String credential) throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
        }
        selectCountryOfOrigin();
        clickFormEu();
        scrollUntilFindSubmit();
        clickSubmit();
        formIsDisplayed();
        chooseBirthDate();
        enterFamilyName();
        enterGivenName();
        scrollUntilCountryCodePid();
        enterCountryCode();
        scrollUntilCountry();
        enterCountry();
        scrollUntilFindConfirm();
        clickConfirm();
        authorizeIsDisplayed();
        if ("PID (SD-JWT)".equalsIgnoreCase(credential)) {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization_sd_jwt_android.yml");
            } else {
                verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization_sd_jwt.yml");
            }
        } else {
            verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_issuer_authorization.yml");
        }
        scrollUntilAuthorize();
        clickAuthorize();
    }

    public void issueLoyalty() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
        }
        formIsDisplayed();
        enterClientIdLoyalty();
        enterCompanyLoyalty();
        enterFamilyNameLoyalty();
        enterGivenNameLoyalty();
        scrollUntilFindSubmit();
        clickConfirm();
        authorizeIsDisplayed();
        test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/Loyalty/py_issuer_authorization.yml");
        scrollUntilAuthorize();
        clickAuthorize();
    }

    public void enterClientIdLoyalty() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String clientId = getValueFromYml("testdata/Loyalty/py_issuer_form.yml", "Client Id");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.clientIdLoyalty)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement field = driver.findElement(eu.europa.eudi.elements.android.IssuerElements.clientIdLoyalty);
            field.clear();
            field.sendKeys(clientId);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String clientId = getValueFromYml("testdata/Loyalty/py_issuer_form.yml", "Client Id");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clientIdLoyalty)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement field = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.clientIdLoyalty);
            field.clear();
            field.sendKeys(clientId);
        }
    }

    public void enterCompanyLoyalty() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String company = getValueFromYml("testdata/Loyalty/py_issuer_form.yml", "Company");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.companyLoyalty)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement field = driver.findElement(eu.europa.eudi.elements.android.IssuerElements.companyLoyalty);
            field.clear();
            field.sendKeys(company);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String company = getValueFromYml("testdata/Loyalty/py_issuer_form.yml", "Company");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.companyLoyalty)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement field = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.companyLoyalty);
            field.clear();
            field.sendKeys(company);
        }
    }

    public void enterFamilyNameLoyalty() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String familyNameLoyalty = getValueFromYml("testdata/Loyalty/py_issuer_form.yml", "Family Name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.familyNameLoyalty)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement field = driver.findElement(eu.europa.eudi.elements.android.IssuerElements.familyNameLoyalty);
            field.clear();
            field.sendKeys(familyNameLoyalty);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String familyNameLoyalty = getValueFromYml("testdata/Loyalty/py_issuer_form.yml", "Family Name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.familyNameLoyalty)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement field = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.familyNameLoyalty);
            field.clear();
            field.sendKeys(familyNameLoyalty);
        }
    }

    public void enterGivenNameLoyalty() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String givenNameLoyalty = getValueFromYml("testdata/Loyalty/py_issuer_form.yml", "Given Name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.givenNameLoyalty)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement field = driver.findElement(eu.europa.eudi.elements.android.IssuerElements.givenNameLoyalty);
            field.clear();
            field.sendKeys(givenNameLoyalty);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String givenNameLoyalty = getValueFromYml("testdata/Loyalty/py_issuer_form.yml", "Given Name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.givenNameLoyalty)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement field = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.givenNameLoyalty);
            field.clear();
            field.sendKeys(givenNameLoyalty);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.familyNameLoyalty)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.companyLoyalty)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clientIdLoyalty)).click();

            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickMandatoryInformation)).click();
        }
    }

    public void selectCountryOfOrigin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            WebElement header = null;
            String headerText = null;

            try {
                // First attempt
                header = WaitsActionsUtils.waitForExactText(
                        eu.europa.eudi.elements.android.IssuerElements.selectCountryOfOriginIsDisplayed,
                        Literals.Issuer.SELECT_COUNTRY_IS_DISPLAYED.label,
                        driver,
                        30
                );

                headerText = driver.findElement(
                        eu.europa.eudi.elements.android.IssuerElements.selectCountryOfOriginIsDisplayed
                ).getText().trim();

            } catch (Exception e) {
                // If not found, refresh and check again
                pullToRefresh(driver);

                header = WaitsActionsUtils.waitForExactText(
                        eu.europa.eudi.elements.android.IssuerElements.selectCountryOfOriginIsDisplayed,
                        Literals.Issuer.SELECT_COUNTRY_IS_DISPLAYED.label,
                        driver,
                        30
                );

                headerText = driver.findElement(
                        eu.europa.eudi.elements.android.IssuerElements.selectCountryOfOriginIsDisplayed
                ).getText().trim();
            }

            Assert.assertEquals(
                    Literals.Issuer.SELECT_COUNTRY_IS_DISPLAYED.label,
                    headerText
            );

            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement header = WaitsActionsUtils.waitForExactText(
                    eu.europa.eudi.elements.ios.IssuerElements.selectCountryOfOriginIsDisplayed,
                    Literals.Issuer.SELECT_COUNTRY_IS_DISPLAYED.label,
                    driver,
                    30
            );
            String headerText = driver.findElement(
                    eu.europa.eudi.elements.ios.IssuerElements.selectCountryOfOriginIsDisplayed
            ).getText().trim();
            Assert.assertEquals(Literals.Issuer.SELECT_COUNTRY_IS_DISPLAYED.label, headerText);
        }
    }

    public void verifyMandatoryInfoLabelsPresentInAuthorizePage(String yamlPath) {
        FormYml yml = YmlLoader.load(yamlPath, FormYml.class);

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            List<String> mandatoryLabels = yml.fields.entrySet().stream()
                    .filter(entry -> entry.getValue().required)
                    .flatMap(entry -> Arrays.stream(entry.getKey().split("\\.")))
                    .distinct()
                    .collect(Collectors.toList());

            Set<String> foundLabels = new HashSet<>();
            int maxScrolls = 5;

            for (int scroll = 0; scroll < maxScrolls && foundLabels.size() < mandatoryLabels.size(); scroll++) {

                String xpath = mandatoryLabels.stream()
                        .map(label -> "contains(@text, \"" + label + "\")")
                        .collect(Collectors.joining(" or "));

                List<WebElement> elements = driver.findElements(By.xpath(
                        "//android.webkit.WebView//*[(@class='android.view.View' or @class='android.widget.TextView') and (" + xpath + ")]"
                ));

                for (WebElement el : elements) {
                    String text = el.getText();
                    for (String label : mandatoryLabels) {
                        if (text.contains(label)) {
                            foundLabels.add(label);
                        }
                    }
                }

                if (foundLabels.size() < mandatoryLabels.size()) {
                    try {
                        MobileActionsUtils.slowScroll();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            mandatoryLabels.stream()
                    .filter(label -> !foundLabels.contains(label))
                    .findFirst()
                    .ifPresent(label -> {
                        throw new AssertionError("Mandatory label not found: " + label);
                    });
        }
    }

    public void clickConfirm() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickConfirm)).click();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(250));
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickConfirm)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(250));

        }
    }

    public void issueMDL() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
        }
        selectCountryOfOrigin();
        clickFormEu();
        scrollUntilFindSubmit();
        clickSubmit();
        formIsDisplayed();
        chooseBirthDate();
        enterDocumentNumber();
        scrollUntilFindSign();
        enterCode();
        scrollUntilFindDate();
//        clickScreen();
        chooseExpiryDate();
        chooseIssueDate();
        scrollUntilFindName();
        enterFamilyNameOnMdl();
        enterGivenNameOnMdl();
        scrollUntilFindSubmit();
        clickConfirm();
        authorizeIsDisplayed();
        verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/mDL/py_issuer_authorization.yml");
        scrollUntilAuthorize();
        clickAuthorize();
    }

    public void enterGivenNameOnMdl() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
            String givenNameText = getValueFromYml("testdata/mDL/py_data_on_wallet.yml", "Given name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickGivenName)).click();
            WebElement givenName = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.clickGivenName));
            givenName.clear();
            givenName.sendKeys(givenNameText);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String givenNameText = getValueFromYml("testdata/mDL/py_data_on_wallet.yml", "Given name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickGivenNameOnMdl)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement givenName = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.clickGivenNameOnMdl);
            givenName.clear();
            givenName.sendKeys(givenNameText);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickPortrait)).click();
        }
    }

    public void enterFamilyNameOnMdl() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            String familyName = getValueFromYml("testdata/mDL/py_data_on_wallet.yml", "Family name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickFamilyName)).click();
            WebElement givenFamily = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.clickFamilyName));
            givenFamily.clear();
            givenFamily.sendKeys(familyName);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String familyName = getValueFromYml("testdata/mDL/py_data_on_wallet.yml", "Family name");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickFamilyNameOnMdl)).click();
            WebElement givenFamily = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.clickFamilyNameOnMdl));
            givenFamily.clear();
            givenFamily.sendKeys(familyName);
        }
    }

    public void enterCode() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String code = getValueFromYml("testdata/mDL/py_data_on_wallet.yml", "Licence number");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.enterCode)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.enterCode);
            searchBar.clear();
            searchBar.sendKeys(code);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String code = getValueFromYml("testdata/mDL/py_data_on_wallet.yml", "Licence number");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.enterCode)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement searchBar = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.enterCode);
            searchBar.clear();
            searchBar.sendKeys(code);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickCode)).click();
        }
    }

    public void scrollUntilFindSign() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            for (int i = 0; i < 3; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(200)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(100), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 1; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void enterCountry() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String country = getValueFromYml("testdata/PID/py_issuer_form.yml", "Place Of Birth.Country");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickCountry)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.clickCountry);
            searchBar.clear();
            searchBar.sendKeys(country);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String countryText = getValueFromYml("testdata/PID/py_issuer_form.yml", "Place Of Birth.Country");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickCountry)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement country = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.clickCountry);
            country.clear();
            country.sendKeys(countryText);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickPlaceOfBirth)).click();
        }
    }

    public void scrollUntilCountryCode() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            for (int i = 0; i < 2; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 1; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void scrollUntilInstitutionId() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            for (int i = 0; i < 2; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 1; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void scrollUntilCountryCodePid() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            for (int i = 0; i < 4; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 1; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void scrollUntilCountry() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            for (int i = 0; i < 3; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 1; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void authorizeIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            int maxAttempts = 5;

            for (int attempt = 1; attempt <= maxAttempts; attempt++) {

                try {
                    System.out.println("Attempt " + attempt + " checking Authorize page...");

                    // Check session before doing anything
                    verifyDriverSession(driver);

                    // 1. Verify header exists
                    String pageHeader = new WebDriverWait(driver, Duration.ofSeconds(15))
                            .until(ExpectedConditions.visibilityOfElementLocated(
                                    eu.europa.eudi.elements.android.IssuerElements.authorizePageIsDisplayed))
                            .getText();

                    Assert.assertEquals(
                            Literals.Issuer.AUTHORIZE_IS_DISPLAYED.label,
                            pageHeader
                    );

                    System.out.println("Authorize header verified.");

                    // 2. Switch context
                    if (!"NATIVE_APP".equals(driver.getContext())) {
                        driver.context("NATIVE_APP");
                    }

                    // 3. Find Review & Send button
                    WebElement element = new WebDriverWait(driver, Duration.ofSeconds(15))
                            .pollingEvery(Duration.ofMillis(500))
                            .ignoring(StaleElementReferenceException.class)
                            .until(ExpectedConditions.elementToBeClickable(
                                    AppiumBy.androidUIAutomator(
                                            "new UiSelector().text(\"Review & Send\")"
                                    )
                            ));

                    // 4. Click/tap
                    element.click();

                    System.out.println("SUCCESS: Review & Send clicked.");
                    return;

                } catch (TimeoutException e) {

                    System.out.println(
                            "Authorize page not ready. Attempt "
                                    + attempt + "/" + maxAttempts
                    );

                    if (attempt < maxAttempts) {
                        pullToRefresh(driver);
                    }

                } catch (WebDriverException e) {

                    // Session is dead - do not retry
                    throw new RuntimeException(
                            "Appium session terminated during Authorize verification",
                            e
                    );
                }
            }

            throw new AssertionError(
                    "Authorize page was not available after " + maxAttempts + " attempts."
            );
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.authorizePageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Issuer.AUTHORIZE_IS_DISPLAYED.label, pageHeader);
        }
    }

    private void verifyDriverSession(AndroidDriver driver) {

        try {
            driver.getPageSource();
        } catch (Exception e) {
            throw new IllegalStateException(
                    "BrowserStack/Appium session is no longer active",
                    e
            );
        }
    }

    public void successfullySharedMessage() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.IssuerElements.successfullyShared)).getText();
            Assert.assertEquals(Literals.Issuer.SUCCESSFULLY_SHARED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.successfullyShared)).getText();
            Assert.assertEquals(Literals.Issuer.SUCCESSFULLY_SHARED.label, pageHeader);
        }
    }

    public void enterCountryCode() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String countryCode = getValueFromYml("testdata/PID/py_issuer_form.yml", "Nationality.Country Code");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickCountryCode)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.clickCountryCode);
            searchBar.clear();
            searchBar.sendKeys(countryCode);
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String countryCodeText = getValueFromYml("testdata/PID/py_issuer_form.yml", "Nationality.Country Code");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickCountryCode)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement countryCode = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.clickCountryCode);
            countryCode.clear();
            countryCode.sendKeys(countryCodeText);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.closeKeyboard)).click();
        }
    }

    public void enterSocialSecurityPin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(IssuerElements.clickSocialSecurityPin)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.clickSocialSecurityPin);
            searchBar.clear();
            searchBar.sendKeys("1234");
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String countryCodeText = getValueFromYml("testdata/PID/py_issuer_form.yml", "Nationality.Country Code");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickCountryCode)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement countryCode = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.clickCountryCode);
            countryCode.clear();
            countryCode.sendKeys(countryCodeText);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.closeKeyboard)).click();
        }
    }

    public void enterInstitutionId() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(IssuerElements.clickInstitutionId)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.clickInstitutionId);
            searchBar.clear();
            searchBar.sendKeys("1234");
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String countryCodeText = getValueFromYml("testdata/PID/py_issuer_form.yml", "Nationality.Country Code");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickCountryCode)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement countryCode = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.clickCountryCode);
            countryCode.clear();
            countryCode.sendKeys(countryCodeText);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.closeKeyboard)).click();
        }
    }

    public void enterDocumentId() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(IssuerElements.clickDocumentId)).click();
            AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement searchBar = driver.findElement(IssuerElements.clickDocumentId);
            searchBar.clear();
            searchBar.sendKeys("1234");
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            String countryCodeText = getValueFromYml("testdata/PID/py_issuer_form.yml", "Nationality.Country Code");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickCountryCode)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebElement countryCode = driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.clickCountryCode);
            countryCode.clear();
            countryCode.sendKeys(countryCodeText);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.closeKeyboard)).click();
        }
    }

    public void transactionCodeIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            WebElement header = WaitsActionsUtils.waitForExactText(
                    IssuerElements.qrCodeIsDisplayed,
                    Literals.Issuer.QR_CODE.label,
                    driver,
                    30
            );
            String headerText = driver.findElement(
                    eu.europa.eudi.elements.android.IssuerElements.qrCodeIsDisplayed
            ).getText().trim();
            Assert.assertEquals(Literals.Issuer.QR_CODE.label, headerText);
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.authorize)).click();
        }
    }

    public void scrollUntilFindSubmitIssuer() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            try {
                driver.hideKeyboard();
            } catch (Exception e) {
                // no keyboard open, nothing to hide
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            for (int i = 0; i < 5; i++) {
                boolean displayed = false;
                try {
                    WebElement pidElement = driver.findElement(eu.europa.eudi.elements.android.IssuerElements.clickSubmitButtonIssuer);
                    displayed = pidElement.isDisplayed();
                } catch (Exception e) {
                    // not found yet, fall through to scroll
                }

                if (displayed) {
                    break;
                }

                driver.findElement(AppiumBy.androidUIAutomator(
                        "new UiScrollable(new UiSelector().scrollable(true)).scrollForward()"
                ));
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            int i = 1;
            while (i < 3) {
                WebElement scrollView = driver.findElement(AppiumBy.className("XCUIElementTypeScrollView"));
                String elementId = ((RemoteWebElement) scrollView).getId();
                Map<String, Object> params = new HashMap<>();
                params.put("direction", "up");
                params.put("element", elementId);
                driver.executeScript("mobile: swipe", params);
                i++;
            }
        }
    }


    public void scrollUntilFindName() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            for (int i = 0; i < 3; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(200)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(100), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(swipe));
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 5; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void kotlinIssuerService() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            envDataConfig = new EnvDataConfig();
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.runAppInBackground(Duration.ofSeconds(10));
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);

            test.envDataConfig();
            String url = test.envDataConfig().getKotlinUrl();
            String env = test.envDataConfig().getExecutionEnvironment();

            if ("browserstack".equalsIgnoreCase(env)) {
                Map<String, Object> deepLinkArgs = new HashMap<>();
                deepLinkArgs.put("url", url);
                deepLinkArgs.put("package", "com.android.chrome");
                driver.executeScript("mobile:deepLink", deepLinkArgs);
            } else {
                Map<String, Object> args = new HashMap<>();
                args.put("command", "am");
                args.put("args", new String[]{"start", "-a", "android.intent.action.VIEW", "-d", url});
                driver.executeScript("mobile:shell", args);
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.runAppInBackground(Duration.ofSeconds(10));
            driver.activateApp("com.apple.mobilesafari");
            String url = test.envDataConfig().getKotlinUrl();
            driver.get(url);
            Map<String, Object> args = new HashMap<>();
            args.put("bundleId", "com.apple.mobilesafari");
            driver.executeScript("mobile: launchApp", args);
        }
    }

    public void scrollUntilGenerate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            for (int i = 0; i < 5; i++) {
                try {
                    WebElement pidElement = driver.findElement(eu.europa.eudi.elements.android.IssuerElements.clickGenerateButton);
                    if (pidElement.isDisplayed()) {
                        break;
                    }
                } catch (Exception e) {
                    driver.findElement(AppiumBy.androidUIAutomator(
                            "new UiScrollable(new UiSelector().scrollable(true)).scrollForward()"
                    ));
                }
            }
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 5; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void clickWalletLink() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            try {
                test.mobileWebDriverFactory().getWait()
                        .until(ExpectedConditions.presenceOfElementLocated(WalletElements.walletLink))
                        .click();

            } catch (Exception e) {
                // Element not found -> refresh and try again
                pullToRefresh(driver);

                test.mobileWebDriverFactory().getWait()
                        .until(ExpectedConditions.presenceOfElementLocated(WalletElements.walletLink))
                        .click();
            }
            driver.context("NATIVE_APP");
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.walletLink)).click();
            if (test.getScenario().getSourceTagNames().contains("@presentation_online")) {
                test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickOpen)).click();
            }else{
                //nothing to do
            }
        }
    }

    public void fillLoginForm() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebElement username;
            try {
                username = waitForVisibleAcrossContexts(driver,
                        IssuerElements.clickUsername, IssuerElements.usernameWeb,
                        Duration.ofSeconds(1000));
            } catch (TimeoutException e) {
                System.out.println("Contexts at failure: " + driver.getContextHandles());
                System.out.println("Page source:\n" + driver.getPageSource());
                throw new AssertionError("Username field was not found within 100 seconds.", e);
            }
            username.click();
            username.sendKeys("tneal"); // or wherever the value comes from
            WebElement password = waitForVisibleAcrossContexts(driver,
                    IssuerElements.clickPassword, IssuerElements.passwordWeb,
                    Duration.ofSeconds(1000));
            password.click();
            password.sendKeys("password");

            clickAcrossContexts(driver,
                    IssuerElements.loginSubmit, IssuerElements.loginSubmitWeb,
                    Duration.ofSeconds(1000));
            driver.context("NATIVE_APP"); // reset before continuing native steps
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebDriverWait waitNativeAppTransition = new WebDriverWait(driver, Duration.ofSeconds(3000));
            waitNativeAppTransition.until(d -> driver.getContextHandles().contains("NATIVE_APP"));
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().iosDriver.rotate(ScreenOrientation.PORTRAIT);
            By locator = eu.europa.eudi.elements.ios.IssuerElements.clickUsername;
            boolean found = false;
            int maxAttempts = 8;
            int waitSeconds = 90;

            for (int attempt = 1; attempt <= maxAttempts && !found; attempt++) {
                try {
                    waitNativeAppTransition.until(d -> driver.getContextHandles().contains("NATIVE_APP"));
                    driver.context("NATIVE_APP");
                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds));
                    WebElement element = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(locator)
                    );

                    System.out.println("Username field is visible on attempt " + attempt);
                    found = true;

                } catch (TimeoutException e) {
                    System.out.println("Attempt " + attempt + " failed - username not visible yet");

                    if (attempt == maxAttempts) {
                        throw e;
                    }
                }
            }
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.visibilityOfElementLocated(locator))
                    .click();

            WebElement username = test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));

            username.clear();
            username.sendKeys("tneal");
            By passwordLocator = eu.europa.eudi.elements.ios.IssuerElements.clickPassword;
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(passwordLocator))
                    .click();
            WebElement password = test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.visibilityOfElementLocated(passwordLocator));
            password.clear();
            password.sendKeys("password");
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(
                            eu.europa.eudi.elements.ios.IssuerElements.clickSignIn))
                    .click();
        }
    }

    public void clickGenerate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(IssuerElements.clickGenerateButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.clickGenerateButton)).click();
        }
    }

    public void selectPIDKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(IssuerElements.pidMsoMdoc)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.pidMsoMdoc)).click();
        }
    }
    public void selectPIDDeferredKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(IssuerElements.pidDeferred)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.pidMsoMdocDefered)).click();
        }
    }

    public void selectMDLKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.selectMDLKotlinCredential)).click();
        } else {
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();

            wait.until(ExpectedConditions.presenceOfElementLocated(
                    eu.europa.eudi.elements.ios.WalletElements.selectMDLKotlin));

            wait.until(driver -> {
                try {
                    driver.findElement(eu.europa.eudi.elements.ios.WalletElements.selectMDLKotlin).click();
                    return true;
                } catch (StaleElementReferenceException e) {
                    return false;
                }
            });
        }
    }

    public void issueCredentialsPageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            String expectedText = "Scan the generated QR Code to issue the requested Credentials:";

            By[] locators = {
                    By.xpath("//android.widget.TextView[@text=\"" + expectedText + "\"]"),
                    By.xpath("//*[normalize-space(text())=\"" + expectedText + "\"]"),
                    By.xpath("//*[contains(@text,\"Scan the generated QR Code\")]"),
                    By.xpath("//*[contains(text(),\"Scan the generated QR Code\")]")
            };

            int maxAttempts = 5;
            int attempt = 0;
            boolean headerFound = false;

            while (attempt < maxAttempts && !headerFound) {
                attempt++;

                System.out.println("Attempt " + attempt + " to find QR header. Refreshing page...");

                // Refresh if needed
                pullToRefresh(driver);

                try {
                    WebElement header = new WebDriverWait(driver, Duration.ofSeconds(20))
                            .pollingEvery(Duration.ofMillis(500))
                            .ignoring(NoSuchElementException.class)
                            .ignoring(StaleElementReferenceException.class)
                            .until(d -> {

                                AndroidDriver ad = (AndroidDriver) d;

                                // Try all available contexts
                                for (String ctx : ad.getContextHandles()) {
                                    try {
                                        System.out.println("Checking context: " + ctx);

                                        ad.context(ctx);

                                        for (By locator : locators) {
                                            try {
                                                List<WebElement> elements = ad.findElements(locator);

                                                if (!elements.isEmpty()) {
                                                    WebElement element = elements.get(0);

                                                    if (element.isDisplayed()) {
                                                        System.out.println(
                                                                "SUCCESS: Found QR header using "
                                                                        + locator
                                                                        + " in context "
                                                                        + ctx
                                                        );

                                                        return element;
                                                    }
                                                }

                                            } catch (Exception ignored) {
                                                // Try next locator
                                            }
                                        }

                                    } catch (Exception ignored) {
                                        // Context unavailable, continue
                                    }
                                }

                                return null;
                            });


                    if (header != null) {
                        Assert.assertTrue(header.isDisplayed());
                        headerFound = true;

                        System.out.println(
                                "Successfully found QR header on attempt " + attempt
                        );
                    }


                } catch (Exception e) {
                    System.out.println(
                            "Attempt " + attempt + " failed: " + e.getMessage()
                    );
                }
            }


            if (!headerFound) {
                throw new AssertionError(
                        "QR header not found after " + maxAttempts + " refresh attempts."
                );
            }
        } else {
            String pageHeader = new WebDriverWait(
                    test.mobileWebDriverFactory().iosDriver,
                    Duration.ofSeconds(2000)
            ).until(
                    ExpectedConditions.visibilityOfElementLocated(
                            eu.europa.eudi.elements.ios.IssuerElements.issueCredentialPageIsDisplayed
                    )
            ).getText();

            Assert.assertEquals(
                    Literals.Issuer.ISSUANCE_CREDENTIALS.label,
                    pageHeader
            );
        }
    }

    public void signInUser() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
// Wait until the NATIVE_APP context exists
            new WebDriverWait(driver, Duration.ofSeconds(2000))
                    .until(d -> driver.getContextHandles().contains("NATIVE_APP"));

            driver.context("NATIVE_APP");
// Perform your native actions
            safeScrollForwardAndBack(driver);

// Define locators for both contexts
            By nativeLocator = eu.europa.eudi.elements.android.IssuerElements.signPageIsDisplayed;
            By webLocator = By.cssSelector("#kc-page-title");

            WebElement header = null;

            int maxAttempts = 5;
            int attempt = 0;

            while (attempt < maxAttempts) {

                attempt++;

                System.out.println("Attempt " + attempt + " to find Sign page header.");

                try {
                    // Always start from NATIVE_APP
                    if (!"NATIVE_APP".equals(driver.getContext())) {
                        driver.context("NATIVE_APP");
                    }

                    // Refresh BEFORE checking
                    System.out.println("Refreshing page before checking...");
                    pullToRefresh(driver);

                    // Check across NATIVE_APP and WEBVIEW
                    header = waitForVisibleAcrossContexts(
                            driver,
                            nativeLocator,
                            webLocator,
                            Duration.ofSeconds(300)
                    );

                    if (header != null && header.isDisplayed()) {
                        System.out.println("SUCCESS: Sign page header found.");
                        break;
                    }

                } catch (TimeoutException e) {

                    System.out.println(
                            "Sign page header not found on attempt " + attempt
                    );

                    System.out.println(
                            "Contexts at failure: " + driver.getContextHandles()
                    );

                    System.out.println(
                            "Current context: " + driver.getContext()
                    );

                    // Don't refresh here.
                    // The next attempt will refresh BEFORE checking again.
                }
            }

            if (header == null || !header.isDisplayed()) {
                System.out.println(
                        "Contexts at final failure: " + driver.getContextHandles()
                );

                System.out.println(
                        "Current context: " + driver.getContext()
                );

                System.out.println(
                        "Page source:\n" + driver.getPageSource()
                );

                throw new AssertionError(
                        "Sign page header was not found after "
                                + maxAttempts + " attempts."
                );
            }

            Assert.assertTrue(header.isDisplayed());

// Reset before continuing native steps
            driver.context("NATIVE_APP");

        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebDriverWait waitNativeAppTransition = new WebDriverWait(driver, Duration.ofSeconds(3000));
            waitNativeAppTransition.until(d -> driver.getContextHandles().contains("NATIVE_APP"));
            driver.context("NATIVE_APP");

            WebElement header = new WebDriverWait(driver, Duration.ofSeconds(80))
                    .until(ExpectedConditions.visibilityOfElementLocated(
                            eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed
                    ));

            String headerText = header.getText().trim();

            Assert.assertEquals(
                    Literals.Issuer.SIGN_IN_USER_PAGE.label,
                    headerText
            );
        }
    }

    public WebElement waitForVisibleAcrossContexts(AndroidDriver driver,
                                                   By nativeLocator,
                                                   By webLocator,
                                                   Duration timeout) {
        WebDriverWait wait = new WebDriverWait(driver, timeout);
        return wait.until(d -> {
            AndroidDriver ad = (AndroidDriver) d;
            for (String ctx : ad.getContextHandles()) {
                try {
                    ad.context(ctx);
                    By locator = ctx.equals("NATIVE_APP") ? nativeLocator : webLocator;
                    List<WebElement> found = ad.findElements(locator);
                    if (!found.isEmpty() && found.get(0).isDisplayed()) {
                        return found.get(0);
                    }
                } catch (Exception ignored) {
                    // context not attached yet / transient — try next context
                }
            }
            return null; // triggers another poll cycle
        });
    }

    public void clickAcrossContexts(AndroidDriver driver,
                                    By nativeLocator,
                                    By webLocator,
                                    Duration timeout) {
        WebDriverWait wait = new WebDriverWait(driver, timeout);
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                waitForVisibleAcrossContexts(driver, nativeLocator, webLocator, timeout);

                String ctx = driver.getContext();
                By locator = ctx.equals("NATIVE_APP") ? nativeLocator : webLocator;

                // Re-find fresh to avoid stale references, and wait until clickable
                WebElement fresh = new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.elementToBeClickable(locator));

                // Bring into view (Appium WebView does NOT auto-scroll before click)
                try {
                    ((JavascriptExecutor) driver).executeScript(
                            "arguments[0].scrollIntoView({block: 'center', behavior: 'auto'});",
                            fresh);
                } catch (Exception ignored) {
                }

                try {
                    fresh.click();
                    return;
                } catch (Exception ignored) {
                    // fall through to JS click
                }

                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].click();", fresh);
                return;
            } catch (Exception e) {
                System.out.println("DEBUG clickAcrossContexts attempt " + (attempt + 1)
                        + " failed: " + e.getMessage()
                        + " contexts=" + driver.getContextHandles()
                        + " current=" + driver.getContext());
                if (attempt == 2) {
                    throw e;
                }
            }
        }
    }

    public void safeScrollForwardAndBack(AndroidDriver driver) {
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollForward()"));
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollBackward()"));
        } catch (Exception e) {
            // no scrollable native element present — safe to ignore
        }
    }

    public void selectMdlPythonIssuer() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            String nativeContext = driver.getContext();

            try {
                // Switch to Chrome WebView
                for (int i = 0; i < 20; i++) {
                    if (driver.getContextHandles().contains("WEBVIEW_chrome")) {
                        driver.context("WEBVIEW_chrome");
                        break;
                    }
                }

                // Locate PID (MSO Mdoc) checkbox by its HTML attributes
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

                WebElement checkbox = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector(
                                        "input[name='eu.europa.ec.eudi.mdl_mdoc']"
                                )
                        )
                );

                if (!checkbox.isSelected()) {
                    checkbox.click();
                }

            } finally {
                // Return to the original context
                driver.context(nativeContext);
            }        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.selectMDLPython)).click();

        }
    }

    public void selectPidPythonIssuer() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            try {
                // Find the checkbox in whichever WEBVIEW context contains it
                WebElement checkbox = findInWebViews(
                        driver,
                        By.cssSelector("input[name='eu.europa.ec.eudi.pid_mdoc']"),
                        Duration.ofSeconds(30)
                );

                if (!checkbox.isSelected()) {
                    checkbox.click();
                }

            } finally {
                // Return to the original context
                driver.context("NATIVE_APP");
            }
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.selectPIDPython)).click();

        }
    }

    public void scrollUntilMdlIssuer() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            String nativeContext = driver.getContext();

            try {
                // Switch to Chrome WebView
                for (int i = 0; i < 20; i++) {
                    if (driver.getContextHandles().contains("WEBVIEW_chrome")) {
                        driver.context("WEBVIEW_chrome");
                        break;
                    }
                }

                // Locate PID (MSO Mdoc) checkbox by its HTML attributes
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

                WebElement checkbox = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector(
                                        "input[name='eu.europa.ec.eudi.mdl_mdoc']"
                                )
                        )
                );

            } finally {
                // Return to the original context
                driver.context(nativeContext);
            }
        } else {
            envDataConfig = new EnvDataConfig();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 9; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void scrollUntilPidSDJWTIssuer() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {

            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            By locator = By.cssSelector("input[name='eu.europa.ec.eudi.pid_vc_sd_jwt']");

            try {
                WebElement element;
                boolean isWeb = true;
                try {
                    element = findInWebViews(driver, locator, Duration.ofSeconds(60));
                } catch (TimeoutException webTimeout) {
                    // Fallback: the issuer HTML is also exposed as native elements
                    System.out.println("Not found in any WEBVIEW, falling back to native locator...");
                    driver.context("NATIVE_APP");
                    element = new WebDriverWait(driver, Duration.ofSeconds(30))
                            .until(ExpectedConditions.visibilityOfElementLocated(IssuerElements.pidSDJWTIssuer));
                    isWeb = false;
                }

                if (isWeb) {
                    // Scroll to element
                    ((JavascriptExecutor) driver).executeScript(
                            "arguments[0].scrollIntoView({block: 'center', behavior: 'auto'});",
                            element
                    );

                    // Click element
                    new WebDriverWait(driver, Duration.ofSeconds(10))
                            .until(ExpectedConditions.elementToBeClickable(locator))
                            .click();
                } else {
                    element.click();
                }

            } catch (Exception e) {
                System.out.println("DEBUG scrollUntilPidIssuer failed. contexts=" + driver.getContextHandles() + " current=" + driver.getContext());
                try {
                    String body = (String) ((JavascriptExecutor) driver).executeScript(
                            "return document.body ? document.body.innerHTML.substring(0, 3000) : 'no body'");
                    System.out.println("DEBUG page body: " + body);
                } catch (Exception ignored) {}
                throw e;
            } finally {
                driver.context("NATIVE_APP");
            }
        } else {
            envDataConfig = new EnvDataConfig();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 1; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    private WebElement findInWebViews(AndroidDriver driver, By locator, Duration timeout) {
        WebDriverWait wait = new WebDriverWait(driver, timeout);

        // Wait until at least one WEBVIEW context is available
        wait.until(d -> {
            for (String ctx : driver.getContextHandles()) {
                if (ctx.startsWith("WEBVIEW")) return true;
            }
            return false;
        });

        // Poll EVERY WEBVIEW context until the element shows up.
        // The issuer page can live in WEBVIEW_chrome OR WEBVIEW_Terrace
        // depending on where it got rendered.
        return wait.until(d -> {
            for (String ctx : driver.getContextHandles()) {
                if (!ctx.startsWith("WEBVIEW")) continue;
                try {
                    driver.context(ctx);
                    List<WebElement> found = driver.findElements(locator);
                    if (!found.isEmpty()) {
                        System.out.println("Found element in context: " + ctx);
                        return found.get(0);
                    }
                } catch (Exception ignored) {
                    // context not attached yet — try next one
                }
            }
            return null;
        });
    }

    public void scrollUntilPidIssuer() throws InterruptedException {

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver)
                    test.mobileWebDriverFactory().getDriverAndroid();

            By locator = By.cssSelector(
                    "input[name='eu.europa.ec.eudi.pid_mdoc']"
            );

            try {
                WebElement element;
                boolean isWeb = true;

                try {
                    element = new WebDriverWait(driver, Duration.ofSeconds(60))
                            .pollingEvery(Duration.ofSeconds(1))
                            .until(d -> {

                                Set<String> contexts = driver.getContextHandles();

                                System.out.println("Available contexts: " + contexts);

                                // Select only Chrome context
                                String chromeContext = contexts.stream()
                                        .filter(ctx ->
                                                ctx.equalsIgnoreCase("WEBVIEW_chrome") ||
                                                        ctx.equalsIgnoreCase("CHROMIUM"))
                                        .findFirst()
                                        .orElse(null);

                                if (chromeContext == null) {
                                    return null;
                                }

                                try {
                                    // Switch to Chrome only when necessary
                                    if (!chromeContext.equals(driver.getContext())) {
                                        driver.context(chromeContext);

                                        System.out.println(
                                                "Switched to: " + chromeContext
                                        );
                                    }

                                    // Check all available Chrome tabs
                                    Set<String> windows = driver.getWindowHandles();

                                    System.out.println("Chrome windows: " + windows);

                                    for (String window : windows) {

                                        try {
                                            driver.switchTo().window(window);

                                            System.out.println(
                                                    "Checking window: " + window
                                            );

                                            String readyState = (String)
                                                    ((JavascriptExecutor) driver)
                                                            .executeScript(
                                                                    "return document.readyState"
                                                            );

                                            if (!"complete".equals(readyState)
                                                    && !"interactive".equals(readyState)) {
                                                continue;
                                            }

                                            List<WebElement> elements =
                                                    driver.findElements(locator);

                                            for (WebElement candidate : elements) {

                                                if (candidate.isDisplayed()
                                                        && candidate.isEnabled()) {

                                                    System.out.println(
                                                            "SUCCESS: Element found in "
                                                                    + chromeContext
                                                    );

                                                    return candidate;
                                                }
                                            }

                                        } catch (WebDriverException e) {
                                            System.out.println(
                                                    "Cannot access window: "
                                                            + window + " - "
                                                            + e.getClass().getSimpleName()
                                            );
                                        }
                                    }

                                } catch (WebDriverException e) {
                                    System.out.println(
                                            "Chrome not ready: "
                                                    + e.getClass().getSimpleName()
                                    );
                                }

                                return null;
                            });

                } catch (TimeoutException webTimeout) {

                    System.out.println(
                            "Element not found in Chrome. Trying NATIVE_APP."
                    );

                    driver.context("NATIVE_APP");

                    element = new WebDriverWait(driver, Duration.ofSeconds(30))
                            .until(ExpectedConditions.elementToBeClickable(
                                    IssuerElements.pidMsoMdocIssuer
                            ));

                    isWeb = false;
                }

                if (isWeb) {

                    // Scroll to the web element
                    ((JavascriptExecutor) driver).executeScript(
                            "arguments[0].scrollIntoView(" +
                                    "{block: 'center', behavior: 'auto'});",
                            element
                    );
                }

                // Wait until clickable and click
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.elementToBeClickable(element))
                        .click();

                System.out.println(
                        "SUCCESS: PID MSO Mdoc clicked in "
                                + driver.getContext()
                );

            } catch (Exception e) {

                System.out.println(
                        "ERROR: scrollUntilPidIssuer failed."
                );

                throw e;

            } finally {

                if (!"NATIVE_APP".equals(driver.getContext())) {
                    driver.context("NATIVE_APP");
                }

                System.out.println("Returned to NATIVE_APP");
            }
    } else {
            envDataConfig = new EnvDataConfig();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 9; i++) {
                Dimension size = driver.manage().window().getSize();
                int startX = size.width / 2;
                int startY = (int) (size.height * 0.6);
                int endY = (int) (size.height * 0.5);
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(0), PointerInput.Origin.viewport(), startX, startY));
                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                swipe.addAction(new Pause(finger, Duration.ofMillis(500)));
                swipe.addAction(finger.createPointerMove(Duration.ofMillis(250), PointerInput.Origin.viewport(), startX, endY));
                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void clickUseEudiwPid() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String issuerUrl = test.envDataConfig().getPythonUrl().replaceAll("/+$", "");

            String deepLink = "haip-vci://credential_offer?credential_offer=%7B%22credential_issuer%22:%20%22"
                    + issuerUrl
                    + "%22%2C%20%22credential_configuration_ids%22:%20%5B%22eu.europa.ec.eudi.pid_mdoc%22%5D%2C%20%22grants%22:%20%7B%22authorization_code%22:%20%7B%22issuer_state%22:%20%22ced958d4-c8c6-4763-9e7d-dd8c8b27b256%22%7D%7D%7D";

            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.executeScript("mobile: deepLink", ImmutableMap.of(
                    "url", deepLink,
                    "package", test.envDataConfig().getAppiumAndroidAppPackage()
            ));
            System.out.println("Deep link executed on Android");
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickEudiwButton)).click();
        }
    }

    public void clickUseEudiwPidDeferred() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String issuerUrl = test.envDataConfig().getPythonUrl().replaceAll("/+$", "");

            String deepLink = "haip-vci://credential_offer?credential_offer=%7B%22credential_issuer%22:%20%22" + issuerUrl + "%22%2C%20%22credential_configuration_ids%22:%20%5B%22eu.europa.ec.eudi.pid_mdoc_deferred%22%5D%2C%20%22grants%22:%20%7B%22authorization_code%22:%20%7B%22issuer_state%22:%20%2283c32b0b-623d-4c26-b079-1baa32a7ff87%22%7D%7D%7D";

            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {

                AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

                driver.executeScript("mobile: deepLink", ImmutableMap.of(
                        "url", deepLink,
                        "package", test.envDataConfig().getAppiumAndroidAppPackage()
                ));

                System.out.println("Deep link executed on Android");

            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickEudiwButton)).click();
        }
    }

    public void clickUseEudiwPidSDJWT() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String issuerUrl = test.envDataConfig().getPythonUrl().replaceAll("/+$", "");

            String deepLink =
                    "haip-vci://credential_offer?credential_offer=%7B%22credential_issuer%22:%20%22" + issuerUrl + "%22%2C%20%22credential_configuration_ids%22:%20%5B%22eu.europa.ec.eudi.pid_vc_sd_jwt%22%5D%2C%20%22grants%22:%20%7B%22authorization_code%22:%20%7B%22issuer_state%22:%20%2256c01aa5-3d6f-4983-b376-5e759bbeded6%22%7D%7D%7D";
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {

                AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

                driver.executeScript("mobile: deepLink", ImmutableMap.of(
                        "url", deepLink,
                        "package", test.envDataConfig().getAppiumAndroidAppPackage()
                ));

                System.out.println("Deep link executed on Android");

            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickEudiwButton)).click();
        }
    }

    public void issuanceMethodIs(String issuanceMethod, String credential, String issuerType) throws InterruptedException {
        this.issuanceMethod = issuanceMethod;
        this.issuerType = issuerType;
        this.credential = credential;
        switch (issuanceMethod.toLowerCase()) {
            case "from list":
                if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                    if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential) || "PID (SD-JWT)".equalsIgnoreCase(this.credential)) {
                        test.mobile().wallet().insertPidFromListKotlin();
                    } else if ("mDL (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                        test.mobile().wallet().insertMdlFromListKotlin();
                    }
                } else {
                    if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential) || "PID (SD-JWT)".equalsIgnoreCase(this.credential)) {
                        test.mobile().wallet().insertPidFromList();
                    } else if ("mDL (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                        test.mobile().wallet().insertMdlFromList();
                    }
                }
                break;
            case "credential offer":
                if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                    test.mobile().issuer().kotlinIssuerService();
                    if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                        test.mobile().issuer().selectPIDKotlin();
                    } else if ("mDL (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                        test.mobile().issuer().selectMDLKotlin();
                    } else if ("PID (SD-JWT)".equalsIgnoreCase(this.credential)) {
                        test.mobile().issuer().selectPIDSDJWTKotlin();
                    }
                    test.mobile().issuer().scrollUntilGenerate();
                    test.mobile().issuer().clickGenerate();
                } else {
                    if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                        test.mobile().issuer().issuerService();
                    } else if ("mDL (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                        test.mobile().issuer().issuerService();
                    }
                }
                break;
        }
    }

    private void selectPIDSDJWTKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(IssuerElements.pidSDJWT)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.IssuerElements.pidSDJWT)).click();
        }
    }

    public void viewDataPage() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(50));

            wait.until(ExpectedConditions.textToBePresentInElementLocated(eu.europa.eudi.elements.android.VerifierElements.viewDataPage, Literals.Verifier.VIEW_DATA_PAGE.label));

            String headerText = driver.findElement(eu.europa.eudi.elements.android.VerifierElements.viewDataPage).getText().trim();

            Assert.assertEquals(Literals.Verifier.VIEW_DATA_PAGE.label, headerText);
            Thread.sleep(5000);

        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.viewDataPage)).getText();
            Assert.assertEquals(Literals.Verifier.VIEW_DATA_PAGE.label, pageHeader);
        }
    }

    public void performIssuance(String issueScenario, String credential, String issuanceMethod, String issuerType) throws InterruptedException {
        this.issuerType = issuerType;
        switch (issuanceMethod.toLowerCase()) {
            case "credential offer":
                if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                    switch (issueScenario.toLowerCase()) {
                        case "same device":
                            if ("credential offer".equalsIgnoreCase(this.issuanceMethod)) {
                                test.mobile().issuer().issueCredentialsPageIsDisplayed();
                                test.mobile().issuer().clickWalletLink();
                                if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().wallet().clickContinueNew();
                                }else{
                                        test.mobile().wallet().clickContinueNew();
                                        test.mobile().wallet().continueToTrustSite();
                                }
                                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                                    test.mobile().wallet().createAPin();
                                }
                                test.mobile().issuer().viewDataPage();
                                test.mobile().wallet().clickAddButton();
                                if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().wallet().clickContinueNew();
                                IOSDriver driver =
                                        (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
                                if (!driver.findElements(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isEmpty()
                                        && driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isDisplayed()) {
                                    test.mobile().issuer().signInUser();
                                    test.mobile().issuer().fillLoginForm();
                                }
                            }else{
                                      test.mobile().issuer().signInUser();
                                      test.mobile().issuer().fillLoginForm();
                                }
                                }
                            break;
                        case "cross device":
                            test.mobile().issuer().qrCodeIsDisplayedKotlin();
                            test.mobile().verifier().captureScreen();
                            test.mobile().wallet().restartApp();
                            test.mobile().wallet().createAPin();
                            test.mobile().wallet().clickOnDocuments();
                            test.mobile().wallet().clickToAddDocument();
                            test.mobile().wallet().clickQROption();
                            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                                if (test.mobile().wallet().isQrVisible()) {
                                    test.mobile().wallet().onlyThisTimeQR();
                                }
                            }
                            test.mobile().wallet().theQRScannerIsActivatedForIssuance();
                            test.mobile().wallet().mockQRInject(test.mobile().verifier().getCapturedScreenFile());
                            test.mobile().issuer().viewDataPage();
                            test.mobile().wallet().clickAddButton();
                            if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                test.mobile().wallet().clickContinueNew();
                                IOSDriver driver =
                                        (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
                                if (!driver.findElements(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isEmpty()
                                        && driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isDisplayed()) {
                                    test.mobile().issuer().signInUser();
                                    test.mobile().issuer().fillLoginForm();
                                }
                            }else{
                                test.mobile().issuer().signInUser();
                                test.mobile().issuer().fillLoginForm();
                            }
                            break;
                    }
                } else {
                    switch (issueScenario.toLowerCase()) {
                        case "same device":
                            if ("PID (MSO Mdoc)".equalsIgnoreCase(credential) || "PID (SD-JWT)".equalsIgnoreCase(credential)) {
                                test.mobile().issuer().issuerService();
                                test.mobile().issuer().clickissuerService();
                                test.mobile().issuer().requestCredentialsPageIsDisplayed();
                                if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                                    test.mobile().issuer().scrollUntilPidIssuer();
                                    test.mobile().issuer().selectPidPythonIssuer();
                                    test.mobile().issuer().scrollUntilFindSubmitIssuer();
                                    test.mobile().issuer().clickSubmitButton();
                                    test.mobile().issuer().clickUseEudiwPid();
                                } else {
                                    test.mobile().issuer().scrollUntilPidSDJWTIssuer();
                                    if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().issuer().selectPidSDJWTPythonIssuer();
                                                                        }
                                    test.mobile().issuer().scrollUntilFindSubmitIssuer();
                                    test.mobile().issuer().clickSubmitButton();
                                    test.mobile().issuer().clickUseEudiwPidSDJWT();
                                }
                                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                                    if (test.mobileWebDriverFactory().getDriverAndroid()
                                            .findElements(AppiumBy.className("android.widget.EditText"))
                                            .stream().anyMatch(WebElement::isDisplayed)) {

                                        test.mobile().wallet().createAPin();
                                    }
                                }
                                if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().wallet().clickOpenNew();
                                }
                                test.mobile().wallet().clickAddButton();
                                if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().wallet().clickContinueNew();
                                }
                                test.mobile().issuer().issuePID(this.credential);
                            } else {
                                if ("credential offer".equalsIgnoreCase(this.issuanceMethod)) {
                                    test.mobile().issuer().issuerService();
                                    test.mobile().issuer().clickissuerService();
                                    test.mobile().issuer().requestCredentialsPageIsDisplayed();
                                    test.mobile().issuer().scrollUntilMdlIssuer();
                                    test.mobile().issuer().selectMdlPythonIssuer();
                                    test.mobile().issuer().scrollUntilFindSubmitIssuer();
                                    test.mobile().issuer().clickSubmitButton();
                                    test.mobile().issuer().clickUseEudiw();
                                    if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                        test.mobile().wallet().clickContinueNew();
                                    }
                                    test.mobile().wallet().clickAddButton();
                                    if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                        test.mobile().wallet().clickContinueNew();
                                    }
                                    test.mobile().issuer().issueMDL();
                                }
                            }
                            break;
                        case "cross device":
                            if ("PID (MSO Mdoc)".equalsIgnoreCase(credential) || "PID (SD-JWT)".equalsIgnoreCase(credential)) {
                                test.mobile().issuer().issuerService();
                                test.mobile().issuer().clickissuerService();
                                test.mobile().issuer().requestCredentialsPageIsDisplayed();
                                if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                                    test.mobile().issuer().scrollUntilPidIssuer();
                                    test.mobile().issuer().selectPidPythonIssuer();
                                } else {
                                    test.mobile().issuer().scrollUntilPidSDJWTIssuer();
                                    if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                        test.mobile().issuer().selectPidSDJWTPythonIssuer();
                                    }
                                }
                                test.mobile().issuer().scrollUntilFindSubmitIssuer();
                                test.mobile().issuer().clickSubmitButton();
                                test.mobile().issuer().qrCodeIsDisplayed();
                                test.mobile().verifier().captureScreen();
                                test.mobile().wallet().restartApp();
                                test.mobile().wallet().createAPin();
                                test.mobile().wallet().clickOnDocuments();
                                test.mobile().wallet().clickToAddDocument();
                                test.mobile().wallet().clickQROption();
                                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                                    if (test.mobile().wallet().isQrVisible()) {
                                        test.mobile().wallet().onlyThisTimeQR();
                                    }
                                }
                                test.mobile().wallet().theQRScannerIsActivatedForIssuance();
                                test.mobile().wallet().mockQRInject(test.mobile().verifier().getCapturedScreenFile());
                                test.mobile().issuer().viewDataPage();
                                test.mobile().wallet().clickAddButton();
                                if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().wallet().clickContinueNew();
                                }
                                test.mobile().issuer().issuePID(this.credential);
                            } else {
                                test.mobile().issuer().issuerService();
                                test.mobile().issuer().clickissuerService();
                                test.mobile().issuer().requestCredentialsPageIsDisplayed();
                                test.mobile().issuer().scrollUntilMdlIssuer();
                                test.mobile().issuer().selectMdlPythonIssuer();
                                test.mobile().issuer().scrollUntilFindSubmitIssuer();
                                test.mobile().issuer().clickSubmitButton();
                                test.mobile().issuer().qrCodeIsDisplayed();
                                test.mobile().verifier().captureScreen();
                                test.mobile().wallet().restartApp();
                                test.mobile().wallet().createAPin();
                                test.mobile().wallet().homePageIsDisplayed();
                                test.mobile().wallet().clickOnDocuments();
                                test.mobile().wallet().clickToAddDocument();
                                test.mobile().wallet().clickQROption();
                                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                                    if (test.mobile().wallet().isQrVisible()) {
                                        test.mobile().wallet().onlyThisTimeQR();
                                    }
                                }
                                test.mobile().wallet().theQRScannerIsActivatedForIssuance();
                                test.mobile().wallet().mockQRInject(test.mobile().verifier().getCapturedScreenFile());
                                test.mobile().issuer().viewDataPage();
                                test.mobile().wallet().clickAddButton();
                                if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().wallet().clickContinueNew();
                                }
                                test.mobile().issuer().issueMDL();
                                if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().wallet().clickContinueNew();
                                }
                                break;
                            }
                    }
                }
                break;
        }
    }

    public void clickOpen() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOpen)).click();
    }

    private void selectPidSDJWTPythonIssuer() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory()
                    .getDriverAndroid();

            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));

            int maxAttempts = 3;

            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    shortWait.until(ExpectedConditions.presenceOfElementLocated(
                            eu.europa.eudi.elements.android.WalletElements.selectPIDSDJWTPython));

                } catch (TimeoutException e) {

                    if (attempt == maxAttempts) {
                        throw e;
                    }

                    System.out.println("DEBUG: selectPIDSDJWTPython not found. "
                            + "Refreshing page. Attempt: " + attempt);

                    String webviewContext = driver.getContextHandles().stream()
                            .filter(ctx -> ctx.startsWith("WEBVIEW"))
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("WEBVIEW not found"));

                    driver.context(webviewContext);

                    try {
                        driver.navigate().refresh();
                    } finally {
                        driver.context("NATIVE_APP");
                    }

                    continue;
                }

                test.mobileWebDriverFactory().getWait()
                        .until(ExpectedConditions.elementToBeClickable(
                                eu.europa.eudi.elements.android.WalletElements.selectPIDSDJWTPython))
                        .click();

                break;
            }
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.selectPIDSDJWTPython)).click();
        }
    }

    public void clickissuerService() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickIssuerCredentialOffer)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.IssuerElements.clickIssuerCredentialOffer)).click();
        }
    }

    public void completedIsuuanceFlow(String issuerType, String credential, String issuanceMethod) {
        this.issuerType = issuerType;
        this.credential = credential;
        this.issuanceMethod = issuanceMethod;
        if ("Python".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().successMessageIsDisplayedForIssuer();
            if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                    test.mobile().wallet().clickExpandVerification();
                    test.mobile().wallet().scrollUntilNationality();
                    test.mobile().wallet().clickExpandVerificationDown();
                    test.mobile().wallet().scrollUntilPlaceOfBirth();
                    test.mobile().wallet().clickExpandVerificationDown();
                    test.mobile().wallet().scrollUpForBirthDateOnPID();
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_wallet.yml");
                } else {
                    test.mobile().wallet().clickExpandVerificationMSODocIOS(issuerType);
                    test.mobile().wallet().clickExpandPlaceOfBirthIOS();
                    test.mobile().wallet().scrollUntilNationality();
                    test.mobile().wallet().clickExpandNationalityIOS();
                    test.mobile().wallet().scrollUpForBirthDateOnPID();
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_wallet.yml");

                }
            } else if ("PID (SD-JWT)".equalsIgnoreCase(this.credential)) {
                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                    test.mobile().wallet().clickExpandVerificationForSDJWT(issuerType);
                    test.mobile().wallet().clickExpandVerificationDown();
                    test.mobile().wallet().scrollUntilNationality();
                    test.mobile().wallet().clickExpandVerificationDown();
                    test.mobile().wallet().scrollUpForBirthDateOnPID();
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_wallet_sdjwt.yml");
                } else {
                    test.mobile().wallet().clickPidSdJwt();
                    test.mobile().wallet().clickExpandPlaceOfBirthIOS();
                    test.mobile().wallet().scrollUntilNationality();
                    test.mobile().wallet().clickExpandNationalityIOS();
                    test.mobile().wallet().scrollUpForBirthDateOnPID();
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_wallet_sd_jwt_ios.yml");
                }
            }
        }
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().successMessageIsDisplayedForIssuer();
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                    test.mobile().wallet().clickExpandVerification();
                    test.mobile().wallet().scrollUntilNationality();
                    test.mobile().wallet().clickExpandVerificationDown();
                    test.mobile().wallet().scrollUntilPlaceOfBirth();
                    test.mobile().wallet().clickExpandVerificationDown();
                    test.mobile().wallet().scrollUpForBirthDateOnPID();
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_data_on_wallet.yml");
                } else if ("PID (SD-JWT)".equalsIgnoreCase(this.credential)) {
                    if ("credential offer".equalsIgnoreCase(this.issuanceMethod)) {
                        test.mobile().wallet().clickExpandVerificationForSDJWT(issuerType);
                        test.mobile().wallet().scrollUntilNationality();
                        test.mobile().wallet().clickExpandVerificationDown();
                        test.mobile().wallet().scrollUntilPlaceOfBirth();
                        test.mobile().wallet().scrollUpForBirthDateOnPID();
                    } else {
                        test.mobile().wallet().clickExpandVerificationForSDJWT(issuerType);
                        test.mobile().wallet().scrollUntilNationality();
                        test.mobile().wallet().clickExpandVerificationDown();
                        test.mobile().wallet().scrollUntilPlaceOfBirth();
                        test.mobile().wallet().scrollUpForBirthDateOnPID();
                    }
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_data_on_wallet_sdjwt.yml");
                } else if ("mDL (MSO Mdoc)".equalsIgnoreCase(credential)) {
                    test.mobile().wallet().clickExpandVerification();
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/mDL/kotlin_data_on_wallet.yml");
                    test.mobile().wallet().clickClose();
                }
            } else {
                if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                    test.mobile().wallet().clickExpandVerificationMSODocIOS(issuerType);
                    test.mobile().wallet().clickExpandNationalityIOS();
                    test.mobile().wallet().clickExpandPlaceOfBirthIOS();
                    test.mobile().wallet().scrollUpForBirthDateOnPID();
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/ios_kotlin_data_on_wallet.yml");
                } else if ("PID (SD-JWT)".equalsIgnoreCase(this.credential)) {
                    if ("credential offer".equalsIgnoreCase(this.issuanceMethod)) {
                        test.mobile().wallet().clickExpandVerificationForSDJWT(issuerType);
                        test.mobile().wallet().scrollUntilNationality();
                        test.mobile().wallet().clickExpandVerificationDown();
                        test.mobile().wallet().scrollUntilPlaceOfBirth();
                        test.mobile().wallet().scrollUpForBirthDateOnPID();
                    } else {
                        test.mobile().wallet().clickExpandVerification();
                        test.mobile().wallet().scrollUntilNationality();
                        test.mobile().wallet().clickExpandVerificationDown();
                        test.mobile().wallet().scrollUntilPlaceOfBirth();
                        test.mobile().wallet().scrollUpForBirthDateOnPID();
                    }
                    if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                        test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_data_on_wallet_sdjwt.yml");
                    } else {
                        test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_data_on_wallet_sdjwt_ios.yml");
                    }
                } else {
                    test.mobile().wallet().clickExpandVerification();
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/mDL/ios_kotlin_data_on_wallet.yml");
                }
            }
        }
    }

    public void clickPreAuthorizationCode() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(WalletElements.clickPreAuthorizationCode)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickPreAuthorizationCode)).click();
        }
    }

    public String getTransactionCode() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            WebDriverWait waitNativeAppTransition =
                    new WebDriverWait(driver, Duration.ofSeconds(2000));

            waitNativeAppTransition.until(
                    d -> driver.getContextHandles().contains("NATIVE_APP")
            );

            String code = null;

            // ==========================================
            // 1. TRY TO FIND TRANSACTION CODE IN NATIVE
            // ==========================================
            try {
                driver.context("NATIVE_APP");

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

                WebElement transactionCode = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                AppiumBy.xpath(
                                        "//android.view.View[@text='Transaction Code']" +
                                                "/following-sibling::android.widget.EditText"
                                )
                        )
                );

                code = transactionCode.getText().trim();

                if (!code.isEmpty()) {
                    System.out.println("Transaction Code found in NATIVE: " + code);
                    return code;
                }

            } catch (Exception e) {
                System.out.println("Transaction Code not found in NATIVE");
            }


            // ==========================================
            // 2. TRY TO FIND TRANSACTION CODE IN WEBVIEW
            // ==========================================
            try {
                String webViewContext = null;

                for (String context : driver.getContextHandles()) {
                    System.out.println("Available Context: " + context);

                    if (context.contains("WEBVIEW")) {
                        webViewContext = context;
                        break;
                    }
                }

                if (webViewContext == null) {
                    throw new RuntimeException("No WEBVIEW context found");
                }

                driver.context(webViewContext);

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));

                WebElement transactionCode = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector("input[name='tx_code']")
                        )
                );

                code = transactionCode.getAttribute("value").trim();

                System.out.println("Transaction Code found in WEBVIEW: " + code);

                return code;

            } catch (Exception e) {
                throw new RuntimeException(
                        "Transaction Code was not found in NATIVE_APP or WEBVIEW",
                        e
                );

            } finally {
                // Always return to native context
                try {
                    driver.context("NATIVE_APP");
                } catch (Exception e) {
                    System.out.println("Could not switch back to NATIVE_APP");
                }
            }
        } else {
            IOSDriver driver =
                    (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            WebElement transactionCode = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            AppiumBy.xpath(
                                    "//XCUIElementTypeOther[@name='Transaction Code']" +
                                            "/following-sibling::XCUIElementTypeTextField"
                            )
                    )
            );

            String code = transactionCode.getAttribute("value");

            System.out.println("Transaction Code: " + code);

            return code;
        }
    }

    public void selectPIDDeferred() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            String nativeContext = driver.getContext();

            try {
                String webviewContext = null;
                for (int i = 0; i < 20 && webviewContext == null; i++) {
                    for (String ctx : driver.getContextHandles()) {
                        if (!ctx.startsWith("WEBVIEW")) {
                            continue;
                        }
                        try {
                            driver.context(ctx);
                            Object href = ((JavascriptExecutor) driver).executeScript("return location.href");
                            String url = href == null ? "" : href.toString();
                            if (!url.isEmpty() && !url.startsWith("chrome-native://")) {
                                webviewContext = ctx;
                                break;
                            }
                        } catch (Exception e) {
                            // try next context
                        }
                    }
                    if (webviewContext == null) {
                        Thread.sleep(500);
                    }
                }

                if (webviewContext != null) {
                    driver.context(webviewContext);
                }

                WebElement checkbox = new WebDriverWait(driver, Duration.ofSeconds(15)).until(
                        ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector(
                                        "input[name='eu.europa.ec.eudi.pid_mdoc_deferred']"
                                )
                        )
                );

                if (!checkbox.isSelected()) {
                    checkbox.click();
                }

            } finally {
                driver.context(nativeContext);
            }
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.selectPIDPythonDeferred)).click();
        }
    }

    public void accessingIssuerType(String issuerType) {
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().issuer().kotlinIssuerService();
        } else {
            test.mobile().issuer().issuerService();
            test.mobile().issuer().clickissuerService();
            test.mobile().issuer().requestCredentialsPageIsDisplayed();
        }
    }

    public void deliverDeferredToWallet(String issuerType) throws InterruptedException {
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().issuer().selectPIDDeferredKotlin();
            test.mobile().issuer().scrollUntilGenerate();
            test.mobile().issuer().clickGenerate();
            test.mobile().issuer().issueCredentialsPageIsDisplayed();
            test.mobile().issuer().clickWalletLink();
            if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                test.mobile().wallet().clickOpenNew();
            }
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().continueToTrustSite();
            }
        } else {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().issuer().ensureIssuerCredentialsPageInChrome();
            } else {
                test.mobile().issuer().scrollUntilPidIssuer();
            }
            test.mobile().issuer().selectPIDDeferred();
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().issuer().submitDeferredCredentialSelection();
            } else {
                test.mobile().issuer().scrollUntilFindSubmitIssuer();
                test.mobile().issuer().clickSubmitButton();
            }
            test.mobile().issuer().qrCodeIsDisplayed();
            test.mobile().issuer().clickUseEudiwPidDeferred();
            if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                test.mobile().wallet().clickOpenNew();
            }
        }
    }

    public void ensureIssuerCredentialsPageInChrome() throws InterruptedException {
        AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

        driver.activateApp("com.android.chrome");

        String webviewContext = null;
        for (int i = 0; i < 20; i++) {
            if (driver.getContextHandles().contains("WEBVIEW_chrome")) {
                webviewContext = "WEBVIEW_chrome";
                break;
            }
            Thread.sleep(500);
        }
        if (webviewContext == null) {
            throw new io.appium.java_client.NoSuchContextException(
                    "WEBVIEW_chrome never attached after launching Chrome directly.");
        }

        driver.context(webviewContext);
        try {
            driver.get(test.envDataConfig().getPythonUrl());

            JavascriptExecutor js = (JavascriptExecutor) driver;
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
                    Boolean.TRUE.equals(js.executeScript("return document.readyState === 'complete'")));

            Object credentialOfferHref = js.executeScript(
                    "var a = document.querySelector('a[href*=\"credential_offer\"]'); return a ? a.href : null;");
            if (credentialOfferHref == null) {
                throw new NoSuchElementException(
                        "No credential_offer link found on issuer homepage: " + js.executeScript("return location.href"));
            }

            driver.get(credentialOfferHref.toString());

            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
                    Boolean.TRUE.equals(js.executeScript("return document.readyState === 'complete'")));
        } finally {
            driver.context("NATIVE_APP");
        }
    }

    public void submitDeferredCredentialSelection() throws InterruptedException {
        AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
        String nativeContext = driver.getContext();

        try {
            String webviewContext = null;
            for (int i = 0; i < 20 && webviewContext == null; i++) {
                for (String ctx : driver.getContextHandles()) {
                    if (!ctx.startsWith("WEBVIEW")) {
                        continue;
                    }
                    try {
                        driver.context(ctx);
                        Object href = ((JavascriptExecutor) driver).executeScript("return location.href");
                        String url = href == null ? "" : href.toString();
                        if (!url.isEmpty() && !url.startsWith("chrome-native://")) {
                            webviewContext = ctx;
                            break;
                        }
                    } catch (Exception e) {
                        // try next context
                    }
                }
                if (webviewContext == null) {
                    Thread.sleep(500);
                }
            }
            if (webviewContext == null) {
                throw new io.appium.java_client.NoSuchContextException(
                        "No navigated WEBVIEW context found for submitting the credential selection.");
            }

            driver.context(webviewContext);

            JavascriptExecutor js = (JavascriptExecutor) driver;

            String findSubmitExpr = """
                    (function() {
                        var btns = [...document.querySelectorAll('button, input[type="submit"]')];
                        return btns.find(b => (b.innerText || b.value || '').trim().toLowerCase() === 'submit') || null;
                    })()
                    """;

            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
                    js.executeScript("return " + findSubmitExpr) != null);

            js.executeScript("var b = " + findSubmitExpr + "; if (b) { b.scrollIntoView({block:'center'}); }");

            js.executeScript(
                    "var b = " + findSubmitExpr + "; if (b) { b.click(); return true; } return false;");
        } finally {
            driver.context(nativeContext);
        }
    }

    public void issuanceInformation(String issuerType) throws InterruptedException {
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().clickAddButton();
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().issuer().signInUser();
            test.mobile().issuer().fillLoginForm();
            }
        }else{
            test.mobile().wallet().defferedIsDisplayed(issuerType);
        }
    }

    public void aTrasactionCodeGenerated() {
        test.mobile().issuer().qrCodeIsDisplayed();
        String code = test.mobile().issuer().getTransactionCode();
        test.setTransactionCode(code); // <-- store it for later steps
        System.out.println("Stored transaction code: " + code);
    }
}
