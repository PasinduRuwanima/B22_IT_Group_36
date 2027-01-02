# Area: PUR - SRS 7.5, 8; test cases TC_UI_PUR_001 to 004 (224230H).
@ui @purchasing_account @224230H @functional
Feature: Buy Plant page display UI test cases
  Background:
    Given a purchasing fixture exists
    And the purchasing client is logged in to the Client App

  @TC_UI_PUR_001
  Scenario: Buy Plant page shows the plant data and a default quantity of 1
    Given the purchasing fixture plant "Price" has price 12.50 and stock 20
    When the purchasing client opens the Buy Plant page of the fixture plant "Price"
    Then the Buy Plant page should show the fixture plant "Price" with unit price "12.50" and available stock "20"
    And the Buy Plant quantity should be "1"
    And the Buy Plant total price should read "12.50"

  @TC_UI_PUR_002
  Scenario: Total Price updates when the quantity changes
    Given the purchasing fixture plant "Price" has price 12.50 and stock 20
    When the purchasing client opens the Buy Plant page of the fixture plant "Price"
    And the purchasing client enters quantity "3" on the Buy Plant page
    Then the Buy Plant total price should read "37.50"
    When the purchasing client enters quantity "4" on the Buy Plant page
    Then the Buy Plant total price should read "50.00"
    And the browser should still be on the Buy Plant page of the fixture plant "Price"

  @TC_UI_PUR_003
  Scenario: An out-of-stock plant opened by direct URL cannot be bought
    Given the purchasing fixture plant "Stock0" has price 5.25 and stock 0
    When the purchasing client opens the Buy Plant page of the fixture plant "Stock0"
    Then the Buy Plant page should show the message "This plant is out of stock"
    And the Confirm Purchase button should be disabled

  @TC_UI_PUR_004
  Scenario: An unknown plant shows Plant not found
    When the purchasing client visits the Buy Plant page of the unknown plant 999999
    Then the Buy Plant page should show "Plant not found" with a Back to Catalog button
