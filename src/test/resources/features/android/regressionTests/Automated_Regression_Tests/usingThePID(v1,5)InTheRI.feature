@ANDROID @automated @US_UTPITRI @Q1_2025 @GENERAL_TESTS
Feature: Support the latest version of PID in EUDI Wallet

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/181

  Background:
    Given the Wallet supports the latest version of the PID

  @US_UTPITRI_TC_01
  Scenario Outline: PID issuance, details and presentation flows
    Given the user starts the process to add a document by choosing from the list using <credential> and <issuer>
    When the user selects the PID from the list
    Then the PID is issued in the EUDI Wallet
    And the user starts the process to add a document by scanning a QR code by <issuer>
    And the user scans the QR code presented by the issuer
    And the PID is issued in the EUDI Wallet from scanning by <issuer>
    When the user navigates to the Documents screen
    Then the user views the PID details
    And the PID details are aligned to the defined data model as described in Update PID
    When the user starts the process to present a document online
    And the user selects the PID to be presented
    Then the PID is presented successfully in the remote scenario
#    And the user starts the process to present a document in proximity
#    And the user selects the PID to be presented
#    And the PID is presented successfully in the proximity scenario

    Examples:
      | credential     | issuer |
      | PID (MSO Mdoc) | Kotlin |
      | PID (MSO Mdoc) | Python |
