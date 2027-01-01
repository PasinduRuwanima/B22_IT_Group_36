# Area: PLT - SRS 1, 2.4, 2.5, 6.4, 7.3, 8; Admin_Plant_Management_Test_Cases_224192P_New.md
@ui @plant @224192P @functional
Feature: Admin Plant Management UI functional test cases
  Background:
    Given the admin is logged in to the Admin App
    And an isolated plant fixture exists

  @TC_UI_PLT_001
  Scenario: Create a plant with valid name, sub-category, positive price and non-negative quantity
    Given the admin opens the Add Plant form
    When the admin submits the Add Plant form for a new plant "Snake Plant" with price "12.5" and quantity "10"
    Then the admin should be redirected to the Admin Plants list
    And the admin plants page should show success message "Plant created successfully"
    And the created plant should appear on the Admin Plants list with fixture sub-category, main category, price "12.50", quantity "10" and no Low badge

  @TC_UI_PLT_002
  Scenario: Category dropdown on Add Plant page displays only sub-categories grouped by main categories
    Given a second main category and sub-category exist in the fixture
    When the admin opens the Add Plant form
    Then the Category dropdown first option should be "Select a category"
    And the Category dropdown should group each fixture sub-category under its main category
    And main categories should not be selectable options in the Category dropdown

  @TC_UI_PLT_003
  Scenario: Create a plant when Plant Name has exactly 3 characters
    Given the admin opens the Add Plant form
    When the admin submits the Add Plant form with a unique 3-character name, price "8.00" and quantity "10"
    Then the admin should be redirected to the Admin Plants list
    And the admin plants page should show success message "Plant created successfully"
    And the created plant should appear on the Admin Plants list with fixture sub-category, price "8.00" and quantity "10"

  @TC_UI_PLT_004
  Scenario: Create a plant when Plant Name has exactly 25 characters
    Given the admin opens the Add Plant form
    When the admin submits the Add Plant form with a unique 25-character name, price "25.00" and quantity "10"
    Then the admin should be redirected to the Admin Plants list
    And the admin plants page should show success message "Plant created successfully"
    And the created plant should appear on the Admin Plants list with fixture sub-category, price "25.00" and quantity "10"

  @TC_UI_PLT_005
  Scenario: Cannot create a plant when all mandatory fields are left empty
    Given the admin opens the Add Plant form
    When the admin submits the Add Plant form with all fields empty
    Then the admin should remain on the Add Plant form
    And the "name" field error should read "Plant name is required"
    And the "category" field error should read "Category is required"
    And the "price" field error should read "Price is required"
    And the "quantity" field error should read "Quantity is required"

  @TC_UI_PLT_006
  Scenario: Cannot create a plant when Price is 10000.01
    Given the admin opens the Add Plant form
    When the admin submits the Add Plant form for a new plant "Rare Bonsai" with price "10000.01" and quantity "2"
    Then the admin should remain on the Add Plant form
    And the "price" field error should read "Price cannot exceed 10000.00"
    And no new fixture plant should exist

  @TC_UI_PLT_007
  Scenario: Cannot create a plant when Quantity is -1
    Given the admin opens the Add Plant form
    When the admin submits the Add Plant form for a new plant "Rubber Plant" with price "18.00" and quantity "-1"
    Then the admin should remain on the Add Plant form
    And the "quantity" field error should read "Quantity cannot be negative"
    And no new fixture plant should exist

  @TC_UI_PLT_008
  Scenario: Edit an existing plant's quantity to 4 and see the Low badge on Plant List
    Given a fixture plant named "Aloe Vera" exists with price 15.00 and quantity 10
    And the admin opens the Edit Plant form for "Aloe Vera"
    When the admin updates the Edit Plant form price to "18.75" and quantity to "4" and clicks Save
    Then the admin should be redirected to the Admin Plants list
    And the admin plants page should show success message "Plant updated successfully"
    And fixture plant "Aloe Vera" should appear on the Admin Plants list with price "18.75", quantity "4" and a yellow Low badge

  @TC_UI_PLT_009
  Scenario: Clicking Cancel on Edit Plant returns to /admin/plants without saving changes
    Given a fixture plant named "Aloe Vera" exists with price 15.00 and quantity 10
    And the admin opens the Edit Plant form for "Aloe Vera"
    Then the Edit Plant price field should be pre-filled with "15.00"
    When the admin changes the Edit Plant price to "99.99" and clicks Cancel
    Then the admin should be redirected to the Admin Plants list
    And fixture plant "Aloe Vera" should appear on the Admin Plants list with price "15.00" and quantity "10"

  @TC_UI_PLT_010
  Scenario: Opening Edit Plant with non-existent ID 99999 displays Plant not found
    Given plant ID 99999 is absent
    When the admin navigates to the Edit Plant page for missing plant ID 99999
    Then the Edit Plant page should display "Plant not found" instead of the form
    And a "Back to Plants" button should be visible

  @TC_UI_PLT_011
  Scenario: Search Admin Plant List by partial plant name in uppercase
    Given fixture search plants for "Aloe Vera" and "Peace Lily" exist
    When the admin searches the Admin Plants list by uppercase partial name of "Aloe Vera"
    Then fixture plant "Aloe Vera" should be visible on the Admin Plants list
    And fixture plant "Peace Lily" should not be visible on the Admin Plants list

  @TC_UI_PLT_012
  Scenario: Filtering by a main category displays plants from all of its sub-categories
    Given fixture plants exist across two sub-categories of the first main category and one sub-category of a second main category
    When the admin opens the Admin Plants list and filters by the first main category
    Then both plants under the first main category should be visible on the Admin Plants list
    And the plant under the second main category should not be visible on the Admin Plants list

  @TC_UI_PLT_013
  Scenario: Delete a plant with 0 sales records after confirming the prompt
    Given a fixture plant named "Spider Plant" exists with price 12.00 and quantity 5
    When the admin opens the Admin Plants list for "Spider Plant" and clicks Delete
    Then the delete confirmation dialog should prompt to delete fixture plant "Spider Plant"
    When the admin confirms deletion in the dialog
    Then the admin plants page should show success message "Plant deleted successfully"
    And fixture plant "Spider Plant" should not be visible on the Admin Plants list

  @TC_UI_PLT_014
  Scenario: Cannot delete a plant that has 1 sales record
    Given a fixture plant named "Peace Lily" exists with price 15.00 and quantity 5
    And fixture plant "Peace Lily" has 1 recorded sale
    When the admin opens the Admin Plants list for "Peace Lily" and clicks Delete
    Then the delete confirmation dialog should prompt to delete fixture plant "Peace Lily"
    When the admin confirms deletion in the dialog
    Then the admin plants page should show error message "Plant cannot be deleted because it has sales records."
    And fixture plant "Peace Lily" should be visible on the Admin Plants list

  @TC_UI_PLT_015
  Scenario: Guest sees updated price 22.50 and orange Only 3 left badge on Client Plant Catalog after Admin edit
    Given a fixture plant named "Jade Plant" exists with price 14.00 and quantity 8
    And the admin opens the Edit Plant form for "Jade Plant"
    When the admin updates the Edit Plant form price to "22.50" and quantity to "3" and clicks Save
    Then the admin should be redirected to the Admin Plants list
    And the admin plants page should show success message "Plant updated successfully"
    When a guest opens the Client Plant Catalog in a separate unauthenticated session and searches for "Jade Plant"
    Then the guest catalog card for "Jade Plant" should show fixture category path, price "22.50", orange stock badge "Only 3 left" and an enabled Buy button
