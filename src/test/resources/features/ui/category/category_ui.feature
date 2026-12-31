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

   Scenario: TC_UI_CAT_003 - Create a new main category through the UI
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I create a main category named "M1UiMain" via the UI
    Then the category "M1UiMain" should appear in the categories table

  Scenario: TC_UI_CAT_004 - Create a sub-category under an existing main category via the UI
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I create a sub-category named "M1UiSub" under parent "M1UiMain" via the UI
    Then the category "M1UiSub" should appear in the categories table

  Scenario: TC_UI_CAT_005 - Update an existing category name via the UI
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I edit category "M1UiMain" to rename it to "M1UiEdit"
    Then the category "M1UiEdit" should appear in the categories table

  Scenario: TC_UI_CAT_006 - Delete an existing category via the UI
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I delete the category "M1UiSub" via the UI
    And I delete the category "M1UiEdit" via the UI
    Then the category "M1UiEdit" should not appear in the categories table

  Scenario: TC_UI_CAT_007 - Reject creating a category with a blank name via the UI
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I attempt to create a category with name "" via the UI
    Then a category validation error should be visible

  Scenario: TC_UI_CAT_008 - Reject creating a category with a name shorter than 3 characters via the UI
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I attempt to create a category with name "AB" via the UI
    Then a category validation error should be visible

  Scenario: TC_UI_CAT_009 - Reject creating a category with a name longer than 10 characters via the UI
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I attempt to create a category with name "TooLongName1" via the UI
    Then a category validation error should be visible

   Scenario: TC_UI_CAT_010 - Search for a non-existent category shows no matching rows
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I search for category "NoSuchCat9"
    Then no category rows should match "NoSuchCat9"

   Scenario: TC_UI_CAT_011 - Reject creating a duplicate category name via the UI
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I create a main category named "M1UiDup" via the UI
    And I attempt to create a category with name "M1UiDup" via the UI
    Then a category validation error should be visible

   Scenario: TC_UI_CAT_012 - Create a category with the minimum valid length of 3 characters
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I create a main category named "Abc" via the UI
    Then the category "Abc" should appear in the categories table

   Scenario: TC_UI_CAT_013 - Create a category with the maximum valid length of 10 characters
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I create a main category named "MaxTenChar" via the UI
    Then the category "MaxTenChar" should appear in the categories table

   Scenario: TC_UI_CAT_014 - Reject duplicate category name under the same parent ignoring case
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I create a main category named "M1Indoor" via the UI
    And I create a sub-category named "M1Ferns" under parent "M1Indoor" via the UI
    And I navigate to the Admin Categories Add page
    And I attempt to create a sub-category named "m1ferns" under parent "M1Indoor" via the UI
    Then the error message "Category name already exists" should be visible

   Scenario: TC_UI_CAT_015 - Edit Category page shows "Category not found" for a non-existent ID
    Given I am logged in as an Admin on the web app
    When I navigate to the Edit Category page for ID "99999"
    Then the error message "Category not found" should be visible




