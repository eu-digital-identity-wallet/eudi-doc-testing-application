@ANDROID @automated @US_UTEA @Q1_2025 @GENERAL_TESTS
Feature: Support EHIC Attestation in EUDI Wallet

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/183

  Background:
    Given the EHIC attestation adheres to the existing functionalities of the EUDI Wallet

  @US_UTEA_TC_01
  Scenario: EHIC attestation issuance, details and presentation flows
    Given the user starts the process to add a document by choosing from the list
    When the user selects the EHIC attestation from the list
    Then the EHIC attestation is issued in the EUDI Wallet
    And the user starts the process to add a document by scanning a QR code for the EHIC
    And the user scans the QR code presented by the issuer
    And the EHIC attestation is issued in the EUDI Wallet
    When the user navigates to the Documents screen
    Then the user views the EHIC attestation details
    And the EHIC attestation details are aligned to the defined data model as described in European Health Insurance Card (EHIC) attestation
    When the user starts the process to present a document online
    And the user selects the EHIC attestation to be presented
    Then the EHIC attestation is presented successfully in the remote scenario
