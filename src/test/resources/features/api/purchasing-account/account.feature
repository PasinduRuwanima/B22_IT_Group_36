# Area: PUR - SRS 4.1, 4.2, 4.3, 6.6.4; test cases TC_API_PUR_014 and 015 (224230H).
@api @purchasing_account @224230H @functional
Feature: Client account details API test cases

  @TC_API_PUR_014
  Scenario: Account details return only the token holder's data
    Given the client is authenticated with the API
    When the client requests their account details
    Then the response status code should be 200
    And the response should be successful with message "Account details retrieved successfully"
    And the account details should be:
      | username | user                 |
      | fullName | Test Client          |
      | email    | user@qatraining.local |
      | role     | CLIENT               |
      | status   | ACTIVE               |
    And the account details should not expose a password

  @TC_API_PUR_015
  Scenario: The token of a deactivated Client is rejected
    Given the admin is authenticated with the API
    And a second purchasing client with no purchases is authenticated
    When the admin deactivates the second purchasing client
    And the second client requests their account details
    Then the response status code should be 401
    And the response should fail with message "Your account is inactive. Please contact support."
    When the admin reactivates the second purchasing client
    And the second client requests their account details
    Then the response status code should be 401
