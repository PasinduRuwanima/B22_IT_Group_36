# Area: PLT - SRS 4.2, 4.3, 4.5-4.8, 6.4; Admin_Plant_Management_Test_Cases_224192P_New.md
@api @plant @224192P @functional
Feature: Admin Plant Management API functional test cases
  Background:
    Given the admin is authenticated with the API
    And an isolated plant fixture exists

  @TC_API_PLT_001
  Scenario: Create trims leading and trailing spaces in plant name
    When the admin creates a fixture plant with padded name "Bamboo Palm", price 14.50 and quantity 6
    Then the response status code should be 201
    And the response should be successful with message "Plant created successfully"
    And the created plant response should have trimmed name for "Bamboo Palm", price 14.50, quantity 6 and lowStock false

  @TC_API_PLT_002
  Scenario: Create returns 409 Conflict when plant name already exists in uppercase
    Given a fixture plant named "Monstera" exists with price 20.00 and quantity 5
    When the admin creates a duplicate fixture plant using uppercase name of "Monstera" with price 25.00 and quantity 5
    Then the response status code should be 409
    And the response should fail with message "Validation failed"
    And the response error for "name" should be "Plant name already exists"

  @TC_API_PLT_003
  Scenario: Create returns 400 Bad Request when categoryId belongs to a main category
    When the admin creates a fixture plant assigned to its main category with price 9.50 and quantity 4
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "categoryId" should be "Category must be a sub-category"

  @TC_API_PLT_004
  Scenario: Create returns 400 Bad Request when price has 3 non-zero decimal places
    When the admin sends a create request with raw price:
      """
      12.345
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price can have at most 2 decimal places"
    And no new fixture plant should exist

  @TC_API_PLT_005 @bug @BUG_021
  Scenario: Create returns 400 Bad Request when price is 0
    When the admin sends a create request with raw price:
      """
      0
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "price" should be "Price must be greater than 0"
    And no new fixture plant should exist

  @TC_API_PLT_006
  Scenario: Create returns 400 Bad Request when quantity is 2.5
    When the admin sends a create request with raw quantity:
      """
      2.5
      """
    Then the response status code should be 400
    And the response should fail with message "Validation failed"
    And the response error for "quantity" should be "Quantity must be a whole number"
    And no new fixture plant should exist

  @TC_API_PLT_007
  Scenario: GET /api/admin/plants sorts by price descending and returns page 1 with size 2
    Given three priced fixture plants exist with prices 10.00, 20.00 and 30.00
    When the admin lists fixture plants sorted by "price" "desc" on page 1 with size 2
    Then the response status code should be 200
    And the response should be successful with message "Plants retrieved successfully"
    And the plant list page 1 of size 2 should return 2 plants ordered by prices 30.00 then 20.00 out of 3 total

  @TC_API_PLT_008
  Scenario: GET /api/admin/plants returns 400 Bad Request when sortBy is id
    When the admin lists plants with sortBy "id"
    Then the response status code should be 400
    And the response should fail with message "Invalid sortBy value. Allowed: name, price, quantity"

  @TC_API_PLT_009
  Scenario: GET /api/admin/plants returns 403 Forbidden when called with a Client Bearer token
    Given the client is authenticated with the API
    When the client requests the admin plants list
    Then the response status code should be 403
    And the response should fail with message "You do not have permission to access this resource"

  @TC_API_PLT_010
  Scenario: GET /api/admin/plants/{id} returns plant details with lowStock true when quantity is 4
    Given a fixture plant named "Calathea" exists with price 16.00 and quantity 4
    When the admin retrieves fixture plant "Calathea" by ID
    Then the response status code should be 200
    And the response should be successful with message "Plant retrieved successfully"
    And the retrieved plant "Calathea" should have fixture category details, price 16.00, quantity 4 and lowStock true

  @TC_API_PLT_011
  Scenario: GET /api/admin/plants/{id} returns 404 Not Found when plant ID 99999 does not exist
    Given plant ID 99999 is absent
    When the admin retrieves plant ID 99999
    Then the response status code should be 404
    And the response should fail with message "Plant not found"
    And the response JSON should omit the "data" and "errors" fields

  @TC_API_PLT_012
  Scenario: PUT /api/admin/plants/{id} updates price and quantity while keeping the plant's own name
    Given a fixture plant named "Maidenhair" exists with price 11.00 and quantity 3
    When the admin updates fixture plant "Maidenhair" keeping its name with price 13.50 and quantity 8
    Then the response status code should be 200
    And the response should be successful with message "Plant updated successfully"
    And the updated plant response should keep name of "Maidenhair" with price 13.50, quantity 8 and lowStock false

  @TC_API_PLT_013
  Scenario: PUT /api/admin/plants/{id} returns 409 Conflict when renaming to another plant's name in lowercase
    Given a fixture plant named "Boston Fern" exists with price 20.00 and quantity 5
    And a fixture plant named "Fern Leaf" exists with price 12.00 and quantity 5
    When the admin updates fixture plant "Fern Leaf" to the lowercase name of "Boston Fern" with price 15.00 and quantity 5
    Then the response status code should be 409
    And the response should fail with message "Validation failed"
    And the response error for "name" should be "Plant name already exists"
    And fixture plant "Fern Leaf" should retain its original name

  @TC_API_PLT_014
  Scenario: DELETE /api/admin/plants/{id} deletes a plant with 0 sales records and returns 200 OK
    Given a fixture plant named "Pothos Vine" exists with price 15.00 and quantity 5
    When the admin deletes fixture plant "Pothos Vine"
    Then the response status code should be 200
    And the response should be successful with message "Plant deleted successfully"
    And the response JSON should omit the "data" field
    And retrieving deleted fixture plant "Pothos Vine" should return 404

  @TC_API_PLT_015
  Scenario: DELETE /api/admin/plants/{id} returns 409 Conflict when the plant has 1 sales record
    Given a fixture plant named "Orchid Gold" exists with price 20.00 and quantity 5
    And fixture plant "Orchid Gold" has 1 recorded sale
    When the admin deletes fixture plant "Orchid Gold"
    Then the response status code should be 409
    And the response should fail with message "Plant cannot be deleted because it has sales records."
    And fixture plant "Orchid Gold" should still exist via GET
