# Area: CATALOG_REGISTRATION - SRS v2.2 API test cases
@api @catalog_registration @224166P
Feature: Ruwanima 224166P catalog and registration API tests
  Background:
    Given a unique registration payload is prepared

  @TC_API_CR_001
  Scenario: TC_API_CR_001 valid registration creates active Client
    When the guest sends a valid registration request
    Then the response status code should be 201
    And the response should be successful with message "Registration successful. Please log in."
    And the registration data should have active Client role

  @TC_API_CR_002
  Scenario: TC_API_CR_002 empty Full Name is rejected
    When the guest sends registration with Full Name ""
    Then the response status code should be 400
    And the response error for "fullName" should be "Full name is required"

  @TC_API_CR_003
  Scenario: TC_API_CR_003 invalid email is rejected
    When the guest sends registration with email "invalidemail"
    Then the response status code should be 400
    And the response error for "email" should be "Please enter a valid email address"

  @TC_API_CR_004
  Scenario: TC_API_CR_004 short username is rejected
    When the guest sends registration with username "abc"
    Then the response status code should be 400
    And the response error for "username" should be "Username must be between 4 and 20 characters"

  @TC_API_CR_005
  Scenario: TC_API_CR_005 password composition is enforced
    When the guest sends registration with password "testpass123"
    Then the response status code should be 400
    And the response error for "password" should be "Password must contain at least one uppercase letter, one lowercase letter and one number"

  @TC_API_CR_006
  Scenario: TC_API_CR_006 mismatched passwords are rejected
    When the guest sends registration with mismatched confirmation
    Then the response status code should be 400
    And the response error for "confirmPassword" should be "Passwords do not match"

  @TC_API_CR_007
  Scenario: TC_API_CR_007 duplicate username is case insensitive
    Given the admin is authenticated with the API
    When the guest sends registration for the existing username regardless of case
    Then the response status code should be 409
    And the response error for "username" should be "Username is already taken"

  @TC_API_CL_008
  Scenario: TC_API_CL_008 admin main categories
    Given the admin is authenticated with the API
    And a main and sub-category fixture are created
    When the guest requests admin main categories
    Then the response status code should be 200
    And admin category responses should include the seeded category names

  @TC_API_CL_009
  Scenario: TC_API_CL_009 admin sub categories
    Given the admin is authenticated with the API
    And a main and sub-category fixture are created
    When the guest requests admin sub categories
    Then the response status code should be 200
    And admin sub-categories should include the seeded sub-category

  @TC_API_CL_010
  Scenario: TC_API_CL_010 public category hierarchy
    Given a main and sub-category fixture are created
    When the guest requests public categories
    Then the response status code should be 200
    And the response should be successful with message "Categories retrieved successfully"
    And public categories should include the seeded hierarchy

  @TC_API_CC_011
  Scenario: TC_API_CC_011 default catalog pagination
    Given a 13-plant catalog fixture is created
    When the guest requests public plants with no parameters
    Then the response status code should be 200
    And public catalog data should contain at most 12 plants

  @TC_API_CC_012
  Scenario: TC_API_CC_012 partial case-insensitive search
    Given Rose and Fern catalog fixtures are created
    When the guest searches public plants with "ROS"
    Then the response status code should be 200
    And public catalog results should contain "Rose" and exclude "Fern"

  @TC_API_CC_013
  Scenario: TC_API_CC_013 ascending price sort
    Given catalog fixtures with prices 100 and 200 are created
    When the guest sorts public plants by price ascending
    Then the response status code should be 200
    And public catalog should contain prices 100.00 followed by 200.00

  @TC_API_PD_014
  Scenario: TC_API_PD_014 public stock privacy
    Given a zero-stock public plant fixture is created
    When the guest requests the public details for the seeded zero-stock plant
    Then the response status code should be 200
    And the public plant response should hide exact stock quantity

  @TC_API_PD_015
  Scenario: TC_API_PD_015 unknown public plant
    When the guest requests public plant details for ID 999999
    Then the response status code should be 404
    And the response should fail with message "Plant not found"

  @TC_API_CR_016 @bug @BUG_004
  Scenario: TC_API_CR_016 normal JSON registration can log in
    When the guest registers an account through the normal JSON API
    Then the response status code should be 201
    And the registration data should have active Client role
    When the guest logs in with the account just registered through the API
    Then the response status code should be 200
    And the response should be successful with message "Login successful"
