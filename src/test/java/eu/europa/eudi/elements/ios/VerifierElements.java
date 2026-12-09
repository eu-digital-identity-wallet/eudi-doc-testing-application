package eu.europa.eudi.elements.ios;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class VerifierElements {
    public static By clickPersonIdentificationData = By.xpath("//XCUIElementTypeButton[@name=\"Person Identification Data (PID)\"]");
    public static By clickNext = By.xpath("//XCUIElementTypeButton[@name=\"Next\"]");
    public static By chooseWallet = By.xpath("//XCUIElementTypeStaticText[@name=\"OPEN WITH YOUR WALLET\"]");
    public static By viewDataPage = By.xpath("//XCUIElementTypeStaticText[@name=\"Issuance request\"]");
    public static By walletResponded = By.xpath("//XCUIElementTypeStaticText[@name=\"eu.europa.ec.eudi.pid.1\"]");
    public static By chooseWalletPageDisplayed = By.xpath("//XCUIElementTypeStaticText[@name=\"Invoke Wallet\"]");
    public static By selectAttributesBy = By.xpath("(//XCUIElementTypeButton[@name='-- attributes by --'])[3] | (//XCUIElementTypeOther[@name='-- attributes by --'])[2]");
    public static By clickFormat = By.xpath("(//XCUIElementTypeButton[@name='-- format --'])[3] | (//XCUIElementTypeOther[@name='-- format --'])[2]");
    public static By msoMdoc = By.xpath("//XCUIElementTypeOther[@name=\"mso_mdoc\"]");
    public static By clickSubmit = By.xpath("//XCUIElementTypeButton[@name=\"Submit\"]");
    public static By clickDataMdl = By.xpath("//XCUIElementTypeButton[@label=\"Mobile Driving Licence (MDL)\"]");
    public static By selectAttributesMdl = By.xpath("(//XCUIElementTypeButton[@label=\"-- attributes by --\"])[2]");
    public static By specificAttributesMdl = By.xpath("//XCUIElementTypeOther[@name=\"Specific attributes\"]");
    public static By clickFormatMdl = By.xpath("(//XCUIElementTypeButton[@label=\"-- format --\"])[2]");
    public static By msoMdocMdl = By.xpath("//XCUIElementTypeOther[@name=\"mso_mdoc\"]");
    public static By selectAttributeButton = By.xpath("//XCUIElementTypeButton[@name=\"Select Attributes\"]");
    public static By clickSelectAttributes = By.xpath("//XCUIElementTypeButton[@name=\"Select\"]");
    public static By viewDataPageOnWallet = By.xpath("//XCUIElementTypeStaticText[@name=\"Data sharing request\"]");
    public static By walletRespondedMdlKotlin = By.id("org.iso.18013.5.1.mDL");
    public static By clickViewContent = By.id("View Content");
    public static By sdJwt = AppiumBy.accessibilityId("dc+sd-jwt");
    public static By walletRespondedSdJwt = By.xpath("//XCUIElementTypeStaticText[@name=\"urn:eudi:pid:1\"]");
    public static By transactionCodePage = By.xpath("//XCUIElementTypeStaticText[@name=\"Digital Credentials Issuer requires verification\"]");
    public static By deferredIsDisplayed = By.xpath("//XCUIElementTypeStaticText[@name=\"PID (MSO Mdoc Deferred)\" or @name=\"PID (MSO Mdoc deferred)\"]");
    public static By deferredIsDisplayedKotlin = By.xpath("//XCUIElementTypeStaticText[@name=\"PID (MSO MDoc) (deferred)\"]");
    public static By clickDeviceRequest = By.xpath("//XCUIElementTypeOther[@name=\"DeviceRequest Version:\" and @value=\"1.1\"]");
    public static By chooseSecond = By.xpath("//XCUIElementTypeButton[@name=\"1.0\"]");
    public static By clickMandatoryDataElements = By.xpath("//XCUIElementTypeButton[@name=\"Mandatory data elements\"]");
    public static By noAttestationFound = By.xpath("//XCUIElementTypeStaticText[@name=\"There are no eligible IDs available on your device.\"]");
    public static By clickClose = By.xpath("//XCUIElementTypeButton[@name=\"Close\"]");
    public static By clickPersonalId = By.xpath("//XCUIElementTypeButton[@name=\"Personal ID (mdoc)\"]");
    public static By multipazVerifierResponded = By.xpath("//XCUIElementTypeStaticText[@name=\"Received 1 credentials\"]");
    public static By clickCloseAfterNoFinding = By.xpath("//XCUIElementTypeStaticText[@name=\"Close\"]");
    public static By clickSubmitOnWeb = By.xpath("//span[@class='mdc-button__label' and normalize-space()='Submit']");
    public static By selectAttributeButtonSecond = By.xpath("//XCUIElementTypeButton[@name='Mobile Driving Licence (MDL)']" + "/following-sibling::XCUIElementTypeButton[@name='Select Attributes']");
}