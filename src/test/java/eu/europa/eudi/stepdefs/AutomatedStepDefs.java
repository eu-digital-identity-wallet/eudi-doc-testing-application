package eu.europa.eudi.stepdefs;

import eu.europa.eudi.data.Literals;
import eu.europa.eudi.elements.android.WalletElements;
import eu.europa.eudi.utils.TestSetup;
import io.appium.java_client.ios.IOSDriver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.io.IOException;
import java.util.List;

public class AutomatedStepDefs {

    private final TestSetup test = TestHooks.getTest();
    public String selectiveDisclosure;
    public String issuerType;
    public String credential;
    public String issuanceMethod;


    @Given("user opens Verifier App")
    public void userOpensVerifierApp() {
        test.mobile().wallet().userOpensVerifier();
        test.mobile().verifier().launchSafari();
        test.mobile().verifier().appOpensSuccessfully();
    }

    @When("the user enters their PIN")
    public void theUserEntersTheirPIN() {
        test.mobile().wallet().createAPin();
    }

    @When("the user enters the correct PIN")
    public void theUserEntersTheCorrectPIN() {
        test.mobile().wallet().createAPin();
    }

    @Given("the user is on the Login screen")
    public void theUserIsOnTheLoginScreen() throws InterruptedException {
        test.mobile().wallet().restartApp();
    }

    @Given("the test is being ignored")
    public void theTestIsBeingIgnored() {
        test.mobile().wallet().skippedTest();
    }

    @Then("the user should see the home screen")
    public void theUserShouldSeeTheHomeScreen() {
        test.mobile().wallet().homePageIsDisplayed();
    }

    @Given("the user is on the home screen")
    public void theUserIsOnTheHomeScreen() throws InterruptedException {
        theUserIsOnTheLoginScreen();
        theUserEntersTheirPIN();
        theUserShouldSeeTheHomeScreen();
    }

    @When("the user navigates to the Documents screen")
    public void theUserNavigatesToTheDocumentsScreen() {
        if ("Python".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().clickOnDocuments();
        }
    }

    @Then("the Documents screen is displayed")
    public void theDocumentsScreenIsDisplayed() {
        test.mobile().wallet().documentsPageIsDisplayed();
    }

    @Given("the user is on the Documents screen")
    public void theUserIsOnTheDocumentsScreen() throws InterruptedException {
        theUserIsOnTheHomeScreen();
        theUserNavigatesToTheDocumentsScreen();
        theDocumentsScreenIsDisplayed();
    }

    @When("the user selects to add a new document")
    public void theUserSelectsToAddANewDocument() {
        test.mobile().wallet().addDocButton();
    }

    @And("the user selects to add a new document From list")
    public void theUserSelectsToAddANewDocumentFromList() {
        test.mobile().wallet().clickFromList();
    }


    @Given("the user is viewing the predefined list of attestations")
    public void theUserIsViewingThePredefinedListOfAttestations() throws InterruptedException {
        theUserIsOnTheDocumentsScreen();
        theUserSelectsToAddANewDocument();
        theUserSelectsToAddANewDocumentFromList();
    }

    @When("the user selects one attestation to be issued")
    public void theUserSelectsOneAttestationToBeIssued() throws InterruptedException {
        test.mobile().wallet().scrollUntilPID();
        test.mobile().wallet().clickPID();
        test.mobile().issuer().issuePID("PID (MSO Mdoc)");
    }

    @Then("the wallet displays a success screen")
    public void theWalletDisplaysASuccessScreen() {
        test.mobile().issuer().successfullySharedMessage();
    }

    @When("the user closes the success screen")
    public void theUserClosesTheSuccessScreen() {
        test.mobile().wallet().clickDone();
    }

    @Then("the user navigates back to the Home screen")
    public void theUserShouldBeNavigatedBackToTheHomeScreen() {
        test.mobile().wallet().documentsPageIsDisplayed();
    }

    @When("the user chooses to issue a doc with pre-authorization")
    public void theUserChoosesToIssueADocWithPreAuthorization() throws InterruptedException {
        test.mobile().issuer().launchSafari();
        test.mobile().issuer().requestCredentialsPageIsDisplayed();
        test.mobile().issuer().scrollUntilFindSubmit();
        test.mobile().issuer().clickPersonalIdentificationData();
        test.mobile().issuer().clickSubmitButton();
    }

    @Then("the user registers their personal data")
    public void theUserRegistersTheirPersonalData() throws InterruptedException {
        test.mobile().issuer().formIsDisplayed();
        test.mobile().issuer().enterFamilyName();
        test.mobile().issuer().enterGivenName();
        test.mobile().issuer().chooseBirthDate();
        test.mobile().issuer().enterCountry();
        test.mobile().issuer().scrollUntilCountryCode();
        test.mobile().issuer().enterCountryCode();
        test.mobile().issuer().scrollUntilFindSubmit();
        test.mobile().issuer().clickSubmit();
        test.mobile().issuer().authorizeIsDisplayed();
        test.mobile().issuer().scrollUntilAuthorize();
        test.mobile().issuer().clickAuthorize();
    }

    @And("a transaction code has been created")
    public void aTransactionCodeHasBeenCreated() {
        test.mobile().issuer().transactionCodeIsDisplayed();
    }

