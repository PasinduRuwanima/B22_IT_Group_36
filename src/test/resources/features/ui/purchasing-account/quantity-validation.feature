# Area: PUR - SRS 4.7, 7.5; test cases TC_UI_PUR_005 to 008 (224230H).
# TC_UI_PUR_007 hits BUG-021 and fails while the planted bugs are on.
@ui @purchasing_account @224230H @functional
Feature: Buy Plant quantity validation UI test cases
  Background:
    Given a purchasing fixture exists
    And the purchasing client is logged in to the Client App

  @TC_UI_PUR_005
  Scenario: A blank quantity is rejected
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the purchasing client opens the Buy Plant page of the fixture plant "Stock5"
    And the purchasing client submits quantity "" on the Buy Plant page
    Then the Buy Plant quantity error should read "Quantity is required"
    And no purchase of the fixture plant "Stock5" should be recorded
    And the admin plant record of the fixture plant "Stock5" should show quantity 5

  @TC_UI_PUR_006
  Scenario: A decimal quantity is rejected
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the purchasing client opens the Buy Plant page of the fixture plant "Stock5"
    And the purchasing client submits quantity "1.5" on the Buy Plant page
    Then the Buy Plant quantity error should read "Quantity must be a whole number"
    And no purchase of the fixture plant "Stock5" should be recorded
    And the admin plant record of the fixture plant "Stock5" should show quantity 5

  @TC_UI_PUR_007 @bug @BUG_021
  Scenario: A quantity of 0 is rejected
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the purchasing client opens the Buy Plant page of the fixture plant "Stock5"
    And the purchasing client submits quantity "0" on the Buy Plant page
    Then the Buy Plant quantity error should read "Quantity must be greater than 0"
    And the Buy Plant total price should read "–"
    And no purchase of the fixture plant "Stock5" should be recorded
    And the admin plant record of the fixture plant "Stock5" should show quantity 5

  @TC_UI_PUR_008
  Scenario: A quantity above the available stock is rejected
    Given the purchasing fixture plant "Stock2" has price 8.00 and stock 2
    When the purchasing client opens the Buy Plant page of the fixture plant "Stock2"
    And the purchasing client submits quantity "3" on the Buy Plant page
    Then the Buy Plant quantity error should read "Only 2 items available in stock"
    And no purchase of the fixture plant "Stock2" should be recorded
    And the admin plant record of the fixture plant "Stock2" should show quantity 2
