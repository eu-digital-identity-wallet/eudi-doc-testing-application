package eu.europa.eudi.elements.android;

import eu.europa.eudi.utils.config.EnvDataConfig;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class IssuerElements {

    private static final String PYTHON_ISSUER_URL = new EnvDataConfig().getPythonUrl().replaceAll("/+$", "");

    public static By requestCredentialsPageIsDisplayed = By.xpath("//android.widget.TextView[@text=\"Please select credentials\"]");
    public static By checkPID = By.xpath("//android.widget.TextView[@text=\" PID (MSO Mdoc)\"]/preceding-sibling::android.widget.CheckBox"); //(//android.widget.CheckBox[@resource-id="check"])[8]
    public static By clickSubmitButton = By.xpath("//android.widget.Button[@text=\"Submit\"]");
    public static By qrCodeIsDisplayed = By.xpath("//android.widget.TextView[@text=\"QR Code\"]");
    public static By qrCodeIsDisplayedKotlin = AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Scan the generated QR Code to issue the requested Credentials:\")");
    public static By authenticationPageIsDisplayed = By.xpath("//android.widget.TextView[@text=\"Authentication Method Selection\"]");
    public static By clickCountrySelection = By.xpath("//android.widget.RadioButton[@text=\"Country Selection\"]");
    public static By successfullyShared = By.id("document_success_screen_content_header_description");
    public static By authorizePageIsDisplayed = By.xpath("//android.widget.TextView[@text=\"Please review the selected attributes before sending to the EudiWallet demo app.\"]");
    public static By clickGivenName = By.xpath("//android.view.View[@text=\"Given Name\"]/following-sibling::android.widget.EditText[1]\n");
    public static By clickFamilyName = By.xpath("//android.view.View[@text='Family Name']/../android.widget.EditText");
    public static By clickBirthDate = By.xpath("//*[@resource-id=\"field-birthdate\" or @resource-id=\"field-birth_date\"]");
    public static By enterDocumentNumber = By.xpath("//android.view.View[@text=\"Document Number\"]/following-sibling::android.widget.EditText[1]\n");
    public static By clickIssueDate = By.xpath("//android.widget.DatePicker[@resource-id=\"field-driving_privileges[0][issue_date]\"]");
    public static By clickExpiryDate = By.xpath("//android.widget.DatePicker[@resource-id=\"field-driving_privileges[0][expiry_date]\"]");
    public static By clickEndingDate = By.xpath("//android.widget.DatePicker[@resource-id=\"field-driving_privileges[0][expiry_date]\"]");
    public static By clickSubmit =  By.xpath("//android.widget.Button[@text=\"Submit\"]");
    public static By clickScreen = By.xpath("//android.view.View[@text=\"Expiry Date\"]");
    public static By authorize = By.xpath("//android.widget.Button[@text=\"Authorize\"]");
    public static By clickPlaceOfBirth = By.xpath("//android.widget.TextView[@text=\"Place of Birth\" or @text=\"Place Of Birth\"]");
    public static By clickCountryCode = By.xpath("//android.view.View[@text='Country Code']/../android.widget.EditText");
    public static By clickSocialSecurityPin = By.xpath("//android.view.View[@text='Social Security Pin']/../android.widget.EditText");
    public static By clickInstitutionId = By.xpath("//android.view.View[@text='Institution Id']/../android.widget.EditText");
    public static By clickDocumentId = By.xpath("//android.view.View[@text='Document Id']/../android.widget.EditText");
    public static By clickCountry = By.xpath("//android.view.View[@text='Country']/../android.widget.EditText[1]");
    public static By closeKeyboardForm = By.xpath("//android.view.View[@text=\"Family Name\"]");
    public static By clickConfirm = By.xpath("//android.widget.Button[@text=\"Confirm\"]");
    public static By enterCode = By.xpath("//android.view.View[@text='Code']/following-sibling::android.widget.EditText[1]");
    public static By clickGenerateButton = By.xpath("//android.widget.Button[@resource-id=\"generateButton\"]");
    public static By clickUsername = AppiumBy.androidUIAutomator("new UiSelector().resourceId(\"username\")");
    public static By clickPassword = By.xpath("//android.widget.EditText[@resource-id=\"password\"]");
    public static By pidMsoMdoc = By.xpath("//android.widget.CheckBox[@resource-id=\"credentialId-Pid-0\"]");
    public static By pidMsoMdocIssuer = By.xpath("//android.widget.CheckBox[@resource-id=\"check\" and @text=\"PID (MSO Mdoc)\"]");
    public static By pidDeferred = By.xpath("//android.widget.CheckBox[@resource-id=\"credentialId-Pid-3\"]");
    public static By nationality = By.xpath("//android.widget.TextView[@text=\"Nationality\"]");
    public static By signPageIsDisplayed = By.xpath("//android.widget.TextView[@resource-id=\"kc-page-title\"]");
    public static By usernameWeb = By.cssSelector("#username");
    public static By passwordWeb = By.cssSelector("#password");;
    public static By loginSubmit = By.xpath("//android.widget.Button[@resource-id=\"kc-login\"]");;
    public static By loginSubmitWeb = By.cssSelector("#kc-login");;
    public static By clickIssuerCredentialOffer = By.xpath("//android.widget.TextView[@text=\"" + PYTHON_ISSUER_URL + "/credential_offer\"]");
    public static By selectCountryOfOriginIsDisplayed = By.xpath("//android.widget.TextView[@text=\"Please select your country of origin\"]");;
    public static By pidSDJWT = By.xpath("//android.widget.CheckBox[@resource-id=\"credentialId-Pid-2\"]");;
    public static By pidSDJWTIssuer = By.xpath("//android.view.View[@resource-id=\"selectCredential\"]/android.view.View[8]");
    public static By clientIdLoyalty = By.xpath("//android.view.View[@resource-id=\"selectCountryForm\"]/android.widget.EditText[1]");
    public static By companyLoyalty = By.xpath("//android.view.View[@resource-id=\"selectCountryForm\"]/android.widget.EditText[2]");
    public static By familyNameLoyalty = By.xpath("//android.view.View[@resource-id=\"selectCountryForm\"]/android.widget.EditText[3]");
    public static By givenNameLoyalty = By.xpath("//android.widget.EditText[@resource-id=\"field-given_name\"]");
    public static By clickSubmitButtonIssuer = By.xpath("//android.widget.Button[@resource-id=\"btncheck\"]");
    public static By clickSearch = By.xpath("//android.widget.TextView[@text=\"Search\"]");
}