    @When("the user selects to register with the EUDI wallet app")
    public void theUserSelectsToRegisterWithTheEUDIWalletApp() {
        test.mobile().issuer().qrCodeIsDisplayed();
        test.mobile().issuer().clickUseEudiw();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().issuer().clickOpen();
        }
    }

    @When("the request from the issuer is displayed on the wallet app")
    public void theRequestFromTheIssuerIsDisplayedOnTheWalletApp() {
        test.mobile().wallet().detailsArePresented();
    }

    @Then("the user clicks on the ISSUE button")
    public void theUserClicksOnTheISSUEButton() {
        test.mobile().wallet().clickIssue();
    }

    @When("the Wallet application displays a success message")
    public void theWalletApplicationDisplaysASuccessMessage() {
        test.mobile().issuer().successfullySharedMessage();
    }

    @Then("the user clicks on the CONTINUE button")
    public void theUserClicksOnTheCONTINUEButton() {
        test.mobile().wallet().clickDone();
    }

    @And("the doc is displayed in the dashboard screen")
    public void theDocIsDisplayedInTheDashboardScreen() {
        test.mobile().wallet().homePageIsDisplayed();
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().nationalIdIsDisplayed();
    }

    @Given("the user visits the Issuer service")
    public void theUserVisitsTheIssuerService() {
        test.mobile().issuer().issuerService();
    }

    @When("the user selects to issue credential")
    public void theUserSelectsToIssueCredential() throws InterruptedException {
        test.mobile().issuer().launchSafari();
        test.mobile().issuer().requestCredentialsPageIsDisplayed();
        test.mobile().issuer().scrollUntilFindSubmit();
        test.mobile().issuer().clickSubmitButton();
    }

    @Then("the user is presented with a URL to initiate the EUDI Wallet on the same device")
    public void theUserIsPresentedWithAURLToInitiateTheEUDIWalletOnTheSameDevice() {
        test.mobile().issuer().requestCredentialsPageIsDisplayed();
    }

    @Given("the user is presented with a URL to initiate the EUDI Wallet")
    public void theUserIsPresentedWithAURLToInitiateTheEUDIWallet() throws InterruptedException {
        theUserVisitsTheIssuerService();
        theUserSelectsToIssueCredential();
        theUserIsPresentedWithAURLToInitiateTheEUDIWalletOnTheSameDevice();
    }

    @When("the user selects the URL")
    public void theUserSelectsTheURL() {
        test.mobile().issuer().qrCodeIsDisplayed();
        test.mobile().issuer().clickUseEudiw();
    }

    @Then("the user is redirected to the Issuer service to present their PID")
    public void theUserIsRedirectedToTheIssuerServiceToPresentTheirPID() {
        test.mobile().issuer().authenticationPageIsDisplayed();
    }

    @Given("the user is on the issuer service page")
    public void theUserIsOnTheIssuerServicePage() {
        test.mobile().issuer().issuerService();
    }

    @When("the user chooses to issue a credential to the wallet app")
    public void theUserChoosesToIssueACredentialToTheWalletApp() throws InterruptedException {
        test.mobile().issuer().launchSafari();
        test.mobile().issuer().requestCredentialsPageIsDisplayed();
        test.mobile().issuer().scrollUntilFindSubmit();
        test.mobile().issuer().clickSubmitButton();
    }

    @Then("the user is redirected to the wallet app")
    public void theUserIsRedirectedToTheWalletApp() {
        test.mobile().issuer().qrCodeIsDisplayed();
        test.mobile().issuer().clickUseEudiw();
    }

    @Then("the user is redirected to the issuer for authentication and consent")
    public void theUserIsRedirectedToTheIssuerForAuthenticationAndConsent() {
        test.mobile().issuer().authenticationPageIsDisplayed();
    }

    @Given("the user is on the Home page")
    public void theUserIsOnTheHomePage() {
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
    }

    @When("the user decides not to proceed")
    public void theUserDecidesNotToProceed() {
        test.mobile().verifier().insertPIN2();
    }

    @And("EUDI Wallet should return the user to the main page")
    public void eudiWalletShouldReturnTheUserToTheMainPage() {
        test.mobile().wallet().dashboardPageIsDisplayed(issuerType);
    }

    @Then("the EUDI Wallet enables the user to share the document or close the process")
    public void theEUDIWalletEnablesTheUserToShareTheDocumentOrCloseTheProcess() {
        test.mobile().wallet().clickDone();
    }

    @When("the EUDI Wallet displays the presentation request for PID")
    public void theEUDIWalletDisplaysThePresentationRequestForPID() {
        test.mobile().issuer().clickSubmit();
        test.mobile().issuer().qrCodeIsDisplayed();
    }

    @Then("the user is prompted to consent by selecting the Share button")
    public void theUserIsPromptedToConsentBySelectingTheShareButton() {
        test.mobile().verifier().viewDataPage();
    }

    @When("the user selects the Share button")
    public void theUserSelectsTheShareButton() {
        test.mobile().wallet().clickShareButton();
    }

    @When("the user enters their six-digit PIN correctly")
    public void theUserEntersTheirSixDigitPINCorrectly() {
        test.mobile().wallet().createAPin();
    }

    @Then("a success message is displayed for the successful presentation of the PID")
    public void aSuccessMessageIsDisplayedForTheSuccessfulPresentationOfThePID() {
        test.mobile().wallet().authenticationSuccessfully();
    }

    @When("the user clicks the Continue button")
    public void theUserClicksTheContinueButton() throws InterruptedException {
        test.mobile().wallet().clickDone();
        test.mobile().wallet().clickSubmit();
        test.mobile().issuer().scrollUntilAuthorize();
        test.mobile().issuer().clickAuthorize();
    }

    @Then("the user views a success message for issuing the document")
    public void theUserViewsASuccessMessageForIssuingTheDocument() {
        test.mobile().wallet().successMessageForDrivingIsDisplayed();
        test.mobile().wallet().clickDone();
    }

    @And("the user views the document on the dashboard which issued based on the PID")
    public void theUserViewsTheDocumentOnTheDashboardWhichIssuedBasedOnThePID() {
        test.mobile().wallet().dashboardPageIsDisplayed(issuerType);
        test.mobile().wallet().clickOnDocuments();
    }

    @When("the user authenticates and consents the issuance")
    public void theUserAuthenticatesAndConsentsTheIssuance() throws InterruptedException {
        test.mobile().issuer().clickCountrySelection();
        test.mobile().issuer().clickSubmit();
        test.mobile().issuer().formIsDisplayed();
        test.mobile().issuer().scrollUntilAuthorize();
        test.mobile().issuer().clickAuthorize();
    }

    @Then("the dashboard appears with the document grayed out and in a pending state")
    public void theDashboardAppearsWithTheDocumentGrayedOutAndInAPendingState() {
        test.mobile().wallet().dashboardPageIsDisplayed(issuerType);
        test.mobile().wallet().clickOnDocuments();
    }


    @Given("the user visits the issuer service on the same device")
    public void theUserVisitsTheIssuerServiceOnTheSameDevice() {
        test.mobile().issuer().issuerService();
    }

    @When("the user requests the issuance of an attestation type")
    public void theUserRequestsTheIssuanceOfAnAttestationType() throws InterruptedException {
        test.mobile().issuer().launchSafari();
        test.mobile().issuer().requestCredentialsPageIsDisplayed();
        test.mobile().issuer().scrollUntilFindSubmit();
        test.mobile().issuer().clickPersonalIdentificationData();
        test.mobile().issuer().clickSubmitButton();
    }

    @Then("the issuer service redirects the user to the Wallet")
    public void theIssuerServiceRedirectsTheUserToTheWallet() {
        test.mobile().issuer().qrCodeIsDisplayed();
        test.mobile().issuer().clickUseEudiw();
    }

    @Given("the EUDI Wallet opens")
    public void theEUDIWalletOpens() throws InterruptedException {
        theUserVisitsTheIssuerServiceOnTheSameDevice();
        theUserRequestsTheIssuanceOfAnAttestationType();
        theIssuerServiceRedirectsTheUserToTheWallet();
    }

    @And("the user authenticates using a six-digit PIN or Biometrics")
    public void theUserAuthenticatesUsingASixDigitPINOrBiometrics() {
        test.mobile().verifier().viewDataPage();
        test.mobile().wallet().clickShareButton();
        test.mobile().wallet().createAPin();
    }


    @Given("the user visits the Relying Party service on their mobile device")
    public void theUserVisitsTheRelyingPartyServiceOnTheirMobileDevice() {
        userOpensVerifierApp();
    }

    @Then("the Relying Party service redirects the user to the EUDI Wallet")
    public void theRelyingPartyServiceRedirectsTheUserToTheEUDIWallet() {
        test.mobile().verifier().chooseWalletPageIsDisplayed();
        test.mobile().verifier().chooseWallet();
        test.mobile().verifier().insertPIN2();
    }

    @Then("the authentication is successful")
    public void theAuthenticationIsSuccessful() {
        test.mobile().wallet().authenticationSuccessfully();
        test.mobile().wallet().clickDone();
    }


    @Then("the EUDI Wallet informs the user that the Relying Party requests an attestation")
    public void theEUDIWalletInformsTheUserThatTheRelyingPartyRequestsAnAttestation() {
        test.mobile().verifier().viewDataPage();
    }

    @Then("the EUDI Wallet displays a confirmation message indicating the outcome")
    public void theEUDIWalletDisplaysAConfirmationMessageIndicatingTheOutcome() {
        test.mobile().wallet().authenticationSuccessfully();
        test.mobile().wallet().clickDone();
    }

    @Then("the Relying Party service receives the attestation")
    public void theRelyingPartyServiceReceivesTheAttestation() {
        test.mobile().verifier().walletResponded();
    }

    @Then("the Wallet uses an attestation not previously presented to any Relying Party")
    public void theWalletUsesAnAttestationNotPreviouslyPresentedToAnyRelyingParty() {
        test.mobile().wallet().dashboardPageIsDisplayed(issuerType);
        test.mobile().wallet().clickOnDocuments();
    }

    @When("the Wallet receives the attestation from the issuer service")
    public void theWalletReceivesTheAttestationFromTheIssuerService() throws InterruptedException {
        test.mobile().issuer().clickFormEu();
        test.mobile().issuer().clickSubmit();
        test.mobile().issuer().formIsDisplayed();
        test.mobile().issuer().enterFamilyName();
        test.mobile().issuer().enterGivenName();
        test.mobile().issuer().chooseBirthDate();
        test.mobile().issuer().enterCountry();
        test.mobile().issuer().scrollUntilCountryCode();
        test.mobile().issuer().enterCountryCode();
        test.mobile().issuer().authorizeIsDisplayed();
        test.mobile().issuer().scrollUntilAuthorize();
        test.mobile().issuer().clickAuthorize();
        test.mobile().wallet().clickClose();
    }

    @Then("issuer service issues multiple attestations")
    public void issuerServiceIssuesMultipleAttestations() {
        test.mobile().wallet().dashboardPageIsDisplayed(issuerType);
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().nationalIdIsDisplayed();
    }

    @When("the user clicks on the X button")
    public void theUserClicksOnTheXButton() {
        test.mobile().wallet().clickBackButton();
    }

    @Then("the document appears on the dashboard screen")
    public void theDocumentAppearsOnTheDashboardScreen() {
        test.mobile().wallet().documentsPageIsDisplayed();
    }

    @Then("verifier verifies the credential successfully with {}")
    public void theVerifierVerifiesTheCredentialSuccessfullyWith(String status) {
        test.mobile().verifier().verifyCredential(status);
    }

    @Given("the user initiates a {} issuance using the {}")
    public void theUserInitiatesACredentialIssuanceUsingThe(String credential, String issuerType) {
        this.issuerType = issuerType;
        this.credential = credential;
        test.mobile().wallet().initiateCredential(credential, issuerType);
    }

    @And("the issuance method is {}")
    public void theIssuanceMethodIs(String issuanceMethod) throws InterruptedException {
        test.mobile().issuer().issuanceMethodIs(issuanceMethod, this.credential, this.issuerType);
    }

    @And("the issuance is performed on a {} for the {} and {}")
    public void theIssuanceIsPerformedOnA(String issueScenario, String credential, String issuanceMethod) throws InterruptedException {
        test.mobile().issuer().performIssuance(issueScenario, credential, issuanceMethod, this.issuerType);
    }

    @When("the issuance flow is completed")
    public void theIssuanceFlowIsCompleted() {
        test.mobile().issuer().completedIsuuanceFlow(this.issuerType, this.credential, this.issuanceMethod);
    }

    @Then("the credential is stored in the Wallet")
    public void theCredentialIsStoredInTheWallet() {
        test.mobile().wallet().credentialStoredInWallet(this.credential, this.issuerType);
    }

    @When("the user presents the credential to the {}")
    public void theUserPresentsTheCredentialToThe(String verifierType) {
        test.mobile().wallet().presentCredential(verifierType);
    }

    @And("the presentation is performed on a {} for the {}")
    public void thePresentationIsPerformedOnA(String presentationScenario, String credential) throws InterruptedException {
        test.mobile().wallet().performPresentation(presentationScenario, credential, this.selectiveDisclosure, this.issuerType);
    }

    @And("the user shares {}")
    public void theUserShares(String selectiveDisclosure) {
        this.selectiveDisclosure = selectiveDisclosure;
    }

    @Then("the verifier verifies the credential successfully with {} for {}")
    public void theVerifierVerifiesTheCredentialSuccessfully(String presentationScenario, String selectiveDisclosure) {
        test.mobile().verifier().verifierVerifyCredential(presentationScenario, selectiveDisclosure, this.issuerType, this.credential);
    }

    @When("the user selects to issue a document using pre-authorization")
    public void theUserSelectsToIssueADocumentUsingPreAuthorization() throws InterruptedException {
        test.mobile().issuer().scrollUntilPidIssuer();
        test.mobile().issuer().selectPidPythonIssuer();
        test.mobile().issuer().scrollUntilFindSubmitIssuer();
        test.mobile().issuer().clickPreAuthorizationCode();
        test.mobile().issuer().clickSubmitButtonIssuer();
    }

    @Then("the user provides their personal information")
    public void theUserProvidesTheirPersonalInformation() throws InterruptedException {
        test.mobile().issuer().formIsDisplayed();
        test.mobile().issuer().chooseBirthDate();
        test.mobile().issuer().enterFamilyName();
        test.mobile().issuer().enterGivenName();
        test.mobile().issuer().scrollUntilCountryCodePid();
        test.mobile().issuer().enterCountryCode();
        test.mobile().issuer().scrollUntilCountry();
        test.mobile().issuer().enterCountry();
        test.mobile().issuer().scrollUntilFindSubmit();
        test.mobile().issuer().clickConfirm();
        test.mobile().issuer().authorizeIsDisplayed();
        test.mobile().issuer().scrollUntilAuthorize();
        test.mobile().issuer().clickAuthorize();
    }

    @And("a transaction code is generated")
    public void aTransactionCodeIsGenerated() {
        test.mobile().issuer().aTrasactionCodeGenerated();
    }

    @When("the user chooses to register through the EUDI wallet app")
    public void theUserChoosesToRegisterThroughTheEUDIWalletApp() {
        test.mobile().issuer().clickUseEudiwPid();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().issuer().clickOpen();
        }
    }

    @Then("the user is navigated to the EUDI wallet application")
    public void theUserIsNavigatedToTheEUDIWalletApplication() {
        //nothing on automation
    }

    @And("the user provides the PIN")
    public void theUserProvidesThePIN() {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().successMessageOfSetUpPin();
        test.mobile().wallet().clickAddMyDigitalID();
    }

    @When("the issuer request is shown in the wallet app")
    public void theIssuerRequestIsShownInTheWalletApp() throws InterruptedException {
        test.mobile().issuer().viewDataPage();
    }

    @Then("the user selects the ISSUE button for {}")
    public void theUserSelectsTheISSUEButton(String issuerType) throws InterruptedException {
        this.issuerType = issuerType;
        if ("Python".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().clickAddButton();
        }
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
            IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
            if (!driver.findElements(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isEmpty()
                    && driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isDisplayed()) {
                test.mobile().issuer().signInUser();
                test.mobile().issuer().fillLoginForm();
            }
        }
    }

    @Then("the user selects ISSUE button")
    public void theUserSelectsISSUEButton() throws InterruptedException {
        test.mobile().wallet().clickAddButton();
    }

    @When("the Wallet app prompts for the transaction code")
    public void theWalletAppPromptsForTheTransactionCode() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().issuer().selectCountryOfOrigin();
            test.mobile().issuer().clickFormEu();
            test.mobile().issuer().scrollUntilFindSubmit();
            test.mobile().issuer().clickSubmit();
            test.mobile().issuer().formIsDisplayed();
            test.mobile().issuer().chooseBirthDate();
            test.mobile().issuer().enterFamilyName();
            test.mobile().issuer().enterGivenName();
            test.mobile().issuer().scrollUntilCountryCodePid();
            test.mobile().issuer().enterCountryCode();
            test.mobile().issuer().scrollUntilCountry();
            test.mobile().issuer().enterCountry();
            test.mobile().issuer().scrollUntilFindSubmit();
            test.mobile().issuer().clickConfirm();
            test.mobile().issuer().authorizeIsDisplayed();
            test.mobile().issuer().scrollUntilAuthorize();
            test.mobile().issuer().clickAuthorize();
        } else {
            test.mobile().wallet().requestTransactionCode();
        }
    }

    @Then("the user enters the transaction code received from the Issuer")
    public void theUserEntersTheTransactionCodeReceivedFromTheIssuer() {
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().insertTransactionCode();
        }
    }

    @When("the Wallet application shows a successful issuance message")
    public void theWalletApplicationShowsASuccessfulIssuanceMessage() {
        test.mobile().wallet().successMessageIsDisplayedForIssuer();
    }

    @Then("the user selects the CONTINUE button")
    public void theUserSelectsTheCONTINUEButton() {
        test.mobile().wallet().clickClose();
    }

    @And("the document appears on the documents screen for {}")
    public void theDocumentAppearsOnTheDocumentsScreen(String issuerType) {
        test.mobile().wallet().pidDeferredIsDisplayed(issuerType);
    }

    @Then("the EUDI Wallet application is opened")
    public void theEUDIWalletApplicationIsOpened() throws InterruptedException {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().successMessageOfSetUpPin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().issuer().viewDataPage();
    }

    @And("the user is redirected to the issuer service for authentication and authorization for {}")
    public void theUserIsRedirectedToTheIssuerServiceForAuthenticationAndAuthorization(String issuerType) throws InterruptedException {
        this.issuerType = issuerType;
        if ("Python".equalsIgnoreCase(this.issuerType)) {
            test.mobile().issuer().selectCountryOfOrigin();
            test.mobile().issuer().clickFormEu();
            test.mobile().issuer().scrollUntilFindSubmit();
            test.mobile().issuer().clickSubmit();
            test.mobile().issuer().formIsDisplayed();
            test.mobile().issuer().chooseBirthDate();
            test.mobile().issuer().enterFamilyName();
            test.mobile().issuer().enterGivenName();
            test.mobile().issuer().scrollUntilCountryCodePid();
            test.mobile().issuer().enterCountryCode();
            test.mobile().issuer().scrollUntilCountry();
            test.mobile().issuer().enterCountry();
            test.mobile().issuer().scrollUntilFindSubmit();
            test.mobile().issuer().clickConfirm();
        }
    }

    @When("the user completes authentication and confirms the issuance for {}")
    public void theUserCompletesAuthenticationAndConfirmsTheIssuance(String issuerType) throws InterruptedException {
        this.issuerType = issuerType;
        if ("Python".equalsIgnoreCase(this.issuerType)) {
            test.mobile().issuer().authorizeIsDisplayed();
            test.mobile().issuer().scrollUntilAuthorize();
            test.mobile().issuer().clickAuthorize();
        }
    }

    @And("a notification indicates that the credential request is being processed")
    public void aNotificationIndicatesThatTheCredentialRequestIsBeingProcessed() {
        test.mobile().wallet().notificationOnWalletForDeferred();
    }

    @When("the user dismisses the notification by pressing OK")
    public void theUserDismissesTheNotificationByPressingOK() {
        test.mobile().wallet().clickingOkButton();
    }

    @And("the document is displayed as unavailable with a pending status")
    public void theDocumentIsDisplayedAsUnavailableWithAPendingStatus() {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().pendingStatus();
    }

    @When("the issuer provides the requested credential to the wallet")
    public void theIssuerProvidesTheRequestedCredentialToTheWallet() {
        //nothing for automation
    }

    @Then("the user receives a confirmation message indicating that the document has been issued")
    public void theUserReceivesAConfirmationMessageIndicatingThatTheDocumentHasBeenIssued() {
        test.mobile().wallet().popUpConfirmation();
    }

    @When("the user chooses to inspect the document details")
    public void theUserChoosesToInspectTheDocumentDetails() {
        test.mobile().wallet().inspectDocument();
    }

    @Then("the issued credential information is displayed for {}")
    public void theIssuedCredentialInformationIsDisplayed(String issuerType) {
        test.mobile().wallet().pidDeferredIsDisplayed(issuerType);
    }

    @And("the user presses the X button to close the document")
    public void theUserPressesTheXButtonToCloseTheDocument() {
        test.mobile().wallet().clickBackButton();
    }

    @Then("the document details are no longer displayed")
    public void theDocumentDetailsAreNoLongerDisplayed() {
        test.mobile().wallet().documentsPageIsDisplayed();
    }

    @Given("the user uploads a document and an attestation using {} and selects a QTSP")
    public void theUserUploadsADocumentAndAnAttestationUsingAndSelectsAQTSP(String issuerType) throws IOException, InterruptedException {
        this.issuerType = issuerType;
        test.mobile().wallet().downloadSampleDocument();
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().successMessageOfSetUpPin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().insertAttestationForSigning(issuerType);
        test.mobile().wallet().clickHome();
    }

    @When("the EUDI Wallet fetches the Credential ID details from the QTSP")
    public void theEUDIWalletFetchesTheCredentialIDDetailsFromTheQTSP() {
        test.mobile().wallet().clickSignDocument();
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().clickFromDevice();
        }
        test.mobile().wallet().clickSelectDocument();
        test.mobile().wallet().selectSamplePDF();
    }

    @Then("the EUDI Wallet displays the Credential ID details to the user")
    public void theEUDIWalletDisplaysTheCredentialIDDetailsToTheUser() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobileWebDriverFactory().androidDriver.rotate(ScreenOrientation.PORTRAIT);
        }
        test.mobile().wallet().selectSigningService();
        test.mobile().wallet().clickWalletCentric();
    }

    @And("the user agrees to proceed with the signing operation")
    public void theUserAgreesToProceedWithTheSigningOperation() {
        test.mobile().wallet().clickProceed();
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().openDigitalWallet();
            test.mobile().wallet().continueToTrustSite();
        }
        test.mobile().verifier().viewDataPage();
    }

    @When("the user opts not to proceed")
    public void theUserOptsNotToProceed() {
        test.mobile().wallet().clickBackButtonSign();
    }

    @Then("the user selects the Abort operation option")
    public void theUserSelectsTheAbortOperationOption() {
        //no actions occur in automation
    }

    @And("the EUDI Wallet redirects the user to the main page")
    public void theEUDIWalletRedirectsTheUserToTheMainPage() {
        test.mobile().wallet().dashboardPageIsDisplayed(issuerType);
    }

    @When("the EUDI Wallet asks the user to consent to the release of the requested attestation")
    public void theEUDIWalletAsksTheUserToConsentToTheReleaseOfTheRequestedAttestation() {
        theEUDIWalletFetchesTheCredentialIDDetailsFromTheQTSP();
        theEUDIWalletDisplaysTheCredentialIDDetailsToTheUser();
        theUserAgreesToProceedWithTheSigningOperation();
    }

    @And("the user successfully authenticates in the Wallet")
    public void theUserSuccessfullyAuthenticatesInTheWallet() {
        test.mobile().wallet().clickShareButton();
        test.mobile().wallet().createAPin();
    }

    @Then("the EUDI Wallet shares the requested attestation with the QTSP")
    public void theEUDIWalletSharesTheRequestedAttestationWithTheQTSP() {
        this.issuerType = issuerType;
        test.mobile().issuer().successfullySharedMessage();
        test.mobile().wallet().clickExpandVerification();
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin.yml");
            } else {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin_ios.yml");
            }
        } else {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python.yml");
            } else {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python_ios.yml");
            }
        }
        test.mobile().wallet().clickDone();
        test.mobile().wallet().selectSigningCertificate();
        test.mobile().wallet().clickCredentialForTests();
        test.mobile().wallet().clickProceed();

        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().clickContinue();
            test.mobile().wallet().openDigitalWallet();
            test.mobile().wallet().continueToTrustSite();
        }

