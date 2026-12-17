@IOS @automated @US_DTFTL @Q3_2026 @GENERAL_TESTS
Feature: Delete a transaction from transaction log
  As an EUDI Wallet User
  I want to delete a transaction from my EUDI Wallet transaction log
  So that I can manage my transaction history

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/331

  Background:
    Given the user is registered to a valid EUDI Wallet on their mobile device
    And the user is authenticated in the EUDI Wallet

  @US_DTFTL_TC_01
  Scenario: User deletes a transaction from the transaction log
    Given the user navigates to the History screen
    When the user selects a transaction entry from the transaction list
    Then the transaction details screen is displayed
    And a delete button is displayed in the top right corner
    When the user selects the delete button
    Then a confirmation dialog appears
    And no transaction has been removed yet
    And the dialog includes a warning message about the consequences of deleting the transaction
    And the dialog shows a Confirm deletion button and a Cancel button
    When the user selects the Cancel option
    Then the dialog is closed
    And the user stays on the details screen of the same transaction
    And the transaction log remains unchanged
    When the user returns to the History screen
    Then the transaction is still listed on the History screen
    When the user selects a transaction entry from the transaction list
    And the user selects the delete button
    Then a confirmation dialog appears
    When the user selects the Confirm deletion button
    Then the dialog is closed
    And the user is navigated back to the History screen
    And the transaction is no longer listed on the History screen
    When the user searches for the transaction or applies matching filters
    Then the deleted transaction is not returned in the search or filter results
    Given the transaction log contains only one transaction
    When the user deletes that transaction and confirms the deletion
    Then the History screen displays the empty state message
    Given the user has reached a transaction through an active search or filter
    When the user deletes that transaction and confirms the deletion
    Then the user is returned to the same filtered or search view
    And the deleted transaction is missing from the search results
    And the other results are still displayed
    Given the user has one transaction available for each category
    When the user deletes them one by one using the delete button and confirmation dialog
    Then the same warning dialog appears for every category
    And each transaction disappears from the list, search and filters
