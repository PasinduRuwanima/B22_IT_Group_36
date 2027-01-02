# Area: PUR - SRS 4.2, 4.5, 4.6, 7.5; test cases TC_API_PUR_001 to 003 (224230H).
@api @purchasing_account @224230H @functional
Feature: Buy Plant information API test cases
  Background:
    Given a purchasing fixture exists
    And the client is authenticated with the API

  @TC_API_PUR_001
  Scenario: Client retrieves buy information for an in-stock plant
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the client requests the buy info of the fixture plant "Stock5"
    Then the response status code should be 200
    And the response should be successful with message "Purchase details retrieved successfully"
    And the buy info response should show the fixture plant "Stock5" with unit price 15.00 and available stock 5
    And the buy info response should be marked in stock

  @TC_API_PUR_002
  Scenario: Buy information for an unknown plant returns Plant not found
    When the client requests the buy info for the plant ID segment "999999"
    Then the response status code should be 404
    And the response should fail with message "Plant not found"
    And the purchasing response should contain no data

  @TC_API_PUR_003
  Scenario: An Admin token cannot access the buy information endpoint
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the admin token is used to request the buy info of the fixture plant "Stock5"
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"
