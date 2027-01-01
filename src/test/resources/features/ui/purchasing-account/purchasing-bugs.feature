# Area: PUR - SRS 2.5, 4.9, 7.5, 7.6; bug reports BUG-020 to BUG-022 (224230H).
@ui @purchasing_account @224230H
Feature: Client purchasing UI bug regression
  Background:
    Given a purchasing fixture exists
    And the purchasing client is logged in to the Client App

  # BUG-020: My Purchases shows Sri Lanka time (SRS 2.5, 4.9).
  @bug @BUG_020 @TC_UI_BUG_020_01
  Scenario: My Purchases shows the purchase date in Sri Lanka time
    Given the purchasing fixture plant "Dated" has price 15.00 and stock 5
    And the client is authenticated with the API
    And the client purchases 2 of the fixture plant "Dated"
    When the purchasing client opens the My Purchases page
    Then the purchase date of the fixture plant "Dated" should be shown in Sri Lanka time

  # BUG-021: quantity below 1 shows the SRS message (SRS 7.5).
  @bug @BUG_021 @TC_UI_BUG_021_01
  Scenario Outline: Quantity below 1 is rejected with the SRS message
    Given the purchasing fixture plant "Qty" has price 15.00 and stock 5
    When the purchasing client opens the Buy Plant page of the fixture plant "Qty"
    And the purchasing client submits quantity "<quantity>" on the Buy Plant page
    Then the Buy Plant quantity error should read "Quantity must be greater than 0"

    Examples:
      | quantity |
      | 0        |
      | -1       |

  @control @BUG_021 @TC_UI_BUG_021_02
  Scenario: A decimal quantity is rejected with the SRS message
    Given the purchasing fixture plant "Qty" has price 15.00 and stock 5
    When the purchasing client opens the Buy Plant page of the fixture plant "Qty"
    And the purchasing client submits quantity "1.5" on the Buy Plant page
    Then the Buy Plant quantity error should read "Quantity must be a whole number"

  # BUG-022 (tentative ID): Total Price = unit price x quantity (SRS 7.5).
  @bug @BUG_022 @TC_UI_BUG_022_01
  Scenario Outline: Total Price is unit price times quantity for ten or more
    Given the purchasing fixture plant "Total" has price 12.50 and stock 200
    When the purchasing client opens the Buy Plant page of the fixture plant "Total"
    And the purchasing client enters quantity "<quantity>" on the Buy Plant page
    Then the Buy Plant total price should read "<total>"

    Examples:
      | quantity | total    |
      | 10       | 125.00   |
      | 100      | 1,250.00 |

  @control @BUG_022 @TC_UI_BUG_022_02
  Scenario: Total Price is correct below ten
    Given the purchasing fixture plant "Total" has price 12.50 and stock 200
    When the purchasing client opens the Buy Plant page of the fixture plant "Total"
    And the purchasing client enters quantity "9" on the Buy Plant page
    Then the Buy Plant total price should read "112.50"
