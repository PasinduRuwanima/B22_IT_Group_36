# Area: CATALOG_REGISTRATION - SRS v2.2 UI test cases
@ui @catalog_registration @224166P
Feature: Ruwanima 224166P catalog and registration UI tests

  @TC_UI_CR_001
  Scenario: TC_UI_CR_001 empty Full Name is rejected
    Given the guest opens the registration page
    When the guest submits an empty Full Name
    Then the guest should see validation errors

  @TC_UI_CR_002
  Scenario: TC_UI_CR_002 one-character Full Name is rejected
    Given the guest opens the registration page
    When the guest submits a one-character Full Name
    Then the guest should see validation errors

  @TC_UI_CR_003
  Scenario: TC_UI_CR_003 invalid email is rejected
    Given the guest opens the registration page
    When the guest submits an invalid email
    Then the guest should see validation errors

  @TC_UI_CR_004
  Scenario: TC_UI_CR_004 invalid username special characters are rejected
    Given the guest opens the registration page
    When the guest submits a username containing special characters
    Then the guest should see validation errors

  @TC_UI_CR_005
  Scenario: TC_UI_CR_005 short password is rejected
    Given the guest opens the registration page
    When the guest submits a seven-character password
    Then the guest should see validation errors

  @TC_UI_CR_006
  Scenario: TC_UI_CR_006 whitespace-only passwords are empty
    Given the guest opens the registration page
    When the guest submits whitespace-only passwords
    Then the guest should see validation errors

  @TC_UI_CR_007
  Scenario: TC_UI_CR_007 registration keeps requested page
    Given the guest opens the login page with return target "/client/plants?search=Ruwanima"
    When the guest registers and continues to login
    Then the guest should be returned to the Plant Catalog

  @TC_UI_CC_008
  Scenario: TC_UI_CC_008 guest catalog layout
    Given the guest opens the public Plant Catalog
    Then the catalog cards and summary should be visible

  @TC_UI_CC_009
  Scenario: TC_UI_CC_009 catalog has 12 plants per page
    Given the guest opens the catalog with a 13-plant test fixture
    Then at most 12 catalog cards should be visible

  @TC_UI_CC_010
  Scenario: TC_UI_CC_010 catalog empty state
    Given the guest opens the public Plant Catalog
    When the guest searches for a value that has no plants
    Then the catalog empty-state should be shown

  @TC_UI_CC_011
  Scenario: TC_UI_CC_011 main category filter
    Given the guest opens the catalog with category filtering fixtures
    When the guest filters by the seeded main category
    Then only related indoor plants should be shown

  @TC_UI_CC_012
  Scenario: TC_UI_CC_012 plant price formatting
    Given the guest opens the catalog with price formatting fixtures
    Then plant prices should use two decimal places

  @TC_UI_CC_013
  Scenario: TC_UI_CC_013 zero-stock card
    Given the guest opens the zero-stock test fixture
    Then M2 Stock0 should be red Out of Stock and Buy disabled

  @TC_UI_PD_014
  Scenario: TC_UI_PD_014 plant details navigation
    Given the guest opens the catalog with a plant details fixture
    When the guest clicks a plant name
    Then the Plant Details page should open

  @TC_UI_PD_015
  Scenario: TC_UI_PD_015 unknown plant details
    Given the guest opens Plant Details for unknown ID
    Then the Plant Details page should show Plant not found

  @TC_UI_CC_016 @bug @BUG_001
  Scenario: TC_UI_CC_016 catalog stock matches public API
    Given the guest opens the zero-stock test fixture
    Then M2 Stock0 should be red Out of Stock and Buy disabled

  @TC_UI_CC_017 @bug @BUG_002
  Scenario: TC_UI_CC_017 invalid page value falls back
    Given the guest opens the catalog with an invalid page value after seeding 13 plants
    Then the catalog address and page should fall back to page 1

  @TC_UI_CR_018 @bug @BUG_003
  Scenario: TC_UI_CR_018 unsafe returnTo is ignored
    Given the guest opens registration with unsafe return target
    When the guest completes a valid registration and login
    Then the guest should be returned to the Plant Catalog
