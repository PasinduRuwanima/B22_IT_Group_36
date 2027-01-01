# Area: PLT - SRS 2.4, 6.4; reports pp.21-23.
@ui @plant @224192P
Feature: Admin Plant Management UI bug regression
  Background:
    Given the admin is logged in to the Admin App
    And an isolated plant fixture exists

  @bug @BUG_021 @TC_UI_BUG_021_01
  Scenario: Add form rejects price 0
    Given the admin opens the Add Plant form
    When the admin saves the Add Plant form with price "0"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Add Plant form
    And no new fixture plant should exist

  @bug @BUG_021 @TC_UI_BUG_021_04
  Scenario: Edit form rejects price 0
    Given a valid fixture plant exists
    And the admin opens the Edit Plant form
    When the admin saves the Edit Plant form with price "0"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Edit Plant form
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_UI_BUG_021_02
  Scenario: Add form rejects price 0.00
    Given the admin opens the Add Plant form
    When the admin saves the Add Plant form with price "0.00"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Add Plant form
    And no new fixture plant should exist

  @bug @BUG_021 @TC_UI_BUG_021_05
  Scenario: Edit form rejects price 0.00
    Given a valid fixture plant exists
    And the admin opens the Edit Plant form
    When the admin saves the Edit Plant form with price "0.00"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Edit Plant form
    And the fixture plant should still have price 12.50

  @bug @BUG_021 @TC_UI_BUG_021_03
  Scenario: Add form rejects price -0
    Given the admin opens the Add Plant form
    When the admin saves the Add Plant form with price "-0"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Add Plant form
    And no new fixture plant should exist

  @bug @BUG_021 @TC_UI_BUG_021_06
  Scenario: Edit form rejects price -0
    Given a valid fixture plant exists
    And the admin opens the Edit Plant form
    When the admin saves the Edit Plant form with price "-0"
    Then the price error should read "Price must be greater than 0"
    And the admin should remain on the Edit Plant form
    And the fixture plant should still have price 12.50

  @bug @BUG_022 @TC_UI_BUG_022_01
  Scenario: Low badge appears only for quantities below 5
    Given plants with quantities 0, 4, 5 and 6 exist
    When the admin opens the list filtered to fixture plants
    Then only quantities below 5 should show the Low badge

  @bug @BUG_023 @TC_UI_BUG_023_01
  Scenario: Page 2 contains the eleventh and twelfth plants
    Given 12 ordered fixture plants exist
    When the admin opens the list filtered to fixture plants
    Then fixture positions 1 through 10 should be visible in order
    And the fixture list summary should read "Showing 1–10 of 12 plants"
    When the admin goes to the next fixture page
    Then fixture positions 11 through 12 should be visible in order
    And the fixture list summary should read "Showing 11–12 of 12 plants"
