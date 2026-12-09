@ANDROID @automated @US_RWVCD @Q4_2024
Feature: EUDIW Web Verifier
  As a User,
  I want the EUDIW web verifier to guide me through in the generation of presentation requests
  so that I can generate presentation requests as per my needs.

  #https://github.com/eu-digital-identity-wallet/eudi-doc-testing-application/issues/206

  @US_RWVCD_TC_01
  Scenario Outline: User generates presentation requests for single and multiple attestations
    Given the user issues a <credential1> attestation using <issuer>
    Given the user issues a <credential2> attestation using <issuer>
    And the user opens the EUDIW web verifier
    When the user opens the presentation request section
    Then the user sees the presentation request guide
    When the user selects a single attestation option for same device
    Then the user's request to the verifier appears in the wallet
    When the user selects the multiple attestations option for same device
    Then the verifier shows the available attestations for same device
    When the user requests to choose specific attributes for the attestations they want
    And the user chooses the format of the attestations
    Then the verifier stores the selected options
    And the user selects the next button on multiple attestations for same device
    And the verifier generates deep link for same device
    Then the user's request to the verifier appears in the wallet for multiple

    Examples:
      | credential1    | issuer | credential2    |
      | PID (MSO Mdoc) | Kotlin | mDL (MSO Mdoc) |
      | PID (MSO Mdoc) | Python | mDL (MSO Mdoc) |
