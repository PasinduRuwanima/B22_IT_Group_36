@category @ui
Feature: Admin Category Management UI

  Scenario: TC_UI_CAT_001 - View categories list page after admin login
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    Then the categories page heading should be visible
    And the categories table should display at least 1 row

  Scenario: TC_UI_CAT_002 - Search categories by partial name ignoring case
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I search for category "m1api"
    Then every visible category row should contain "m1api" ignoring case