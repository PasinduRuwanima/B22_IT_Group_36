# Area: PUR - SRS 3.3, 3.4, 7.5, 7.6, 8; test cases TC_UI_PUR_009 to 011 (224230H).
# TC_UI_PUR_009 hits BUG-017 (stock badge) and fails while the planted bugs are on.
@ui @purchasing_account @224230H @functional
Feature: Purchase flow UI test cases
  Background:
    Given a purchasing fixture exists

  @TC_UI_PUR_009 @bug @BUG_017
  Scenario: A successful purchase redirects to My Purchases
    Given the purchasing client is logged in to the Client App
    And the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the purchasing client opens the Buy Plant page of the fixture plant "Stock5"
    And the purchasing client enters quantity "2" on the Buy Plant page
    Then the Buy Plant total price should read "30.00"
    When the purchasing client confirms the purchase
    Then the purchasing client should be on My Purchases with the message "Purchase completed successfully."
    And My Purchases should list the fixture plant "Stock5" with quantity "2", unit price "15.00" and total "30.00"
    When the purchasing client opens the Plant Details page of the fixture plant "Stock5"
    Then the Plant Details stock badge should read "Only 3 left"

  @TC_UI_PUR_010
  Scenario: Cancel returns to Plant Details without buying
    Given the purchasing client is logged in to the Client App
    And the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When the purchasing client opens the Buy Plant page of the fixture plant "Stock5"
    And the purchasing client enters quantity "2" on the Buy Plant page
    And the purchasing client cancels the purchase
    Then the Plant Details page of the fixture plant "Stock5" should be displayed
    And no purchase of the fixture plant "Stock5" should be recorded
    And the admin plant record of the fixture plant "Stock5" should show quantity 5

  @TC_UI_PUR_011
  Scenario: A Guest opening the Buy Plant page is redirected to login
    Given the purchasing fixture plant "Stock5" has price 15.00 and stock 5
    When a guest visits the Buy Plant page of the fixture plant "Stock5"
    Then the guest should be redirected to the Client login page
    And the Buy Plant card should not be displayed
