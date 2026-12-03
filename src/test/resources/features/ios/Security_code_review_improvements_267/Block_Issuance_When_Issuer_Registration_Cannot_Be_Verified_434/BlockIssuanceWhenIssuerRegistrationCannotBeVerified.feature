@IOS @US_BIWIRCBV @Q4_2026
Feature: Block issuance when issuer registration cannot be verified
   As a EUDI Wallet User
   I want the wallet to block credential issuance when the issuer's registration certificate cannot be established
   So that I do not receive credentials from an issuer that cannot be verified

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/434

  @US_BIWIRCBV_TC_01 @manual:Passed
  Scenario: Block issuance without RC under relaxed policy with toggle on
    Given relaxed trust policy is configured
    And Check Registration Certificates toggle is on
    And the wallet application has been restarted
    When the user attemps to issue an attestation from the related issuer
    Then credential issuance is blocked
    And an alert titled Issuance blocked is displayed
    And no new credential is added to the wallet
    And the Close button is enabled

  @US_BIWIRCBV_TC_02 @manual:Passed
  Scenario: Close Issuance blocked alert
    Given credential issuance has been blocked
    And the Issuance blocked alert is displayed
    When the user selects Close
    Then the alert is closed
    And no credential is added to the wallet

  @US_BIWIRCBV_TC_03 @manual:Passed
  Scenario: Issuance is enabled with toggle off without RC under relaxed policy
    Given relaxed trust policy is configured
    And Check Registration Certificates toggle is off
    And the wallet application has been restarted
    When the user attemps to issue an attestation from the related issuer
    Then credential issuance proceeds succesfully