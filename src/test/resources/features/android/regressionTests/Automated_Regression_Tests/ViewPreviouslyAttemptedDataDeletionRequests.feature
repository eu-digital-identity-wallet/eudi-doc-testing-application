@ANDROID @automated @US_VPADDR @Q3_2026 @GENERAL_TESTS
Feature: View previously attempted data deletion requests
  As a EUDI Wallet User
  I want to view my previously attempted data deletion requests,
  So that I can review my previous data deletion request activity

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/222

  @US_VPADDR_TC_01
  Scenario Outline: User views previously attempted data deletion requests
    Given the authenticated user has presentation transactions recorded in the Wallet History using <issuer> and <credential>
    When the user selects a presentation transaction from the Wallet History
    Then the Wallet shows the Presentation Information for the selected transaction
    And the selected presentation transaction has no data deletion request attempts recorded
    And the Wallet does not show the View previously attempted requests link
    When the selected presentation transaction has recorded data deletion request attempts
    Then the Wallet shows the View previously attempted requests link
    When the user taps the View previously attempted requests link
    Then the Data Deletion Request History screen is displayed
    And the Wallet shows the corresponding title
    And the Wallet shows explanatory text above the list of previous attempts
    And the Wallet shows the previous attempts associated with the selected presentation transaction
    And each attempt shows the date of the attempt
    And each attempt shows the communication method used
    When the user presses the Back navigation button
    Then the Wallet navigates back to the Presentation Information screen
    Examples:
      | issuer | credential   |
      | Python | PID (SD-JWT) |
      | Kotlin | PID (SD-JWT) |
