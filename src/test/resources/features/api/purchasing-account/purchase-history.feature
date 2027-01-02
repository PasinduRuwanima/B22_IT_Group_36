# Area: PUR - SRS 4.3, 4.8, 6.5.1, 7.6; test cases TC_API_PUR_011 to 013 (224230H).
# TC_API_PUR_011 hits BUG-018 and fails while the planted bugs are on.
@api @purchasing_account @224230H @functional
Feature: My Purchases API test cases
  Background:
    Given a purchasing fixture exists
    And the client is authenticated with the API

  @TC_API_PUR_011 @bug @BUG_018
  Scenario: My Purchases returns only the Client's own purchases, newest first
    Given the purchasing fixture plant "Price" has price 12.50 and stock 20
    And the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    And the client purchases 1 of the fixture plant "Price"
    And the client purchases 1 of the fixture plant "Stock5"
    And the second client purchases 1 of the fixture plant "Stock5"
    When the client lists their purchases
    Then the response status code should be 200
    And the response should be successful with message "Purchases retrieved successfully"
    And the purchase list should be sorted by purchase date, newest first
    And the purchase list should contain the client's purchases from this scenario
    And the purchase list should not contain the second client's purchases
    When the second client lists their purchases
    Then the response status code should be 200
    And the purchase list should contain only the second client's purchases

  @TC_API_PUR_012
  Scenario: My Purchases rejects an invalid sortBy value
    When the client lists their purchases sorted by "foo"
    Then the response status code should be 400
    And the response should fail with message "Invalid sortBy value. Allowed: purchaseDate, plantName, quantity, totalPrice"

  @TC_API_PUR_013
  Scenario: A purchase keeps the unit price from the time of sale
    Given the purchasing fixture plant "Price" has price 12.50 and stock 20
    And the client purchases 1 of the fixture plant "Price"
    And the admin changes the price of the fixture plant "Price" to 15.00
    When the client lists their purchases
    Then the response status code should be 200
    And the listed purchase of the fixture plant "Price" should have unit price 12.50 and total price 12.50
    When the client requests the buy info of the fixture plant "Price"
    Then the response status code should be 200
    And the buy info response should show unit price 15.00
