package eu.europa.eudi.pages;

import eu.europa.eudi.data.Literals;
import eu.europa.eudi.elements.android.VerifierElements;
import eu.europa.eudi.utils.MobileActionsUtils;
import eu.europa.eudi.utils.TestSetup;
import eu.europa.eudi.utils.WaitsActionsUtils;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.junit.Assert;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.awt.Robot;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static org.junit.Assert.fail;

public class Verifier {
    TestSetup test;
    public File capturedScreenFile;
    public String issuerType;
    public String credential;
    public String selectiveDisclosure;

    public Verifier(TestSetup test) {
        this.test = test;
    }

    public void clickNext() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickNextForVerifier)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickNext)).click();
        }
    }

    public void chooseWallet() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.chooseWallet)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.chooseWallet)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOpen)).click();
        }
    }

    public void chooseWalletOnWeb() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.chooseWalletOnWeb)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.chooseWallet)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOpen)).click();
        }
    }

    public void viewDataPage() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WaitsActionsUtils.waitForExactText(
                    eu.europa.eudi.elements.android.VerifierElements.dataSharingRequestPage,
                    Literals.Verifier.DATA_SHARING_REQUEST.label,
                    driver,
                    50
            );
            String headerText = driver.findElement(
                    eu.europa.eudi.elements.android.VerifierElements.dataSharingRequestPage
            ).getText().trim();
            Assert.assertEquals(Literals.Verifier.DATA_SHARING_REQUEST.label, headerText);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.viewDataPageOnWallet)).getText();
            Assert.assertEquals(Literals.Verifier.DATA_SHARING_REQUEST.label, pageHeader);
        }
    }

    public void appOpensSuccessfully() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.appOpensSuccessfully)).getText();
            Assert.assertEquals(Literals.Verifier.APP_OPEN_SUCCESSFULLY.label, pageHeader);
        }
    }

    public void scrollUntilNext() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true))" +
                            ".setAsVerticalList()" +
                            ".flingForward()" +
                            ".setMaxSearchSwipes(150)" +
                            ".scrollIntoView(new UiSelector().text(\"Next\"))"
            ));
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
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
        }
    }

    public void launchSafari() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            try {
                try {
                    driver.terminateApp("eu.europa.ec.euidi");
                } catch (Exception e) {
                }
                driver.activateApp("com.apple.mobilesafari");
                WebDriverWait waitNativeAppTransition = new WebDriverWait(driver, Duration.ofSeconds(2000));
                waitNativeAppTransition.until(d -> driver.getContextHandles().contains("NATIVE_APP"));
                driver.context("NATIVE_APP");
            } catch (Exception e) {
                throw new RuntimeException("Failed to launch Safari", e);
            }
        }
    }

    public void insertPIN2() {
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            String fullPin = test.envDataConfig().getPin();
            char secondDigit = fullPin.charAt(1);
            char thirdDigit = fullPin.charAt(2);
            char fourthDigit = fullPin.charAt(3);
            char fifthDigit = fullPin.charAt(4);
            char sixthDigit = fullPin.charAt(5);
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield1Ver).click();
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield2Ver).sendKeys(String.valueOf(secondDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield3Ver).sendKeys(String.valueOf(thirdDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield4Ver).sendKeys(String.valueOf(fourthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield5Ver).sendKeys(String.valueOf(fifthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield6Ver).sendKeys(String.valueOf(sixthDigit));
        }
    }

    public void walletResponded() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.walletResponded)).getText();
            Assert.assertEquals(Literals.Verifier.WALLET_RESPONDED.label, pageHeader);
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.walletResponded)).getText();
            Assert.assertEquals(Literals.Verifier.WALLET_RESPONDED.label, pageHeader);
        }
    }

    public void chooseWalletPageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.chooseWalletPageDisplayed)).getText();
            Assert.assertEquals(Literals.Verifier.CHOOSE_WALLET_DISPLAYED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.chooseWalletPageDisplayed)).getText();
            Assert.assertEquals(Literals.Verifier.CHOOSE_WALLET_DISPLAYED.label, pageHeader);
        }
    }

    public void captureScreen() {
        WebDriver driver;

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            driver = test.mobileWebDriverFactory().getDriverAndroid();
        } else {
            driver = test.mobileWebDriverFactory().getDriverIos();
        }

        if (driver == null) {
            throw new RuntimeException("Driver is null.");
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("img[src^='data:image/png']")));
        } catch (Exception e) {
            System.out.println("Warning: Stability element not found.");
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File screenshotsDir = new File("screenshots");
        if (!screenshotsDir.exists()) {
            screenshotsDir.mkdirs();
        }
        File destFile = new File(screenshotsDir, timestamp + "_verifier.png");

        int maxRetries = 3;
        int attempts = 0;
        boolean success = false;

        while (attempts < maxRetries && !success) {
            try {
                File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

                Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                if (destFile.exists() && destFile.length() > 0) {
                    success = true;
                } else {
                    attempts++;
                }
            } catch (Exception e) {
                attempts++;
                if (attempts >= maxRetries) {
                    throw new RuntimeException("Screenshot failed after " + maxRetries + " attempts: " + e.getMessage(), e);
                }
            }
        }

        if (success) {
            this.capturedScreenFile = destFile;
        } else {
            throw new RuntimeException("Failed to capture a non-empty screenshot.");
        }
    }

    public File getCapturedScreenFile() {
        return capturedScreenFile;
    }

    public void appOpensSuccessfullyOnWeb() {
        String pageHeader = test.webWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.appOpensSuccessfullyOnWeb)).getText();
        Assert.assertEquals(Literals.Verifier.APP_OPEN_SUCCESSFULLY.label, pageHeader);
    }

    public void scrollUntilNextOnWeb() {
        WebDriver driver = test.webWebDriverFactory().getDriverWeb();
        WebDriverWait wait = test.webWebDriverFactory().getWait();

        By nextCandidates = By.xpath("//button[.//*[normalize-space(.)='Next'] or normalize-space(.)='Next']");

        try {
            WebElement btn = wait.until(d -> {
                List<WebElement> buttons = d.findElements(nextCandidates);

                for (int i = 0; i < buttons.size(); i++) {
                    WebElement b = buttons.get(i);
                    try {
                        String disabled = b.getAttribute("disabled");
                        String ariaDisabled = b.getAttribute("aria-disabled");
                        boolean displayed = b.isDisplayed();
                        boolean enabled = b.isEnabled();

                        if (displayed) {
                            ((JavascriptExecutor) d).executeScript(
                                    "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", b
                            );
                        }

                        boolean reallyEnabled =
                                (disabled == null) &&
                                        (ariaDisabled == null || ariaDisabled.equalsIgnoreCase("false"));

                        if (displayed && reallyEnabled) return b;

                    } catch (StaleElementReferenceException ignored) {
                    }
                }
                return null;
            });

            try {
                btn.click();
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            }

        } catch (TimeoutException e) {
            throw e;
        }
    }

    public void scrollUntilSubmitOnWeb() {
        WebDriver driver = test.webWebDriverFactory().getDriverWeb();
        WebDriverWait wait = test.webWebDriverFactory().getWait();

        By nextCandidates = By.xpath("//button[.//*[normalize-space(.)='Submit'] or normalize-space(.)='Submit']");

        try {
            WebElement btn = wait.until(d -> {
                List<WebElement> buttons = d.findElements(nextCandidates);

                for (int i = 0; i < buttons.size(); i++) {
                    WebElement b = buttons.get(i);
                    try {
                        String disabled = b.getAttribute("disabled");
                        String ariaDisabled = b.getAttribute("aria-disabled");
                        boolean displayed = b.isDisplayed();
                        boolean enabled = b.isEnabled();

                        if (displayed) {
                            ((JavascriptExecutor) d).executeScript(
                                    "arguments[0].scrollIntoView({block:'center', inline:'nearest'});", b
                            );
                        }

                        boolean reallyEnabled =
                                (disabled == null) &&
                                        (ariaDisabled == null || ariaDisabled.equalsIgnoreCase("false"));

                        if (displayed && reallyEnabled) return b;

                    } catch (StaleElementReferenceException ignored) {
                    }
                }
                return null;
            });

            try {
                btn.click();
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            }

        } catch (TimeoutException e) {
            throw e;
        }
    }

    public void assertQrCodeIsVisible() {
        WebDriverWait wait = test.webWebDriverFactory().getWait();

        By qrCanvas = By.xpath("//qrcode//canvas");
        WebElement canvas = wait.until(
                ExpectedConditions.visibilityOfElementLocated(qrCanvas)
        );
        Assert.assertTrue("QR Code canvas is not displayed", canvas.isDisplayed());
    }

    public void pidIsDisplayedOnWeb() {
        String pageHeader = test.webWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.pidIdDisplayedOnWeb)).getText();
        Assert.assertEquals(Literals.Verifier.PID_IS_DISPLAYED_ON_WEB.label, pageHeader);
    }

    public void mdlIsDisplayedOnWeb() {
        String pageHeader = test.webWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.mdlIdDisplayedOnWeb)).getText();
        Assert.assertEquals(Literals.Verifier.MDL_IS_DISPLAYED_ON_WEB_KOTLIN.label, pageHeader);
    }

    public void uriMethodIsDisplayed() {
        String pageHeader = test.webWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.uriMethodIdDisplayedOnWeb)).getText();
        Assert.assertEquals(Literals.Verifier.URI_METHOD_IS_DISPLAYED_ON_WEB.label, pageHeader);
    }

    public void captureScreenOnWeb() {
        WebDriver driver = test.webWebDriverFactory().getDriverWeb();
        WebDriverWait wait = test.webWebDriverFactory().getWait();

        if (driver == null) {
            throw new RuntimeException("Web driver is null. Cannot capture QR.");
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

        File screenshotsDir = new File("screenshots");
        if (!screenshotsDir.exists()) {
            screenshotsDir.mkdirs();
        }

        File destFile = new File(screenshotsDir, timestamp + "_verifier.png");

        try {
            By qrContainerSelector = By.cssSelector(".vc-verifiable-credential");

            WebElement container = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(qrContainerSelector)
            );

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});",
                    container
            );

            WebElement canvas = wait.until(d -> {
                try {
                    WebElement c = container.findElement(
                            By.cssSelector("qrcode canvas")
                    );
                    return c.isDisplayed() ? c : null;
                } catch (Exception e) {
                    return null;
                }
            });

            // Wait until canvas has dimensions
            wait.until(d -> {
                Long width = ((Number) ((JavascriptExecutor) d).executeScript(
                        "return arguments[0].width;", canvas
                )).longValue();

                Long height = ((Number) ((JavascriptExecutor) d).executeScript(
                        "return arguments[0].height;", canvas
                )).longValue();

                return width > 0 && height > 0;
            });

            // Export canvas directly as PNG
            String dataUrl = (String) ((JavascriptExecutor) driver).executeScript(
                    "return arguments[0].toDataURL('image/png');",
                    canvas
            );

            if (dataUrl == null || !dataUrl.startsWith("data:image/png;base64,")) {
                throw new RuntimeException("Canvas did not return a valid PNG.");
            }

            String base64 = dataUrl.substring(dataUrl.indexOf(',') + 1);

            byte[] imageBytes = Base64.getDecoder().decode(base64);

            Files.write(destFile.toPath(), imageBytes);

            if (!destFile.exists() || destFile.length() == 0) {
                throw new RuntimeException(
                        "Generated QR image is empty: " + destFile.getAbsolutePath()
                );
            }

            System.out.println("QR image saved: " + destFile.getAbsolutePath());

            this.capturedScreenFile = destFile;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to capture QR image at: " + destFile.getAbsolutePath(), e);
        }
    }

    public void scrollUntilSumbit() {

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true))" +
                            ".setAsVerticalList()" +
                            ".flingForward()" +
                            ".setMaxSearchSwipes(50)" +
                            ".scrollIntoView(new UiSelector().text(\"Submit\"))"
            ));
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            int i = 1;
            while (i < 5) {
                Map<String, Object> params = new HashMap<>();
                params.put("direction", "up");
                driver.executeScript("mobile: swipe", params);
                i++;
            }
        }
    }

    public void clickSubmit() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickSubmit)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickSubmit)).click();
        }
    }

    public void selectSpecificAttributesOnVerifier(String credential) {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickData)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectAttributes)).click();
            WebElement dropdown = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.specificAttributes));
            Dimension dropdownSize = dropdown.getSize();
            MobileActionsUtils.tapActionOffSet(dropdown, dropdownSize.getWidth() / 2, dropdownSize.getHeight() / 3);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickFormat)).click();
            if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
                WebElement dropdown2 = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.msoMdoc));
                Dimension dropdownSize2 = dropdown2.getSize();
                MobileActionsUtils.tapActionOffSet(dropdown2, dropdownSize2.getWidth() / 2, dropdownSize2.getHeight() / 3);
            } else {
                WebElement dropdown2 = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.msoMdoc));
                Dimension dropdownSize2 = dropdown2.getSize();
                MobileActionsUtils.tapActionOffSet(dropdown2, dropdownSize2.getWidth() / 2, dropdownSize2.getHeight() * 2 / 3);
            }
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.clickPersonIdentificationData)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.selectAttributesBy)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.specificAttributesMdl)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickFormat)).click();
            if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
                test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.msoMdoc)).click();
            } else {
                test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.sdJwt)).click();
            }
        }
    }

    public void selectAttributes() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectAttributeButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.selectAttributeButton)).click();
        }
    }

    public void selectAttributesSecond() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectAttributeButtonSecond)).click();
        } else {

            WebElement button = test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(
                            eu.europa.eudi.elements.ios.VerifierElements.selectAttributeButtonSecond));

            System.out.println("Button displayed: " + button.isDisplayed());
            System.out.println("Button enabled: " + button.isEnabled());

            if (button.isDisplayed() && button.isEnabled()) {
                System.out.println("Button is clickable. Attempting to click...");
                button.click();
                System.out.println("Click command completed.");
            } else {
                System.out.println("Button is not clickable.");
            }

            ((JavascriptExecutor) test.mobileWebDriverFactory().getDriverIos())
                    .executeScript("mobile: tap", Map.of(
                            "elementId", ((RemoteWebElement) button).getId(),
                            "x", button.getSize().getWidth() / 2,
                            "y", button.getSize().getHeight() / 2
                    ));
        }
    }

    public void clickSpecificAttributes() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectFirstAttribute)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectSecondAttribute)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectThirdAttribute)).click();
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
            List<WebElement> switches = wait.until(d ->
                    driver.findElements(AppiumBy.className("XCUIElementTypeSwitch"))
            );
            for (int i = 0; i < 3; i++) {
                switches = driver.findElements(AppiumBy.className("XCUIElementTypeSwitch"));
                WebElement el = switches.get(i);
                wait.until(ExpectedConditions.visibilityOf(el));
                wait.until(ExpectedConditions.elementToBeClickable(el));

                el.click();
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(40));
        }
    }

    public void clickSpecificAttributesSecond() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectFirstAttributeSecond)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectSecondAttributeSecond)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectThirdAttributeSecond)).click();
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));
            List<WebElement> switches = wait.until(d ->
                    driver.findElements(AppiumBy.className("XCUIElementTypeSwitch"))
            );
            for (int i = 0; i < 3; i++) {
                switches = driver.findElements(AppiumBy.className("XCUIElementTypeSwitch"));
                WebElement el = switches.get(i);
                wait.until(ExpectedConditions.visibilityOf(el));
                wait.until(ExpectedConditions.elementToBeClickable(el));

                el.click();
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(40));
        }
    }

    public void clickSelect() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickSelectAttributes)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickSelectAttributes)).click();
        }
    }

    public void clickViewContent() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickViewContent)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickViewContent)).click();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(100));
        }
    }

    public void clickViewContentOnWeb() {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickViewContentOnWeb)).click();
    }

    public void selectSpecificAttributesForMdl() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickDataMdl)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectAttributesMdl)).click();
            WebElement dropdown = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.specificAttributesMdl));
            Dimension dropdownSize = dropdown.getSize();
            MobileActionsUtils.tapActionOffSet(dropdown, dropdownSize.getWidth() / 2, dropdownSize.getHeight() / 3);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickFormatMdl)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.msoMdocMdl)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickDataMdl)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.selectAttributesMdl)).click();
            WebElement dropdown = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.specificAttributesMdl));
            Dimension dropdownSize = dropdown.getSize();
            MobileActionsUtils.tapActionOffSet(dropdown, dropdownSize.getWidth() / 2, dropdownSize.getHeight() / 3);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickFormatMdl)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.msoMdocMdl)).click();
        }
    }

    public void walletRespondedMdlKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.walletRespondedMdlKotlin)).getText();
            Assert.assertEquals(Literals.Verifier.WALLET_RESPONDED_MDL_KOTLIN.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.walletRespondedMdlKotlin)).getText();
            Assert.assertEquals(Literals.Verifier.WALLET_RESPONDED_MDL_KOTLIN.label, pageHeader);
        }
    }

    public void selectSpecificAttributesOnWebForMdl() {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickDataOnWebForMdl)).click();
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectAttributesOnWebForMdl)).click();
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.firstAttributeSpecificOnWebForMdl)).click();
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickFormatOnWebForMdl)).click();
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.msoMdocOnWebForMdl)).click();
    }

    public void selectSpecificAttributesOnWebForPID(String credential) {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickDataOnWebForPID)).click();
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.selectAttributesOnWebForPID)).click();
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.firstAttributeSpecificOnWebForPID)).click();
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickFormatOnWebForPID)).click();
        if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
            WebDriverWait wait = test.webWebDriverFactory().getWait();

            test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.msoMdocOnWebForPID)).click();
        } else if ("PID (SD-JWT)".equalsIgnoreCase(credential)) {
            test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.sdJwtOnWebForPID)).click();
        }
    }

    public void clickSpecificAttributesButtonForMdl() {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickSpecificAttributesButtonForMdlOnWeb)).click();
    }

    public void clickSpecificAttributesButtonForPID() {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickSpecificAttributesButtonForPIDOnWeb)).click();
    }

    public void selectSpecificAttributesOnWeb() {
        for (int i = 0; i < 3; i++) {
            try {
                By attributeLocator = By.xpath("//label[@for='mat-mdc-checkbox-" + i + "-input']");
                test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(attributeLocator)).click();
            } catch (Exception e) {
                System.out.println("Could not click attribute " + i + ", continuing...");
            }
        }
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(By.xpath("//button[.//span[normalize-space()='Select']]"))).click();
    }

    public void selectSpecificAttributesOnWebMdl() {
        for (int i = 0; i < 1; i++) {
            try {
        By attributeLocator1 = By.xpath("//label[@for='mat-mdc-checkbox-" + 24 + "-input']");
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(attributeLocator1)).click();
        By attributeLocator2 = By.xpath("//label[@for='mat-mdc-checkbox-" + 25 + "-input']");
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(attributeLocator2)).click();
        By attributeLocator3 = By.xpath("//label[@for='mat-mdc-checkbox-" + 26 + "-input']");
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(attributeLocator3)).click();
        AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));
            } catch (Exception e) {
                System.out.println("Could not click attribute " + i + ", continuing...");
            }
        }
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(By.xpath("//button[.//span[normalize-space()='Select']]"))).click();
    }

    public void walletRespondedOnWebforMdlKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.webWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.walletRespondedWebMdlKotlin)).getText();
            Assert.assertEquals(Literals.Verifier.WALLET_RESPONDED_MDL_KOTLIN.label, pageHeader);
        }
    }

    public void clickCloseOnVerifierWeb() {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickCloseVerifierOnWeb)).click();
    }

    public void checkTheResponse() {
        WebDriverWait wait = test.webWebDriverFactory().getWait();

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    eu.europa.eudi.elements.android.VerifierElements.walletRespondedWebMdlKotlin
            ));

            wait.until(ExpectedConditions.elementToBeClickable(
                    eu.europa.eudi.elements.android.VerifierElements.clickViewContentOnWeb
            )).click();

        } catch (TimeoutException e) {
            test.webWebDriverFactory().getDriverWeb().navigate().refresh();
            test.web().verifier().walletRespondedOnWebforMdlKotlin();
            test.web().verifier().clickViewContentOnWeb();
        }
    }

    public void verifyCredential(String status) {
        if ("failed".equalsIgnoreCase(status)) {
            fail("Credential verification failed as per test input.");
        }
        if ("passed".equalsIgnoreCase(status)) {
            System.out.println("Credential verification passed as per test input.");
        }
    }

    public void verifierVerifyCredential(String presentationScenario, String selectiveDisclosure, String issuerType, String credential) {
        this.credential = credential;
        this.selectiveDisclosure = selectiveDisclosure;
        this.issuerType = issuerType;
        if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
            switch (presentationScenario.toLowerCase()) {
                case "same device":
                    test.mobile().wallet().clickClose();
                    test.mobile().verifier().walletResponded();
                    test.mobile().verifier().clickViewContent();
                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/data_on_verifier_from_wallet.yml");
                        }
                    } else {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_data_on_verifier_from_wallet.yml");
                        }
                    }
                    break;
                case "cross device":
                    test.mobile().wallet().clickClose();
                    test.web().verifier().clickViewContentOnWeb();
                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePageOnWeb("testdata/PID/data_on_verifier_from_wallet.yml");
                        }
                    } else {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePageOnWeb("testdata/PID/kotlin_data_on_verifier_from_wallet.yml");
                        }
                    }
                    test.web().verifier().clickCloseOnVerifierWeb();
                    test.webWebDriverFactory().quitDriverWeb();
                    break;
            }
        } else if ("PID (SD-JWT)".equalsIgnoreCase(credential)) {
            switch (presentationScenario.toLowerCase()) {
                case "same device":
                    test.mobile().wallet().clickClose();
                    test.mobile().verifier().walletRespondedSdJwt();
                    test.mobile().verifier().clickViewContent();
                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/data_on_verifier_from_wallet_sdjwt.yml");
                        }
                    } else {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_data_on_verifier_from_wallet_sdjwt.yml");
                        }
                    }
                    break;
                case "cross device":
                    test.mobile().wallet().clickClose();
                    test.web().verifier().clickViewContentOnWeb();
                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePageOnWeb("testdata/PID/data_on_verifier_from_wallet_sdjwt.yml");
                        }
                    } else {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePageOnWeb("testdata/PID/kotlin_data_on_verifier_from_wallet_sdjwt.yml");
                        }
                    }
                    test.web().verifier().clickCloseOnVerifierWeb();
                    test.webWebDriverFactory().quitDriverWeb();
                    break;
            }
        } else if ("mDL (MSO Mdoc)".equalsIgnoreCase(credential)) {
            switch (presentationScenario.toLowerCase()) {
                case "same device":
                    test.mobile().wallet().clickClose();
                    test.mobile().verifier().walletRespondedMdlKotlin();
                    test.mobile().verifier().clickViewContent();
                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/mDL/data_on_verifier_from_wallet.yml");
                        }
                    } else {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/mDL/kotlin_data_on_verifier_from_wallet.yml");
                        }
                    }
                    break;
                case "cross device":
                    test.mobile().wallet().clickClose();
                    test.web().verifier().checkTheResponse();
                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePageOnWeb("testdata/mDL/data_on_verifier_from_wallet.yml");
                        }
                    } else {
                        if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePageOnWeb("testdata/mDL/kotlin_data_on_verifier_from_wallet.yml");
                        }
                    }
                    test.web().verifier().clickCloseOnVerifierWeb();
                    test.webWebDriverFactory().quitDriverWeb();
                    break;
            }
        }
    }

    private void walletRespondedSdJwt() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.walletRespondedSdJwt)).getText();
            Assert.assertEquals(Literals.Verifier.WALLET_RESPONDED_SDJWT.label, pageHeader);
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.walletRespondedSdJwt)).getText();
            Assert.assertEquals(Literals.Verifier.WALLET_RESPONDED_SDJWT.label, pageHeader);
        }
    }

    public void clickContinue() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickContinue)).click();
        } else {
            //nothing for ios
        }
    }

    public void clickViaDcApi() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickViaDcApi)).click();
    }

    public void verifierAsksPermissionToProceed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.verifierAsksPermision)).getText();
            Assert.assertEquals(Literals.Verifier.VERIFIER_ASKS_PERMISION.label, pageHeader);
        } else {
            //nothing for ios
        }
    }

    public void noAttestationFound() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.noAttestationFound)).getText();
            String normalizedPageHeader = pageHeader.replace('’', '\'');
            String normalizedExpected = Literals.Verifier.NO_ATTESTATION_FOUND.label.replace('’', '\'');
            Assert.assertEquals(normalizedExpected, normalizedPageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.noAttestationFound)).getText();
            Assert.assertEquals(Literals.Verifier.NO_ELIGIBLE_IDS_FOUND.label, pageHeader);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickClose)).click();
        }
    }

    public void clickClose() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickClose)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickCloseAfterNoFinding)).click();
        }
    }

    public void clickBack() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.clickBack)).click();
        } else {
            //nothing for ios
        }
    }

    public void refreshVerifierPage() {
        String url = test.envDataConfig().getVerifierUrl();
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            Map<String, Object> deepLinkArgs = new HashMap<>();
            deepLinkArgs.put("url", url);
            deepLinkArgs.put("package", "com.android.chrome");
            driver.executeScript("mobile:deepLink", deepLinkArgs);
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.get(url);
        }
    }

    public void listedAttestationDetails(String issuerType) {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.credentialType)).getText();
            if (issuerType.equalsIgnoreCase("Python")) {
                Assert.assertEquals(Literals.Verifier.CREDENTIAL_TYPE.label, pageHeader);
            } else {
                Assert.assertEquals(Literals.Verifier.CREDENTIAL_TYPE_KOTLIN.label, pageHeader);
            }
            String pageHeader2 = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.VerifierElements.walletUnit)).getText();
            Assert.assertEquals(Literals.Verifier.WALLET_UNIT.label, pageHeader2);
        } else {
            //nothing for ios
        }
    }

    public void clickAgreeAndContinue() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(VerifierElements.agreeAndContinue)).click();
        } else {
//nothing for ios
        }
    }

    public void openVerifierOnDesktopBrowser() {
        test.webWebDriverFactory().startWebDriverSession();
        String url = test.envDataConfig().getVerifierUrl();
        test.webWebDriverFactory().getDriverWeb().get(url);
        appOpensSuccessfullyOnWeb();
    }

    public void startDcApiFlowOnDesktopBrowser(String credential) {
        selectSpecificAttributesOnWebForPID(credential);
        scrollUntilNextOnWeb();
        pidIsDisplayedOnWeb();
        clickSpecificAttributesButtonForPID();
        selectSpecificAttributesOnWeb();
        scrollUntilNextOnWeb();
        uriMethodIsDisplayed();
        clickViaDcApiOnWeb();
        scrollUntilSubmitOnWeb();
        acceptNativeChromeDialogWithEnterKey();
    }

    private void acceptNativeChromeDialogWithEnterKey() {
        try {
            WebDriver driver = test.webWebDriverFactory().getDriverWeb();
            driver.manage().window().maximize();
            Thread.sleep(1500);

            org.openqa.selenium.Point position = driver.manage().window().getPosition();
            org.openqa.selenium.Dimension size = driver.manage().window().getSize();

            Robot robot = new Robot();
            robot.mouseMove(position.getX() + size.getWidth() / 2, position.getY() + 10);
            robot.mousePress(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseRelease(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
            Thread.sleep(300);

            robot.keyPress(java.awt.event.KeyEvent.VK_ENTER);
            robot.keyRelease(java.awt.event.KeyEvent.VK_ENTER);
        } catch (Exception e) {
            throw new RuntimeException("Failed to accept native Chrome Digital Credentials dialog via Robot", e);
        }
    }

    public void captureNativeQrScreenshot() {
        try {
            WebDriver driver = test.webWebDriverFactory().getDriverWeb();
            driver.manage().window().maximize();
            Thread.sleep(1500);

            org.openqa.selenium.Point position = driver.manage().window().getPosition();
            org.openqa.selenium.Dimension size = driver.manage().window().getSize();
            Rectangle windowRect = new Rectangle(position.getX(), position.getY(), size.getWidth(), size.getHeight());

            Robot robot = new Robot();
            BufferedImage screenCapture = robot.createScreenCapture(windowRect);

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            File screenshotsDir = new File("screenshots");
            if (!screenshotsDir.exists()) {
                screenshotsDir.mkdirs();
            }
            File destFile = new File(screenshotsDir, timestamp + "_dc_api_qr.png");
            ImageIO.write(screenCapture, "png", destFile);

            this.capturedScreenFile = destFile;
        } catch (Exception e) {
            throw new RuntimeException("Failed to capture native Digital Credentials QR screenshot", e);
        }
    }

    public void clickViaDcApiOnWeb() {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.VerifierElements.clickViaDcApiOnWeb)).click();
    }

    public void scrollUntilDeviceRequest() {
        IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
        for (int i = 0; i < 15; i++) {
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

    public void clickDeviceRequest() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickDeviceRequest)).click();
    }

    public void chooseSecond() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.chooseSecond)).click();
    }

    public void clickMandatoryDataElements() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickMandatoryDataElements)).click();
    }

    public void scrollUpUntilPid() {
        IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

        Dimension size = driver.manage().window().getSize();

        int startX = size.width / 2;
        int startY = (int) (size.height * 0.3);
        int endY = (int) (size.height * 0.8);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        for (int i = 0; i < 5; i++) {

            Sequence swipe = new Sequence(finger, 1);

            swipe.addAction(finger.createPointerMove(
                    Duration.ZERO,
                    PointerInput.Origin.viewport(),
                    startX, startY
            ));

            swipe.addAction(finger.createPointerDown(
                    PointerInput.MouseButton.LEFT.asArg()
            ));

            swipe.addAction(finger.createPointerMove(
                    Duration.ofMillis(700),
                    PointerInput.Origin.viewport(),
                    startX, endY
            ));

            swipe.addAction(finger.createPointerUp(
                    PointerInput.MouseButton.LEFT.asArg()
            ));

            driver.perform(Collections.singletonList(swipe));

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void clickPersonalId() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickPersonalId)).click();
    }

    public void verifierResponded() {
        String pageHeader2 = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.VerifierElements.multipazVerifierResponded)).getText();
        Assert.assertEquals(Literals.Verifier.VERFIER_RESPONDED.label, pageHeader2);
    }

    public void clickSubmitOnWeb() {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.VerifierElements.clickSubmitOnWeb)).click();
    }

    public void clickNextOnWeb() {
        test.webWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(By.xpath("//button[.//span[normalize-space()='Next']]"))).click();
    }
}