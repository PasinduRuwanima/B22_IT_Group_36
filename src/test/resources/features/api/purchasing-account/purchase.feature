# Area: PUR - SRS 4.2, 4.3, 4.6, 4.7, 4.9, 7.5; test cases TC_API_PUR_004 to 010 (224230H).
# Cases that also hit a reported defect carry its @bug tag and fail while the planted bugs are on.
@api @purchasing_account @224230H @functional
Feature: Client purchase API test cases
  Background:
    Given a purchasing fixture exists
    And the client is authenticated with the API

  @TC_API_PUR_004 @bug @BUG_017
  Scenario: Client purchases one unit of a plant
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the client purchases 1 of the fixture plant "Stock5"
    Then the response status code should be 201
    And the response should be successful with message "Purchase completed successfully."
    And the purchase response should show 1 of the fixture plant "Stock5" at unit price 15.00 and total price 15.00
    And the purchase response date should be in UTC
    And the admin sales should show 1 of the fixture plant "Stock5" sold to the client
    And the buy info of the fixture plant "Stock5" should show available stock 4

  @TC_API_PUR_005 @bug @BUG_017
  Scenario: Client purchases exactly the available stock
    Given the purchasing fixture plant "Stock3" has price 10.00 and stock 3
    When the client purchases 3 of the fixture plant "Stock3"
    Then the response status code should be 201
    And the response should be successful with message "Purchase completed successfully."
    And the purchase response should show 3 of the fixture plant "Stock3" at unit price 10.00 and total price 30.00
    And the buy info of the fixture plant "Stock3" should show available stock 0
    And the buy info of the fixture plant "Stock3" should be marked out of stock

  @TC_API_PUR_006
  Scenario: A quantity one above the available stock is rejected
    Given the purchasing fixture plant "Stock2" has price 8.00 and stock 2
    When the client purchases 3 of the fixture plant "Stock2"
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "quantity" should be "Only 2 items available in stock"
    And no purchase of the fixture plant "Stock2" should be recorded
    And the buy info of the fixture plant "Stock2" should show available stock 2

  @TC_API_PUR_007
  Scenario: Purchasing an out-of-stock plant is rejected
    Given the purchasing fixture plant "Stock0" has price 5.25 and stock 0
    When the client purchases 1 of the fixture plant "Stock0"
    Then the response status code should be 409
    And the response should fail with message "This plant is out of stock"
    And no purchase of the fixture plant "Stock0" should be recorded
    And the buy info of the fixture plant "Stock0" should show available stock 0

  @TC_API_PUR_008
  Scenario: A purchase quantity of 0 is rejected
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the client purchases 0 of the fixture plant "Stock5"
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "quantity" should be "Quantity must be greater than 0"
    And no purchase of the fixture plant "Stock5" should be recorded
    And the buy info of the fixture plant "Stock5" should show available stock 5

  @TC_API_PUR_009
  Scenario: A decimal purchase quantity is rejected
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the client purchases a decimal quantity 1.5 of the fixture plant "Stock5"
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "quantity" should be "Quantity must be a whole number"
    And no purchase of the fixture plant "Stock5" should be recorded
    And the buy info of the fixture plant "Stock5" should show available stock 5

  @TC_API_PUR_010
  Scenario: A purchase without a token is rejected
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When a guest without a token purchases 1 of the fixture plant "Stock5"
    Then the response status code should be 401
    And the response should fail with message "Authentication required"
    And no purchase of the fixture plant "Stock5" should be recorded
