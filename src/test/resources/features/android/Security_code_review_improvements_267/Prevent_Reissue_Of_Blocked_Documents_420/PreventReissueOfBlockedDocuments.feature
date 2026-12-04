@ANDROID @US_PROBD @Q4_2026
Feature: Prevent reissue of blocked documents
  As a EUDI Wallet User
  I want revoked documents to be unavailable for manual or background reissuance so that the wallet cannot obtain a new copy of a document that the issuer has blocked.

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/420

  @US_PROBD_TC_01 @manual:Passed
  Scenario: Reissue action is hidden on the issuer card for a revoked document
    Given a document with status Revoked exists in the wallet
    When the user views the issuer card for the revoked document
    Then the reissue action is hidden

  @US_PROBD_TC_02 @manual:Passed
  Scenario: Reissue action is disabled in the documents options menu for a revoked document
    Given a document with status Revoked exists in the wallet
    When the user opens the documents options menu for the revoked document
    Then the reissue option is disabled
    And the reissue option cannot be selected

  @US_PROBD_TC_03 @manual:Passed
  Scenario: Revoked documents are excluded from background reissuance
    Given the wallet contains a revoked and a non-revoked document
    When a background reissuance process is triggered
    Then the revoked document is excluded from background reissuance
    And the non-revoked document is included in background reissuance

  @US_PROBD_TC_04 @manual:Passed
  Scenario: Reissue action is not possible after a document becomes revoked while its details are open
    Given the document is not revoked
    And the user is viewing the details of the document
    When the document becomes revoked
    Then the reissue action is disabled on the issuer card
    And the reissue action is disabled in the document options menu


