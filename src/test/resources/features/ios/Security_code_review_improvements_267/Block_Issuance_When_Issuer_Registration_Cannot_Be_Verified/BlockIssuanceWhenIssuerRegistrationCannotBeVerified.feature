@IOS @US_BIWIRCBV @Q4_2026
Feature: Block issuance when issuer registration cannot be verified
   As a EUDI Wallet User
   I want the wallet to block credential issuance when the issuer's registration certificate cannot be established
   So that I do not receive credentials from an issuer that cannot be verified

  #

  @US_BIWIRCBV_TC_01
  Scenario: Block issuance without RC under relaxed policy
    Given relaxed policy configured for an attestation
    And Check Registration Certificates is enabled
    And the wallet application has been restarted
    When the user opens a valid credential offer from the issuer
    Then credential issuance is blocked
    And an alert titled Issuance blocked is displayed
    And no new credential is added to the wallet
    And the Close button is enabled

  @US_BIWIRCBV_TC_02
  Scenario: Block issuance without RC under strict policy
    Given strict policy configured for an attestation
    And Check Registration Certificates is enabled
    And the wallet application has been restarted
    When the user opens a valid credential offer from the issuer
    Then credential issuance is blocked
    And an alert titled Issuance blocked is displayed
    And no new credential is added to the wallet
    And the Close button is enabled

  @US_BIWIRCBV_TC_03
  Scenario: Close Issuance blocked alert
    Given credential issuance has been blocked
    And the Issuance blocked alert is displayed
    When the user selects Close
    Then the alert is closed
    And no credential is added to the wallet








