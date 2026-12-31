@category @ui
Feature: Admin Category Management UI

  Scenario: TC_UI_CAT_001 - View categories list page after admin login
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    Then the categories page heading should be visible
    And the categories table should display at least 1 row