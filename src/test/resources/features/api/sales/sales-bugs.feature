# Area: SAL - SRS 4.6-4.8, 6.5; Bug Report - Sales Management - 224126U.
@api @sales @224126U
Feature: Sales Management API bug regression
  Background:
    Given the admin is authenticated with the API

  @bug @review @BUG_SAL_001 @TC_API_SAL_007
  Scenario: Selling a non-existent plant returns 404
    When the admin sells plant ID 999999 through the sales API
    Then the response status code should be 404
    And the response should fail with message "Plant not found"

  @bug @review @BUG_SAL_002 @TC_API_SAL_022
  Scenario Outline: Quantity <quantity> above the 32-bit maximum returns a field error
    Given an isolated sales plant fixture exists
    When the admin sells the sales fixture plant with raw quantity:
      """
      <quantity>
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "quantity"

    Examples:
      | quantity    |
      | 2147483648  |
      | 99999999999 |

  @bug @review @BUG_SAL_003 @TC_API_SAL_023
  Scenario: Quantity sent as text "1.0" is accepted as a whole number
    Given an isolated sales plant fixture exists
    When the admin sells the sales fixture plant with raw quantity:
      """
      "1.0"
      """
    Then the response status code should be 201
    And the created sale quantity should be 1

  @control @BUG_SAL_003 @TC_API_SAL_023
  Scenario: Quantity sent as text with surrounding spaces is accepted
    Given an isolated sales plant fixture exists
    When the admin sells the sales fixture plant with raw quantity:
      """
      " 1 "
      """
    Then the response status code should be 201
    And the created sale quantity should be 1

  @bug @review @BUG_SAL_004 @TC_API_SAL_024
  Scenario: Whitespace-only search does not return unrelated sales
    Given an isolated sales plant fixture exists
    And a sales fixture sale exists
    When the admin searches sales for two spaces
    Then the response status code should be 200
    And every listed sale should contain two spaces in its plant name or customer

  @bug @review @BUG_SAL_004 @TC_API_SAL_024
  Scenario: Leading space in search text is not trimmed
    Given an isolated sales plant fixture exists
    And a sales fixture sale exists
    When the admin searches sales for the fixture plant name with a leading space
    Then the response status code should be 200
    And the sales list should contain 0 sales

  @control @BUG_SAL_004 @TC_API_SAL_024
  Scenario: Search by plant name finds the sale
    Given an isolated sales plant fixture exists
    And a sales fixture sale exists
    When the admin searches sales for the fixture plant name
    Then the response status code should be 200
    And the sales list should contain 1 sale

  @bug @review @BUG_SAL_005 @TC_API_SAL_025
  Scenario Outline: Empty <parameter> parameter is rejected
    When the admin lists sales with raw query "<parameter>="
    Then the response status code should be 400

    Examples:
      | parameter    |
      | sortBy       |
      | sortDir      |
      | page         |
      | size         |
      | customerType |
      | soldFrom     |
      | soldTo       |

  @control @BUG_SAL_005 @TC_API_SAL_025
  Scenario Outline: Invalid non-empty value is rejected: <query>
    When the admin lists sales with raw query "<query>"
    Then the response status code should be 400
    And the sales response body should mention "<message>"

    Examples:
      | query      | message                                  |
      | page=0     | Page must be 1 or greater                |
      | sortDir=up | Invalid sortDir value. Allowed: asc, desc |
