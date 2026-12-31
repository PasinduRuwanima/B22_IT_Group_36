@category @api
Feature: Admin Category Management API

  Scenario: TC_API_CAT_001 - Get first page with default 10 categories sorted by ID ascending
    Given I have an active Admin API token
    When I send a GET request to "/api/admin/categories"
    Then the API status code should be 200
    And the API success flag should be true
    And the API message should be "Categories retrieved successfully"
    And the category list should have 10 items sorted by ID ascending

  Scenario: TC_API_CAT_002 - Search categories by partial name ignoring case
    Given I have an active Admin API token
    When I send a GET request to "/api/admin/categories?search=m1API"
    Then the API status code should be 200
    And every returned category name should contain "m1api" ignoring case

   Scenario: TC_API_CAT_003 - Reject page size above maximum of 100
    Given I have an active Admin API token
    When I send a GET request to "/api/admin/categories?size=101"
    Then the API status code should be 400
    And the API success flag should be false
    And the API message should be "Size must be between 1 and 100"

  Scenario: TC_API_CAT_004 - Reject request without authentication token
    When I send a GET request to "/api/admin/categories" without a token
    Then the API status code should be 401
    And the API success flag should be false
    And the API message should be "Authentication required"

  Scenario: TC_API_CAT_005 - Create a main category when parentId is null
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "M1NewCat" and null parentId
    Then the API status code should be 201
    And the API success flag should be true
    And the API message should be "Category created successfully"
    And the created category should have name "M1NewCat" and a positive ID

  Scenario: TC_API_CAT_006 - Create a sub-category under an existing main category
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "M1ApiSub" under main category "M1ApiMain"
    Then the API status code should be 201
    And the API success flag should be true
    And the API message should be "Category created successfully"
    And the created category should have name "M1ApiSub" and parent "M1ApiMain"

 Scenario: TC_API_CAT_007 - Reject creating a duplicate category name
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "M1ApiMain" and null parentId
    Then the API status code should be 409
    And the API success flag should be false

 Scenario: TC_API_CAT_008 - Return 404 for a non-existent category ID
    Given I have an active Admin API token
    When I send a GET request to "/api/admin/categories/999999"
    Then the API status code should be 404
    And the API success flag should be false

  Scenario: TC_API_CAT_009 - Update an existing category name
    Given I have an active Admin API token
    And I create a temporary category named "M1TempOld"
    When I send a PUT request to update the created category name to "M1TempNew"
    Then the API status code should be 200
    And the API success flag should be true
    And the updated category name should be "M1TempNew"

  Scenario: TC_API_CAT_010 - Delete an existing category
    Given I have an active Admin API token
    And I create a temporary category named "M1TempDel"
    When I send a DELETE request for the created category
    Then the API status code should be 200
    And the API success flag should be true

  Scenario: TC_API_CAT_011 - Return 404 when deleting a non-existent category
    Given I have an active Admin API token
    When I send a DELETE request to "/api/admin/categories/999999"
    Then the API status code should be 404
    And the API success flag should be false

  Scenario: TC_API_CAT_012 - Return 404 when updating a non-existent category
    Given I have an active Admin API token
    When I send a PUT request to "/api/admin/categories/999999" with name "NoSuchCat"
    Then the API status code should be 404
    And the API success flag should be false

  Scenario: TC_API_CAT_013 - Reject creating a category with a blank name
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "" and null parentId
    Then the API status code should be 400
    And the API success flag should be false

  Scenario: TC_API_CAT_014 - Reject creating a category with a non-existent parentId
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "M1BadParent" and parentId 999999
    Then the API status code should be 400
    And the API success flag should be false

  Scenario: TC_API_CAT_015 - Reject updating a category with a blank name
    Given I have an active Admin API token
    And I create a temporary category named "M1TmpBlnk"
    When I send a PUT request to update the created category name to ""
    Then the API status code should be 400
    And the API success flag should be false

  Scenario: TC_API_CAT_016 - Reject creating a category with a name longer than 10 characters
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "TooLongName1" and null parentId
    Then the API status code should be 400
    And the API success flag should be false

  Scenario: TC_API_CAT_017 - Reject creating a category with a name shorter than 3 characters
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "AB" and null parentId
    Then the API status code should be 400
    And the API success flag should be false

  Scenario: TC_API_CAT_018 - Reject creating a category without authentication token
    When I send a POST request to "/api/admin/categories" with name "M1NoAuth" without a token
    Then the API status code should be 401
    And the API success flag should be false