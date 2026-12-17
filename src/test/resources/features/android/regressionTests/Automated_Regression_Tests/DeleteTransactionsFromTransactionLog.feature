@ANDROID @automated @US_DTFTL @Q3_2026
Feature: Delete a transaction from transaction log
  As an EUDI Wallet User
  I want to delete a transaction from my EUDI Wallet transaction log
  So that I can manage my transaction history

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/331

  Background:
    Given the user is registered to a valid EUDI Wallet on their mobile device
    And the user is authenticated in the EUDI Wallet

  @US_DTFTL_TC_01 @US_DTFTL_TC_02 @US_DTFTL_TC_03 @US_DTFTL_TC_04 @US_DTFTL_TC_05 @US_DTFTL_TC_06 @US_DTFTL_TC_07 @US_DTFTL_TC_08 @US_DTFTL_TC_09 @US_DTFTL_TC_10
  Scenario Outline: Delete button is displayed
    Given the user is on History screen using <credential> and <issuer>
    When the user selects transaction entry from the list
    Then transaction details screen opens
    And delete button is visible in the top right corner
    When user clicks the delete button
    Then confirmation dialog is displayed
    And no transaction is removed yet on wallet
    Then dialog include a warning message indicating the consequences of deleting the transaction
    And dialog provides a Confirm deletion button and a Cancel button
    When user selects Cancel
    Then dialog closes
    And user remains on the details screen of the same transaction
    And transaction log is unchanged
    When user navigates back to the History screen
    Then transaction is still visible in the list
    When user selects Confirm deletion
    Then dialog closes
    And user is returned to the History screen
    And transaction is no longer shown in the list
    When user searches for it or applies matching filters
    Then deleted transaction is not returned in any of the search or filter
    And the user reached transaction through an active search or filter
    When the user deletes transaction and confirms
    Then the user returns to same filtered or search view
    And the deleted transaction is missing from results
    And the other results remain displayed in screen
    When user deletes them one by one via the delete button and confirmation dialog
    And same warning dialog appear for every category
    And history screen shows the empty state message
    Then each transaction disappears from list search and filters

    Examples:
      | credential   | issuer |
      | PID (SD-JWT) | Kotlin |