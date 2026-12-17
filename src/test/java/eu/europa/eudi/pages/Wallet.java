package eu.europa.eudi.pages;

import eu.europa.eudi.data.Literals;
import eu.europa.eudi.data.yml.FormYml;
import eu.europa.eudi.elements.android.IssuerElements;
import eu.europa.eudi.elements.android.WalletElements;
import eu.europa.eudi.utils.MobileActionsUtils;
import eu.europa.eudi.utils.TestSetup;
import eu.europa.eudi.utils.WalletActionsUtils;
import eu.europa.eudi.utils.yaml.YmlLoader;
import eu.europa.eudi.utils.config.EnvDataConfig;
import io.appium.java_client.*;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.ios.IOSDriver;
import org.junit.Assert;
import org.junit.Assume;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import com.google.common.collect.ImmutableMap;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Wallet {

    public String selectiveDisclosure;
    public String issuerType;
    public String credential;
    public String pin;
    TestSetup test;
    EnvDataConfig envDataConfig;

    public Wallet(TestSetup test) {
        this.test = test;
    }

    /**
     * Extracts the host (without scheme) from the configured kotlin issuer URL,
     * e.g. "https://issuer-backend.eudiw.dev/issuer/credentialsOffer/generate" -> "issuer-backend.eudiw.dev".
     */
    private String getKotlinIssuerHost() {
        try {
            URI uri = new URI(test.envDataConfig().getKotlinUrl());
            return uri.getHost();
        } catch (Exception e) {
            throw new IllegalStateException("Invalid kotlin issuer URL: " + test.envDataConfig().getKotlinUrl(), e);
        }
    }

    public void launchApp() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.activateApp(test.envDataConfig().getAppiumAndroidAppPackage());
        } else {
            test.mobileWebDriverFactory().iosDriver.activateApp(test.envDataConfig().getAppiumIosBundleId());
        }
    }

    public void checkIfPageIsTrue() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.welcomeScreen)).getText();
            Assert.assertEquals(Literals.Wallet.WELCOME_HEADER.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.welcomeScreen)).getText();
            Assert.assertEquals(Literals.Wallet.WELCOME_HEADER_IOS.label, pageHeader);
        }
    }

    public void createAPin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String fullPin = test.envDataConfig().getPin();
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            WebElement pinField = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.className("android.widget.EditText")));
            pinField.click();
            for (char digit : fullPin.toCharArray()) {
                driver.pressKey(
                        new KeyEvent(
                                AndroidKey.valueOf("DIGIT_" + digit)
                        )
                );
            }
        } else {
            String fullPin = test.envDataConfig().getPin();
            char secondDigit = fullPin.charAt(1);
            char thirdDigit = fullPin.charAt(2);
            char fourthDigit = fullPin.charAt(3);
            char fifthDigit = fullPin.charAt(4);
            char sixthDigit = fullPin.charAt(5);
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            WebElement pinField = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.className("XCUIElementTypeTextField")
                    )
            );
            pinField.click();

            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield1).sendKeys(String.valueOf(secondDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield2).sendKeys(String.valueOf(secondDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield3).sendKeys(String.valueOf(thirdDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield4).sendKeys(String.valueOf(fourthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield5).sendKeys(String.valueOf(fifthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield6).sendKeys(String.valueOf(sixthDigit));
        }
    }

    public void createAFalsePin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String fullPin = test.envDataConfig().getFalsePin();
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            WebElement pinField = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.className("android.widget.EditText")
                    )
            );

            pinField.click();

            for (char digit : fullPin.toCharArray()) {
                driver.pressKey(
                        new KeyEvent(
                                AndroidKey.valueOf("DIGIT_" + digit)
                        )
                );
            }
        } else {
            String fullPin = test.envDataConfig().getFalsePin();
            char secondDigit = fullPin.charAt(1);
            char thirdDigit = fullPin.charAt(2);
            char fourthDigit = fullPin.charAt(3);
            char fifthDigit = fullPin.charAt(4);
            char sixthDigit = fullPin.charAt(5);
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));


            WebElement pinField = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.className("XCUIElementTypeTextField")
                    )
            );
            pinField.click();
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield1).sendKeys(String.valueOf(secondDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield2).sendKeys(String.valueOf(secondDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield3).sendKeys(String.valueOf(thirdDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield4).sendKeys(String.valueOf(fourthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield5).sendKeys(String.valueOf(fifthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield6).sendKeys(String.valueOf(sixthDigit));
        }
    }

    public void renterThePin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String fullPin = test.envDataConfig().getPin();

            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            WebElement pinField = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.className("android.widget.EditText")
                    )
            );
            pinField.click();
            for (char digit : fullPin.toCharArray()) {
                driver.pressKey(
                        new KeyEvent(
                                AndroidKey.valueOf("DIGIT_" + digit)
                        )
                );
            }
        } else {
            String fullPin = test.envDataConfig().getPin();
            char secondDigit = fullPin.charAt(1);
            char thirdDigit = fullPin.charAt(2);
            char fourthDigit = fullPin.charAt(3);
            char fifthDigit = fullPin.charAt(4);
            char sixthDigit = fullPin.charAt(5);
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));


            WebElement pinField = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.className("XCUIElementTypeTextField")
                    )
            );
            pinField.click();
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield1).sendKeys(String.valueOf(secondDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield2).sendKeys(String.valueOf(secondDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield3).sendKeys(String.valueOf(thirdDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield4).sendKeys(String.valueOf(fourthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield5).sendKeys(String.valueOf(fifthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield6).sendKeys(String.valueOf(sixthDigit));
        }
    }

    public void successMessageOfSetUpPin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.successMessage)).getText();
            Assert.assertEquals(Literals.Wallet.SUCCESS_MESSAGE.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.successMessage)).getText();
            Assert.assertEquals(Literals.Wallet.SUCCESS_MESSAGE.label, pageHeader);
        }
    }

    public void clickShareButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickShare)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickShare)).click();

        }
    }

    public void authenticationSuccessfully() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.authenticationSuccess)).getText();
            Assert.assertEquals(Literals.Wallet.AUTHENTICATION_SUCCESS.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.authenticationSuccess)).getText();
            Assert.assertEquals(Literals.Wallet.AUTHENTICATION_SUCCESS.label, pageHeader);
        }
    }

    public void loginPageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.loginPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.LOGIN_ANDROID.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.loginPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.LOGIN.label, pageHeader);
        }
    }

    public void nationalIdIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.PIDIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PID.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.PIDIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PID.label, pageHeader);
        }
    }

    public void clickMdl() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickMdlPython)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickMdl)).click();

        }
    }

    public void clickMdlKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickMdlKotlin)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickMdlKotlin)).click();

        }
    }

    public void clickLearningCredentialKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickLearningCredentialKotlin)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickLearning)).click();
        }
    }

    public void scrollUntilLearningCredentialOnDocuments() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            WebElement element = null;

            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

            for (int i = 0; i < 80; i++) {
                try {
                    element = driver.findElement(WalletElements.clickLearningCredentialKotlin);

                    if (element.isDisplayed() && element.isEnabled()) {
                        break;
                    }

                } catch (Exception ignored) {
                    slowScroll(driver);
                }
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

            for (int i = 0; i < 80; i++) {

                if (isElementVisibleLearning(driver)) {
                    break;
                }

                Dimension size = driver.manage().window().getSize();

                int startX = size.width / 2;
                int startY = (int) (size.height * 0.80);
                int endY = (int) (size.height * 0.40);

                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        startX,
                        startY
                ));

                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

                swipe.addAction(new Pause(finger, Duration.ofMillis(120)));

                swipe.addAction(finger.createPointerMove(
                        Duration.ofMillis(350),
                        PointerInput.Origin.viewport(),
                        startX,
                        endY
                ));

                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void insertLearningCredentialFromListKotlin() {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickFromList();
        test.mobile().wallet().scrollUntilLearningCredentialOnDocuments();
        test.mobile().wallet().clickLearningCredentialKotlin();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                test.mobile().wallet().clickContinueNew();
        }
    }

    public void dashboardPageIsDisplayed(String issuerType) {
        this.issuerType = issuerType;
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            if ("kotlin".equalsIgnoreCase(issuerType)) {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(WalletElements.dashboardPageIsDisplayedSecondKotlin)).getText();
                Assert.assertEquals(Literals.Wallet.DASHBOARD_PAGE_SECOND_KOTLIN.label, pageHeader);
            }else {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.dashboardPageIsDisplayedSecond)).getText();
                Assert.assertEquals(Literals.Wallet.DASHBOARD_PAGE_SECOND.label, pageHeader);
            }
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.dashboardPageIsDisplayed)).isDisplayed();
        }
    }

    public void dashboardPageIsDisplayedDeferred() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.dashboardPageIsDisplayedDeferred)).getText();
            Assert.assertEquals(Literals.Wallet.DASHBOARD_PAGE_DEFERRED.label, pageHeader);
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.dashboardPageIsDisplayed)).isDisplayed();
        }
    }

    public void addDocButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.addDoc)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.addDoc)).click();
        }
    }

    public void addDocumentPageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.addDocumentPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.ADD_DOCUMENT.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.addDocumentPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.ADD_DOCUMENT.label, pageHeader);
        }
    }

    public void clickSubmit() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickSubmit)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickSubmit)).click();
        }
    }

    public void successMessageForDrivingIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.successMessageForDrivingIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.SUCCESS_MESSAGE_DRIVING_LICENCE_ANDROID.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.successMessageForDrivingIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.SUCCESS_MESSAGE_DRIVING_LICENCE.label, pageHeader);
        }
    }

    public void userOpensVerifier() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.runAppInBackground(Duration.ofSeconds(10));
            String url = test.envDataConfig().getVerifierUrl();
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
            String url = test.envDataConfig().getVerifierUrl();
            driver.get(url);
            Map<String, Object> args = new HashMap<>();
            args.put("bundleId", "com.apple.mobilesafari");
            driver.executeScript("mobile: launchApp", args);
        }
    }

    public void userOpensMultipazVerifier() {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.runAppInBackground(Duration.ofSeconds(10));
            driver.activateApp("com.apple.mobilesafari");
            String url = test.envDataConfig().getMultipazVerifierUrl();
            driver.get(url);
            Map<String, Object> args = new HashMap<>();
            args.put("bundleId", "com.apple.mobilesafari");
            driver.executeScript("mobile: launchApp", args);
    }

    public void detailsArePresented() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.issuanceDetails)).getText();
            Assert.assertEquals(Literals.Wallet.ISSUANCE_DETAILS.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.issuanceDetailsNew)).getText();
            Assert.assertEquals(Literals.Wallet.ISSUANCE_DETAILS.label, pageHeader);
        }
    }

    public void clickIssue() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickAdd)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickIssue)).click();

        }
    }

    public void successMessageIsDisplayedForIssuer() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.successMessageIsDisplayedForIssuer)).getText();
            Assert.assertEquals(Literals.Wallet.SUCCESS_MESSAGE_IS_DISPLAYED_FOR_ISSUER.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.successMessageIsDisplayedForIssuer)).getText();
            Assert.assertEquals(Literals.Wallet.SUCCESS_MESSAGE_IS_DISPLAYED_FOR_ISSUER.label, pageHeader);
        }
    }

    public void clickExpandVerification() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickExpandVerification)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickExpandVerification)).click();
        }
    }

    public void clickExpandVerificationSigning() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickExpandVerification)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickExpandVerificationSigning)).click();
        }
    }

    public void clickExpandVerificationMSODocIOS(String issuerType) {
        if ("Python".equalsIgnoreCase(issuerType)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickExpandVerificationMSODoc)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickPidFromKotlin)).click();
        }
    }

    public void clickExpandNationalityIOS() {
        scrollToAndClickIOS(eu.europa.eudi.elements.ios.WalletElements.clickExpandNationality);
    }

    public void clickExpandPlaceOfBirthIOS() {
        scrollToAndClickIOS(eu.europa.eudi.elements.ios.WalletElements.clickExpandPlaceOfBirth);
    }

    private void scrollToAndClickIOS(By locator) {
        IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
        driver.setSetting("waitForQuiescence", false);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        Dimension size = driver.manage().window().getSize();
        int startX = size.width / 2;
        try {
            for (int i = 0; i < 12; i++) {
                List<WebElement> els = driver.findElements(locator);
                if (!els.isEmpty() && els.get(0).isDisplayed()) {
                    WebElement el = els.get(0);
                    // if element is too low (Done button area), scroll up a bit first
                    if (el.getLocation().getY() > size.height * 0.72) {
                        PointerInput nudge = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                        Sequence nudgeUp = new Sequence(nudge, 1);
                        nudgeUp.addAction(nudge.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, (int) (size.height * 0.58)));
                        nudgeUp.addAction(nudge.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                        nudgeUp.addAction(nudge.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), startX, (int) (size.height * 0.40)));
                        nudgeUp.addAction(nudge.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                        driver.perform(Collections.singletonList(nudgeUp));
                        els = driver.findElements(locator);
                        if (!els.isEmpty()) {
                            els.get(0).click();
                            return;
                        }
                    } else {
                        el.click();
                        return;
                    }
                }
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence scroll = new Sequence(finger, 1);
                scroll.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, (int) (size.height * 0.62)));
                scroll.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                scroll.addAction(finger.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), startX, (int) (size.height * 0.43)));
                scroll.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                driver.perform(Collections.singletonList(scroll));
            }
            throw new RuntimeException("Element not found after scroll: " + locator);
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            driver.setSetting("waitForQuiescence", true);
        }
    }

    public void pinFieldIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.pinFieldIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PIN_FIELD_IS_DISPLAYED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.pinFieldIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PIN_FIELD_IS_DISPLAYED_IOS.label, pageHeader);
        }
    }

    public void clickAddMyDigitalID() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            WebElement myDigitalIDButton = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickAddMyDigitalID));
            MobileActionsUtils.tapActionWallet(myDigitalIDButton, false);
        } else {
            WebElement myDigitalIDButton = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickAddMyDigitalID));
            MobileActionsUtils.tapActionWallet(myDigitalIDButton, false);
        }
    }

    public void clickPID() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            WebElement button = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickPID));
            MobileActionsUtils.tapActionWallet(button, false);
            Thread.sleep(5000); // 3-second delay

        } else {
            WebElement button = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickPID));
            MobileActionsUtils.tapActionWallet(button, false);
        }
    }

    public void clickEHIC() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            WebElement button = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickEHIC));
            MobileActionsUtils.tapActionWallet(button, false);
            Thread.sleep(5000); // 3-second delay

        } else {
            WebElement button = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickPID));
            MobileActionsUtils.tapActionWallet(button, false);
        }
    }

    public void clickOnDocuments() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickDocuments)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOnDocuments)).click();
        }
    }

    public void documentsIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.documentsTab)).getText();
            Assert.assertEquals(Literals.Wallet.DOCUMENTS_PAGE_IS_DISPLAYED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.documentsTab)).getText();
            Assert.assertEquals(Literals.Wallet.DOCUMENTS_PAGE_IS_DISPLAYED_IOS.label, pageHeader);        }
    }

    public void documentsIsDisplayedSecond() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.documentsTab)).getText();
            Assert.assertEquals(Literals.Wallet.DOCUMENTS_PAGE_IS_DISPLAYED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.documentsTab)).getText();
            Assert.assertEquals(Literals.Wallet.DOCUMENTS_PAGE_IOS.label, pageHeader);        }
    }

    public void clickClose() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickClose)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickDone)).click();
        }
    }

    public void clickCloseOnSuccess() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickX)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickDone)).click();
        }
    }

    public void documentsPageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.documentsPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.DOCUMENTS_PAGE_IS_DISPLAYED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.documentsPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.DOCUMENTS_PAGE_IS_DISPLAYED.label, pageHeader);
        }
    }

    public void clickToAddDocument() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickToAddDocument)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickToAddDocument)).click();
        }
    }

    public void clickFromList() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickFromList)).click();
        } else {
            WebElement button = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickFromList));
            MobileActionsUtils.tapActionWallet(button, false);
        }
    }

    public void clickBackButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickBackButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickBackButton)).click();
        }
    }

    public void clickBackButtonChangePin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickBackButtonChangePin)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickBackButton)).click();
        }
    }

    public void clickBackButtonSign() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickBackButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickBackButtonSign)).click();
        }
    }

    public void clickBackButtonSigning() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickBackButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickBackButtonSigning)).click();
        }
    }

    public void scrollUntilPID() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            for (int i = 0; i < 10; i++) {
                try {
                    WebElement pidElement = driver.findElement(eu.europa.eudi.elements.android.WalletElements.clickPID);
                    if (pidElement.isDisplayed()) break;
                } catch (Exception e) {
                    slowScroll(driver);
                }
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        } else {
            envDataConfig = new EnvDataConfig();
            String env = envDataConfig.getExecutionEnvironment();
            if (env.equalsIgnoreCase("browserstack")) {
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
            } else {
                IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
                for (int i = 0; i < 12; i++) {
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
    }

    private void slowScroll(AndroidDriver driver) {
        int startX = driver.manage().window().getSize().width / 2;
        int startY = (int) (driver.manage().window().getSize().height * 0.8);
        int endY = (int) (driver.manage().window().getSize().height * 0.4);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(300), PointerInput.Origin.viewport(), startX, endY)); // slow scroll
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(swipe));
    }

    public void secondPIDKotlinIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.secondPidIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PID_KOTLIN.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.secondPidIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PID_KOTLIN.label, pageHeader);
        }
    }

    public void skippedTest() {
        boolean shouldRunTest = false;
        Assume.assumeTrue("Test is skipped because the required condition is not met", shouldRunTest);
    }

    public void clickDone() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickClose)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickDone)).click();
        }
    }

    public void homePageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.homePageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.HOME_PAGE_IS_DISPLAYED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.homePageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.HOME_PAGE_IS_DISPLAYED.label, pageHeader);
        }
    }

    public void walletHomeScreenIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.walletHomeScreenDisplayed));
        } else {
            // On iOS, the About screen "Back" returns to the menu drawer. Close it first (if open),
            // then verify the home/dashboard screen.
            closeIosMenuIfOpen();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.dashboardPageIsDisplayed));
        }
    }

    /**
     * On iOS, if the menu drawer is open (identified by the "My EU Wallet" navigation bar),
     * taps the menu's back button to close it and reveal the home screen.
     */
    private void closeIosMenuIfOpen() {
        if (!test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            try {
                WebElement menuBar = test.mobileWebDriverFactory().getWait().until(
                        ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.myEuWalletMenu));
                if (menuBar.isDisplayed()) {
                    test.mobileWebDriverFactory().getWait().until(
                            ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickBackButton)).click();
                    Thread.sleep(1500);
                }
            } catch (Exception e) {
                // Menu not open - nothing to close
            }
        }
    }

    public void clickToViewDetails() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickDownArrow)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickDownArrow)).click();
        }
    }

    public void scrollUntilmDLOnDocuments(String issuerType) {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();

            WebElement element = null;

            By mdlLocator = "kotlin".equalsIgnoreCase(issuerType)
                    ? WalletElements.clickMdlKotlin
                    : WalletElements.clickMdlPython;

            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

            for (int i = 0; i < 30; i++) {
                try {
                    element = driver.findElement(mdlLocator);

                    if (element.isDisplayed() && element.isEnabled()) {
                        break;
                    }

                } catch (Exception ignored) {
                    slowScroll(driver);
                }
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

            for (int i = 0; i < 80; i++) {

                if (isElementVisible(driver, issuerType)) {
                    break;
                }

                Dimension size = driver.manage().window().getSize();

                int startX = size.width / 2;
                int startY = (int) (size.height * 0.80);
                int endY = (int) (size.height * 0.40);

                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        startX,
                        startY
                ));

                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

                swipe.addAction(new Pause(finger, Duration.ofMillis(120)));

                swipe.addAction(finger.createPointerMove(
                        Duration.ofMillis(350),
                        PointerInput.Origin.viewport(),
                        startX,
                        endY
                ));

                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(swipe));
            }

        }
    }

    public void scrollUntilPidOnDocuments() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            WebElement element = null;

            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

            for (int i = 0; i < 80; i++) {
                try {
                    element = driver.findElement(WalletElements.clickPowerOfPresentation);

                    if (element.isDisplayed() && element.isEnabled()) {
                        break;
                    }

                } catch (Exception ignored) {
                    slowScroll(driver);
                }
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 80; i++) {

                if (isElementVisiblePID(driver)) {
                    break;
                }

                Dimension size = driver.manage().window().getSize();

                int startX = size.width / 2;
                int startY = (int) (size.height * 0.80);
                int endY = (int) (size.height * 0.40);

                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        startX,
                        startY
                ));

                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

                swipe.addAction(new Pause(finger, Duration.ofMillis(120)));

                swipe.addAction(finger.createPointerMove(
                        Duration.ofMillis(350),
                        PointerInput.Origin.viewport(),
                        startX,
                        endY
                ));

                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(swipe));
            }

        }
    }

    public void scrollUntilEhicOnDocuments() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            WebElement element = null;

            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

            for (int i = 0; i < 80; i++) {
                try {
                    element = driver.findElement(WalletElements.clickPowerOfPresentation);

                    if (element.isDisplayed() && element.isEnabled()) {
                        break;
                    }

                } catch (Exception ignored) {
                    slowScroll(driver);
                }
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 80; i++) {

                if (isElementVisiblePID(driver)) {
                    break;
                }

                Dimension size = driver.manage().window().getSize();

                int startX = size.width / 2;
                int startY = (int) (size.height * 0.80);
                int endY = (int) (size.height * 0.40);

                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        startX,
                        startY
                ));

                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

                swipe.addAction(new Pause(finger, Duration.ofMillis(120)));

                swipe.addAction(finger.createPointerMove(
                        Duration.ofMillis(350),
                        PointerInput.Origin.viewport(),
                        startX,
                        endY
                ));

                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(swipe));
            }

        }
    }

    public void scrollUntilLoyaltyOnDocuments() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            WebElement element = null;

            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

            for (int i = 0; i < 80; i++) {
                try {
                    element = driver.findElement(WalletElements.clickLoyalty);

                    if (element.isDisplayed() && element.isEnabled()) {
                        break;
                    }

                } catch (Exception ignored) {
                    slowScroll(driver);
                }
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

            for (int i = 0; i < 80; i++) {

                if (isElementVisibleLoyalty(driver)) {
                    break;
                }

                Dimension size = driver.manage().window().getSize();

                int startX = size.width / 2;
                int startY = (int) (size.height * 0.80);
                int endY = (int) (size.height * 0.40);

                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence swipe = new Sequence(finger, 1);

                swipe.addAction(finger.createPointerMove(
                        Duration.ZERO,
                        PointerInput.Origin.viewport(),
                        startX,
                        startY
                ));

                swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

                swipe.addAction(new Pause(finger, Duration.ofMillis(120)));

                swipe.addAction(finger.createPointerMove(
                        Duration.ofMillis(350),
                        PointerInput.Origin.viewport(),
                        startX,
                        endY
                ));

                swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(Collections.singletonList(swipe));
            }
        }
    }

    public void clickLoyalty() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            WebElement button = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickLoyalty));
            MobileActionsUtils.tapActionWallet(button, false);
            Thread.sleep(5000);
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickLoyalty)).click();
            Thread.sleep(5000);
        }
    }

    public void insertLoyaltyFromList() throws InterruptedException {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickFromList();
        test.mobile().wallet().scrollUntilLoyaltyOnDocuments();
        test.mobile().wallet().clickLoyalty();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
        }
            test.mobile().issuer().issueLoyalty();
    }

    private boolean isElementVisible(IOSDriver driver, String issuerType) {
        By mdlLocator = "kotlin".equalsIgnoreCase(issuerType)
                ? eu.europa.eudi.elements.ios.WalletElements.clickMdlKotlin
                : eu.europa.eudi.elements.ios.WalletElements.clickMdl;
        return !driver.findElements(mdlLocator).isEmpty()
                && driver.findElements(mdlLocator).get(0).isDisplayed();
    }


    private boolean isElementVisiblePID(IOSDriver driver) {
        return !driver.findElements(eu.europa.eudi.elements.ios.WalletElements.clickPID).isEmpty()
                && driver.findElements(eu.europa.eudi.elements.ios.WalletElements.clickPID).get(0).isDisplayed();
    }

    private boolean isElementVisibleLoyalty(IOSDriver driver) {
        return !driver.findElements(eu.europa.eudi.elements.ios.WalletElements.clickLoyalty).isEmpty()
                && driver.findElements(eu.europa.eudi.elements.ios.WalletElements.clickLoyalty).get(0).isDisplayed();
    }

    private boolean isElementVisibleLearning(IOSDriver driver) {
        return !driver.findElements(eu.europa.eudi.elements.ios.WalletElements.clickLearning).isEmpty()
                && driver.findElements(eu.europa.eudi.elements.ios.WalletElements.clickLearning).get(0).isDisplayed();
    }

    public void clickQROption() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.scanQRButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.scanQR)).click();
            test.mobile().wallet().clickContinueNew();
        }
    }

    public void onlyThisTimeQR() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(
                            eu.europa.eudi.elements.android.WalletElements.onlyThisTimeQR))
                    .click();
        }
    }

    private String decodeQrContent(File qrImagePath) throws Exception {
        if (qrImagePath == null) {
            throw new IllegalArgumentException("QR image file path is null");
        }
        if (!qrImagePath.exists()) {
            throw new IllegalArgumentException("QR image file does not exist: " + qrImagePath.getAbsolutePath());
        }

        BufferedImage bufferedImage = ImageIO.read(qrImagePath);

        BufferedImage grayImage = new BufferedImage(
                bufferedImage.getWidth(),
                bufferedImage.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY
        );
        grayImage.getGraphics().drawImage(bufferedImage, 0, 0, null);

        LuminanceSource source = new BufferedImageLuminanceSource(grayImage);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
        Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
        hints.put(DecodeHintType.POSSIBLE_FORMATS, Collections.singletonList(BarcodeFormat.QR_CODE));
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);

        Result result = new MultiFormatReader().decode(bitmap, hints);
        return result.getText();
    }

    public void mockQRInject(File qrImagePath) {
        int maxAttempts = 2;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                String qrContent = decodeQrContent(qrImagePath);

                System.out.println("QR decoded successfully on attempt " + attempt);

                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                    test.mobileWebDriverFactory().androidDriver.executeScript("mobile: deepLink",
                            ImmutableMap.of(
                                    "url", qrContent,
                                    "package", test.envDataConfig().getAppiumAndroidAppPackage()
                            ));
                } else {
                    test.mobileWebDriverFactory().iosDriver.get(qrContent);
                }

                return;

            } catch (com.google.zxing.NotFoundException e) {
                System.out.println("QR not found in image (attempt " + attempt + ")");

                if (attempt == maxAttempts) {
                    throw new RuntimeException("QR code not found after retries: " + qrImagePath.getAbsolutePath(), e);
                }

            } catch (Exception e) {
                System.out.println("General QR processing error (attempt " + attempt + "): " + e.getMessage());

                if (attempt == maxAttempts) {
                    throw new RuntimeException("Failed to process QR code after retries", e);
                }
            }
        }
    }

    public void injectHybridTransportQr(File qrImagePath) {
        int maxAttempts = 2;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                String qrContent = decodeQrContent(qrImagePath);

                System.out.println("Hybrid QR decoded successfully on attempt " + attempt);

                test.mobileWebDriverFactory().androidDriver.executeScript("mobile: deepLink",
                        ImmutableMap.of(
                                "url", qrContent,
                                "package", "com.google.android.gms"
                        ));

                return;

            } catch (com.google.zxing.NotFoundException e) {
                System.out.println("QR not found in image (attempt " + attempt + ")");

                if (attempt == maxAttempts) {
                    throw new RuntimeException("QR code not found after retries: " + qrImagePath.getAbsolutePath(), e);
                }

            } catch (Exception e) {
                System.out.println("Hybrid QR processing error (attempt " + attempt + "): " + e.getMessage());

                if (attempt == maxAttempts) {
                    throw new RuntimeException("Failed to inject hybrid-transport QR after retries", e);
                }
            }
        }
    }

    public void clickAuthenticate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.authenticateButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.authenticateButton)).click();
        }
    }

    public void clickAddButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.context("NATIVE_APP");
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.addButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickIssue)).click();
        }
    }

    public void insertPidFromList() throws InterruptedException {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickFromList();
        test.mobile().wallet().scrollUntilPidOnDocuments();
        test.mobile().wallet().clickPID();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
        }
        test.mobile().issuer().issuePID(this.credential);
    }

    public void clickContinueNew() {
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {

            IOSDriver driver =
                    (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(50));
            try {
                Alert alert = wait.until(ExpectedConditions.alertIsPresent());
                alert.accept();
                System.out.println("Alert found and accepted.");
            } catch (TimeoutException e) {
                System.out.println("No alert appeared. Continuing test...");
            }
        }else{
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(50));
            try {
                Alert alert = wait.until(ExpectedConditions.alertIsPresent());
                alert.accept();
                System.out.println("Alert found and accepted.");
            } catch (TimeoutException e) {
                System.out.println("No alert appeared. Continuing test...");
            }
        }

    }

    public void clickOpenNew() {
        IOSDriver driver =
                (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(50));
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
            System.out.println("Alert found and accepted.");
        } catch (TimeoutException e) {
            System.out.println("No alert appeared. Continuing test...");
        }
    }

    public void clickAllowNew() {
        IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(50));

        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
            System.out.println("Alert found and accepted.");
        } catch (TimeoutException e) {
            System.out.println("No alert appeared. Continuing test...");
        }
    }

    public void insertAttestationForSigning(String issuerType) throws InterruptedException {
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().wallet().insertPidFromListKotlin();
            test.mobile().wallet().clickClose();
        } else {
            test.mobile().wallet().insertPidFromList();
            test.mobile().wallet().clickDone();
        }
    }

    public void clickExpandVerificationDown() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(WalletElements.clickExpandDetails)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickExpandDetails)).click();
        }
    }

    public void scrollUntilNationality() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            for (int i = 0; i < 10; i++) {
                try {
                    WebElement pidElement = driver.findElement(IssuerElements.nationality);
                    if (pidElement.isDisplayed()) break;
                } catch (Exception e) {
                    slowScroll(driver);
                }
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

    public void clickPIDFromKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(WalletElements.clickPidFromKotlin)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.secondPidIsDisplayed)).click();
        }
    }

    public void clickMDLFromKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            WalletActionsUtils.safeClick(WalletElements.mdlIsDisplayedKotlin);
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickMdlKotlin)).click();
        }
    }

    public void rotateScreen() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
        }
    }

    public void theQRScannerIsActivatedForIssuance() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.scanQRIsActivatedForIssuance)).getText();
            Assert.assertEquals(Literals.Wallet.QR_SCANNER_IS_ACTIVATED_FOR_ISSUANCE.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait()
                    .until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.scanQRIsActivated)).getText();
            Assert.assertEquals(Literals.Wallet.QR_SCANNER_IS_ACTIVATED_FOR_ISSUANCE.label, pageHeader);
        }
    }

    public void insertMdlFromList() throws InterruptedException {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickFromList();
        test.mobile().wallet().scrollUntilmDLOnDocuments("python");
        test.mobile().wallet().clickMdl();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
        }
        test.mobile().issuer().issueMDL();
    }

    public void mdlIsDisplayedKotlin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.mdlIsDisplayedKotlin)).getText();
            Assert.assertEquals(Literals.Wallet.MDL_KOTLIN.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.mdlIsDisplayedKotlin)).getText();
            Assert.assertEquals(Literals.Wallet.MDL_KOTLIN.label, pageHeader);
        }
    }

    public boolean isQrVisible() {
        if (!test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            return false;
        }
        AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
        return !driver.findElements(eu.europa.eudi.elements.android.WalletElements.onlyThisTimeQR).isEmpty();
    }

    public void clickOnlinePresentation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.onlinePresentation)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOnlinePresentation)).click();
        }
    }

    public void scrollUpForBirthDateOnPID() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
            int maxScrolls = 10;     // safety limit
            int count = 0;
            By locator = By.xpath("//android.widget.TextView[@text=\"Birth Date\"]");
            while (driver.findElements(locator).isEmpty() && count < maxScrolls) {
                MobileActionsUtils.slowScrollUp();
                count++;
            }

            if (driver.findElements(locator).isEmpty()) {
                throw new RuntimeException("Mandatory Information not found after scrolling up");
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            int maxScrolls = 10;
            int count = 0;

            By locator = By.xpath(
                    "//XCUIElementTypeStaticText[@name='Birth Date' " +
                            "or @label='Birth Date' " +
                            "or @value='Birth Date']"
            );

            while (driver.findElements(locator).isEmpty() && count < maxScrolls) {
                MobileActionsUtils.slowScrollUp();
                count++;
            }

            if (driver.findElements(locator).isEmpty()) {
                throw new RuntimeException("Mandatory Information not found after scrolling up");
            }
        }
    }


    public void scrollUntilKotlinPidOnDocuments() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            WebDriverWait wait = test.mobileWebDriverFactory().getWait();

            WebElement element = null;

            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(500));
            try {
                for (int i = 0; i < 80; i++) {
                    try {
                        element = driver.findElement(WalletElements.clickPidFromKotlinFromList);

                        if (element.isDisplayed() && element.isEnabled()) {
                            break;
                        }

                    } catch (Exception ignored) {
                        slowScroll(driver);
                    }
                }
            } finally {
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            try {
                driver.executeScript("mobile: scroll", ImmutableMap.of(
                        "predicateString", "name == 'add_document_screen_attestation_" + getKotlinIssuerHost() + "_sdJwtPid' OR name == 'add_document_screen_attestation_" + getKotlinIssuerHost() + "_mDocPid'",
                        "direction", "down"
                ));
            } catch (Exception ignored) {
                // element already visible or scroll not needed
            }
        }
    }

    public void insertPidFromListKotlin() throws InterruptedException {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickFromList();
        test.mobile().wallet().scrollUntilKotlinPidOnDocuments();
        test.mobile().wallet().clickKotlinPIDFromList();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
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

    public void insertPidFromListKotlinSecond() throws InterruptedException {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickFromList();
        test.mobile().wallet().scrollUntilKotlinPidOnDocuments();
        test.mobile().wallet().clickKotlinPIDFromList();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
        }
    }

    public void clickKotlinPIDFromList() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickPidFromKotlinFromList)).click();
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            By locator = AppiumBy.iOSNsPredicateString(
                    "name == 'add_document_screen_attestation_" + getKotlinIssuerHost() + "_sdJwtPid' OR name == 'add_document_screen_attestation_" + getKotlinIssuerHost() + "_mDocPid'"
            );
            driver.setSetting("waitForQuiescence", false);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
            try {
                for (int attempt = 0; attempt < 5; attempt++) {
                    try {
                        driver.findElement(locator).click();
                        return;
                    } catch (Exception e) {
                        driver.executeScript("mobile: scroll", ImmutableMap.of(
                                "predicateString", "name == 'add_document_screen_attestation_" + getKotlinIssuerHost() + "_sdJwtPid' OR name == 'add_document_screen_attestation_" + getKotlinIssuerHost() + "_mDocPid'",
                                "direction", "down"
                        ));
                    }
                }
                throw new RuntimeException("PID Combined (Kotlin) not clickable after retries");
            } finally {
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
                driver.setSetting("waitForQuiescence", true);
            }
        }
    }

    public void scrollUntilPlaceOfBirth() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
            for (int i = 0; i < 10; i++) {
                try {
                    WebElement pidElement = driver.findElement(IssuerElements.clickPlaceOfBirth);
                    if (pidElement.isDisplayed()) break;
                } catch (Exception e) {
                    slowScroll(driver);
                }
            }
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

    public void verifyMandatoryInfoLabelsPresentInAuthorizePageOnWeb(String yamlPath) {
        FormYml yml = YmlLoader.load(yamlPath, FormYml.class);
        WebDriver driver = test.webWebDriverFactory().getDriverWeb();

        String firstRequiredKey = yml.fields.entrySet().stream()
                .filter(e -> e.getValue().required)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        if (firstRequiredKey != null) {
            new WebDriverWait(driver, Duration.ofSeconds(30))
                    .until(d -> d.findElement(By.tagName("body")).getText().contains(firstRequiredKey));
        }

        String pageText = driver.findElement(By.tagName("body")).getText();

        yml.fields.forEach((fieldKey, cfg) -> {

            if (!cfg.required) return;

            if (!pageText.contains(fieldKey)) {
                throw new AssertionError("Label not found: " + fieldKey);
            }

            if (cfg.value != null && !cfg.value.trim().isEmpty()) {

                if (!pageText.contains(cfg.value.trim())) {
                    throw new AssertionError(
                            "Wrong value for " + fieldKey +
                                    " expected: " + cfg.value
                    );
                }
            }
        });
    }

    public void verifyMandatoryInfoLabelsPresentInAuthorizePage(String yamlPath) {

        FormYml yml = YmlLoader.load(yamlPath, FormYml.class);

        boolean isAndroid = test.getSystemOperation().equals(Literals.General.ANDROID.label);

        AppiumDriver driver = isAndroid
                ? (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid()
                : (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

        Set<String> screenTexts = WalletActionsUtils.collectAllTexts(driver, isAndroid, 8);

        yml.fields.forEach((fieldKey, cfg) -> {

            if (!cfg.required) return;

            if (!screenTexts.contains(fieldKey)) {
                throw new AssertionError("Missing label: " + fieldKey);
            }

            if (cfg.value != null && !cfg.value.trim().isEmpty()) {
                if (!screenTexts.contains(cfg.value.trim())) {
                    throw new AssertionError("Missing value: " + cfg.value);
                }
            }
        });
    }

    public void restartApp() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            Thread.sleep(500);
            driver.terminateApp(test.envDataConfig().getAppiumAndroidAppPackage());
            new WebDriverWait(driver, Duration.ofSeconds(50))
                    .until(d -> {
                        try {
                            return ((AndroidDriver) d).getPageSource() != null;
                        } catch (Exception e) {
                            return false;
                        }
                    });
            driver.activateApp(test.envDataConfig().getAppiumAndroidAppPackage());
            test.mobile().wallet().loginPageIsDisplayed();
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            Thread.sleep(500);
            driver.terminateApp(test.envDataConfig().getAppiumIosBundleId());
            new WebDriverWait(driver, Duration.ofSeconds(50))
                    .until(d -> {
                        try {
                            return ((IOSDriver) d).getPageSource() != null;
                        } catch (Exception e) {
                            return false;
                        }
                    });
            driver.activateApp(test.envDataConfig().getAppiumIosBundleId());
            test.mobile().wallet().loginPageIsDisplayed();
        }
    }

    public void initiateCredential(String credential, String issuerType) {
        test.mobile().wallet().launchApp();
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().successMessageOfSetUpPin();
        test.mobile().wallet().clickAddMyDigitalID();
    }

    public void credentialStoredInWallet(String credential, String issuerType) {
        this.credential = credential;
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            if ("PID (SD-JWT)".equalsIgnoreCase(this.credential)) {
                test.mobile().wallet().clickClose();
                test.mobile().wallet().clickOnDocuments();
                test.mobile().wallet().pidSdJwtIsDisplayedOnDocuments(issuerType);
            } else if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                test.mobile().wallet().clickClose();
                test.mobile().wallet().clickOnDocuments();
                test.mobile().wallet().secondPIDKotlinIsDisplayed();
                test.mobile().wallet().clickPIDFromKotlin();
                test.mobile().wallet().pidDetailsDisplayed(issuerType);
                test.mobile().wallet().clickBackButton();
            } else if ("mDL (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                test.mobile().wallet().clickClose();
                test.mobile().wallet().clickOnDocuments();
                test.mobile().wallet().mdlIsDisplayedKotlin();
            }
        } else {
            test.mobile().wallet().clickDone();
            test.mobile().wallet().clickOnDocuments();
            if ("PID (MSO Mdoc)".equalsIgnoreCase(this.credential)) {
                test.mobile().wallet().pidMdocIsDisplayed();
                test.mobile().wallet().openPidAttestation();
                test.mobile().wallet().pidDetailsDisplayed(issuerType);
                test.mobile().wallet().clickBackButton();
            } else if ("PID (SD-JWT)".equalsIgnoreCase(this.credential)) {
                test.mobile().wallet().pidSdJwtIsDisplayedOnDocuments(issuerType);
            }
        }
    }

    private void pidSdJwtIsDisplayedOnDocuments(String issuerType) {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            if ("Python".equalsIgnoreCase(issuerType)) {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.pidSdJwtIsDisplayedOnDocuments)).getText();
                Assert.assertEquals(Literals.Wallet.PID_SD_JWT_ON_DOCUMENTS_ANDROID_PYTHON.label, pageHeader);
            } else {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(WalletElements.pidSdJwtIsDisplayedKotlin)).getText();
                Assert.assertEquals(Literals.Wallet.PID_SD_JWT_ON_DOCUMENTS_ANDROID.label, pageHeader);
            }
        } else {
            if ("Python".equalsIgnoreCase(issuerType)) {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.pidSdJwtIsDisplayedOnDocumentsPython)).getText();
                Assert.assertEquals(Literals.Wallet.PID_SD_JWT_ON_DOCUMENTS_IOS_PYTHON.label, pageHeader);
            } else {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.pidSdJwtIsDisplayedOnDocuments)).getText();
                Assert.assertEquals(Literals.Wallet.PID_SD_JWT_ON_DOCUMENTS_IOS.label, pageHeader);
            }
        }
    }

    public void pidMdocIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.pidMdocIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PID_PYTHON.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.pidMdocIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PID_IOS.label, pageHeader);
        }
    }

    public void presentCredential(String verifierType) {
        switch (verifierType.toLowerCase()) {
            case "web verifier":
                test.mobile().wallet().userOpensVerifier();
                break;

            case "multipaz":
                test.mobile().wallet().userOpensMultipazVerifier();
                break;

        }
    }

    public void performPresentation(String presentationScenario, String credential, String selectiveDisclosure, String issuerType) throws InterruptedException {
        this.selectiveDisclosure = selectiveDisclosure;
        this.issuerType = issuerType;
        if ("PID (MSO Mdoc)".equalsIgnoreCase(credential) || "PID (SD-JWT)".equalsIgnoreCase(credential)) {
            switch (presentationScenario.toLowerCase()) {
                case "same device":
                    switch (this.selectiveDisclosure.toLowerCase()) {
                        case "specific attributes":
                            test.mobile().verifier().launchSafari();
                            test.mobile().wallet().rotateScreen();
                            test.mobile().verifier().appOpensSuccessfully();
                            test.mobile().verifier().selectSpecificAttributesOnVerifier(this.credential);
                            test.mobile().verifier().scrollUntilNext();
                            test.mobile().verifier().clickNext();
                            test.mobile().verifier().selectAttributes();
                            test.mobile().verifier().clickSpecificAttributes();
                            test.mobile().verifier().clickSelect();
                            test.mobile().verifier().clickNext();
                            test.mobile().verifier().scrollUntilSumbit();
                            test.mobile().verifier().clickSubmit();
                            break;
                    }

                    test.mobile().verifier().chooseWallet();
                    if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                        test.mobile().verifier().clickContinue();
                    }
                    test.mobile().verifier().viewDataPage();

                    if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                        if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
                            test.mobile().wallet().clickPIDFromKotlin();
                        } else {
                            test.mobile().wallet().clickPIDSdjwt();
                        }
                    } else {
                        test.mobile().wallet().clickToViewDetails();
                    }

                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
                            if (selectiveDisclosure.equalsIgnoreCase("specific attributes")) {
                                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                        "testdata/PID/pre_final_shared_data_on_wallet.yml");
                            }
                        } else if ("PID (SD-JWT)".equalsIgnoreCase(credential)) {
                            if (selectiveDisclosure.equalsIgnoreCase("specific attributes")) {
                                if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                            "testdata/PID/pre_final_shared_data_on_wallet_sdjwt.yml");
                                } else {
                                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                            "testdata/PID/pre_final_shared_data_on_wallet_sdjwt_android.yml");
                                }
                            }
                        }
                    }

                    test.mobile().wallet().clickShareButton();
                    test.mobile().wallet().pinFieldIsDisplayed();
                    test.mobile().wallet().createAPin();
                    test.mobile().wallet().authenticationSuccessfully();
                    break;

                case "cross device":

                    switch (this.selectiveDisclosure.toLowerCase()) {
                        case "specific attributes":
                            test.webWebDriverFactory().startWebDriverSession();
                            try {
                                test.envDataConfig();
                                String url = test.envDataConfig().getVerifierUrl();
                                test.webWebDriverFactory().getDriverWeb().get(url);
                                test.web().verifier().appOpensSuccessfullyOnWeb();
                                test.web().verifier().selectSpecificAttributesOnWebForPID(this.credential);
                                test.web().verifier().scrollUntilNextOnWeb();
                                test.web().verifier().pidIsDisplayedOnWeb();
                                test.web().verifier().clickSpecificAttributesButtonForPID();
                                test.web().verifier().selectSpecificAttributesOnWeb();
                                test.web().verifier().scrollUntilNextOnWeb();
                                test.web().verifier().uriMethodIsDisplayed();
                                test.web().verifier().scrollUntilSubmitOnWeb();
                                test.web().verifier().assertQrCodeIsVisible();
                                test.web().verifier().captureScreenOnWeb();
                            } catch (org.openqa.selenium.WebDriverException e) {
                                e.printStackTrace();
                            }
                            break;
                    }

                    test.mobile().wallet().restartApp();
                    test.mobile().wallet().createAPin();
                    test.mobile().wallet().clickAuthenticate();
                    test.mobile().wallet().clickOnlinePresentation();
                    if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                        test.mobile().wallet().clickAllowNew();
                    }

                    if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                        if (test.mobile().wallet().isQrVisible()) {
                            test.mobile().wallet().onlyThisTimeQR();
                        }
                    }
                    test.mobile().wallet().mockQRInject(test.web().verifier().getCapturedScreenFile());

                    if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                        if ("PID (SD-JWT)".equalsIgnoreCase(credential)) {
                            test.mobile().wallet().clickPIDSdjwt();
                        } else {
                            test.mobile().wallet().clickPIDFromKotlin();
                        }
                    } else {
                        test.mobile().wallet().clickToViewDetails();
                    }

                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if (selectiveDisclosure.equalsIgnoreCase("specific attributes")) {
                            if ("PID (SD-JWT)".equalsIgnoreCase(credential)) {
                                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                        "testdata/PID/pre_final_shared_data_on_wallet_sdjwt.yml");
                            } else {
                                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                        "testdata/PID/pre_final_shared_data_on_wallet.yml");
                            }
                        }
                        test.mobile().wallet().clickShareButton();
                        test.mobile().wallet().createAPin();
                        test.mobile().wallet().authenticationSuccessfully();
                        break;
                    } else {

                        if (selectiveDisclosure.equalsIgnoreCase("specific attributes")) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_pre_final_shared_data_on_wallet.yml");
                        }
                        test.mobile().wallet().clickShareButton();
                        test.mobile().wallet().createAPin();
                        test.mobile().wallet().authenticationSuccessfully();
                        break;
                    }
            }
        } else {
            switch (presentationScenario.toLowerCase()) {
                case "same device":
                    switch (this.selectiveDisclosure.toLowerCase()) {
                        case "specific attributes":
                            test.mobile().verifier().launchSafari();
                            test.mobile().verifier().appOpensSuccessfully();
                            test.mobile().verifier().selectSpecificAttributesForMdl();
                            test.mobile().verifier().scrollUntilNext();
                            test.mobile().verifier().clickNext();
                            test.mobile().verifier().selectAttributes();
                            test.mobile().verifier().clickSpecificAttributes();
                            test.mobile().verifier().clickSelect();
                            test.mobile().verifier().clickNext();
                            test.mobile().verifier().scrollUntilSumbit();
                            test.mobile().verifier().clickSubmit();
                            break;
                    }

                    test.mobile().verifier().chooseWallet();
                    test.mobile().verifier().clickContinue();
                    test.mobile().verifier().viewDataPage();

                    if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                        test.mobile().wallet().clickMDLFromKotlin();
                    } else {
                        test.mobile().wallet().clickToViewDetails();
                    }

                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if (selectiveDisclosure.equalsIgnoreCase("specific attributes")) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                    "testdata/mDL/pre_final_shared_data_on_wallet.yml");
                        }
                    } else {
                        if (selectiveDisclosure.equalsIgnoreCase("specific attributes")) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                    "testdata/mDL/kotlin_pre_final_shared_data_on_wallet.yml");
                        }
                    }

                    test.mobile().wallet().clickShareButton();
                    test.mobile().wallet().pinFieldIsDisplayed();
                    test.mobile().wallet().createAPin();
                    test.mobile().wallet().authenticationSuccessfully();
                    break;
                case "cross device":
                    switch (this.selectiveDisclosure.toLowerCase()) {
                        case "specific attributes":
                            test.webWebDriverFactory().startWebDriverSession();
                            try {
                                test.envDataConfig();
                                String url = test.envDataConfig().getVerifierUrl();
                                test.webWebDriverFactory().getDriverWeb().get(url);
                                test.web().verifier().appOpensSuccessfullyOnWeb();
                                test.web().verifier().appOpensSuccessfullyOnWeb();
                                test.web().verifier().selectSpecificAttributesOnWebForMdl();
                                test.web().verifier().scrollUntilNextOnWeb();
                                test.web().verifier().mdlIsDisplayedOnWeb();
                                test.web().verifier().clickSpecificAttributesButtonForMdl();
                                test.web().verifier().selectSpecificAttributesOnWeb();
                                test.web().verifier().scrollUntilNextOnWeb();
                                test.web().verifier().uriMethodIsDisplayed();
                                test.web().verifier().scrollUntilSubmitOnWeb();
                                test.web().verifier().assertQrCodeIsVisible();
                                test.web().verifier().captureScreenOnWeb();
                            } catch (org.openqa.selenium.WebDriverException e) {

                                e.printStackTrace();
                            }
                            break;
                    }
                    test.mobile().wallet().restartApp();
                    test.mobile().wallet().createAPin();
                    test.mobile().wallet().clickAuthenticate();
                    test.mobile().wallet().clickOnlinePresentation();
                    if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                        test.mobile().wallet().clickAllowNew();
                    }
                    if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                        if (test.mobile().wallet().isQrVisible()) {
                            test.mobile().wallet().onlyThisTimeQR();
                        }
                    }
                    test.mobile().wallet().mockQRInject(test.web().verifier().getCapturedScreenFile());

                    if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                        test.mobile().wallet().clickMDLFromKotlin();
                    } else {
                        test.mobile().wallet().clickToViewDetails();
                    }

                    if ("Python".equalsIgnoreCase(this.issuerType)) {
                        if (selectiveDisclosure.equalsIgnoreCase("specific attributes")) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                    "testdata/mDL/pre_final_shared_data_on_wallet.yml");
                        }
                    } else {
                        if (selectiveDisclosure.equalsIgnoreCase("specific attributes")) {
                            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                                    "testdata/mDL/kotlin_pre_final_shared_data_on_wallet.yml");
                        }
                    }
                    test.mobile().wallet().clickShareButton();
                    test.mobile().wallet().createAPin();
                    test.mobile().wallet().authenticationSuccessfully();
                    break;
            }
        }
    }


    private void clickPIDSdjwt() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickPidSDJWTFromKotlin)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.pidSdJwtIsDisplayedOnDocuments)).click();
        }
    }

    public void insertMdlFromListKotlin() throws InterruptedException {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickFromList();
        test.mobile().wallet().scrollUntilmDLOnDocuments("kotlin");
        test.mobile().wallet().clickMdlKotlin();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            if (!driver.findElements(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isEmpty()
                    && driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isDisplayed()) {
                test.mobile().issuer().signInUser();
                test.mobile().issuer().fillLoginForm();
            }
        } else {
//            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
//            if (!driver.findElements(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isEmpty()
//                    && driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isDisplayed()) {
                test.mobile().issuer().signInUser();
                test.mobile().issuer().fillLoginForm();
//            }
        }
        }

        public void clickExpandVerificationForSDJWT (String issuerType){
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                if ("Python".equalsIgnoreCase(issuerType)) {
                    test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickExpandVerificationSDJWT)).click();
                } else {
                    test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.pidSdJwtIsDisplayedKotlin)).click();
                }
            } else {
                test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickExpandVerificationForSDJWT)).click();
            }
        }

    public void clickPidSdJwt() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.pidSdJwtIsDisplayedOnDocuments)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickPidSdjwt)).click();
        }
    }

    public void requestTransactionCode() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            String headerText = driver.findElement(eu.europa.eudi.elements.android.VerifierElements.transactionCodePage).getText();
            Assert.assertEquals(Literals.Verifier.TRANSACTION_CODE_PAGE.label, headerText);
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            String headerText = driver.findElement(eu.europa.eudi.elements.ios.VerifierElements.transactionCodePage).getText();
            Assert.assertEquals(Literals.Verifier.TRANSACTION_CODE_PAGE.label, headerText);
        }
    }

    public void insertTransactionCode() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String fullPin = test.getTransactionCode();

            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            WebElement pinField = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.className("android.widget.EditText")
                    )
            );

            pinField.click();

            for (char digit : fullPin.toCharArray()) {
                driver.pressKey(
                        new KeyEvent(
                                AndroidKey.valueOf("DIGIT_" + digit)
                        )
                );
            }
        } else {
            String fullPin = test.getTransactionCode();
            char secondDigit = fullPin.charAt(0);
            char thirdDigit = fullPin.charAt(1);
            char fourthDigit = fullPin.charAt(2);
            char fifthDigit = fullPin.charAt(3);
            char sixthDigit = fullPin.charAt(4);
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));


            WebElement pinField = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.className("XCUIElementTypeTextField")
                    )
            );
            pinField.click();

            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield1).sendKeys(String.valueOf(secondDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield3).sendKeys(String.valueOf(thirdDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield4).sendKeys(String.valueOf(fourthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield5).sendKeys(String.valueOf(fifthDigit));
            driver.findElement(eu.europa.eudi.elements.ios.WalletElements.pinTexfield5).sendKeys(String.valueOf(sixthDigit));
        }
    }

    public void defferedIsDisplayed(String issuerType) {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            String headerText = driver.findElement(eu.europa.eudi.elements.android.WalletElements.deferredIsDisplayed).getText();
            Assert.assertTrue("Unexpected deferred PID label: " + headerText, headerText.equals(Literals.Verifier.DEFERRED_IS_DISPLAYED.label) || headerText.equals(Literals.Verifier.DEFERRED_IS_DISPLAYED_KOTLIN.label));
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            if ("kotlin".equalsIgnoreCase(issuerType)) {
                String headerText = driver.findElement(eu.europa.eudi.elements.ios.VerifierElements.deferredIsDisplayedKotlin).getText();
                Assert.assertEquals(Literals.Verifier.DEFERRED_IS_DISPLAYED_KOTLIN.label, headerText);
            } else {
                String headerText = driver.findElement(eu.europa.eudi.elements.ios.VerifierElements.deferredIsDisplayed).getText();
                Assert.assertTrue("Unexpected deferred PID label: " + headerText,
                        headerText.equals(Literals.Verifier.DEFERRED_IS_DISPLAYED.label) || headerText.equals(Literals.Verifier.DEFERRED_IS_DISPLAYED_IOS.label));
            }
        }
    }

    public void notificationOnWalletForDeferred() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.notificationForDeferred)).getText();
            Assert.assertEquals(Literals.Wallet.NOTIFICATION_DEFERRED_WALLET.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.notificationForDeferred)).getText();
            Assert.assertEquals(Literals.Wallet.NOTIFICATION_DEFERRED_WALLET_IOS.label, pageHeader);
        }
    }

    public void clickingOkButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickOkButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOkButton)).click();
        }
    }

    public void pendingStatus() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.pendigStatus)).getText();
            Assert.assertEquals(Literals.Wallet.PENDING_STATUS.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.pendigStatus)).getText();
            Assert.assertEquals(Literals.Wallet.PENDING_STATUS.label, pageHeader);
        }
    }

    public void popUpConfirmation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.popUpConfirmation)).getText();
            Assert.assertEquals(Literals.Wallet.POP_UP_CONFIRMATION.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.popUpConfirmation)).getText();
            Assert.assertEquals(Literals.Wallet.POP_UP_CONFIRMATION.label, pageHeader);
        }
    }

    public void inspectDocument() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.inspectDeferredDocument)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.inspectDeferredDocument)).click();
        }
    }

    public void pidDeferredIsDisplayed(String issuerType) {
        this.issuerType = issuerType;
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            if ("Python".equalsIgnoreCase(this.issuerType)) {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.pidDefrredIsDisplayedPython)).getText();
                Assert.assertEquals(Literals.Wallet.PID_DEFERRED_DISPLAYED.label, pageHeader);
        }else{
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.pidDefrredIsDisplayedKotlin)).getText();
                Assert.assertEquals(Literals.Wallet.PID_DEFERRED_DISPLAYED_KOTLIN.label, pageHeader);
            }
        } else {
            if ("Python".equalsIgnoreCase(this.issuerType)) {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.pidDefrredIsDisplayedPython)).getText();
                Assert.assertEquals(Literals.Wallet.PID_DEFERRED_DISPLAYED.label, pageHeader);
            }else {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.pidDefrredIsDisplayedKotlin)).getText();
                Assert.assertEquals(Literals.Wallet.PID_DEFERRED_DISPLAYED_KOTLIN_IOS.label, pageHeader);
            }
        }
    }

    public void pidIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.PIDIsDisplayedPython)).getText();
            Assert.assertEquals(Literals.Wallet.PID_PYTHON.label, pageHeader);
        }else{
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.PIDIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PID_PYTHON.label, pageHeader);
        }
    }

    public void counterIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.counterIsDisplayedKotlin)).getText();
                Assert.assertEquals(Literals.Wallet.COUNTER_DISPLAYED_KOTLIN.label, pageHeader);
            }else {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.counterIsDisplayed)).getText();
                Assert.assertEquals(Literals.Wallet.COUNTER_DISPLAYED.label, pageHeader);
            }
        } else {
            if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.counterIsDisplayedKotlin)).getText();
                Assert.assertEquals(Literals.Wallet.COUNTER_DISPLAYED_KOTLIN.label, pageHeader);
            }else {
                String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.counterIsDisplayed)).getText();
                Assert.assertEquals(Literals.Wallet.COUNTER_DISPLAYED.label, pageHeader);
            }
        }
    }

    public void presentAttestation() {
        test.mobile().verifier().launchSafari();
        test.mobile().wallet().rotateScreen();
        test.mobile().verifier().appOpensSuccessfully();
        test.mobile().verifier().selectSpecificAttributesOnVerifier(this.credential);
        test.mobile().verifier().scrollUntilNext();
        test.mobile().verifier().clickNext();
        test.mobile().verifier().selectAttributes();
        test.mobile().verifier().clickSpecificAttributes();
        test.mobile().verifier().clickSelect();
        test.mobile().verifier().clickNext();
        test.mobile().verifier().scrollUntilSumbit();
        test.mobile().verifier().clickSubmit();
    }

    public void navigateUserToWallet() {
        test.mobile().verifier().chooseWallet();
    }

    public void authenticationError() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.authenticationError)).getText();
            Assert.assertEquals(Literals.Wallet.AUTHENTICATION_ERROR.label, pageHeader);
        }else{
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.authenticationError)).getText();
            Assert.assertEquals(Literals.Wallet.AUTHENTICATION_ERROR.label, pageHeader);
        }
    }

    public void downloadSampleDocument() throws IOException, InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            File sampleDocument = new File("src/test/resources/testdata/signing/sample.pdf");
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.pushFile("/sdcard/Download/sample.pdf", sampleDocument);
        } else {
            IOSDriver driver =
                    (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            // Open Safari
            driver.activateApp("com.apple.mobilesafari");

            // Open the PDF
            driver.get(test.envDataConfig().getSampleDocumentUrl());

            // Wait for the PDF to load
            Thread.sleep(5000);

            // Tap the Share button in Safari
            driver.findElement(
                    AppiumBy.accessibilityId("Download")
            ).click();

            // Wait for the Share Sheet
            Thread.sleep(2000);

            // Return to EUDI Wallet
            driver.activateApp(
                    test.envDataConfig().getAppiumIosBundleId()
            );
        }
    }

    public void clickHome() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickHome)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickHome)).click();
        }
    }

    public void homeIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.homeTabTextDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.HOME.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickHome)).getText();
            Assert.assertEquals(Literals.Wallet.HOME_IOS.label, pageHeader);        }
    }

    public void clickSignDocument() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickSignDocument)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickSignDocument)).click();
        }
    }

    public void clickSelectDocument() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickSelectDocument)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickSelectDocument)).click();
        }
    }

    public void selectSamplePDF() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.selectPDFSample)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.selectPDFSample)).click();
        }
    }

    public void selectSigningService() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.selectSigningService)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.selectSigningService)).click();
        }
    }

    public void clickWalletCentric() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            //nothing for android
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickWalletCentric)).click();
        }
    }

    public void clickProceed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickProceed)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickProceed)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOpenDigitalWallet)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOpen)).click();
        }
    }

    public void selectSigningCertificate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.selectSigningCertificate)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOpen)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.selectSigningCertificate)).click();
        }
    }

    public void clickCredentialForTests() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.credentialForTests)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.credentialForTests)).click();
        }
    }

    public void successfullySignedTheDoc() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.successfullySigned)).getText();
            Assert.assertEquals(Literals.Wallet.SUCCESSFULLY_SIGNED.label, pageHeader);
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickOpen)).click();
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.successfullySigned)).getText();
            Assert.assertEquals(Literals.Wallet.SUCCESSFULLY_SIGNED.label, pageHeader);
        }
    }

    public void clickX() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickX)).click();
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.setSetting("autoAcceptAlerts", false);
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickX)).click();
        }
    }

    public void openPidAttestation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.pidMdocIsDisplayed)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.pidMdocIsDisplayed)).click();
        }
    }

    public void pidDetailsDisplayed(String issuerType) {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().clickExpandVerification();
            test.mobile().wallet().scrollUntilNationality();
            test.mobile().wallet().clickExpandVerificationDown();
            test.mobile().wallet().scrollUntilPlaceOfBirth();
            test.mobile().wallet().clickExpandVerificationDown();
            test.mobile().wallet().scrollUpForBirthDateOnPID();
            if ("kotlin".equalsIgnoreCase(issuerType)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_data_on_wallet.yml");
            } else {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_wallet.yml");
            }
        } else {
            if ("kotlin".equalsIgnoreCase(issuerType)) {
                test.mobile().wallet().clickExpandVerificationMSODocIOS(issuerType);
                test.mobile().wallet().clickExpandNationalityIOS();
                test.mobile().wallet().clickExpandPlaceOfBirthIOS();
                test.mobile().wallet().scrollUpForBirthDateOnPID();
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/ios_kotlin_data_on_wallet.yml");
            } else {
                test.mobile().wallet().clickPlaceOfBirth();
                test.mobile().wallet().scrollUntilNationality();
                test.mobile().wallet().clickExpandNationalityIOS();
                test.mobile().wallet().scrollUpForBirthDateOnPID();
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_wallet.yml");
            }
        }
    }

    public void clickPlaceOfBirth() {
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.placeOfBirth)).click();
        }
    }

    public void detailsAreBlurred(String blurred) {
        test.mobile().wallet().scrollUpForEyeIcon();
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String contentDesc = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(WalletElements.eyeIcon)).getAttribute("content-desc");
            if ("yes".equalsIgnoreCase(blurred)) {
                Assert.assertEquals("Show", contentDesc);
            } else {
                Assert.assertEquals("Hide", contentDesc);
            }
        } else {
            String name = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.eyeIcon)).getAttribute("name");
            if ("yes".equalsIgnoreCase(blurred)) {
                Assert.assertEquals("document_details_screen_eye_slash_button", name);
            } else {
                Assert.assertEquals("document_details_screen_eye_button", name);
            }
        }
    }

    public void clickEyeIcon() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.eyeIcon)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.eyeIconNoBlured)).click();
        }
    }

    public void scrollUpForEyeIcon() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            int maxScrolls = 10;
            int count = 0;

            List<WebElement> els = driver.findElements(WalletElements.eyeIcon);
            while ((els.isEmpty() || !els.get(0).isDisplayed()) && count < maxScrolls) {
                MobileActionsUtils.slowScrollUp();
                count++;
                els = driver.findElements(WalletElements.eyeIcon);
            }

            if (els.isEmpty() || !els.get(0).isDisplayed()) {
                throw new RuntimeException("Eye icon not found after scrolling up");
            }
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            int maxScrolls = 30;
            int count = 0;

            List<WebElement> els = driver.findElements(eu.europa.eudi.elements.ios.WalletElements.openIssuerDetails);
            while ((els.isEmpty() || !els.get(0).isDisplayed()) && count < maxScrolls) {
                MobileActionsUtils.slowScrollUp();
                count++;
                els = driver.findElements(eu.europa.eudi.elements.ios.WalletElements.openIssuerDetails);
            }

            if (els.isEmpty() || !els.get(0).isDisplayed()) {
                throw new RuntimeException("Eye icon not found after scrolling up");
            }
        }
    }

    public void clickBookmarkButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.bookmarkIcon)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.closeBookmarkSheet)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.bookmarkIcon)).click();
        }
    }

    public void bookmarkIsMarked() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String contentDesc = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(WalletElements.bookmarkIcon)).getAttribute("content-desc");
            Assert.assertEquals("Bookmark filled", contentDesc);
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.bookmarkIconFilled));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickClose)).click();
        }
    }

    public void openIssuerDetails() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.openIssuerDetails)).click();
        }else{
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.openIssuerDetails)).click();
        }
    }

    public void scrollUpForIssuerDetails() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            int maxScrolls = 10;
            int count = 0;

            List<WebElement> els = driver.findElements(WalletElements.expiresOnLabel);
            while ((els.isEmpty() || !els.get(0).isDisplayed()) && count < maxScrolls) {
                MobileActionsUtils.slowScrollUp();
                count++;
                els = driver.findElements(WalletElements.expiresOnLabel);
            }

            if (els.isEmpty() || !els.get(0).isDisplayed()) {
                throw new RuntimeException("Issuer details not found after scrolling up");
            }
        }
    }

    public void issuerDetailsAreDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            scrollUpForIssuerDetails();
            Assert.assertTrue(test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.expiresOnLabel)).isDisplayed());
            Assert.assertTrue(test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.issuedOnLabel)).isDisplayed());
            Assert.assertTrue(test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.reissueDocumentText)).isDisplayed());
        } else {
            Assert.assertTrue(test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.expiresOnLabel)).isDisplayed());
            Assert.assertTrue(test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.issuedOnLabel)).isDisplayed());
            Assert.assertTrue(test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.reissueDocumentText)).isDisplayed());
        }
    }

    public void removeAttestation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.threeDotMenu)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.clickRemoveInDropdown)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.selectRemove)).click();
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();

            int maxScrolls = 10;
            int count = 0;

            List<WebElement> els = driver.findElements(eu.europa.eudi.elements.ios.WalletElements.deleteButton);
            while ((els.isEmpty() || !els.get(0).isDisplayed()) && count < maxScrolls) {
                try {
                    MobileActionsUtils.slowScroll();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                count++;
                els = driver.findElements(eu.europa.eudi.elements.ios.WalletElements.deleteButton);
            }

            if (els.isEmpty() || !els.get(0).isDisplayed()) {
                throw new RuntimeException("Delete button not found after scrolling down");
            }

            els.get(0).click();
        }
    }

    public void attestationRemovedFromDocuments(String issuerType) {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            By locator = "kotlin".equalsIgnoreCase(issuerType) ? WalletElements.clickPidFromKotlin : WalletElements.pidMdocIsDisplayed;
            Assert.assertTrue(test.mobileWebDriverFactory().getWait().until(ExpectedConditions.invisibilityOfElementLocated(locator)));
        } else {
            By locator = "kotlin".equalsIgnoreCase(issuerType) ? eu.europa.eudi.elements.ios.WalletElements.clickPidFromKotlin : eu.europa.eudi.elements.ios.WalletElements.pidMdocIsDisplayed;
            Assert.assertTrue(test.mobileWebDriverFactory().getWait().until(ExpectedConditions.invisibilityOfElementLocated(locator)));
        }
    }

    public void clickFromDevice() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.clickFromDevice)).click();
    }

    public void clickContinue() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(WalletElements.clickContinue)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickContinue)).click();
        }
    }

    public void walletUnableToAuthenticate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().continueToTrustSite();
        }
        test.mobile().verifier().viewDataPage();

        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
                test.mobile().wallet().clickPIDFromKotlin();
            }
        } else {
            test.mobile().wallet().clickToViewDetails();
        }

        if ("Python".equalsIgnoreCase(this.issuerType)) {
            if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage(
                        "testdata/PID/pre_final_shared_data_on_wallet.yml");

            }
        }
        test.mobile().wallet().clickShareButton();
        test.mobile().wallet().pinFieldIsDisplayed();
        test.mobile().wallet().createAFalsePin();
    }

    public void clickView() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickView)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickView)).click();
        }
    }

    public void trustIconIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.trustIconIsDisplayed)).getAttribute("content-desc");
            Assert.assertEquals(Literals.Wallet.TRUST_ICON.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustIconIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.TRUST_ICON_IOS.label, pageHeader);
        }
    }

    public void historyIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.historyIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.HISTORY.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.historyIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.HISTORY_IOS.label, pageHeader);
        }
    }

    public void homeHighlighted() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.homeHighlighted)).getAttribute("focusable");
            Assert.assertEquals("true", pageHeader);
        } else {
            //nothing for ios
        }
    }

    public void authenticateIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.authenticateButton)).getText();
            Assert.assertEquals(Literals.Wallet.AUTHENTICATE.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.authenticateButton)).getText();
            Assert.assertEquals(Literals.Wallet.AUTHENTICATE.label, pageHeader);
        }
    }

    public void signIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickSignDocument)).getText();
            Assert.assertEquals(Literals.Wallet.SIGN.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.signDocumentButton)).getText();
            Assert.assertEquals(Literals.Wallet.SIGN_DOCUMENT.label, pageHeader);
        }
    }

    public void inPersonIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.inPersonIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.IN_PERSON.label, pageHeader);
        } else {
            //nothing for ios
        }
    }

    public void onlineIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.onlineIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.ONLINE.label, pageHeader);
        } else {
            //nothing for ios
        }
    }

    public void clickScreen() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickScreen)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickScreen)).click();
        }
    }

    public void signDocumentScreen() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.signDocument)).getText();
            Assert.assertEquals(Literals.Wallet.SIGN_DOCUMENT.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.signDocumentInside)).getText();
            Assert.assertEquals(Literals.Wallet.SIGN_DOCUMENT.label, pageHeader);
        }
    }

    public void nameOfIssuerDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.issuerNameDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.NAME_OF_ISSUER_DISPLAYED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.issuerNameDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.NAME_OF_ISSUER_DISPLAYED.label, pageHeader);
        }
    }

    public void clickCancel() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickCancel)).click();
    }

    public void bottomNavigationBarTabDisplays() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickHome));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickDocuments));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickHistory));
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickHome));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickOnDocuments));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.historyIsDisplayed));
        }
    }

    public void documentsTabIsHighlighted() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            WebElement documentsTab = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickDocuments));
            Assert.assertEquals("true", documentsTab.getAttribute("selected"));
        } else {
            WebElement documentsTab = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickOnDocumentsHighlighted));
            Assert.assertTrue(documentsTab.isEnabled());
        }
    }

    public void searchBarIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.searchBar));
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.searchBar));
        }
    }

    public void listedAttestationsAreOrganizedByCategory(String issuerType) {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            By secondCategoryHeader = "kotlin".equalsIgnoreCase(issuerType)
                    ? eu.europa.eudi.elements.android.WalletElements.otherCategoryHeader
                    : eu.europa.eudi.elements.android.WalletElements.retailCategoryHeader;
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.governmentCategoryHeader));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(secondCategoryHeader));
        } else {
            By secondCategoryHeader = "kotlin".equalsIgnoreCase(issuerType)
                    ? eu.europa.eudi.elements.ios.WalletElements.otherCategoryHeader
                    : eu.europa.eudi.elements.ios.WalletElements.retailCategoryHeader;
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.governmentCategoryHeader));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(secondCategoryHeader));
        }
    }

    public void attestationCardDisplaysRequiredFields() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.issuerNameDisplayed));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.validUntilLabelOnCard));
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.issuerNameDisplayed));
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.validUntilLabelOnCard));
        }
    }

    public void filterButtonIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.filterButton));
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.filterButton));
        }
    }

    public void clickDoneSign() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickDoneSign)).click();
    }

    public void userScrollUntilRemoveButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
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
        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            for (int i = 0; i < 25; i++) {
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

    public void filterByIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.filterByIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.FILTER_BY.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.filterByIsDisplayed)).getAttribute("name");
            Assert.assertEquals(Literals.Wallet.FILTER_BY.label, pageHeader);
        }
    }

    public void expandFilterSection() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.expandFilterSection)).getText();
            Assert.assertEquals(Literals.Wallet.EXPAND_FILTER_SECTION.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.scanQRText)).getText();
            Assert.assertEquals(Literals.Wallet.SCANQRText.label, pageHeader);
        }
    }

    public void switchesIsDisplayed() {
        boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.switchesIsDisplayed)).isDisplayed();
        Assert.assertTrue("Switches is displayed", pageHeader);
    }

    public void switchesIsDisplayedOnHistory() {
        boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.switchesIsDisplayedOnHistory)).isDisplayed();
        Assert.assertTrue("Switches is displayed", pageHeader);
    }

    public void checkOnRightTop() {
        boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.checkOnRightTop)).isDisplayed();
        Assert.assertTrue("Check on right top is displayed", pageHeader);
    }

    public void eudiPageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.eudiIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.EU_IS_DISPLAYED.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.eudiIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.EU_IS_DISPLAYED.label, pageHeader);
        }
    }

    public void requestedAttestationWithQtsp() {
        this.issuerType = issuerType;
        test.mobile().issuer().successfullySharedMessage();
        test.mobile().wallet().clickExpandVerification();
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin.yml");
            }else{
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin_ios.yml");
            }
        } else {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python.yml");
            }else{
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python_ios.yml");
            }
        }
        test.mobile().wallet().clickDone();
        test.mobile().wallet().selectSigningCertificate();
        test.mobile().wallet().clickCredentialForTests();
        test.mobile().wallet().clickProceed();
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().clickContinue();
        }
        test.mobile().wallet().clickExpandVerification();
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin.yml");
            }else{
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin_ios.yml");
            }
        } else {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python.yml");
            }else{
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python_ios.yml");
            }
        }
        test.mobile().wallet().clickShareButton();
        test.mobile().wallet().createAPin();
    }

    public void sucessScreenWithSignedDocument() {
        test.mobile().issuer().successfullySharedMessage();
        test.mobile().wallet().clickExpandVerification();
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin.yml");
            }else{
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin_ios.yml");
            }
        } else {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python.yml");
            }else{
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python_ios.yml");
            }
        }
        test.mobile().wallet().clickDone();
    }

    public void allowShareOrCloseTheProcess() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().clickX();
        }else{
            test.mobile().wallet().clickDoneSign();
        }
        test.mobile().wallet().dashboardPageIsDisplayed(issuerType);
    }

    public void userIssuesAttestation() throws InterruptedException {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().successMessageOfSetUpPin();
        test.mobile().wallet().clickAddMyDigitalID();
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().wallet().insertPidFromListKotlin();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickClose();
        } else {
            test.mobile().wallet().insertPidFromList();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickDone();
        }
    }

    public void issueSecondAttestation(String issuerType) throws InterruptedException {
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().wallet().insertLearningCredentialFromListKotlin();
            test.mobile().wallet().successMessageIsDisplayedForIssuer();
            test.mobile().wallet().clickClose();
        } else {
            test.mobile().wallet().insertLoyaltyFromList();
            test.mobile().wallet().successMessageIsDisplayedForIssuer();
            test.mobile().wallet().clickExpandVerification();
            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/Loyalty/py_data_on_wallet.yml");
            test.mobile().wallet().clickDone();
        }
    }

    public void qrCodeIsDisplayedOnTheTopRight() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            Boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.qrCodeOnTopRight)).isDisplayed();
            Assert.assertTrue("QR is displayed", pageHeader);
        } else {
            Boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.qrCodeOnTopRight)).isEnabled();
            Assert.assertTrue("QR is displayed", pageHeader);
        }
    }

    public void historyTabIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.historyTab)).getText();
            Assert.assertEquals(Literals.Wallet.HISTORY_TAB.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.historyTab)).getText();
            Assert.assertEquals(Literals.Wallet.HISTORY_TAB.label, pageHeader);
        }
    }

    public void clickInPersonPresentation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.android.WalletElements.InPersonPresentation)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.presenceOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.InPersonPresentation)).click();
        }
    }

    public void clickEnable() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickEnable)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickEnable)).click();
        }
    }

    public void clickOn() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickOn)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.clickAllow)).click();
        }
    }

    public void clickBackOnBlutooth() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickBackOnBlutooth)).click();
        } else {
            //nothing for ios
        }
    }

    public void clickBackOnDevice() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        } else {
            test.mobile().wallet().restartApp();
            test.mobile().wallet().createAPin();
        }
    }

    public void authenticateMyIdentity() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.authenticateMyIdentity)).getText();
            Assert.assertEquals(Literals.Wallet.AUTHENTICATE_ME_IDENTITY.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.authenticateMyIdentity)).getText();
            Assert.assertEquals(Literals.Wallet.AUTHENTICATE_ME_IDENTITY_IOS.label, pageHeader);
        }
    }

    public void scanQrText() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.scanQRText)).getText();
            Assert.assertEquals(Literals.Wallet.SCANQRText.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.scanQRText)).getText();
            Assert.assertEquals(Literals.Wallet.SCANQRText.label, pageHeader);
        }
    }

    public void searchIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.searchIsDsiaplyed)).getText();
            Assert.assertEquals(Literals.Wallet.SEARCH.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.searchIsDsiaplyed)).getText();
            Assert.assertEquals(Literals.Wallet.SEARCH.label, pageHeader);
        }
    }

    public void counterIsDisplayedOnDetails() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.counterIsDisplayedKotlinOnDetails)).getText();
            Assert.assertEquals(Literals.Wallet.COUNTER_DISPLAYED_KOTLIN_ON_DETAILS.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.counterIsDisplayedKotlinOnDetails)).getText();
            Assert.assertEquals(Literals.Wallet.COUNTER_DISPLAYED_KOTLIN_ON_DETAILS.label, pageHeader);
        }
    }

    public void clickFilter() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.filterTab)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.filterTab)).click();
        }
    }

    public void clickDownward() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.downwardIsDisplayed)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.ios.WalletElements.downwardIsDisplayed)).click();
        }
    }

    public void upwardIsDisplayed() {
        boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.upwardIsDisplayed)).isDisplayed();
        Assert.assertTrue("Upward is displayed", pageHeader);
    }

    public void historyIconIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.historyIcon)).isDisplayed();
            Assert.assertTrue("History icon is displayed", pageHeader);
        } else {
            boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.historyIcon)).isDisplayed();
            Assert.assertTrue("History icon is displayed", pageHeader);
        }
    }

    public void clickHistoryTab() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.historyTab)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.historyTab)).click();
        }
    }

    public void historyScreenIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.historyScreen)).getText();
            Assert.assertEquals(Literals.Wallet.HISTORY_TAB.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.historyScreen)).getAttribute("name");
            Assert.assertEquals(Literals.Wallet.HISTORY_TAB.label, pageHeader);
        }
    }

    public void downwardIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.downwardIsDisplayed)).isDisplayed();
            Assert.assertTrue("Downward is displayed", pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.scanQRText)).getText();
            Assert.assertEquals(Literals.Wallet.SCANQRText.label, pageHeader);
        }
    }

    public void clickMenu() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickMenu)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickMenu)).click();
        }
    }

    public void clickChangePin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickChangePin)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickChangePin)).click();
        }
    }

    public void changePinIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.changePinIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.CHANGE_PIN.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.changePinIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.CHANGE_PIN.label, pageHeader);
        }
    }

    public void clickCloseButton() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.WalletElements.clickCloseButton)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickCloseButton)).click();
        }
    }

    public void cancelPinIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.cancelPinIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.CANCEL_PIN.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.cancelPinIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.CANCEL_PIN.label, pageHeader);
        }
    }

    public void welcomeLogoIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.welcomeLogo)).isDisplayed();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.welcomeLogo)).isDisplayed();
        }
    }

    public void welcomeSubtitleIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String subtitle = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.welcomeSubtitle)).getText();
            Assert.assertEquals(Literals.Wallet.WELCOME_SUBTITLE.label, subtitle);
        } else {
            String subtitle = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.welcomeSubtitle)).getText();
            Assert.assertEquals(Literals.Wallet.WELCOME_SUBTITLE.label, subtitle);
        }
    }

    public void typeApin() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.typeApinIsDispalyed)).getText();
            Assert.assertEquals(Literals.Wallet.TYPE_A_PIN.label, pageHeader);
        } else {
            String pageHeader = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.typeApinIsDispalyed)).getText();
            Assert.assertEquals(Literals.Wallet.TYPE_A_PIN.label, pageHeader);
        }
    }

    public void confirmPinLabelIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.confirmPinLabel)).getText();
            Assert.assertEquals(Literals.Wallet.CONFIRM_PIN_LABEL.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.confirmPinLabel)).getText();
            Assert.assertEquals(Literals.Wallet.CONFIRM_PIN_LABEL.label, label);
        }
    }

    public void clickSettings() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.settings)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.settings)).click();
        }
    }

    public void enableRegistrationCertificate() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.enableRegistrationsCertifiacte)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.enableRegistrationsCertifiacte)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.restartRequiredOkButton)).click();
        }
    }

    public void clickPresentationTransaction() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.presentationTransaction)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.presentationTransaction)).click();
        }
    }

    public void transactionInformationIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.transactionInformationIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.TRANSACTION_INFORMATION.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.transactionInformationIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.TRANSACTION_INFORMATION.label, label);
        }
    }

    public void clickViewDetails() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickViewDetails)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickViewDetails)).click();
        }
    }

    public void intededUseIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.intededUse)).getText();
            Assert.assertEquals(Literals.Wallet.INTETED_USE.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.intededUse)).getText();
            Assert.assertEquals(Literals.Wallet.INTETED_USE.label, label);
        }
    }

    public void forTestingPurposes() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.forTestingPurposes)).getText();
            Assert.assertEquals(Literals.Wallet.FOR_TESTING_PURPOSES.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.forTestingPurposes)).getText();
            Assert.assertEquals(Literals.Wallet.FOR_TESTING_PURPOSES_IOS.label, label);
        }
    }

    public void privacyPolicyIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.privacyPolicy)).getText();
            Assert.assertEquals(Literals.Wallet.PRIVACY_POLICY.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.privacyPolicy)).getText();
            Assert.assertEquals(Literals.Wallet.PRIVACY_POLICY.label, label);
        }
    }

    public void urlPrivacyPolicyIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.urlPrivacyPolicy)).getText();
            Assert.assertEquals(Literals.Wallet.URL_PRIVACY.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.urlPrivacyPolicy)).getText();
            Assert.assertEquals(Literals.Wallet.URL_PRIVACY.label, label);
        }
    }

    public void dataSharedIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.dataSharedIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.DATA_SHARED.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.dataSharedIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.DATA_SHARED.label, label);
        }
    }

    public void scrollUntilDataShared() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            for (int i = 0; i < 7; i++) {
                try {
                    WebElement pidElement = driver.findElement(eu.europa.eudi.elements.android.WalletElements.dataSharedIsDisplayed);
                    if (pidElement.isDisplayed()) break;
                } catch (Exception e) {
                    MobileActionsUtils.slowScroll();
                }
            }
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));

        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            int i = 1;
            while (i < 6) {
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

    public void familyNameOnHistory() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.familyNameOnHistory)).getText();
            Assert.assertEquals(Literals.Wallet.FAMILY_NAME_HISTORY.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.familyNameOnHistory)).getText();
            Assert.assertEquals(Literals.Wallet.FAMILY_NAME_HISTORY.label, label);
        }
    }

    public void givemNameOnHistory() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.givenNameOnHistory)).getText();
            Assert.assertEquals(Literals.Wallet.GIVEN_NAME_HISTORY.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.givenNameOnHistory)).getText();
            Assert.assertEquals(Literals.Wallet.GIVEN_NAME_HISTORY.label, label);
        }
    }

    public void birthDateOnHistory() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.birthDateOnHistory)).getText();
            Assert.assertEquals(Literals.Wallet.BIRTH_DATE.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.birthDateOnHistory)).getText();
            Assert.assertEquals(Literals.Wallet.BIRTH_DATE.label, label);
        }
    }

    public void scrollUntilInitiateDeletion() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            for (int i = 0; i < 7; i++) {
                try {
                    WebElement pidElement = driver.findElement(eu.europa.eudi.elements.android.WalletElements.initiateDeletion);
                    if (pidElement.isDisplayed()) break;
                } catch (Exception e) {
                    MobileActionsUtils.slowScroll();
                }
            }
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));

        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            int i = 1;
            while (i < 6) {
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

    public void scrollUntilDataDeletionRequestInitiation() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

            for (int i = 0; i < 7; i++) {
                try {
                    WebElement pidElement = driver.findElement(eu.europa.eudi.elements.android.WalletElements.dataDeletionRequestInitiation);
                    if (pidElement.isDisplayed()) break;
                } catch (Exception e) {
                    MobileActionsUtils.slowScroll();
                }
            }
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(50));

        } else {
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            int i = 1;
            while (i < 6) {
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

    public void initiateDeletionIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.initiateDeletion)).getText();
            Assert.assertEquals(Literals.Wallet.INITIATE_DELETION.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.initiateDeletion)).getText();
            Assert.assertEquals(Literals.Wallet.INITIATE_DELETION.label, label);
        }
    }

    public void clickInitiateDeletion() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.initiateDeletion)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.initiateDeletion)).click();
        }
    }

    public void informationalScreen() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.informationalScreen)).getText();
            Assert.assertEquals(Literals.Wallet.INFORMATIONAL_SCREEN.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.informationalScreen)).getText();
            Assert.assertEquals(Literals.Wallet.INFORMATIONAL_SCREEN.label, label);
        }
    }

    public void clarifyForCommunicationChanel() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clarifyForCommunicationChanel)).getText();
            Assert.assertEquals(Literals.Wallet.CLARIFY_FOR_COMMUNICATION_CHANEL.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait(). until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clarifyForCommunicationChanel)).getText();
            Assert.assertEquals(Literals.Wallet.CLARIFY_FOR_COMMUNICATION_CHANEL_IOS.label, label);
        }
    }

    public void notesForTheRequest() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.notesForRequest)).getText();
            Assert.assertEquals(Literals.Wallet.NOTES_FOR_REQUEST.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.notesForRequest)).getText();
            Assert.assertEquals(Literals.Wallet.NOTES_FOR_REQUEST.label, label);
        }
    }

    public void theRelyingPartyIsResponsible() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.theRelyingPartyIsResponsible)).getText();
            Assert.assertTrue(label.contains(Literals.Wallet.THE_RELYING_PARTY_IS_RESPONSIBLE.label));
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.theRelyingPartyIsResponsible)).getText();
            Assert.assertTrue(label.contains(Literals.Wallet.THE_RELYING_PARTY_IS_RESPONSIBLE_IOS.label));
        }
    }

    public void buttonToWebsite() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.buttonToWebsite)).getText();
            Assert.assertEquals(Literals.Wallet.BUTTON_TO_WEBSITE.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.buttonToWebsite)).getText();
            Assert.assertEquals(Literals.Wallet.BUTTON_TO_WEBSITE_IOS.label, label);
        }
    }

    public void clickButtonToWebsite() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.buttonToWebsite)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.buttonToWebsite)).click();
        }
    }

    public void dataDeletionRequestInitiation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.dataDeletionRequestInitiation)).getText();
            Assert.assertEquals(Literals.Wallet.DATA_DELETION_REQUEST_INITIATION.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.dataDeletionRequestInitiation)).getText();
            Assert.assertEquals(Literals.Wallet.DATA_DELETION_REQUEST_INITIATION.label, label);
        }
    }

    public void previousDataDeletionIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.previousDataDeletionIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PREVIOUS_DATA_DELETION_IS_DISPLAYED.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.previousDataDeletionIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.PREVIOUS_DATA_DELETION_IS_DISPLAYED_IOS.label, label);
        }
    }

    public void clickdataDeletionRequestInitiation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.dataDeletionRequestInitiation)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.dataDeletionRequestInitiation)).click();
        }
    }

    public void dataDeletionRequestInitiationIsNotDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            List<WebElement> elements = test.mobileWebDriverFactory().getDriverAndroid().findElements(eu.europa.eudi.elements.android.WalletElements.dataDeletionRequestInitiation);
            Assert.assertFalse("The View previous data deletion requests link should not be displayed", !elements.isEmpty() && elements.get(0).isDisplayed());
        } else {
            List<WebElement> elements = test.mobileWebDriverFactory().getDriverIos().findElements(eu.europa.eudi.elements.ios.WalletElements.dataDeletionRequestInitiation);
            Assert.assertFalse("The View previous data deletion requests link should not be displayed", !elements.isEmpty() && elements.get(0).isDisplayed());
        }
    }

    public void scrollUntilInitiateDeletionIsDisabled() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.initiateDeletion)).isSelected();
            Assert.assertFalse("Initiate Deletion is Disabled", label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.initiateDeletion)).getText();
            Assert.assertEquals(Literals.Wallet.INITIATE_DELETION.label, label);
        }
    }

    public void clickAboutEudiWallet() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.aboutEudiWallet)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.aboutEudiWallet)).click();
        }
    }

    public void trustMarkIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.trustMarkIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.TRUSTMARK_IS_DISPLAYED.label, label);
        } else {
            // The trust mark title is localized; "EU Digital Identity Wallet" is present in both languages.
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.EU_IS_DISPLAYED.label, label);
        }
    }

    public void trustMarkContentIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.trustMarkContentIsDisplayed)).isDisplayed();
            Assert.assertTrue("Trust Mark is displayed", label);
        } else {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkContentIsDisplayed)).isDisplayed();
            Assert.assertTrue("Trust Mark is displayed", label);
        }
    }

    public void linkToWalletProviderIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.linkToWalletProviderIsDisplayed)).isDisplayed();
            Assert.assertTrue("Link is displayed", label);
        } else {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.linkToWalletProviderIsDisplayed)).isDisplayed();
            Assert.assertTrue("Link is displayed", label);
        }
    }

    public void selectlinkToWalletProvider() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.linkToWalletProviderIsDisplayed)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.linkToWalletProviderIsDisplayed)).click();
        }
    }

    public void europeanCommissionWebPage() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.europeanCommissionWebPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.EUROPEAN_COMMISSION_IS_DISPLAYED.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.europeanCommissionWebPageIsDisplayed)).getText();
            Assert.assertEquals(Literals.Wallet.EUROPEAN_COMMISSION_IS_DISPLAYED.label, label);
        }
    }

    public void linkToWalletSolutionInformationPage() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String label = test.mobileWebDriverFactory()
                    .getWait()
                    .until(ExpectedConditions.visibilityOfElementLocated(
                            eu.europa.eudi.elements.android.WalletElements.linkToWalletSolutionInformationPage))
                    .getText();

            String expected = Literals.Wallet.LINK_TO_WALLET_SOLUTION_INFORMATION.label;

            Assert.assertEquals(
                    expected.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim(),
                    label.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim()
            );
        } else {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.linkToWalletSolutionInformationPage)).isDisplayed();
            Assert.assertTrue("Link is displayed", label);
        }
    }

    public void clicklinkToWalletSolutionInformationPage() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clicklinkToWalletSolutionInformationPage)).click();
        } else {
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.linkToWalletSolutionInformationPage)).click();
        }
    }

    public void EUTrustMarkLogoIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.EUTrustMarkLogoIsDisplayed)).isDisplayed();
            Assert.assertTrue("Link is displayed", label);
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void changeDeviceLanguageToGermanAndVerifyTrustMarkText() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();

            driver.activateApp("com.android.settings");
            scrollToTextInSettings("General management", 10);
            clickByTextInSettings("General management");
            scrollToTextInSettings("Language", 6);
            clickByTextInSettings("Language");
            clickByTextInSettings("Add language");
            scrollToTextInSettings("Deutsch", 15);
            clickByTextInSettings("Deutsch");
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(
                    eu.europa.eudi.elements.android.WalletElements.settingsCountryGermany)).click();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(
                    eu.europa.eudi.elements.android.WalletElements.settingsSetAsDefault)).click();
            driver.activateApp(test.envDataConfig().getAppiumAndroidAppPackage());
            WebElement pinField = test.mobileWebDriverFactory().getWait().until(
                    ExpectedConditions.presenceOfElementLocated(AppiumBy.className("android.widget.EditText")));
            pinField.click();
            for (char digit : test.envDataConfig().getPin().toCharArray()) {
                driver.pressKey(new KeyEvent(AndroidKey.valueOf("DIGIT_" + digit)));
            }
            test.mobile().wallet().clickMenu();
            test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(
                    eu.europa.eudi.elements.android.WalletElements.aboutEudiWallet)).click();
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(
                    eu.europa.eudi.elements.android.WalletElements.trustMarkContentIsDisplayedGerman)).getText();
            Assert.assertEquals(Literals.Wallet.TRUSTMARK_CONTENT_IS_DISPLAYED_GERMAN.label, label);
        } else {
            String label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(
                    eu.europa.eudi.elements.ios.WalletElements.trustMarkContentIsDisplayedGerman)).getText();
            Assert.assertEquals(Literals.Wallet.TRUSTMARK_CONTENT_IS_DISPLAYED_GERMAN.label, label);
        }
    }

    public void scrollToTextInSettings(String text, int maxSwipes) {
        AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
        for (int i = 0; i < maxSwipes; i++) {
            try {
                WebElement el = driver.findElement(AppiumBy.androidUIAutomator(
                        "new UiSelector().text(\"" + text + "\")"));
                if (el.isDisplayed()) return;
            } catch (Exception e) {
                // not visible yet, keep scrolling
            }
            slowScroll(driver);
        }
    }

    public void clickByTextInSettings(String text) {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(
                AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")"))).click();
    }

    public void openDigitalWallet() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.openDigitalWallet)).click();
    }

    public void continueToTrustSite() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.continueToTrustSite)).click();
    }

    public void clickUnderstandTheRisk() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickUnderstandTheRisk)).click();
    }

    public void clickAccept() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.clickAccept)).click();
    }

    public void clickCancelOnWallet() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickCancelOnWallet)).click();
    }

    public void logsIsNotDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            AndroidDriver driver =
                    (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
            Assert.assertFalse(
                    "The text 'logs' should not be displayed",
                    driver.getPageSource().contains("logs")
            );
        } else {

        }
    }

    public void websiteIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.websiteIsDisplayed)).isDisplayed();
            Assert.assertTrue("Web form", label);
        } else {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.websiteIsDisplayed)).isDisplayed();
            Assert.assertTrue("Website", label);
        }
    }

    public void textAboveTheListOfPreviousAttempts() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.textAboveTheListOfPreviousAttempts)).isDisplayed();
            Assert.assertTrue("Data deletion requests are completed outside the wallet; therefore their final outcome cannot be tracked.", label);
        } else {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.textAboveTheListOfPreviousAttempts)).isDisplayed();
            Assert.assertTrue("Data deletion requests are completed outside the wallet; therefore their final outcome cannot be tracked.", label);
        }
    }

    public void dateOfAttempt() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            String currentDate = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH));

            By dateElement = By.xpath(
                    "//android.widget.TextView[starts-with(@text,'" + currentDate + " - ')]"
            );

            WebDriverWait wait = new WebDriverWait(
                    test.mobileWebDriverFactory().getDriverAndroid(),
                    Duration.ofSeconds(30)
            );

            Assert.assertTrue(
                    "Current date is not displayed: " + currentDate,
                    wait.until(ExpectedConditions.visibilityOfElementLocated(dateElement))
                            .isDisplayed()
            );
        } else {
            String currentDate = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH));

            By dateElement = By.xpath(
                    "//XCUIElementTypeStaticText[starts-with(@name,'" + currentDate + " - ')]"
            );

            WebDriverWait wait = new WebDriverWait(
                    test.mobileWebDriverFactory().getDriverIos(),
                    Duration.ofSeconds(30)
            );

            Assert.assertTrue(
                    "Current date is not displayed: " + currentDate,
                    wait.until(ExpectedConditions.visibilityOfElementLocated(dateElement))
                            .isDisplayed()
            );
        }
    }

    public void scrollUpForPresentationScreen() {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                AndroidDriver driver = (AndroidDriver) test.mobileWebDriverFactory().getDriverAndroid();
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));
                int maxScrolls = 10;     // safety limit
                int count = 0;
                By locator = By.xpath("//android.widget.TextView[@text=\"Transaction information\"]");
                while (driver.findElements(locator).isEmpty() && count < maxScrolls) {
                    MobileActionsUtils.slowScrollUp();
                    count++;
                }

                if (driver.findElements(locator).isEmpty()) {
                    throw new RuntimeException("Transaction information not found after scrolling up");
                }
            } else {
                IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

                int maxScrolls = 10;
                int count = 0;

                By locator = By.xpath(
                        "//XCUIElementTypeStaticText[@name='Transaction information' " +
                                "or @label='Transaction information' " +
                                "or @value='Transaction information']"
                );

                while (driver.findElements(locator).isEmpty() && count < maxScrolls) {
                    MobileActionsUtils.slowScrollUp();
                    count++;
                }

                if (driver.findElements(locator).isEmpty()) {
                    throw new RuntimeException("Transaction information not found after scrolling up");
                }
            }
        }

    public void clickFirstTransaction() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.clickTransaction)).click();
    }

    public void deleteButtonIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.deleteButtonIsDisplayed)).isDisplayed();
            Assert.assertTrue("Delete", label);
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void clickDeleteButton() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.deleteButtonIsDisplayed)).click();
    }

    public void confirmationDialogIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.confirmationDialogIsDisplayed)).isDisplayed();
            Assert.assertTrue("Delete transaction?", label);
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void warningMessageIsDisplayed() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.warningMessageIsDisplayed)).isDisplayed();
            Assert.assertTrue("This transaction record will be permanently deleted from your wallet. Losing this record may make it harder to exercise your data protection rights, including requesting data deletion or reporting misuse.", label);
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void deleteButtonIsDisplayedOnConfirmation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.deleteButtonsDisplayedOnConfirmation)).isDisplayed();
            Assert.assertTrue("Delete", label);
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void cancelButtonIsDisplayedOnConfirmation() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.cancelButtonsDisplayedOnConfirmation)).isDisplayed();
            Assert.assertTrue("Cancel", label);
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void transactionIsStillVisible() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.firstTransactionIsVisible)).isDisplayed();
            Assert.assertTrue("Digital Credentials Issuer", label);
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void clickDeleteButtonOnConfirmation() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.deleteButtonsDisplayedOnConfirmation)).click();
    }

    public void transactionIsNoLongerShown() {
        By issuerElement = By.xpath(
                "//android.widget.TextView[@text=\"Signing\"]"
        );

        WebDriverWait wait = new WebDriverWait(
                test.mobileWebDriverFactory().getDriverAndroid(),
                Duration.ofSeconds(30)
        );

        Assert.assertTrue(
                "Digital Credentials Issuer is still visible",
                wait.until(ExpectedConditions.invisibilityOfElementLocated(issuerElement))
        );
    }

    public void transactionIsNoLongerShownForIssuance() {
        By issuerElement = By.xpath("(//android.widget.TextView[@text=\"Digital Credentials Issuer\"])[3]");

        WebDriverWait wait = new WebDriverWait(
                test.mobileWebDriverFactory().getDriverAndroid(),
                Duration.ofSeconds(30)
        );

        Assert.assertTrue(
                "Digital Credentials Issuer is no visible",
                wait.until(ExpectedConditions.invisibilityOfElementLocated(issuerElement))
        );
    }

    public void searchForIt() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickSearch)).click();

        AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();

        WebElement searchBar = test.mobileWebDriverFactory().getWait().until(
                ExpectedConditions.elementToBeClickable(AppiumBy.className("android.widget.EditText"))
        );
        searchBar.click();
        searchBar.clear();
        searchBar.sendKeys("Wallet-Centric");

        try {
            ((AndroidDriver) driver).hideKeyboard();
        } catch (Exception e) {
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        }
    }

    public void searchForActive() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.elementToBeClickable(eu.europa.eudi.elements.android.IssuerElements.clickSearch)).click();

        AppiumDriver driver = (AppiumDriver) test.mobileWebDriverFactory().getDriverAndroid();

        WebElement searchBar = test.mobileWebDriverFactory().getWait().until(
                ExpectedConditions.elementToBeClickable(AppiumBy.className("android.widget.EditText"))
        );
        searchBar.click();
        searchBar.clear();
        searchBar.sendKeys("Digital Credentials Issuer");

        try {
            ((AndroidDriver) driver).hideKeyboard();
        } catch (Exception e) {
            ((AndroidDriver) driver).pressKey(new KeyEvent(AndroidKey.BACK));
        }
    }

    public void emptyStateMessage() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.emptyState)).isDisplayed();
            Assert.assertTrue("No transactions found. Try changing your search query or filters.", label);
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void clickThirdIssuance() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickThirdIssuance)).click();
    }

    public void transactionIsVisible() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.android.WalletElements.transactionsIsVisible)).isDisplayed();
        } else {
            // iOS: the trust mark logo is rendered as part of the trust mark header (localized title)
            boolean label = test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(eu.europa.eudi.elements.ios.WalletElements.trustMarkTitleIsDisplayed)).isDisplayed();
            Assert.assertTrue("EU Digital Identity Wallet Trust Mark is displayed", label);
        }
    }

    public void deleteOneByOne() {

        AndroidDriver driver = (AndroidDriver)
                test.mobileWebDriverFactory().getDriverAndroid();

        By arrowRight = By.xpath(
                "(//android.view.View[@content-desc='Arrow right'])[1]"
        );

        By noTransactions = By.xpath(
                "//android.widget.TextView[@text='No transactions found. Try changing your search query or filters.']"
        );

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        int maxAttempts = 30;

        for (int i = 0; i < maxAttempts; i++) {

            // Wait until either a transaction or the empty state is displayed
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.elementToBeClickable(arrowRight),
                    ExpectedConditions.visibilityOfElementLocated(noTransactions)
            ));

            // If no transactions are displayed, exit the method
            if (ExpectedConditions.visibilityOfElementLocated(noTransactions)
                    .apply(driver) != null) {

                System.out.println("No transactions found.");
                return;
            }

            // Click the first available transaction
            wait.until(
                    ExpectedConditions.elementToBeClickable(arrowRight)
            ).click();

            // Perform deletion
            test.mobile().wallet().clickDeleteButton();
            test.mobile().wallet().clickDeleteButtonOnConfirmation();

            System.out.println("Attempt: " + (i + 1));
        }

        // Verify empty state after maximum attempts
        Assert.assertTrue(
                "No transactions found message is not displayed",
                wait.until(
                        ExpectedConditions.visibilityOfElementLocated(noTransactions)
                ).isDisplayed()
        );
    }

    public void clickXOnSearch() {
        test.mobileWebDriverFactory().getWait().until(ExpectedConditions.visibilityOfElementLocated(WalletElements.clickXOnSearch)).click();
    }
}
