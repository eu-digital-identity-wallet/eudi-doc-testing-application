@ANDROID @US_BIDFBS @Q4_2026
Feature: Block ineligible documents from being shared
  As a EUDI Wallet User
  I want revoked, suspended, and unrecognised documents to be excluded from sharing and Digital Credentials API requests
  So that documents with an invalid or unknown status cannot be offered or disclosed

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/419

  @US_BIDFBS_TC_01 @manual:Passed
  Scenario: DC API does not offer a revoked document
    Given a document with status Revoked exists in the wallet
    When a Digital Credentials API request is made to list offerable documents
    Then the revoked document is NOT included in the response
    And the response contains only valid-active documents

  @US_BIDFBS_TC_02 @manual:Passed
  Scenario: Wallet-initiated presentation does not show a revoked document
    Given a document with status Revoked exists in the wallet
    When the user initiates a presentation request from within the wallet
    Then the revoked document is NOT displayed in the document selection list

  @US_BIDFBS_TC_03 @manual:Failed
  Scenario: Document becomes revoked after status check and is no longer offered to a website
    Given a valid-active document exists in the wallet
    And the wallet performs a document-status check
    And the status check returns status Revoked for the document
    And a website has initiated a presentation request
    When the wallet responds to the website's presentation request
    Then the document is NOT offered to the website

  @US_BIDFBS_TC_04 @manual:Ignored
  Scenario: DC API does not offer a suspended document
    Given a document with status Suspended exists in the wallet
    When a Digital Credentials API request is made to list offerable documents
    Then the suspended document is NOT included in the response
    And the response contains only valid-active documents

  @US_BIDFBS_TC_05 @manual:Ignored
  Scenario: Wallet-initiated presentation does not show a suspended document
    Given a document with status Suspended exists in the wallet
    When the user initiates a presentation request from within the wallet
    Then the suspended document is NOT displayed in the document selection list

  @US_BIDFBS_TC_06 @manual:Ignored
  Scenario: Document becomes suspended after status check and is no longer offered to a website
    Given a document with status Active exists in the wallet
    And a website has initiated a presentation request
    And the wallet performs a document-status check
    And the status check returns status Suspended for the document
    When the wallet responds to the website's presentation request
    Then the document is NOT offered to the website

  @US_BIDFBS_TC_07 @manual:Ignored
  Scenario: DC API does not offer an unrecognised document
    Given a document with status Unrecognised exists in the wallet
    When a Digital Credentials API request is made to list offerable documents
    Then the unrecognised document is NOT included in the response
    And the response contains only valid-active documents

  @US_BIDFBS_TC_08 @manual:Ignored
  Scenario: Wallet-initiated presentation does not show an unrecognised document
    Given a document with status Unrecognised exists in the wallet
    When the user initiates a presentation request from within the wallet
    Then the unrecognised document is NOT displayed in the document selection list

  @US_BIDFBS_TC_09 @manual:Ignored
  Scenario: Document becomes unrecognised after status check and is no longer offered to a website
    Given a document with status Active exists in the wallet
    And a website has initiated a presentation request
    And the wallet performs a document-status check
    And the status check returns status Unrecognised for the document
    When the wallet responds to the website's presentation request
    Then the document is NOT offered to the website