//            test.mobile().wallet().clickExpandVerificationSigning();
//            if ("kotlin".equalsIgnoreCase(this.issuerType)) {
//                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
//                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin.yml");
//                }else{
//                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin_ios.yml");
//                }
//            } else {
//                if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
//                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python.yml");
//                }else{
//                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python_ios.yml");
//                }
//            }
        test.mobile().wallet().clickShareButton();
        test.mobile().wallet().createAPin();

    }

    @And("a success screen appears with the signed document")
    public void aSuccessScreenAppearsWithTheSignedDocument() {
        test.mobile().issuer().successfullySharedMessage();
        test.mobile().wallet().clickExpandVerification();
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin.yml");
            } else {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_kotlin_ios.yml");
            }
        } else {
            if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python.yml");
            } else {
                test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/py_data_on_sign_document_python_ios.yml");
            }
        }
        test.mobile().wallet().clickDone();
    }

    @When("the EUDI Wallet obtains the signed document")
    public void theEUDIWalletObtainsTheSignedDocument() {
        test.mobile().wallet().successfullySignedTheDoc();
        test.mobile().wallet().clickView();
        test.mobile().wallet().trustIconIsDisplayed();
        test.mobile().wallet().clickBackButtonSigning();
        test.mobile().wallet().clickX();
    }

    @Then("the EUDI Wallet allows the user to share the document or close the process")
    public void theEUDIWalletAllowsTheUserToShareTheDocumentOrCloseTheProcess() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().clickX();
        } else {
            test.mobile().wallet().clickDoneSign();
        }
        test.mobile().wallet().dashboardPageIsDisplayed(issuerType);
    }

    @Given("the user issues a {} attestation using {}")
    public void theUserIssuesAnAttestationUsing(String credential, String issuerType) throws InterruptedException {
        this.credential = credential;
        this.issuerType = issuerType;
        if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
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
        } else {
            if ("kotlin".equalsIgnoreCase(issuerType)) {
                test.mobile().wallet().insertMdlFromListKotlin();
                test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
                test.mobile().wallet().clickClose();
            } else {
                test.mobile().wallet().insertMdlFromList();
                test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
                test.mobile().wallet().clickDone();
            }
        }
    }

    @And("the user issues the second attestation for {}")
    public void theUserIssuesTheSecondAttestationFor(String issuerType) throws InterruptedException {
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

    @And("the user is on the Home screen of the Wallet")
    public void theUserIsOnTheHomeScreenOfTheWallet() {
        test.mobile().wallet().clickHome();
    }

    @When("the user opens the Documents screen")
    public void theUserOpensTheDocumentsScreen() {
        test.mobile().wallet().clickOnDocuments();
    }

    @Then("the Documents screen lists the issued attestations")
    public void theDocumentsScreenListsTheIssuedAttestations() {
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().secondPIDKotlinIsDisplayed();
        } else {
            test.mobile().wallet().pidMdocIsDisplayed();
        }
        test.mobile().wallet().defferedIsDisplayed(this.issuerType);
    }

    @When("the user taps on an attestation from the list")
    public void theUserTapsOnAnAttestationFromTheList() {
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().clickPIDFromKotlin();
        } else {
            test.mobile().wallet().openPidAttestation();
        }
    }

    @Then("the attestation details are displayed")
    public void theAttestationDetailsAreDisplayed() {
        test.mobile().wallet().pidDetailsDisplayed(this.issuerType);
    }

    @And("the attestation details are blurred by default")
    public void theAttestationDetailsAreBlurredByDefault() {
        test.mobile().wallet().detailsAreBlurred("yes");
    }

    @And("an eye icon is shown to reveal the attestation details")
    public void anEyeIconIsShownToRevealTheAttestationDetails() {
        //no action occurs for automation
    }

    @When("the user taps on the eye icon")
    public void theUserTapsOnTheEyeIcon() {
        test.mobile().wallet().scrollUpForEyeIcon();
        test.mobile().wallet().clickEyeIcon();
    }

    @Then("the attestation details are no longer blurred")
    public void theAttestationDetailsAreNoLongerBlurred() {
        test.mobile().wallet().detailsAreBlurred("no");
    }

    @And("the user can view the full attestation details")
    public void theUserCanViewTheFullAttestationDetails() {
        //no action occurs for automation
    }

    @When("the user taps the bookmark icon on the attestation")
    public void theUserTapsTheBookmarkIconOnTheAttestation() {
        test.mobile().wallet().clickBookmarkButton();
    }

    @Then("the attestation gets marked as bookmarked")
    public void theAttestationGetsMarkedAsBookmarked() {
        //no action occurs for automation
    }

    @And("the bookmark icon updates to indicate the bookmarked state")
    public void theBookmarkIconUpdatesToIndicateTheBookmarkedState() {
        test.mobile().wallet().bookmarkIsMarked();
    }

    @When("the user opens the issuer details from the attestation")
    public void theUserOpensTheIssuerDetailsFromTheAttestation() {
        test.mobile().wallet().openIssuerDetails();
    }

    @Then("the issuer details are displayed to the user")
    public void theIssuerDetailsAreDisplayedToTheUser() {
        test.mobile().wallet().issuerDetailsAreDisplayed();
    }

    @When("the user closes the attestation details without deleting it")
    public void theUserClosesTheAttestationDetailsWithoutDeletingIt() {
        test.mobile().wallet().clickBackButton();
    }

    @Then("the user lands back on the Documents screen")
    public void theUserLandsBackOnTheDocumentsScreen() {
        test.mobile().wallet().documentsPageIsDisplayed();
    }

    @When("the user reopens the attestation and selects the delete option")
    public void theUserReopensTheAttestationAndSelectsTheDeleteOption() {
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().clickPIDFromKotlin();
        } else {
            test.mobile().wallet().openPidAttestation();
        }
        test.mobile().wallet().removeAttestation();
    }

    @Then("the attestation gets removed from the EUDI Wallet")
    public void theAttestationGetsRemovedFromTheEUDIWallet() {
        //no action occurs in automation
    }

    @And("the Documents screen no longer lists the deleted attestation")
    public void theDocumentsScreenNoLongerListsTheDeletedAttestation() {
        test.mobile().wallet().attestationRemovedFromDocuments(this.issuerType);
    }

    @Given("the user visits the Issuer service, generates a QR code for a PID attestation using {} and returns to the Home screen of the Wallet")
    public void theUserVisitsTheIssuerServiceGeneratesAQRCodeForAPIDAttestationAndReturnsToTheHomeScreenOfTheWallet(String issuerType) throws InterruptedException {
        this.credential = "PID (MSO Mdoc)";
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().issuer().kotlinIssuerService();
            test.mobile().issuer().selectPIDKotlin();
            test.mobile().issuer().scrollUntilGenerate();
            test.mobile().issuer().clickGenerate();
            test.mobile().issuer().qrCodeIsDisplayedKotlin();
        } else {
            test.mobile().issuer().issuerService();
            test.mobile().issuer().clickissuerService();
            test.mobile().issuer().requestCredentialsPageIsDisplayed();
            test.mobile().issuer().scrollUntilPidIssuer();
            if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                test.mobile().issuer().selectPidPythonIssuer();
            }
            test.mobile().issuer().scrollUntilFindSubmitIssuer();
            test.mobile().issuer().clickSubmitButton();
            test.mobile().issuer().qrCodeIsDisplayed();
        }
        test.mobile().verifier().captureScreen();
        test.mobile().wallet().launchApp();
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().successMessageOfSetUpPin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().homePageIsDisplayed();
    }

    @When("the user taps the add document button on the Documents screen")
    public void theUserTapsTheAddDocumentButtonOnTheDocumentsScreen() {
        test.mobile().wallet().clickToAddDocument();
    }

    @Then("the wallet displays the Add document screen")
    public void theWalletDisplaysTheAddDocumentScreen() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().addDocumentPageIsDisplayed();
        } else {
            test.mobile().wallet().addDocumentPageIsDisplayed();
        }
    }

    @When("the user selects the option to scan a QR code")
    public void theUserSelectsTheOptionToScanAQRCode() {
        test.mobile().wallet().clickQROption();
    }

    @Then("the wallet opens the scanner to scan the QR code rendered by the Issuer")
    public void theWalletOpensTheScannerToScanTheQRCodeRenderedByTheIssuer() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            if (test.mobile().wallet().isQrVisible()) {
                test.mobile().wallet().onlyThisTimeQR();
            }
        }
        test.mobile().wallet().theQRScannerIsActivatedForIssuance();
    }

    @When("the user scans a valid QR code rendered by the Issuer")
    public void theUserScansAValidQRCodeRenderedByTheIssuer() {
        test.mobile().wallet().mockQRInject(test.mobile().verifier().getCapturedScreenFile());
    }

    @Then("the wallet displays the credential offer with the attestation to be issued and the name of the issuer")
    public void theWalletDisplaysTheCredentialOfferWithTheAttestationToBeIssuedAndTheNameOfTheIssuer() throws InterruptedException {
        test.mobile().issuer().viewDataPage();
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().secondPIDKotlinIsDisplayed();
        } else {
            test.mobile().wallet().pidMdocIsDisplayed();
        }
        test.mobile().wallet().nameOfIssuerDisplayed();
    }

    @When("the user selects the Cancel button on the credential offer")
    public void theUserSelectsTheCancelButtonOnTheCredentialOffer() {
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickX();
//                test.mobile().wallet().clickBackButton();
//                test.mobile().wallet().clickBackButton();
        } else {
            test.mobile().wallet().clickCancel();
        }
    }

    @Then("the issuing process is canceled")
    public void theIssuingProcessIsCanceled() {
        //no action occurs in automation
    }

    @And("the user is returned to the Documents screen")
    public void theUserIsReturnedToTheDocumentsScreen() {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().documentsPageIsDisplayed();
    }

    @And("the user selects the Add document button on the credential offer")
    public void theUserSelectsTheAddDocumentButtonOnTheCredentialOffer() throws InterruptedException {
        test.mobile().wallet().clickAddButton();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
        }
    }

    @Then("the user proceeds with the attestation issuing flow")
    public void theUserProceedsWithTheAttestationIssuingFlow() throws InterruptedException {
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                IOSDriver driver = (IOSDriver) test.mobileWebDriverFactory().getDriverIos();
                if (!driver.findElements(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isEmpty()
                        && driver.findElement(eu.europa.eudi.elements.ios.IssuerElements.signPageIsDisplayed).isDisplayed()) {
                    test.mobile().issuer().signInUser();
                    test.mobile().issuer().fillLoginForm();
                }
            } else {
                test.mobile().issuer().signInUser();
                test.mobile().issuer().fillLoginForm();
            }
        } else {
            test.mobile().issuer().issuePIDFromCross(this.credential);
        }
    }

    @And("the wallet displays a success screen with the details of the issued attestation")
    public void theWalletDisplaysASuccessScreenWithTheDetailsOfTheIssuedAttestation() {
        test.mobile().issuer().completedIsuuanceFlow(this.issuerType, this.credential, "credential offer");
    }

    @Then("the attestation is added to the EUDI Wallet")
    public void theAttestationIsAddedToTheEUDIWallet() {
        test.mobile().wallet().clickOnDocuments();
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().secondPIDKotlinIsDisplayed();
        } else {
            test.mobile().wallet().pidMdocIsDisplayed();
        }
    }

    @Given("the user is accessing {} service")
    public void theUserIsAccessingService(String issuerType) {
        test.mobile().issuer().accessingIssuerType(issuerType);
    }

    @When("the user chooses to deliver a deferred credential to the wallet with {}")
    public void theUserChoosesToDeliverADeferredCredentialToTheWalletWith(String issuerType) throws InterruptedException {
        test.mobile().issuer().deliverDeferredToWallet(issuerType);
    }

    @And("the issuance information is displayed to the user for {}")
    public void theIssuanceInformationIsDisplayedToTheUserFor(String issuerType) throws InterruptedException {
        test.mobile().issuer().issuanceInformation(issuerType);
    }

    @When("the user selects the cancel button")
    public void theUserSelectsTheCancelButton() {
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickScreen();
        } else {
            test.mobile().wallet().clickCancel();
        }
    }

    @Then("the wallet displays a confirmation modal to cancel the issuance process")
    public void theWalletDisplaysAConfirmationModalToCancelTheIssuanceProcess() {
        //no action occurs in automation
    }

    @When("the user selects the cancel button on the confirmation modal")
    public void theUserSelectsTheCancelButtonOnTheConfirmationModal() {
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickScreen();
        } else {
            test.mobile().wallet().clickCancel();
        }
    }

    @Then("the document appears on the documents screen")
    public void theDocumentAppearsOnTheDocumentsScreen() {
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().pidIsDisplayed();
    }

    @Then("the issuer service generates multiple attestations")
    public void theIssuerServiceGeneratesMultipleAttestations() {
        //nothing for automation
    }

    @And("the Wallet shows a counter indicating the total number of attestations issued")
    public void theWalletShowsACounterIndicatingTheTotalNumberOfAttestationsIssued() {
        test.mobile().wallet().counterIsDisplayed();
    }

    @Then("the issuance process continues with the issuer's maximum batch size")
    public void theIssuanceProcessContinuesWithTheIssuerSMaximumBatchSize() {
        //nothing for automation
    }

    @And("the Wallet saves the attestations based on the issuer-defined batch size")
    public void theWalletSavesTheAttestationsBasedOnTheIssuerDefinedBatchSize() {
        //nothing for automation
    }

    @When("the issuer advertised maximum batch size is below the Wallet internal minimum threshold")
    public void theIssuerAdvertisedMaximumBatchSizeIsBelowTheWalletInternalMinimumThreshold() {
        //nothing for automation
    }

    @And("the user accesses the Relying Party service through their mobile device using {}")
    public void theUserAccessesTheRelyingPartyServiceThroughTheirMobileDevice(String verifierType) {
        test.mobile().wallet().presentCredential(verifierType);
    }

    @When("the user chooses to present an attestation type")
    public void theUserChoosesToPresentAnAttestationType() {
        test.mobile().wallet().presentAttestation();
    }

    @Then("the Relying Party service navigates the user to the EUDI Wallet")
    public void theRelyingPartyServiceNavigatesTheUserToTheEUDIWallet() {
        test.mobile().wallet().navigateUserToWallet();
    }

    @When("the user verifies their identity using a six-digit PIN or Biometrics")
    public void theUserVerifiesTheirIdentityUsingASixDigitPINOrBiometrics() {
        test.mobile().wallet().createAPin();
    }

    @Then("the authentication is completed successfully")
    public void theAuthenticationIsCompletedSuccessfully() {
        test.mobile().wallet().authenticationSuccessfully();
    }

    @And("the user is allowed to attempt the authentication again")
    public void theUserIsAllowedToAttemptTheAuthenticationAgain() {
        //NOTHING FOR AUTOMATION
    }

    @When("the user is unable to authenticate using a six-digit PIN or Biometrics")
    public void theUserIsUnableToAuthenticateUsingASixDigitPINOrBiometrics() {
        test.mobile().wallet().walletUnableToAuthenticate();
    }

    @Then("the Wallet displays an authentication error")
    public void theWalletDisplaysAnAuthenticationError() {

        test.mobile().wallet().authenticationError();
    }

    @Then("the EUDI Wallet notifies the user that the Relying Party is requesting an attestation with {}")
    public void theEUDIWalletNotifiesTheUserThatTheRelyingPartyIsRequestingAnAttestation(String presentationScenario) {
        test.mobile().verifier().verifierVerifyCredential(presentationScenario, selectiveDisclosure, this.issuerType, this.credential);
    }

    @Given("the user is viewing the EUDI Wallet Home screen")
    public void theUserIsViewingTheEUDIWalletHomeScreen() {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
    }

    @Then("the bottom navigation bar displays Home, Documents, and Transactions")
    public void theBottomNavigationBarDisplaysHomeDocumentsAndTransactions() {
        test.mobile().wallet().homeIsDisplayed();
        test.mobile().wallet().documentsIsDisplayed();
        test.mobile().wallet().historyIsDisplayed();
    }

    @When("the user chooses the Home option from the bottom navigation bar")
    public void theUserChoosesTheHomeOptionFromTheBottomNavigationBar() {
        //NOTHING FOR AUTOMATION
    }

    @Then("the Home option appears highlighted")
    public void theHomeOptionAppearsHighlighted() {
        test.mobile().wallet().homeHighlighted();
    }

    @And("the Home screen presents the Authenticate and Sign a document sections")
    public void theHomeScreenPresentsTheAuthenticateAndSignADocumentSections() {
        test.mobile().wallet().authenticateIsDisplayed();
        test.mobile().wallet().signIsDisplayed();
    }

    @When("the user taps the Authenticate section")
    public void theUserTapsTheAuthenticateSection() {
        test.mobile().wallet().clickAuthenticate();
    }

    @Then("the Authenticate section provides In Person and Online options")
    public void theAuthenticateSectionProvidesInPersonAndOnlineOptions() {
        test.mobile().wallet().inPersonIsDisplayed();
        test.mobile().wallet().onlineIsDisplayed();
    }

    @When("the user selects the Sign a document section")
    public void theUserSelectsTheSignADocumentSection() {
        test.mobile().wallet().clickScreen();
        test.mobile().wallet().clickSignDocument();
    }

    @Then("the Sign Document screen appears")
    public void theSignDocumentScreenAppears() {
        test.mobile().wallet().signDocumentScreen();
    }

    @Then("the bottom navigation bar shows the Home, Documents, and History tabs")
    public void theBottomNavigationBarShowsTheHomeDocumentsAndHistoryTabs() {
        test.mobile().wallet().bottomNavigationBarTabDisplays();
    }

    @Then("the Documents tab becomes highlighted after selection")
    public void theDocumentsTabBecomesHighlightedAfterSelection() {
        test.mobile().wallet().documentsTabIsHighlighted();
    }

    @And("the Documents screen provides a Search bar")
    public void theDocumentsScreenProvidesASearchBar() {
        test.mobile().wallet().searchBarIsDisplayed();
    }

    @And("the Documents screen provides a Filter control")
    public void theDocumentsScreenProvidesAFilterControl() {
        test.mobile().wallet().filterButtonIsDisplayed();
    }

    @And("the listed attestations are organized by category")
    public void theListedAttestationsAreOrganizedByCategory() {
        test.mobile().wallet().listedAttestationsAreOrganizedByCategory(this.issuerType);
    }

    @And("each attestation card shows the attestation name, the issuer, and the validity end date")
    public void eachAttestationCardShowsTheAttestationNameTheIssuerAndTheValidityEndDate() {
        test.mobile().wallet().attestationCardDisplaysRequiredFields();
    }

    @When("the user taps twice on an attestation from the list")
    public void theUserTapsTwiceOnAnAttestationFromTheList() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                test.mobile().wallet().clickPIDFromKotlin();
            } else {
                test.mobile().wallet().openPidAttestation();
            }
        } else {
            if ("kotlin".equalsIgnoreCase(this.issuerType)) {
                test.mobile().wallet().clickPIDFromKotlin();
                test.mobile().wallet().clickPIDFromKotlin();
            } else {
                test.mobile().wallet().openPidAttestation();
                test.mobile().wallet().openPidAttestation();
            }
        }
    }

    @And("a Relying Party renders a presentation request as a QR code")
    public void aRelyingPartyRendersAPresentationRequestAsAQRCode() {
        test.webWebDriverFactory().startWebDriverSession();
        try {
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
    }

    @When("the user opens the Online option from the Authenticate section")
    public void theUserOpensTheOnlineOptionFromTheAuthenticateSection() throws InterruptedException {
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().clickAuthenticate();
        test.mobile().wallet().clickOnlinePresentation();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickAllowNew();
        }

    }

    @And("the Wallet scans the Relying Party's presentation request QR code")
    public void theWalletScansTheRelyingPartySPresentationRequestQRCode() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            if (test.mobile().wallet().isQrVisible()) {
                test.mobile().wallet().onlyThisTimeQR();
            }
        }
        test.mobile().wallet().mockQRInject(test.web().verifier().getCapturedScreenFile());
    }

    @Then("the Wallet displays the attestation details requested for sharing")
    public void theWalletDisplaysTheAttestationDetailsRequestedForSharing() {
        test.mobile().wallet().clickToViewDetails();
        test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/pre_final_shared_data_on_wallet.yml");
    }

    @When("the user cancels the presentation request")
    public void theUserCancelsThePresentationRequest() {
        test.mobile().wallet().clickBackButton();
    }

    @Then("the user returns to the Wallet Home screen")
    public void theUserReturnsToTheWalletHomeScreen() {
        test.mobile().wallet().walletHomeScreenIsDisplayed();
    }

    @Given("the user opens the Add Document screen")
    public void theUserOpensTheAddDocumentScreen() {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
    }

    @When("the user selects add document from the list")
    public void theUserSelectsAddDocumentFromTheList() {
        test.mobile().wallet().clickFromList();
    }

    @Then("the QR code option is displayed in the top right corner")
    public void theQRCodeOptionIsDisplayedInTheTopRightCorner() {
        test.mobile().wallet().qrCodeIsDisplayedOnTheTopRight();
    }

    @And("when the user proceeds with attestation issuance, no instance count is shown")
    public void whenTheUserProceedsWithAttestationIssuanceNoInstanceCountIsShown() throws InterruptedException {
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
        } else {
            test.mobile().issuer().signInUser();
            test.mobile().issuer().fillLoginForm();
        }


        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            List<WebElement> counterElements = test.mobileWebDriverFactory()
                    .getDriverAndroid()
                    .findElements(WalletElements.counterIsDisplayedKotlin);

            Assert.assertTrue(
                    "Counter is not displayed",
                    counterElements.isEmpty()
            );
        } else {
            List<WebElement> counterElements = test.mobileWebDriverFactory()
                    .getDriverIos()
                    .findElements(eu.europa.eudi.elements.ios.WalletElements.counterIsDisplayedKotlin);

            Assert.assertTrue(
                    "Counter is not displayed",
                    counterElements.isEmpty()
            );
        }
        test.mobile().wallet().clickClose();
    }

    @Given("the History section is displayed")
    public void theHistorySectionIsDisplayed() throws InterruptedException {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().issuer().issuanceMethodIs("from list", "PID (MSO Mdoc)", "kotlin");
            test.mobile().issuer().performIssuance("same device", "PID (MSO Mdoc)", "from list", "kotlin");
            test.mobile().issuer().completedIsuuanceFlow("kotlin", "PID (MSO Mdoc)", "from list");
            test.mobile().wallet().credentialStoredInWallet("PID (MSO Mdoc)", "kotlin");
            test.mobile().wallet().presentCredential("Web verifier");
            test.mobile().wallet().performPresentation("same device", "PID (MSO Mdoc)", "specific attributes", "kotlin");
            test.mobile().verifier().verifierVerifyCredential("same device", "specific attributes", "kotlin", "PID (MSO Mdoc)");
            test.mobile().wallet().restartApp();
            test.mobile().wallet().createAPin();
        }
        test.mobile().wallet().historyTabIsDisplayed();
    }

    @Given("the user is on the Home page and then selects Authenticate with {} and {}")
    public void theUserIsOnTheHomePageAndThenSelectsAuthenticate(String credential, String issuerType) throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().eudiPageIsDisplayed();
            test.mobile().wallet().clickContinue();
            test.mobile().wallet().checkIfPageIsTrue();
            test.mobile().wallet().createAPin();
            test.mobile().wallet().renterThePin();
            test.mobile().wallet().clickAddMyDigitalID();
            test.mobile().wallet().dashboardPageIsDisplayedDeferred();
            test.mobile().wallet().clickAuthenticate();
        } else {
            this.credential = credential;
            this.issuerType = issuerType;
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
            test.mobile().wallet().clickHome();
            test.mobile().wallet().clickAuthenticate();
        }
    }

    @When("the user chooses in person")
    public void theUserChoosesInPerson() throws InterruptedException {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().clickInPersonPresentation();
            test.mobile().wallet().clickEnable();
            test.mobile().wallet().clickOn();
            test.mobile().wallet().clickBackOnBlutooth();
            test.mobile().wallet().clickBackOnBlutooth();
            test.mobile().wallet().clickBackOnDevice();
            test.mobile().wallet().clickAuthenticate();
            test.mobile().wallet().clickInPersonPresentation();
        } else {
            test.mobile().wallet().clickInPersonPresentation();
            test.mobile().wallet().clickAllowNew();
//            test.mobile().wallet().clickEnable();
//            test.mobile().wallet().clickBackOnDevice();
//            test.mobile().wallet().clickAuthenticate();
//            test.mobile().wallet().clickInPersonPresentation();
        }
    }

    @And("the title Authenticate my identity is shown")
    public void theTitleAuthenticateMyIdentityIsShown() {
        test.mobile().wallet().authenticateMyIdentity();
        test.mobile().wallet().clickBackButton();
    }

    @When("the user chooses online")
    public void theUserChoosesOnline() {
        test.mobile().wallet().clickAuthenticate();
        test.mobile().wallet().clickOnlinePresentation();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickAllowNew();
        }
    }

    @Then("the scan the QR code provided by the interacting party is displayed")
    public void theScanTheQRCodeProvidedByTheInteractingPartyIsDisplayed() {
        test.mobile().wallet().scanQrText();
    }

    @Given("the user launches the app")
    public void theUserLaunchesTheApp() {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
    }

    @When("Document List screen is displayed")
    public void documentListScreenIsDisplayed() {
        //nothing for automation
    }

    @Then("the + button is not visible anymore")
    public void theButtonIsNotVisibleAnymore() throws InterruptedException {
        test.mobile().wallet().insertPidFromListKotlin();
        test.mobile().wallet().successMessageIsDisplayedForIssuer();
        test.mobile().wallet().clickClose();
        test.mobile().wallet().clickOnDocuments();
    }

    @And("the user is on Document List screen")
    public void theUserIsOnDocumentListScreen() {
        test.mobile().wallet().documentsIsDisplayedSecond();
    }

    @Then("search field should display the label Search")
    public void searchFieldShouldDisplayTheLabelSearch() {
        test.mobile().wallet().searchIsDisplayed();
    }

    @When("user scrolls down the list")
    public void userScrollsDownTheList() {
        //nothing for automation
    }

    @Then("Add document FAB should collapse to icon only")
    public void addDocumentFABShouldCollapseToIconOnly() {
        //nothing for automation
    }

    @When("user scrolls up")
    public void userScrollsUp() {
        //nothing for automation
    }

    @Then("FAB should expand to show label and icon")
    public void fabShouldExpandToShowLabelAndIcon() {
        //nothing for automation
    }

    @Given("user opens a document details screen")
    public void userOpensADocumentDetailsScreen() {
        test.mobile().wallet().secondPIDKotlinIsDisplayed();
        test.mobile().wallet().clickPIDFromKotlin();
    }

    @When("user navigates at the bottom of the screen")
    public void userNavigatesAtTheBottomOfTheScreen() {
        test.mobile().wallet().userScrollUntilRemoveButton();
    }

    @And("the remaining instances section is displayed at the bottom of the screen page")
    public void theRemainingInstancesSectionIsDisplayedAtTheBottomOfTheScreenPage() {
        test.mobile().wallet().counterIsDisplayedOnDetails();
    }

    @And("Eye button should be placed next to Document Details text")
    public void eyeButtonShouldBePlacedNextToDocumentDetailsText() {
        test.mobile().wallet().scrollUpForEyeIcon();
    }

    @When("user observes the top of the screen")
    public void userObservesTheTopOfTheScreen() {
        //nothing for automation
    }

    @And("Issuer details card is displayed on top")
    public void issuerDetailsCardIsDisplayedOnTop() {
        test.mobile().wallet().openIssuerDetails();
        test.mobile().wallet().issuerDetailsAreDisplayed();
    }

    @And("button should be labeled Remove from wallet")
    public void buttonShouldBeLabeledRemoveFromWallet() {
        test.mobile().wallet().userScrollUntilRemoveButton();
    }

    @And("text Delete document should not be visible")
    public void textDeleteDocumentShouldNotBeVisible() {
        //nothing for automation
    }

    @And("user opens the Filter screen on device")
    public void userOpensTheFilterScreen() {
        test.mobile().wallet().clickBackButton();
        test.mobile().wallet().clickFilter();
    }

    @And("filter section is collapsed")
    public void filterSectionIsCollapsed() {
        test.mobile().wallet().filterByIsDisplayed();
    }

    @Then("arrow icon should point down")
    public void arrowIconShouldPointDown() {
        test.mobile().wallet().clickDownward();
    }

    @And("user expands a filter section")
    public void userExpandsAFilterSection() {
        test.mobile().wallet().expandFilterSection();
    }

    @Then("arrow icon should point up")
    public void arrowIconShouldPointUp() {
        test.mobile().wallet().upwardIsDisplayed();
    }

    @And("the corresponding icon should be updated to History")
    public void theCorrespondingIconShouldBeUpdatedToHistory() {
        test.mobile().wallet().historyIconIsDisplayed();
    }

    @Then("all references to Transactions should be displayed as History")
    public void allReferencesToTransactionsShouldBeDisplayedAsHistory() {
        test.mobile().wallet().clickHistoryTab();
        test.mobile().wallet().historyScreenIsDisplayed();
    }

    @And("the search field should be labelled Search")
    public void theSearchFieldShouldBeLabelledSearch() {
        test.mobile().wallet().searchIsDisplayed();
    }

    @And("the filter section is collapsed on history")
    public void theFilterSectionIsCollapsedOnHistory() {
        test.mobile().wallet().filterButtonIsDisplayed();
    }

    @Then("filters options should use switches instead of checkboxes")
    public void filtersOptionsShouldUseSwitchesInsteadOfCheckboxes() {
        test.mobile().wallet().switchesIsDisplayedOnHistory();
    }

    @And("the filter section is collapsed")
    public void theFilterSectionIsCollapsed() {
        test.mobile().wallet().clickFilter();
    }

    @And("collapsed filter sections should display a downward arrow")
    public void collapsedFilterSectionsShouldDisplayADownwardArrow() {
        test.mobile().wallet().downwardIsDisplayed();
        test.mobile().wallet().clickDownward();
    }

    @Then("expanded filter sections should display an upward arrow")
    public void expandedFilterSectionsShouldDisplayAnUpwardArrow() {
        test.mobile().wallet().upwardIsDisplayed();
    }

    @Given("the user opens the Settings option")
    public void theUserOpensTheSettingsOption() {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
        test.mobile().wallet().clickMenu();
    }

    @When("the user accesses the Change PIN screen")
    public void theUserAccessesTheChangePINScreen() {
        test.mobile().wallet().clickChangePin();
    }

    @Then("the title is displayed as Change PIN")
    public void theTitleIsDisplayedAsChangePIN() {
        test.mobile().wallet().changePinIsDisplayed();
    }

    @When("the user taps Back button")
    public void theUserTapsBackButton() {
        test.mobile().wallet().clickBackButtonChangePin();
    }

    @Then("a confirmation prompt is displayed with the text Cancel PIN change")
    public void aConfirmationPromptIsDisplayedWithTheTextCancelPINChange() {
        test.mobile().wallet().cancelPinIsDisplayed();
    }

    @Given("the user launches the application for the first time or opens it again")
    public void theUserLaunchesTheApplicationForTheFirstTimeOrOpensItAgain() {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
    }

    @When("the user proceeds through the onboarding flow")
    public void theUserProceedsThroughTheOnboardingFlow() {
        //nothing for automation
    }

    @Then("the updated wallet logo is shown consistently across the onboarding screens")
    public void theUpdatedWalletLogoIsShownConsistentlyAcrossTheOnboardingScreens() {
        test.mobile().wallet().welcomeLogoIsDisplayed();
    }

    @And("the message Secure your wallet with a PIN code and connect to your National System is displayed on the screen")
    public void theMessageSecureYourWalletWithAPINCodeAndConnectToYourNationalSystemIsDisplayedOnTheScreen() {
        test.mobile().wallet().welcomeSubtitleIsDisplayed();
    }

    @And("the Type a PIN label is displayed above the PIN input fields")
    public void theTypeAPINLabelIsDisplayedAboveThePINInputFields() {
        test.mobile().wallet().typeApin();
    }

    @And("the Next button is not displayed after a PIN is entered")
    public void theNextButtonIsNotDisplayedAfterAPINIsEntered() {
        //nothing for automation
    }

    @When("the user completes the PIN entry")
    public void theUserCompletesThePINEntry() {
        test.mobile().wallet().createAPin();
    }

    @And("the Confirm PIN label is displayed above the input fields")
    public void theConfirmPINLabelIsDisplayedAboveTheInputFields() {
        test.mobile().wallet().confirmPinLabelIsDisplayed();
    }

    @And("the user re-enters the PIN")
    public void theUserReEntersThePIN() {
        test.mobile().wallet().renterThePin();
    }

    @When("the user opens the application again after successfully issuing a PID")
    public void theUserOpensTheApplicationAgainAfterSuccessfullyIssuingAPID() throws InterruptedException {
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().insertPidFromListKotlin();
        test.mobile().wallet().clickCloseOnSuccess();
    }

    @And("navigates to the Home tab")
    public void navigatesToTheHomeTab() throws InterruptedException {
        test.mobile().wallet().clickHome();
    }

    @Then("the greeting displays Welcome, [Name]")
    public void theGreetingDisplaysWelcomeName() {
        test.mobile().wallet().dashboardPageIsDisplayed("Kotlin");
    }

    @Given("a wallet user navigates to Documents section and selects to add from a list {} using {}")
    public void aWalletUserNavigatesToDocumentsSectionAndSelectsToAddFromAListUsing(String credential, String issuerType) {
        this.issuerType = issuerType;
        this.credential = credential;
        test.mobile().wallet().initiateCredential(credential, issuerType);
    }

    @When("the documents on list are displayed using {}")
    public void theDocumentsOnListAreDisplayedUsing(String issuanceMethod) throws InterruptedException {
        test.mobile().issuer().issuanceMethodIs(issuanceMethod, this.credential, this.issuerType);
    }

    @Then("the user can see one PID option without format indication on a {} for the {} and {}")
    public void theUserCanSeeOnePIDOptionWithoutFormatIndicationOnAForTheAnd(String issueScenario, String issuanceMethod, String issuerType) throws InterruptedException {
        test.mobile().issuer().performIssuance(issueScenario, credential, issuanceMethod, this.issuerType);
    }

    @And("both formats are delivered to user's wallet in a secure transaction")
    public void bothFormatsAreDeliveredToUserSWalletInASecureTransaction() {
        test.mobile().issuer().completedIsuuanceFlow(this.issuerType, this.credential, this.issuanceMethod);
    }

    @And("both formats are stored in wallet")
    public void bothFormatsAreStoredInWallet() {
        test.mobile().wallet().credentialStoredInWallet(this.credential, this.issuerType);
    }

    @When("the wallet user requests a PID issuance")
    public void theWalletUserRequestsAPIDIssuance() {
        //nothing for automation
    }

    @And("the PID provider processes the request of issuance")
    public void thePIDProviderProcessesTheRequestOfIssuance() {
        //nothing for automation
    }

    @Then("both ISO mdoc and SD-JWT VC formats are generated the same time")
    public void bothISOMdocAndSDJWTVCFormatsAreGeneratedTheSameTime() {
        //nothing for automation
    }

    @Then("the wallet automatically selects appropriate format for {}")
    public void theWalletAutomaticallySelectsAppropriateFormat(String issuerType) throws InterruptedException {
        test.mobile().wallet().presentCredential("Web verifier");
        test.mobile().wallet().performPresentation("same device", "PID (MSO Mdoc)", "specific attributes", this.issuerType);
    }

    @And("both formats are accessible in Documents section")
    public void bothFormatsAreAccessibleInDocumentsSection() {
        //nothing for automation
    }

    @And("they appear as PID mdoc and PID sd-jwt docs")
    public void theyAppearAsPIDMdocAndPIDSdJwtDocs() {
        //nothing for automation
    }

    @When("service requests PID-based identity verification")
    public void serviceRequestsPIDBasedIdentityVerification() {
        //nothing for automation
    }

    @And("use switches instead of checkboxes on filters")
    public void useSwitchesInsteadOfCheckboxesOnFilters() {
        test.mobile().wallet().switchesIsDisplayed();
    }

    @Then("a check button should be visible in upper right corner")
    public void aCheckButtonShouldBeVisibleInUpperRightCorner() {
        test.mobile().wallet().checkOnRightTop();
    }

    @And("the Apply button should not be visible anymore")
    public void theApplyButtonShouldNotBeVisibleAnymore() {
        //nothing for automation
    }

    @Given("the authenticated user has selected presentation transaction from the Wallet History")
    public void theAuthenticatedUserHasSelectedPresentationTransactionFromTheWalletHistory() {
        test.mobile().wallet().historyTabIsDisplayed();
        test.mobile().wallet().clickHistoryTab();
        test.mobile().wallet().clickPresentationTransaction();
    }

    @Given("the user issues the {} attestation using {}")
    public void theUserIssuesTheAttestationUsing(String credential, String issuerType) throws InterruptedException {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
        test.mobile().wallet().clickMenu();
        test.mobile().wallet().clickSettings();
        test.mobile().wallet().enableRegistrationCertificate();
        test.mobile().wallet().clickBackButton();
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();
        this.credential = credential;
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().wallet().insertPidFromListKotlin();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickClose();
        } else {
            test.mobile().wallet().insertPidFromList();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickDone();
        }
        test.mobile().wallet().presentCredential("Web verifier");
        test.mobile().wallet().performPresentation("same device", credential, "specific attributes", issuerType);
        test.mobile().verifier().verifierVerifyCredential("same device", "specific attributes", issuerType, credential);
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();

    }

    @When("the Presentation Information screen is shown")
    public void thePresentationInformationScreenIsShown() {
        test.mobile().wallet().transactionInformationIsDisplayed();
    }

    @Then("the intended use of the presentation request is visible")
    public void theIntendedUseOfThePresentationRequestIsVisible() {
        test.mobile().wallet().clickViewDetails();
        test.mobile().wallet().intededUseIsDisplayed();
        test.mobile().wallet().forTestingPurposes();
    }

    @And("the applicable privacy policy is displayed when available")
    public void theApplicablePrivacyPolicyIsDisplayedWhenAvailable() {
        test.mobile().wallet().privacyPolicyIsDisplayed();
        test.mobile().wallet().urlPrivacyPolicyIsDisplayed();
    }

    @And("the attributes shared during the presentation transaction are listed")
    public void theAttributesSharedDuringThePresentationTransactionAreListed() throws InterruptedException {
        test.mobile().wallet().scrollUntilDataShared();
        test.mobile().wallet().dataSharedIsDisplayed();
        test.mobile().wallet().clickDownward();
        test.mobile().wallet().familyNameOnHistory();
        test.mobile().wallet().givemNameOnHistory();
        test.mobile().wallet().birthDateOnHistory();
    }

    @And("the Initiate Deletion Request button is presented")
    public void theInitiateDeletionRequestButtonIsPresented() throws InterruptedException {
        test.mobile().wallet().scrollUntilInitiateDeletion();
        test.mobile().wallet().initiateDeletionIsDisplayed();
    }

    @When("the user taps the Initiate Deletion Request button")
    public void theUserTapsTheInitiateDeletionRequestButton() {
        test.mobile().wallet().clickInitiateDeletion();
    }

    @Then("an informational screen appears explaining that the user is about to leave the Wallet")
    public void anInformationalScreenAppearsExplainingThatTheUserIsAboutToLeaveTheWallet() {
        test.mobile().wallet().informationalScreen();
    }

    @And("the screen clarifies that the Wallet facilitates the initiation of the request by opening the appropriate communication channel")
    public void theScreenClarifiesThatTheWalletFacilitatesTheInitiationOfTheRequestByOpeningTheAppropriateCommunicationChannel() {
        test.mobile().wallet().clarifyForCommunicationChanel();
    }

    @And("the screen notes that the Wallet does not submit, manage or track the request")
    public void theScreenNotesThatTheWalletDoesNotSubmitManageOrTrackTheRequest() {
        test.mobile().wallet().notesForTheRequest();
    }

    @And("the screen informs that the user is responsible for completing and submitting the request outside the Wallet")
    public void theScreenInformsThatTheUserIsResponsibleForCompletingAndSubmittingTheRequestOutsideTheWallet() {
        //nothing for automation
    }

    @And("the screen states that the Relying Party is responsible for evaluating and processing the request")
    public void theScreenStatesThatTheRelyingPartyIsResponsibleForEvaluatingAndProcessingTheRequest() {
        test.mobile().wallet().theRelyingPartyIsResponsible();
    }

    @Given("the WRPRC holds a website for the Relying Party")
    public void theWRPRCHoldsAWebsiteForTheRelyingParty() {
        //nothing for automation
    }

    @Then("a single action button labelled Continue to [Relying Party]'s website is shown")
    public void aSingleActionButtonLabelledContinueToRelyingPartySWebsiteIsShown() {
        test.mobile().wallet().buttonToWebsite();
    }

    @When("the user activates the Continue to [Relying Party]'s website button")
    public void theUserActivatesTheContinueToRelyingPartySWebsiteButton() {
        test.mobile().wallet().clickButtonToWebsite();
    }

    @Then("the Relying Party website opens in the device's default browser")
    public void theRelyingPartyWebsiteOpensInTheDeviceSDefaultBrowser() throws InterruptedException {
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().clickHistoryTab();
        test.mobile().wallet().clickPresentationTransaction();
    }

    @And("the Wallet logs the data deletion request initiation")
    public void theWalletLogsTheDataDeletionRequestInitiation() throws InterruptedException {
        test.mobile().wallet().scrollUntilDataDeletionRequestInitiation();
        test.mobile().wallet().dataDeletionRequestInitiation();
        test.mobile().wallet().clickdataDeletionRequestInitiation();
        test.mobile().wallet().previousDataDeletionIsDisplayed();
    }

    @When("the user presses the Back navigation button")
    public void theUserPressesTheBackNavigationButton() {
        test.mobile().wallet().clickBackButton();
    }

    @Then("the Wallet navigates back to the Presentation Information screen")
    public void theWalletNavigatesBackToThePresentationInformationScreen() {
        test.mobile().wallet().scrollUpForPresentationScreen();
        test.mobile().wallet().transactionInformationIsDisplayed();
    }

    @Given("the WRPRC contains no contact information")
    public void theWRPRCContainsNoContactInformation() throws InterruptedException {
        test.mobile().wallet().clickBackButton();
        test.mobile().wallet().clickMenu();
        test.mobile().wallet().clickSettings();
        test.mobile().wallet().enableRegistrationCertificate();
        test.mobile().wallet().clickBackButton();
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();
    }

    @Then("data deletion request cannot be initiated for {} using {}")
    public void dataDeletionRequestCannotBeInitiated(String credential, String issuerType) throws InterruptedException {
        this.credential = credential;
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().wallet().insertPidFromListKotlinSecond();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickClose();
        } else {
            test.mobile().wallet().insertPidFromList();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickDone();
        }
        test.mobile().wallet().presentCredential("Web verifier");
        test.mobile().wallet().performPresentation("same device", credential, "specific attributes", issuerType);
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();
        theAuthenticatedUserHasSelectedPresentationTransactionFromTheWalletHistory();
        thePresentationInformationScreenIsShown();
    }

    @And("the Initiate Deletion Request button remains disabled")
    public void theInitiateDeletionRequestButtonRemainsDisabled() throws InterruptedException {
        test.mobile().wallet().scrollUntilInitiateDeletion();
        test.mobile().wallet().scrollUntilInitiateDeletionIsDisabled();
    }

    @Given("the authenticated user has presentation transactions recorded in the Wallet History")
    public void theAuthenticatedUserHasPresentationTransactionsRecordedInTheWalletHistory() {
        test.mobile().wallet().historyTabIsDisplayed();
        test.mobile().wallet().clickHistoryTab();
    }

    @When("the user selects a presentation transaction from the Wallet History")
    public void theUserSelectsAPresentationTransactionFromTheWalletHistory() {
        test.mobile().wallet().historyTabIsDisplayed();
        test.mobile().wallet().clickHistoryTab();
        test.mobile().wallet().clickPresentationTransaction();
    }

    @Then("the Wallet shows the Presentation Information for the selected transaction")
    public void theWalletShowsThePresentationInformationForTheSelectedTransaction() {
        test.mobile().wallet().transactionInformationIsDisplayed();
    }

    @Given("the selected presentation transaction has recorded data deletion request attempts")
    public void theSelectedPresentationTransactionHasRecordedDataDeletionRequestAttempts() throws InterruptedException {
        test.mobile().wallet().scrollUntilInitiateDeletion();
        test.mobile().wallet().initiateDeletionIsDisplayed();
    }

    @Then("the Wallet shows the View previously attempted requests link")
    public void theWalletShowsTheViewPreviouslyAttemptedRequestsLink() throws InterruptedException {
        test.mobile().wallet().clickInitiateDeletion();
        test.mobile().wallet().informationalScreen();
        test.mobile().wallet().buttonToWebsite();
        test.mobile().wallet().clickButtonToWebsite();
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().clickHistoryTab();
        test.mobile().wallet().clickPresentationTransaction();
    }

    @Given("the selected presentation transaction has no data deletion request attempts recorded")
    public void theSelectedPresentationTransactionHasNoDataDeletionRequestAttemptsRecorded() {
        test.mobile().wallet().dataDeletionRequestInitiationIsNotDisplayed();
    }

    @Then("the Wallet does not show the View previously attempted requests link")
    public void theWalletDoesNotShowTheViewPreviouslyAttemptedRequestsLink() {
        test.mobile().wallet().dataDeletionRequestInitiationIsNotDisplayed();
    }

    @When("the user taps the View previously attempted requests link")
    public void theUserTapsTheViewPreviouslyAttemptedRequestsLink() throws InterruptedException {
        test.mobile().wallet().scrollUntilDataDeletionRequestInitiation();
        test.mobile().wallet().clickdataDeletionRequestInitiation();
    }

    @Then("the Data Deletion Request History screen is displayed")
    public void theDataDeletionRequestHistoryScreenIsDisplayed() {
        //nothing for automation
    }

    @And("the Wallet shows the corresponding title")
    public void theWalletShowsTheCorrespondingTitle() {
        test.mobile().wallet().previousDataDeletionIsDisplayed();
    }

    @And("the Wallet shows explanatory text above the list of previous attempts")
    public void theWalletShowsExplanatoryTextAboveTheListOfPreviousAttempts() {
        test.mobile().wallet().textAboveTheListOfPreviousAttempts();
    }

    @And("the Wallet shows the previous attempts associated with the selected presentation transaction")
    public void theWalletShowsThePreviousAttemptsAssociatedWithTheSelectedPresentationTransaction() {
        test.mobile().wallet().websiteIsDisplayed();
    }

    @And("each attempt shows the date of the attempt")
    public void eachAttemptShowsTheDateOfTheAttempt() {
        test.mobile().wallet().dateOfAttempt();
    }

    @And("each attempt shows the communication method used")
    public void eachAttemptShowsTheCommunicationMethodUsed() {
        test.mobile().wallet().websiteIsDisplayed();
    }

    @And("the user opens the Relying Party service page on the same device")
    public void theUserOpensTheRelyingPartyServicePageOnTheSameDevice() {
        test.mobile().wallet().presentCredential("Web verifier");
    }

    @And("the user opens the Relying Party multipaz service page on the same device")
    public void theUserOpensTheRelyingPartyMultipazServicePageOnTheSameDevice() {
        test.mobile().wallet().presentCredential("multipaz");
    }

    @When("the user starts the wallet verification flow from the Relying Party page")
    public void theUserStartsTheWalletVerificationFlowFromTheRelyingPartyPage() throws InterruptedException {
        test.mobile().verifier().launchSafari();
        test.mobile().verifier().appOpensSuccessfully();
        test.mobile().wallet().rotateScreen();
        test.mobile().verifier().selectSpecificAttributesForMdl();
        test.mobile().verifier().scrollUntilNext();
        test.mobile().verifier().clickNext();
        test.mobile().verifier().selectAttributes();
        test.mobile().verifier().clickSpecificAttributes();
        test.mobile().verifier().clickSelect();
        test.mobile().verifier().clickNext();
        test.mobile().verifier().clickViaDcApi();
        test.mobile().verifier().scrollUntilSumbit();
        test.mobile().verifier().clickSubmit();
    }

    @When("the user starts the wallet verification flow from the multipaz Relying Party page")
    public void theUserStartsTheWalletVerificationFlowFromTheMultipazRelyingPartyPage() throws InterruptedException {
        test.mobile().verifier().scrollUntilDeviceRequest();
        test.mobile().verifier().clickDeviceRequest();
        test.mobile().verifier().chooseSecond();
        test.mobile().verifier().clickMandatoryDataElements();
    }

    @Then("the Relying Party raises a presentation request")
    public void theRelyingPartyRaisesAPresentationRequest() {
        //no action occurs in automation
    }

    @When("Chrome invokes the Digital Credentials API for the presentation request")
    public void chromeInvokesTheDigitalCredentialsAPIForThePresentationRequest() {
        //no action occurs in automation
    }

    @Then("the browser asks the user to grant permission to proceed")
    public void theBrowserAsksTheUserToGrantPermissionToProceed() {
        test.mobile().verifier().verifierAsksPermissionToProceed();
    }

    @When("the user grants the requested permission")
    public void theUserGrantsTheRequestedPermission() {
        test.mobile().verifier().clickContinue();
    }

    @Then("the device searches the installed Wallet Units for matching attestations")
    public void theDeviceSearchesTheInstalledWalletUnitsForMatchingAttestations() {
        //no action occurs in automation
    }

    @And("the process ends with a user notification when no attestations match the request")
    public void theProcessEndsWithAUserNotificationWhenNoAttestationsMatchTheRequest() {
        test.mobile().verifier().noAttestationFound();
    }

    @When("suitable attestations are located on the device")
    public void suitableAttestationsAreLocatedOnTheDevice() {
        test.mobile().verifier().clickClose();
        test.mobile().verifier().clickBack();
    }

    @Then("the browser presents a selector listing the matching attestations")
    public void theBrowserPresentsASelectorListingTheMatchingAttestations() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().verifier().appOpensSuccessfully();
            test.mobile().verifier().refreshVerifierPage();
            test.mobile().verifier().selectSpecificAttributesOnVerifier(this.credential);
            test.mobile().verifier().scrollUntilNext();
            test.mobile().verifier().clickNext();
            test.mobile().verifier().selectAttributes();
            test.mobile().verifier().clickSpecificAttributes();
            test.mobile().verifier().clickSelect();
            test.mobile().verifier().clickNext();
            test.mobile().verifier().clickViaDcApi();
            test.mobile().verifier().scrollUntilSumbit();
            test.mobile().verifier().clickSubmit();
            test.mobile().verifier().verifierAsksPermissionToProceed();
            test.mobile().verifier().clickContinue();
        } else {
            test.mobile().verifier().scrollUpUntilPid();
            test.mobile().verifier().clickPersonalId();
            test.mobile().verifier().scrollUntilDeviceRequest();
            test.mobile().verifier().clickDeviceRequest();
            test.mobile().verifier().chooseSecond();
            test.mobile().verifier().clickMandatoryDataElements();
        }
    }

    @And("each listed attestation shows its credential type and the Wallet Unit that holds it")
    public void eachListedAttestationShowsItsCredentialTypeAndTheWalletUnitThatHoldsIt() {
        test.mobile().verifier().listedAttestationDetails(this.issuerType);
    }

    @And("the selector marks which Wallet Unit each listed attestation belongs to")
    public void theSelectorMarksWhichWalletUnitEachListedAttestationBelongsTo() {
        //TODO
    }

    @When("the user picks one of the listed attestations")
    public void theUserPicksOneOfTheListedAttestations() {
        test.mobile().verifier().clickAgreeAndContinue();
    }

    @Then("the matching Wallet Unit launches automatically")
    public void theMatchingWalletUnitLaunchesAutomatically() {
        test.mobile().wallet().loginPageIsDisplayed();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().clickExpandVerification();
    }

    @And("the presentation request screen displays the requested attestations and their attributes")
    public void thePresentationRequestScreenDisplaysTheRequestedAttestationsAndTheirAttributes() {
        if ("kotlin".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_pre_final_shared_data_on_wallet.yml");
        } else {
            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/pre_final_shared_data_on_wallet.yml");
        }
    }

    @When("the user consents to share the requested attributes")
    public void theUserConsentsToShareTheRequestedAttributes() {
        this.selectiveDisclosure = "";
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().wallet().clickShareButton();
        } else {
            test.mobile().wallet().clickUnderstandTheRisk();
            test.mobile().wallet().clickAccept();
        }
    }

    @Then("the Wallet prompts the user for a six-digit PIN")
    public void theWalletPromptsTheUserForASixDigitPIN() {
        test.mobile().wallet().pinFieldIsDisplayed();
    }

    @Then("the attestation is shared successfully")
    public void theAttestationIsSharedSuccessfully() {
        test.mobile().wallet().authenticationSuccessfully();
    }

    @Given("the wallet is freshly set up with no attestations issued for {}")
    public void theWalletIsFreshlySetUpWithNoAttestationsIssuedFor(String credential) {
        this.credential = credential;
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().successMessageOfSetUpPin();
    }

    @And("the user opens the Relying Party service page on a different device")
    public void theUserOpensTheRelyingPartyServicePageOnADifferentDevice() {
        test.mobile().verifier().openVerifierOnDesktopBrowser();
    }

    @When("the user starts the wallet verification flow from the Relying Party page on the different device")
    public void theUserStartsTheWalletVerificationFlowFromTheRelyingPartyPageOnTheDifferentDevice() {
        test.mobile().verifier().startDcApiFlowOnDesktopBrowser(this.credential);
    }

    @When("the Desktop browser invokes the Digital Credentials API for the presentation request")
    public void theDesktopBrowserInvokesTheDigitalCredentialsAPIForThePresentationRequest() {
        //no action occurs in automation
    }

    @Then("the browser displays a QR code for the user to scan with the mobile device")
    public void theBrowserDisplaysAQRCodeForTheUserToScanWithTheMobileDevice() {
        test.web().verifier().captureNativeQrScreenshot();
    }

    @When("the mobile device camera scans the displayed QR code")
    public void theMobileDeviceCameraScansTheDisplayedQRCode() {
        test.mobile().wallet().injectHybridTransportQr(test.web().verifier().getCapturedScreenFile());
    }

    @Then("the Mobile Operating System presents a selector listing the matching attestations")
    public void theMobileOperatingSystemPresentsASelectorListingTheMatchingAttestations() {
        //todo: not verified on a real cross-device run - injectHybridTransportQr deep-links into Google
    }

    @And("the Relying Party confirms the verification was successful in the Desktop browser")
    public void theRelyingPartyConfirmsTheVerificationWasSuccessfulInTheDesktopBrowser() {
        test.mobile().verifier().verifierVerifyCredential("cross device", "specific attributes", this.issuerType, this.credential);
    }

    @And("the Relying Party confirms the verification was successful in the browser")
    public void theRelyingPartyConfirmsTheVerificationWasSuccessfulInTheBrowser() {
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().verifier().verifierVerifyCredential("same device", this.selectiveDisclosure, this.issuerType, this.credential);
        } else {
            test.mobile().verifier().verifierResponded();
            if ("Python".equalsIgnoreCase(this.issuerType)) {
                if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/data_on_multipaz_verifier_from_wallet.yml");
                }
            } else {
                if ("specific attributes".equalsIgnoreCase(this.selectiveDisclosure)) {
                    test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_data_on_multipaz_verifier_from_wallet.yml");
                }
            }
        }
    }

    @Given("the user opens the Wallet for first time")
    public void theUserOpensTheWalletForFirstTime() {
        //nothing for automation
    }

    @And("the Wallet displays Trust Mark view")
    public void theWalletDisplaysTrustMarkView() {
        test.mobile().wallet().eudiPageIsDisplayed();
    }

    @When("the user selects the Continue button")
    public void theUserSelectsTheContinueButton() {
        test.mobile().wallet().clickContinue();
    }

    @Then("the Wallet displays Login screen")
    public void theWalletDisplaysLoginScreen() {
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
    }

    @And("the authenticated user is on Wallet home screen")
    public void theAuthenticatedUserIsOnWalletHomeScreen() {
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
    }

    @When("user selects the burger menu and chooses About EUDI Wallet")
    public void userSelectsTheBurgerMenuAndChoosesAboutEUDIWallet() {
        test.mobile().wallet().clickMenu();
        test.mobile().wallet().clickAboutEudiWallet();
    }

    @Then("Wallet displays the Trust Mark view")
    public void walletDisplaysTheTrustMarkView() {
        test.mobile().wallet().trustMarkIsDisplayed();
    }

    @And("Trust Mark content is displayed")
    public void trustMarkContentIsDisplayed() {
        test.mobile().wallet().trustMarkContentIsDisplayed();
    }

    @And("Wallet displays a link to the EUDI Wallet Provider Trusted List")
    public void walletDisplaysALinkToTheEUDIWalletProviderTrustedList() {
        test.mobile().wallet().linkToWalletProviderIsDisplayed();
    }

    @And("user selects the link")
    public void userSelectsTheLink() {
        test.mobile().wallet().selectlinkToWalletProvider();
    }

    @When("Wallet opens the European Commission-hosted webpage in an external browser or supported web view")
    public void walletOpensTheEuropeanCommissionHostedWebpageInAnExternalBrowserOrSupportedWebView() {
        test.mobile().wallet().europeanCommissionWebPage();
    }

    @Then("webpage allows the user to view the officially certified Wallet Solutions")
    public void webpageAllowsTheUserToViewTheOfficiallyCertifiedWalletSolutions() {
        //nothing for automation
    }

    @And("Wallet displays a link to the Wallet Solution certification information page")
    public void walletDisplaysALinkToTheWalletSolutionCertificationInformationPage() {
        test.mobile().wallet().linkToWalletSolutionInformationPage();
    }

    @When("user selects the certification information link")
    public void userSelectsTheCertificationInformationLink() {
        test.mobile().wallet().clicklinkToWalletSolutionInformationPage();
    }

    @And("Wallet opens the European Commission-hosted certification information page in an external browser or supported web view")
    public void walletOpensTheEuropeanCommissionHostedCertificationInformationPageInAnExternalBrowserOrSupportedWebView() {
        test.mobile().wallet().europeanCommissionWebPage();
    }

    @Then("page allows the user to verify the certification status of the Wallet Solution")
    public void pageAllowsTheUserToVerifyTheCertificationStatusOfTheWalletSolution() {
        //nothing for automation
    }

    @Then("Wallet displays the official EU Digital Identity Wallet Trust Mark graphics or logo")
    public void walletDisplaysTheOfficialEUDigitalIdentityWalletTrustMarkGraphicsOrLogo() {
        test.mobile().wallet().EUTrustMarkLogoIsDisplayed();
    }

    @And("Wallet displays informational text according to the device language settings")
    public void walletDisplaysInformationalTextAccordingToTheDeviceLanguageSettings() throws InterruptedException {
        test.mobile().wallet().changeDeviceLanguageToGermanAndVerifyTrustMarkText();
    }

    @And("Wallet provides links to certification status information")
    public void walletProvidesLinksToCertificationStatusInformation() {
        test.mobile().wallet().linkToWalletSolutionInformationPage();
    }

    @When("the user selects back arrow")
    public void theUserSelectsBackArrow() {
        test.mobile().wallet().clickBackButton();
    }

    @Then("the Wallet returns to Wallet home screen")
    public void theWalletReturnsToWalletHomeScreen() {
        test.mobile().wallet().walletHomeScreenIsDisplayed();
    }

    @Then("Wallet displays general informational text explaining the certification of Wallet Solutions within the EUDI Wallet ecosystem")
    public void walletDisplaysGeneralInformationalTextExplainingTheCertificationOfWalletSolutionsWithinTheEUDIWalletEcosystem() {
        //nothing for automation
    }

    @Then("the attestation is shared successfully for multipaz")
    public void theAttestationIsSharedSuccessfullyForMultipaz() {
        //nothing for ios
    }

    @Given("the user opens the EUDIW web verifier")
    public void theUserOpensTheEUDIWWebVerifier() {
        test.web().verifier().openVerifierOnDesktopBrowser();
    }

    @When("the user opens the presentation request section")
    public void theUserOpensThePresentationRequestSection() {
        test.web().verifier().appOpensSuccessfullyOnWeb();
    }

    @Then("the user sees the presentation request guide")
    public void theUserSeesThePresentationRequestGuide() {
        test.web().verifier().appOpensSuccessfullyOnWeb();
    }

    @When("the user selects a single attestation option for same device")
    public void theUserSelectsASingleAttestationOptionForSame() {
        test.mobile().wallet().userOpensVerifier();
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
        test.mobile().verifier().chooseWallet();
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().verifier().clickContinue();
        }

    }

    @Then("the verifier permits the user to move to the next step")
    public void theVerifierPermitsTheUserToMoveToTheNextStep() {
        test.web().verifier().scrollUntilNextOnWeb();
        test.web().verifier().pidIsDisplayedOnWeb();
    }

    @When("the user requests to choose specific attributes")
    public void theUserRequestsToChooseSpecificAttributes() {
        test.web().verifier().clickSpecificAttributesButtonForPID();
        test.web().verifier().selectSpecificAttributesOnWeb();
    }

    @And("the user chooses the format of the attestation")
    public void theUserChoosesTheFormatOfTheAttestation() {
        //no action occurs in automation
    }

    @Then("the user selects the next button")
    public void theUserSelectsTheNextButton() {
        test.web().verifier().scrollUntilNextOnWeb();
    }

    @When("the user selects the applicable data items for the request")
    public void theUserSelectsTheApplicableDataItemsForTheRequest() {
        //nothing for automation
    }

    @Then("the user reaches the third step")
    public void theUserReachesTheThirdStep() {
        test.web().verifier().uriMethodIsDisplayed();
    }

    @Then("the verifier produces a QR code")
    public void theVerifierProducesAQRCode() {
        test.web().verifier().assertQrCodeIsVisible();
        test.web().verifier().captureScreenOnWeb();
    }


    @And("the verifier generates deep link")
    public void theVerifierGeneratesDeepLink() {
        test.mobile().verifier().chooseWalletOnWeb();
    }

    @And("the verifier generates deep link for same device")
    public void theVerifierGeneratesDeepLinkForSameDevice() {
        test.mobile().verifier().chooseWallet();
        if (test.getSystemOperation().equals(Literals.General.ANDROID.label)) {
            test.mobile().verifier().clickContinue();
        }
    }

    @And("the user scans the generated QR code")
    public void theUserScansTheGeneratedQRCode() {
        test.mobile().wallet().mockQRInject(test.web().verifier().getCapturedScreenFile());
    }

    @Then("the user's request to the verifier appears in the wallet")
    public void theUserSRequestToTheVerifierAppearsInTheWallet() {
        test.mobile().verifier().viewDataPage();
    }

    @Then("the user's request to the verifier appears in the wallet for multiple")
    public void theUserSRequestToTheVerifierAppearsInTheWalletForMultiple() {
        test.mobile().wallet().createAPin();
        test.mobile().wallet().clickToViewDetails();
    }

    @When("the user selects the multiple attestations option")
    public void theUserSelectsTheMultipleAttestationsOption() throws InterruptedException {
        test.mobile().wallet().restartApp();
        test.web().verifier().openVerifierOnDesktopBrowser();
    }

    @When("the user selects the multiple attestations option for same device")
    public void theUserSelectsTheMultipleAttestationsOptionForSameDevice() throws InterruptedException {
        test.mobile().wallet().restartApp();
        test.mobile().wallet().userOpensVerifier();
        test.mobile().verifier().launchSafari();
        test.mobile().wallet().rotateScreen();
        test.mobile().verifier().appOpensSuccessfully();
    }

    @Then("the verifier shows the available attestations")
    public void theVerifierShowsTheAvailableAttestations() {
        test.web().verifier().appOpensSuccessfullyOnWeb();
        test.web().verifier().selectSpecificAttributesOnWebForPID("PID (MSO Mdoc)");
        test.mobile().verifier().selectSpecificAttributesOnWebForMdl();
        test.web().verifier().scrollUntilNextOnWeb();
        test.web().verifier().pidIsDisplayedOnWeb();
        test.web().verifier().clickSpecificAttributesButtonForPID();
        test.web().verifier().selectSpecificAttributesOnWeb();
        test.web().verifier().clickSpecificAttributesButtonForMdl();
        test.mobile().verifier().selectSpecificAttributesOnWebMdl();
//        test.web().verifier().scrollUntilNextOnWeb();
    }

    @Then("the verifier shows the available attestations for same device")
    public void theVerifierShowsTheAvailableAttestationsForSameDevice() {
        test.web().verifier().appOpensSuccessfully();
        test.web().verifier().selectSpecificAttributesOnVerifier("PID (MSO Mdoc)");
        test.mobile().verifier().selectSpecificAttributesForMdl();
        test.web().verifier().scrollUntilNext();
        test.mobile().verifier().clickNext();
        test.mobile().verifier().selectAttributes();
        test.mobile().verifier().clickSpecificAttributes();
        test.mobile().verifier().clickSelect();
        test.mobile().verifier().selectAttributesSecond();
        test.mobile().verifier().clickSpecificAttributesSecond();
        test.mobile().verifier().clickSelect();
    }

    @When("the user requests to choose specific attributes for the attestations they want")
    public void theUserRequestsToChooseSpecificAttributesForTheAttestationsTheyWant() {
        //no action occurs in automation
    }

    @And("the user chooses the format of the attestations")
    public void theUserChoosesTheFormatOfTheAttestations() {
        //no action occurs in automation
    }

    @Then("the verifier stores the selected options")
    public void theVerifierStoresTheSelectedOptions() {
        //no action occurs in automation
    }

    @When("the user scans the generated QR code with the EUDI wallet app")
    public void theUserScansTheGeneratedQRCodeWithTheEUDIWalletApp() {
        test.mobile().wallet().mockQRInject(test.web().verifier().getCapturedScreenFile());
    }

    @When("the user selects the next button on second step")
    public void theUserSelectsTheNextButtonOnSecondStep() {
        test.web().verifier().scrollUntilSubmitOnWeb();
    }

    @And("the user selects the next button on multiple attestations")
    public void theUserSelectsTheNextButtonOnMultipleAttestations() {
        test.mobile().verifier().scrollUntilNextOnWeb();
//        test.mobile().verifier().clickNextOnWeb();
        test.mobile().verifier().scrollUntilSubmitOnWeb();
//        test.mobile().verifier().clickSubmitOnWeb();
    }

    @And("the user selects the next button on multiple attestations for same device")
    public void theUserSelectsTheNextButtonOnMultipleAttestationsForSameDevice() {
        test.mobile().verifier().scrollUntilNext();
        test.mobile().verifier().clickNext();
        test.mobile().verifier().scrollUntilSumbit();
        test.mobile().verifier().clickSubmit();
    }

    @Given("the user has installed a release build of wallet")
    public void theUserHasInstalledAReleaseBuildOfWallet() {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().successMessageOfSetUpPin();
        test.mobile().wallet().clickAddMyDigitalID();
    }

    @And("wallet is unlocked")
    public void walletIsUnlocked() {
        test.mobile().wallet().clickMenu();
    }

    @When("user navigates to Settings")
    public void userNavigatesToSettings() {
        test.mobile().wallet().clickSettings();
    }

    @Then("Retrieve logs option is not displayed")
    public void retrieveLogsOptionIsNotDisplayed() {
        test.mobile().wallet().logsIsNotDisplayed();
    }

    @And("no log retrieval action is available in Settings anymore")
    public void noLogRetrievalActionIsAvailableInSettingsAnymore() {
        //nothing for automation
    }

    @Given("the Wallet supports the latest version of the PID")
    public void theWalletSupportsTheLatestVersionOfThePID() {
        //nothing for automation
    }

    @Given("the user starts the process to add a document by choosing from the list using {} and {}")
    public void theUserStartsTheProcessToAddADocumentByChoosingFromTheList(String credential, String issuerType) throws InterruptedException {
        this.credential = credential;
        this.issuerType = issuerType;
        if ("PID (MSO Mdoc)".equalsIgnoreCase(credential)) {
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
        } else {
            if ("kotlin".equalsIgnoreCase(issuerType)) {
                test.mobile().wallet().insertMdlFromListKotlin();
                test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
                test.mobile().wallet().clickClose();
            } else {
                test.mobile().wallet().insertMdlFromList();
                test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
                test.mobile().wallet().clickDone();
            }
        }
    }

    @When("the user selects the PID from the list")
    public void theUserSelectsThePIDFromTheList() throws InterruptedException {
        //nothing for this step
    }

    @Then("the PID is issued in the EUDI Wallet")
    public void thePIDIsIssuedInTheEUDIWallet() {
        //nothing for this step
    }

    @And("the user starts the process to add a document by scanning a QR code for the EHIC")
    public void theUserStartsTheProcessToAddADocumentByScanningAQRCodeForEhic() throws InterruptedException {
        test.mobile().issuer().issuerService();
        test.mobile().issuer().clickissuerService();
        test.mobile().issuer().requestCredentialsPageIsDisplayed();
        test.mobile().issuer().scrollUntilPidIssuer();
        test.mobile().issuer().scrollUntilFindSubmitIssuer();
        test.mobile().issuer().clickSubmitButton();
        test.mobile().issuer().qrCodeIsDisplayed();
        test.mobile().verifier().captureScreen();
        test.mobile().wallet().launchApp();
        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickQROption();
    }

    @And("the user starts the process to add a document by scanning a QR code by {}")
    public void theUserStartsTheProcessToAddADocumentByScanningAQRCode(String issuerType) throws InterruptedException {
        this.credential = "PID (MSO Mdoc)";
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().issuer().kotlinIssuerService();
            test.mobile().issuer().selectPIDKotlin();
            test.mobile().issuer().scrollUntilGenerate();
            test.mobile().issuer().clickGenerate();
            test.mobile().issuer().qrCodeIsDisplayedKotlin();
        } else {
            test.mobile().issuer().issuerService();
            test.mobile().issuer().clickissuerService();
            test.mobile().issuer().requestCredentialsPageIsDisplayed();
            test.mobile().issuer().scrollUntilPidIssuer();
            if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
                test.mobile().issuer().selectPidPythonIssuer();
            }
            test.mobile().issuer().scrollUntilFindSubmitIssuer();
            test.mobile().issuer().clickSubmitButton();
            test.mobile().issuer().qrCodeIsDisplayed();
        }
        test.mobile().verifier().captureScreen();
        test.mobile().wallet().launchApp();
