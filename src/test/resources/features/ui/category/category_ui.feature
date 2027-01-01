@category @ui
Feature: Admin Category Management UI

  Scenario: TC_UI_CAT_001 - Redirect guest visitor to Admin login page
    Given I am not logged in to the web app
    When I navigate directly to "/admin/categories"
    Then I should be redirected to "/admin/login"
    And the categories table should not be displayed

  Scenario: TC_UI_CAT_002 - Default 10 categories per page sorted by ID ascending
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    Then the categories table should display 10 rows on page 1
    And the category IDs should be sorted in ascending order
    When I go to page 2 of the categories table
    Then the categories table should display at least 1 row

  Scenario: TC_UI_CAT_003 - Search categories by partial name ignoring case
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I search for category "m1IND"
    Then every visible category row should contain "m1ind" ignoring case

  Scenario: TC_UI_CAT_004 - Show "No category found" when search matches nothing
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I search for category "ZZZ999"
    Then the message "No category found" should be visible
    And no category rows should match "ZZZ999"

    Scenario: TC_UI_CAT_005 - Filter categories by parent category
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I filter categories by parent "M1Indoor"
    Then every visible category row should have parent "M1Indoor"


  Scenario: TC_UI_CAT_006 - Sort by Parent places main categories first asc and last desc
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I sort categories by Parent ascending
    Then main categories with no parent should appear first
    When I sort categories by Parent descending
    Then main categories with no parent should appear last

   Scenario: TC_UI_CAT_007 - Delete an unused category after confirming prompt
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories Add page
    And I create a main category named "M1Del01" via the UI
    And I navigate to the Admin Categories page
    And I delete the category "M1Del01" via the UI
    Then the message "Category deleted successfully" should be visible
    And the category "M1Del01" should not appear in the categories table


  Scenario: TC_UI_CAT_008 - Block deleting a category that has sub-categories
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories page
    And I delete the category "M1Indoor" via the UI
    Then the error message "Category cannot be deleted" should be visible


  Scenario: TC_UI_CAT_009 - Add a main category with empty Parent Category
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories Add page
    And I create a main category named "M1Cat01X" via the UI
    Then the category "M1Cat01X" should appear in the categories table
    When I delete the category "M1Cat01X" via the UI

  Scenario: TC_UI_CAT_010 - Add a sub-category under a main category
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories Add page
    And I create a sub-category named "M1Sub01X" under parent "M1Indoor" via the UI
    Then the category "M1Sub01X" should appear in the categories table
    When I delete the category "M1Sub01X" via the UI


  Scenario: TC_UI_CAT_011 - Reject empty Category Name when adding a category
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories Add page
    And I attempt to create a category with name "" via the UI
    Then the error message "Category name is required" should be visible

  Scenario: TC_UI_CAT_012 - Reject Category Name of 2 characters
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories Add page
    And I attempt to create a category with name "M1" via the UI
    Then the error message "Category name must be between 3 and 10 characters" should be visible

  Scenario: TC_UI_CAT_013 - Reject Category Name of 11 characters
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories Add page
    And I attempt to create a category with name "M1Category1" via the UI
    Then the error message "Category name must be between 3 and 10 characters" should be visible

  Scenario: TC_UI_CAT_014 - Reject duplicate category name under the same parent ignoring case
    Given I am logged in as an Admin on the web app
    When I navigate to the Admin Categories Add page
    And I attempt to create a sub-category named "m1ferns" under parent "M1Indoor" via the UI
    Then the error message "Category name already exists" should be visible

  Scenario: TC_UI_CAT_015 - Edit Category page shows "Category not found" for unknown ID
    Given I am logged in as an Admin on the web app
    When I navigate to the Edit Category page for ID "99999"
    Then the error message "Category not found" should be visible
