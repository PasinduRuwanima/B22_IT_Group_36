# Area: PLT - SRS 2.4, 4.3, 4.6-4.8, 6.4; reports pp.21-29.
@api @plant @224192P
Feature: Admin Plant Management API bug regression
  Background:
    Given the admin is authenticated with the API
    And an isolated plant fixture exists

  @bug @BUG_021 @TC_API_BUG_021_01
  Scenario: Create rejects price 0
    When the admin sends a create request with raw price:
      """
      0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_06
  Scenario: Update rejects price 0
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_API_BUG_021_02
  Scenario: Create rejects price 0.00
    When the admin sends a create request with raw price:
      """
      0.00
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_07
  Scenario: Update rejects price 0.00
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      0.00
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_API_BUG_021_03
  Scenario: Create rejects price -0
    When the admin sends a create request with raw price:
      """
      -0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_08
  Scenario: Update rejects price -0
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      -0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_API_BUG_021_04
  Scenario: Create rejects price "0"
    When the admin sends a create request with raw price:
      """
      "0"
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_09
  Scenario: Update rejects price "0"
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      "0"
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_API_BUG_021_05
  Scenario: Create rejects price "-0.0"
    When the admin sends a create request with raw price:
      """
      "-0.0"
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @bug @BUG_021 @TC_API_BUG_021_10
  Scenario: Update rejects price "-0.0"
    Given a valid fixture plant exists
    When the admin sends an update request with raw price:
      """
      "-0.0"
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And the fixture plant should still have price 12.50

  @bug @BUG_023 @TC_API_BUG_023_01
  Scenario: All 11 fixture plants appear with page size 5
    Given 11 ordered fixture plants exist
    When the admin lists all fixture pages of size 5
    Then every fixture page should contain exactly the expected ordered plants

  @bug @BUG_023 @TC_API_BUG_023_02
  Scenario: All 35 fixture plants appear with page size 3
    Given 35 ordered fixture plants exist
    When the admin lists all fixture pages of size 3
    Then every fixture page should contain exactly the expected ordered plants

  @bug @BUG_023 @TC_API_BUG_023_03
  Scenario: All 35 fixture plants appear with page size 4
    Given 35 ordered fixture plants exist
    When the admin lists all fixture pages of size 4
    Then every fixture page should contain exactly the expected ordered plants

  @bug @BUG_023 @TC_API_BUG_023_04
  Scenario: All 35 fixture plants appear with page size 5
    Given 35 ordered fixture plants exist
    When the admin lists all fixture pages of size 5
    Then every fixture page should contain exactly the expected ordered plants

  @bug @BUG_023 @TC_API_BUG_023_05
  Scenario: All 35 fixture plants appear with page size 10
    Given 35 ordered fixture plants exist
    When the admin lists all fixture pages of size 10
    Then every fixture page should contain exactly the expected ordered plants

  @bug @review @P224192_P24 @TC_API_P24_01
  Scenario: Overflow 2147483648 receives a quantity field error
    When the admin sends a create request with raw quantity:
      """
      2147483648
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "quantity"
    And no new fixture plant should exist

  @bug @review @P224192_P24 @TC_API_P24_02
  Scenario: Overflow 99999999999 receives a quantity field error
    When the admin sends a create request with raw quantity:
      """
      99999999999
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "quantity"
    And no new fixture plant should exist

  @bug @review @P224192_P25 @TC_API_P25_01
  Scenario: Wrong name JSON type 12345 receives a name error
    When the admin sends a create request with raw name:
      """
      12345
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "name"
    And no new fixture plant should exist

  @bug @review @P224192_P25 @TC_API_P25_02
  Scenario: Wrong name JSON type ["abc"] receives a name error
    When the admin sends a create request with raw name:
      """
      ["abc"]
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response should contain an error for "name"
    And no new fixture plant should exist

  @bug @review @P224192_P26 @TC_API_P26_01
  Scenario: Explicitly empty sortBy is rejected
    When the admin lists plants with empty sortBy
    Then the response status code should be 400
    And the list parameter error should start with "Invalid sortBy value. Allowed:"

  @bug @review @P224192_P26 @TC_API_P26_02
  Scenario: Explicitly empty sortDir is rejected
    When the admin lists plants with empty sortDir
    Then the response status code should be 400
    And the list parameter error should start with "Invalid sortDir value. Allowed: asc, desc"

  @bug @review @P224192_P26 @TC_API_P26_03
  Scenario: Explicitly empty page is rejected
    When the admin lists plants with empty page
    Then the response status code should be 400
    And the list parameter error should start with "Page must be 1 or greater"

  @bug @review @P224192_P26 @TC_API_P26_04
  Scenario: Explicitly empty size is rejected
    When the admin lists plants with empty size
    Then the response status code should be 400
    And the list parameter error should start with "Size must be between 1 and 100"

  @bug @review @P224192_P27 @TC_API_P27_01
  Scenario: Missing plant with invalid body returns not found
    Given plant ID 999999 is absent
    When the admin updates absent plant ID 999999 with invalid body
    Then the response status code should be 404
    And the response should fail with message "Plant not found"

  @control @P224192_P27 @TC_API_P27_02
  Scenario: Missing plant with valid body returns not found
    Given plant ID 999999 is absent
    When the admin updates absent plant ID 999999 with valid body
    Then the response status code should be 404
    And the response should fail with message "Plant not found"

  @bug @review @P224192_P28 @TC_API_P28_01
  Scenario: Whitespace-padded price is rejected if strict numeric parsing is required
    When the admin sends a create request with raw price:
      """
      " 5 "
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be a number"
    And no new fixture plant should exist

  @bug @review @P224192_P29 @TC_API_P29_01
  Scenario: Search preserves only whitespace if literal matching is required
    Given a fixture search target exists
    When the admin searches plants using only whitespace
    Then the response status code should be 200
    And the response should contain no plant records

  @bug @review @P224192_P29 @TC_API_P29_02
  Scenario: Search preserves leading whitespace if literal matching is required
    Given a fixture search target exists
    When the admin searches plants using leading whitespace
    Then the response status code should be 200
    And the response should contain no plant records