//        test.mobile().wallet().eudiPageIsDisplayed();
//        test.mobile().wallet().clickContinue();
//        test.mobile().wallet().createAPin();
//        test.mobile().wallet().renterThePin();
//        test.mobile().wallet().successMessageOfSetUpPin();
//        test.mobile().wallet().clickAddMyDigitalID();
//        test.mobile().wallet().homePageIsDisplayed();
//        test.mobile().wallet().clickOnDocuments();
        test.mobile().wallet().clickToAddDocument();
        test.mobile().wallet().addDocumentPageIsDisplayed();
        test.mobile().wallet().clickQROption();
    }

    @And("the user scans the QR code presented by the issuer")
    public void theUserScansTheQRCodePresentedByTheIssuer() throws InterruptedException {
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
        if ("Python".equalsIgnoreCase(this.issuerType)) {
            test.mobile().issuer().issuePIDFromCross("PID (MSO Mdoc)");
        }
        test.mobile().wallet().clickClose();
    }

    @Then("the user views the PID details")
    public void theUserViewsThePIDDetails() {
        test.mobile().wallet().openPidAttestation();
        test.mobile().wallet().pidDetailsDisplayed(this.issuerType);
    }

    @And("the PID details are aligned to the defined data model as described in Update PID")
    public void thePIDDetailsAreAlignedToTheDefinedDataModelAsDescribedInUpdatePID() {
        //nothing for automation
    }

    @When("the user starts the process to present a document online")
    public void theUserStartsTheProcessToPresentADocumentOnline() throws InterruptedException {
        test.webWebDriverFactory().startWebDriverSession();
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
    }

    @And("the user selects the PID to be presented")
    public void theUserSelectsThePIDToBePresented() throws InterruptedException {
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
        test.mobile().wallet().clickToViewDetails();
        if ("Python".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/pre_final_shared_data_on_wallet.yml");
        } else {
            test.mobile().wallet().verifyMandatoryInfoLabelsPresentInAuthorizePage("testdata/PID/kotlin_pre_final_shared_data_on_wallet.yml");
        }
        test.mobile().wallet().clickShareButton();
        test.mobile().wallet().createAPin();
    }

    @Then("the PID is presented successfully in the remote scenario")
    public void thePIDIsPresentedSuccessfullyInTheRemoteScenario() {
        test.mobile().wallet().authenticationSuccessfully();
    }

    @And("the user starts the process to present a document in proximity")
    public void theUserStartsTheProcessToPresentADocumentInProximity() throws InterruptedException {
        test.mobile().wallet().clickHome();
        test.mobile().wallet().clickAuthenticate();
        test.mobile().wallet().clickInPersonPresentation();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickAllowNew();
        }
    }

    @And("the PID is presented successfully in the proximity scenario")
    public void thePIDIsPresentedSuccessfullyInTheProximityScenario() {
        test.mobile().wallet().authenticationSuccessfully();
        test.mobile().verifier().verifierResponded();
    }

    @When("the user selects the EHIC attestation from the list")
    public void theUserSelectsTheEHICAttestationFromTheList() throws InterruptedException {
        test.mobile().wallet().clickEHIC();
        if (test.getSystemOperation().equals(Literals.General.IOS.label)) {
            test.mobile().wallet().clickContinueNew();
        }
        test.mobile().issuer().issueEHIC();
    }

    @Then("the EHIC attestation is issued in the EUDI Wallet")
    public void theEHICAttestationIsIssuedInTheEUDIWallet() {
        //nothing for automation
    }

    @Then("the user views the EHIC attestation details")
    public void theUserViewsTheEHICAttestationDetails() {
        //nothing for automation
    }

    @And("the EHIC attestation details are aligned to the defined data model as described in European Health Insurance Card (EHIC) attestation")
    public void theEHICAttestationDetailsAreAlignedToTheDefinedDataModelAsDescribedInEuropeanHealthInsuranceCardEHICAttestation() {
        //nothing for automation
    }

    @And("the user selects the EHIC attestation to be presented")
    public void theUserSelectsTheEHICAttestationToBePresented() throws InterruptedException {
        //nothing for automation
    }

    @Then("the EHIC attestation is presented successfully in the remote scenario")
    public void theEHICAttestationIsPresentedSuccessfullyInTheRemoteScenario() {
        //nothing for automation
    }

    @When("the user selects a single attestation option")
    public void theUserSelectsASingleAttestationOption() {
        test.web().verifier().selectSpecificAttributesOnWebForPID(this.credential);
    }

    @Given("the authenticated user has presentation transactions recorded in the Wallet History using {} and {}")
    public void theAuthenticatedUserHasPresentationTransactionsRecordedInTheWalletHistoryUsing(String issuerType, String credential) throws InterruptedException {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
        test.mobile().wallet().clickMenu();
        test.mobile().wallet().clickSettings();
        test.mobile().wallet().enableRegistrationCertificate();
        test.mobile().wallet().clickBackButton();
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();
        this.credential = credential;
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().wallet().insertPidFromListKotlin();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickClose();
        } else {
            test.mobile().wallet().insertPidFromList();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickDone();
        }
        test.mobile().wallet().presentCredential("Web verifier");
        test.mobile().wallet().performPresentation("same device", credential, "specific attributes", issuerType);
        test.mobile().verifier().verifierVerifyCredential("same device", "specific attributes", issuerType, credential);
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();
    }

    @And("the PID is issued in the EUDI Wallet from scanning by {}")
    public void thePIDIsIssuedInTheEUDIWalletFromScanning(String issuerType) {
        this.issuerType = issuerType;
        if ("Python".equalsIgnoreCase(this.issuerType)) {
            test.mobile().wallet().pidIsDisplayed();
        }
    }

    @Given("the user is on History screen using {} and {}")
    public void theUserIsOnHistoryScreen(String credential, String issuerType) throws InterruptedException, IOException {
        test.mobile().wallet().eudiPageIsDisplayed();
        test.mobile().wallet().clickContinue();
        test.mobile().wallet().checkIfPageIsTrue();
        test.mobile().wallet().createAPin();
        test.mobile().wallet().renterThePin();
        test.mobile().wallet().clickAddMyDigitalID();
        test.mobile().wallet().dashboardPageIsDisplayedDeferred();
        this.credential = credential;
        this.issuerType = issuerType;
        if ("kotlin".equalsIgnoreCase(issuerType)) {
            test.mobile().wallet().insertPidFromListKotlin();
            test.mobile().issuer().completedIsuuanceFlow(this.issuerType, this.credential, "from list");
            test.mobile().wallet().clickClose();
        } else {
            test.mobile().wallet().insertPidFromList();
            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
            test.mobile().wallet().clickDone();
        }
        test.mobile().wallet().presentCredential("Web verifier");
        test.mobile().wallet().performPresentation("same device", this.credential, "specific attributes", this.issuerType);
        test.mobile().verifier().verifierVerifyCredential("same device", "specific attributes", this.issuerType, this.credential);
        test.mobile().wallet().restartApp();
        test.mobile().wallet().createAPin();


//        this.credential = credential;
//        this.issuerType = issuerType;
//        test.mobile().wallet().initiateCredential(this.credential, this.issuerType);
//        test.mobile().wallet().insertMdlFromListKotlin();
//        test.mobile().issuer().completedIsuuanceFlow(this.issuerType, this.credential, "from list");
//
//        if ("kotlin".equalsIgnoreCase(issuerType)) {
//            test.mobile().wallet().insertPidFromListKotlin();
//            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
//            test.mobile().wallet().clickClose();
//        } else {
//            test.mobile().wallet().insertPidFromList();
//            test.mobile().issuer().completedIsuuanceFlow(issuerType, credential, "from list");
//            test.mobile().wallet().clickDone();
//        }
//        test.mobile().wallet().presentCredential("Web verifier");
//        test.mobile().wallet().performPresentation("same device", credential, "specific attributes", issuerType);
//        test.mobile().verifier().verifierVerifyCredential("same device", "specific attributes", issuerType, credential);
//        test.mobile().wallet().restartApp();
//        test.mobile().wallet().createAPin();

        test.mobile().wallet().downloadSampleDocument();
        theEUDIWalletFetchesTheCredentialIDDetailsFromTheQTSP();
        theEUDIWalletDisplaysTheCredentialIDDetailsToTheUser();
        theUserAgreesToProceedWithTheSigningOperation();
        theUserOptsNotToProceed();
        theEUDIWalletRedirectsTheUserToTheMainPage();
        theEUDIWalletAsksTheUserToConsentToTheReleaseOfTheRequestedAttestation();
        theUserSuccessfullyAuthenticatesInTheWallet();
        theEUDIWalletSharesTheRequestedAttestationWithTheQTSP();
        aSuccessScreenAppearsWithTheSignedDocument();
        theEUDIWalletObtainsTheSignedDocument();
        theEUDIWalletAllowsTheUserToShareTheDocumentOrCloseTheProcess();
    }

    @When("the user selects transaction entry from the list")
    public void theUserSelectsTransactionEntryFromTheList() {
        test.mobile().wallet().historyTabIsDisplayed();
        test.mobile().wallet().clickHistoryTab();
        test.mobile().wallet().clickFirstTransaction();
    }

    @Then("transaction details screen opens")
    public void transactionDetailsScreenOpens() {
        test.mobile().wallet().transactionInformationIsDisplayed();
    }

    @And("delete button is visible in the top right corner")
    public void deleteButtonIsVisibleInTheTopRightCorner() {
        test.mobile().wallet().deleteButtonIsDisplayed();
    }

    @When("user clicks the delete button")
    public void userClicksTheDeleteButton() {
        test.mobile().wallet().clickDeleteButton();
    }

    @Then("confirmation dialog is displayed")
    public void confirmationDialogIsDisplayed() {
        test.mobile().wallet().confirmationDialogIsDisplayed();
    }

    @And("no transaction is removed yet on wallet")
    public void noTransactionIsRemovedYetOnWallet() {
        //nothing for automation
    }

    @Then("dialog include a warning message indicating the consequences of deleting the transaction")
    public void dialogIncludeAWarningMessageIndicatingTheConsequencesOfDeletingTheTransaction() {
        test.mobile().wallet().warningMessageIsDisplayed();
    }

    @And("dialog provides a Confirm deletion button and a Cancel button")
    public void dialogProvidesAConfirmDeletionButtonAndACancelButton() {
        test.mobile().wallet().deleteButtonIsDisplayedOnConfirmation();
        test.mobile().wallet().cancelButtonIsDisplayedOnConfirmation();
    }

    @When("user selects Cancel")
    public void userSelectsCancel() {
        test.mobile().wallet().clickCancel();
    }

    @Then("dialog closes")
    public void dialogCloses() {
        //nothing for automation
    }

    @And("user remains on the details screen of the same transaction")
    public void userRemainsOnTheDetailsScreenOfTheSameTransaction() {
        test.mobile().wallet().transactionInformationIsDisplayed();
    }

    @And("transaction log is unchanged")
    public void transactionLogIsUnchanged() {
        //nothing for automation
    }

    @When("user navigates back to the History screen")
    public void userNavigatesBackToTheHistoryScreen() {
        test.mobile().wallet().clickBackButton();
    }

    @Then("transaction is still visible in the list")
    public void transactionIsStillVisibleInTheList() {
        test.mobile().wallet().transactionIsStillVisible();
        test.mobile().wallet().clickFirstTransaction();
    }

    @And("user is returned to the History screen")
    public void userIsReturnedToTheHistoryScreen() {
       //nothing for automation
    }

    @When("user selects Confirm deletion")
    public void userSelectsConfirmDeletion() {
        test.mobile().wallet().clickDeleteButton();
        test.mobile().wallet().clickDeleteButtonOnConfirmation();
    }

    @And("transaction is no longer shown in the list")
    public void transactionIsNoLongerShownInTheList() {
        test.mobile().wallet().transactionIsNoLongerShown();
    }

    @When("user searches for it or applies matching filters")
    public void userSearchesForItOrAppliesMatchingFilters() {
        test.mobile().wallet().searchForIt();
    }

    @Then("deleted transaction is not returned in any of the search or filter")
    public void deletedTransactionIsNotReturnedInAnyOfTheSearchOrFilter() {
        test.mobile().wallet().transactionIsNoLongerShown();
    }

    @When("transaction log contains exactly one transaction")
    public void transactionLogContainsExactlyOneTransaction() throws InterruptedException {
        //nothing for automation

    }

    @And("user deletes that transaction and confirms")
    public void userDeletesThatTransactionAndConfirms() {
//        test.mobile().wallet().clickDeleteButton();
//        test.mobile().wallet().clickDeleteButtonOnConfirmation();
        //nothing for automation
    }

    @Then("history screen shows the empty state message")
    public void historyScreenShowsTheEmptyStateMessage() {
        test.mobile().wallet().emptyStateMessage();
    }

    @And("the user reached transaction through an active search or filter")
    public void theUserReachedTransactionThroughAnActiveSearchOrFilter() {
        test.mobile().wallet().clickXOnSearch();
        test.mobile().wallet().searchForActive();
    }

    @When("the user deletes transaction and confirms")
    public void theUserDeletesTransactionAndConfirms() {
        test.mobile().wallet().clickThirdIssuance();
        test.mobile().wallet().clickDeleteButton();
        test.mobile().wallet().clickDeleteButtonOnConfirmation();
    }

    @Then("the user returns to same filtered or search view")
    public void theUserReturnsToSameFilteredOrSearchView() {
        test.mobile().wallet().clickXOnSearch();
        test.mobile().wallet().searchForActive();
    }

    @And("the deleted transaction is missing from results")
    public void theDeletedTransactionIsMissingFromResults() {
        test.mobile().wallet().transactionIsNoLongerShownForIssuance();
    }

    @And("the other results remain displayed in screen")
    public void theOtherResultsRemainDisplayedInScreen() {
        test.mobile().wallet().transactionIsVisible();
        test.mobile().wallet().clickXOnSearch();
    }

    @When("user deletes them one by one via the delete button and confirmation dialog")
    public void userDeletesThemOneByOneViaTheDeleteButtonAndConfirmationDialog() {
       test.mobile().wallet().deleteOneByOne();
    }

    @Then("same warning dialog appear for every category")
    public void sameWarningDialogAppearForEveryCategory() {
        //nothing for automation
    }

    @Then("each transaction disappears from list search and filters")
    public void eachTransactionDisappearsFromListSearchAndFilters() {
        test.mobile().wallet().searchForIt();
        test.mobile().wallet().emptyStateMessage();
    }
}
