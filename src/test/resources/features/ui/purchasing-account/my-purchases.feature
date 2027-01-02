# Area: PUR - SRS 4.3, 6.5.1, 7.6; test cases TC_UI_PUR_012 to 015 (224230H).
# TC_UI_PUR_012 and 013 hit BUG-018 and fail while the planted bugs are on.
@ui @purchasing_account @224230H @functional
Feature: My Purchases UI test cases
  Background:
    Given a purchasing fixture exists

  @TC_UI_PUR_012 @bug @BUG_018
  Scenario: A Client without purchases sees the empty message
    Given a second purchasing client with no purchases is authenticated
    And the second purchasing client is logged in to the Client App
    When the purchasing client opens the My Purchases page
    Then My Purchases should show "You have not made any purchases yet." with a Browse plants button

  @TC_UI_PUR_013 @bug @BUG_018
  Scenario: My Purchases shows only own purchases, newest first and read only
    Given the purchasing client is logged in to the Client App
    And the purchasing fixture plant "Price" has price 12.50 and stock 20
    And the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    And the client purchases 1 of the fixture plant "Price"
    And the client purchases 1 of the fixture plant "Stock5"
    And the second client purchases 1 of the fixture plant "Stock5"
    When the purchasing client opens the My Purchases page
    Then My Purchases should have the columns Plant, Quantity, Unit Price, Total Price and Purchase Date
    And My Purchases should offer no edit or cancel action
    And My Purchases should not show the second client's purchases
    And My Purchases should start with the client's purchases from this scenario, newest first

  @TC_UI_PUR_014
  Scenario: Purchase history keeps the original unit price
    Given the purchasing client is logged in to the Client App
    And the admin is logged in to the Admin App
    And the purchasing fixture plant "Price" has price 12.50 and stock 20
    And the client purchases 1 of the fixture plant "Price"
    When the admin changes the price of the fixture plant "Price" to "15.00" in the Admin App
    And the purchasing client opens the My Purchases page
    Then My Purchases should list the fixture plant "Price" with quantity "1", unit price "12.50" and total "12.50"
    When the purchasing client opens the Buy Plant page of the fixture plant "Price"
    Then the Buy Plant unit price should read "15.00"

  @TC_UI_PUR_015
  Scenario: A purchase deleted by an Admin disappears from My Purchases
    Given the purchasing client is logged in to the Client App
    And the admin is logged in to the Admin App
    And the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    And the client purchases 1 of the fixture plant "Stock5"
    When the purchasing client opens the My Purchases page
    Then My Purchases should list the fixture plant "Stock5" with quantity "1", unit price "15.00" and total "15.00"
    When the admin deletes the sale of the fixture plant "Stock5" in the Admin App
    And the purchasing client opens the My Purchases page
    Then My Purchases should not list the fixture plant "Stock5"
