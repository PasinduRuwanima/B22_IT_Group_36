# Area: PUR - SRS 4.3, 4.6, 7.5, 7.6; bug reports BUG-017 to BUG-019 (224230H).
@api @purchasing_account @224230H
Feature: Client purchasing API bug regression
  Background:
    Given a purchasing fixture exists
    And the client is authenticated with the API

  # BUG-017: a Client purchase must reduce the plant stock (SRS 7.5).
  @bug @BUG_017 @TC_API_BUG_017_01
  Scenario: A purchase reduces the available stock shown by buy info
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the client purchases 2 of the fixture plant "Stock5"
    Then the response status code should be 201
    And the buy info of the fixture plant "Stock5" should show available stock 3

  @bug @BUG_017 @TC_API_BUG_017_02
  Scenario: A purchase reduces the quantity the Admin sees
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the client purchases 2 of the fixture plant "Stock5"
    Then the response status code should be 201
    And the admin plant record of the fixture plant "Stock5" should show quantity 3

  @bug @BUG_017 @TC_API_BUG_017_03
  Scenario: Buying the whole stock makes the plant out of stock
    Given the purchasing fixture plant "Stock3" has price 10.00 and stock 3
    When the client purchases 3 of the fixture plant "Stock3"
    Then the response status code should be 201
    And the buy info of the fixture plant "Stock3" should be marked out of stock

  @bug @BUG_017 @TC_API_BUG_017_04
  Scenario: A second purchase above the remaining stock is rejected
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the client purchases 3 of the fixture plant "Stock5"
    Then the response status code should be 201
    When the client purchases 3 of the fixture plant "Stock5"
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "quantity" should be "Only 2 items available in stock"

  # BUG-018: a Client may see only their own purchases (SRS 4.3, 7.6).
  @bug @BUG_018 @TC_API_BUG_018_01
  Scenario: A Client with no purchases gets an empty list
    Given the purchasing fixture plant "Own" has price 15.00 and stock 5
    And a second purchasing client with no purchases is authenticated
    When the client purchases 1 of the fixture plant "Own"
    And the second client lists their purchases
    Then the response status code should be 200
    And the purchase list should contain 0 purchases

  @bug @BUG_018 @TC_API_BUG_018_02
  Scenario: Another Client's purchase is not visible in the list
    Given the purchasing fixture plant "Own" has price 15.00 and stock 5
    And a second purchasing client with no purchases is authenticated
    When the client purchases 1 of the fixture plant "Own"
    And the second client lists their purchases
    Then the response status code should be 200
    And the purchase list should not contain the fixture plant "Own"

  @control @BUG_018 @TC_API_BUG_018_03
  Scenario: The buying Client still sees their own purchase
    Given the purchasing fixture plant "Own" has price 15.00 and stock 5
    When the client purchases 1 of the fixture plant "Own"
    And the client lists their purchases
    Then the response status code should be 200
    And the purchase list should contain the fixture plant "Own"

  # BUG-019: an invalid plant ID must give 400 or 404, never a server error (SRS 4.6).
  # Tagged @review: the 500 also occurs with TRAINING_BUGS=none, so it is not one of the planted
  # bugs and stays out of the confirmed regression run (@bug and not @review).
  @bug @review @BUG_019 @TC_API_BUG_019_01
  Scenario: Buy info rejects a blank plant ID
    When the client requests the buy info for the plant ID segment "%20"
    Then the response should not be a server error
    And the response status code should be either 400 or 404

  @bug @review @BUG_019 @TC_API_BUG_019_02
  Scenario: Buy info rejects a tab character as plant ID
    When the client requests the buy info for the plant ID segment "%09"
    Then the response should not be a server error
    And the response status code should be either 400 or 404

  @control @BUG_019 @TC_API_BUG_019_03
  Scenario: Buy info rejects a non-numeric plant ID with 400
    When the client requests the buy info for the plant ID segment "abc"
    Then the response status code should be 400
    And the response should fail with message "Invalid value for parameter 'id'"
