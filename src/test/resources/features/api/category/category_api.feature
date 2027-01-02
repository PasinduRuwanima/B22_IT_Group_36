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
    When I send a POST request to "/api/admin/categories" with name "M1ApiMainX" and null parentId
    Then the API status code should be 201
    And the API success flag should be true
    And the API message should be "Category created successfully"
    And the created category should have name "M1ApiMainX" and a positive ID

  Scenario: TC_API_CAT_006 - Create a sub-category under an existing main category
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "M1ApiSub" under main category "M1ApiMain"
    Then the API status code should be 201
    And the API success flag should be true
    And the API message should be "Category created successfully"
    And the created category should have name "M1ApiSub" and parent "M1ApiMain"

  Scenario: TC_API_CAT_007 - Reject creating a category with an empty name
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "" and null parentId
    Then the API status code should be 400
    And the API success flag should be false
    And the API message should be "Validation failed"
    And the API field error for "name" should be "Category name is required"

  Scenario: TC_API_CAT_008 - Reject creating a category with an 11-character name
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "M1ApiName01" and null parentId
    Then the API status code should be 400
    And the API success flag should be false
    And the API message should be "Validation failed"
    And the API field error for "name" should be "Category name must be between 3 and 10 characters"

  Scenario: TC_API_CAT_009 - Reject duplicate category name under the same parent ignoring case
    Given I have an active Admin API token
    When I send a POST request to "/api/admin/categories" with name "m1apimain" and null parentId
    Then the API status code should be 409
    And the API success flag should be false
    And the API message should be "Validation failed"
    And the API field error for "name" should be "Category name already exists"


  Scenario: TC_API_CAT_010 - Get a single category by valid ID
    Given I have an active Admin API token
    When I send a GET request for the existing main category "M1ApiMain"
    Then the API status code should be 200
    And the API success flag should be true
    And the returned category ID should match the existing main category ID


  Scenario: TC_API_CAT_011 - Return 404 for a non-existent category ID
    Given I have an active Admin API token
    When I send a GET request to "/api/admin/categories/99999"
    Then the API status code should be 404
    And the API success flag should be false
    And the API message should be "Category not found"

  Scenario: TC_API_CAT_012 - Update an existing category name
    Given I have an active Admin API token
    And I create a temporary category named "M1ApiOld"
    When I send a PUT request to update the created category name to "M1ApiNewX"
    Then the API status code should be 200
    And the API success flag should be true
    And the API message should be "Category updated successfully"
    And the updated category name should be "M1ApiNewX"

  Scenario: TC_API_CAT_013 - Reject updating a category using a Client token
    Given I have an active Admin API token
    When I send a PUT request to "/api/admin/categories/1" with name "M1ApiHack" using a Client token
    Then the API status code should be 403
    And the API success flag should be false
    And the API message should be "You do not have permission to access this resource"

  Scenario: TC_API_CAT_014 - Delete an unused category
    Given I have an active Admin API token
    And I create a temporary category named "M1ApiDel"
    When I send a DELETE request for the created category
    Then the API status code should be 200
    And the API success flag should be true
    And the API message should be "Category deleted successfully"

  Scenario: TC_API_CAT_015 - Reject deleting a category that has a sub-category
    Given I have an active Admin API token
    When I send a DELETE request for the existing main category "M1ApiMain"
    Then the API status code should be 409
    And the API success flag should be false
