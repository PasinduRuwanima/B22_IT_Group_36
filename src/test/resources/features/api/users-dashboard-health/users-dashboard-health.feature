# Area: USR/DSH/HLT - SRS 4.1, 4.2, 4.5-4.9, 6.2, 6.6; API_Test_Cases_224185X
@api @users_dashboard_health @224185X
Feature: User Management, Dashboard and Health API

  @TC_API_USR_001
  Scenario: User list returns only Client accounts, newest first, with default paging
    Given the admin is authenticated with the API
    And the standard User Management client accounts exist
    When the admin requests the user list without parameters
    Then the response status code should be 200
    And the module response should be JSON
    And the response should be successful with message "Users retrieved successfully"
    And the returned users should be the newest client accounts with default paging
    And the clients should be registered from newest to oldest as:
      | ruwan_88  |
      | nimali_qa |
      | kasun_dev |
      | user      |
    And no returned user should be "admin"
    And every returned user should have role "CLIENT" and a UTC registration date

  @TC_API_USR_002
  Scenario: User list returns only Inactive clients when status is INACTIVE
    Given the admin is authenticated with the API
    And the standard User Management client accounts exist
    When the admin requests the user list with status "INACTIVE"
    Then the response status code should be 200
    And the module response should be JSON
    And the response should be successful with message "Users retrieved successfully"
    And only the inactive clients should be returned, including "ruwan_88"

  @TC_API_USR_003
  Scenario: User search treats an underscore as a literal character
    Given the admin is authenticated with the API
    And the client accounts "sam_01" and "samx01" exist for the underscore search
    When the admin requests the user list with search "sam_"
    Then the response status code should be 200
    And the module response should be JSON
    And only user "sam_01" should be returned
    And no returned user should be "samx01"

  @TC_API_USR_004
  Scenario: User list rejects sorting by email
    Given the admin is authenticated with the API
    When the admin requests the user list with sortBy "email"
    Then the response status code should be 400
    And the module response should be JSON
    And the response should fail with message "Invalid sortBy value. Allowed: registeredDate, username"
    And the module response should not contain a data field

  @TC_API_USR_005
  Scenario: User list is forbidden for a Client token
    Given the client is authenticated with the API
    When the client requests the admin user list
    Then the response status code should be 403
    And the module response should be JSON
    And the response should fail with message "You do not have permission to access this resource"
    And the module response should not contain a data field

  @TC_API_USR_006
  Scenario: Deactivate changes an Active client to INACTIVE
    Given the admin is authenticated with the API
    And the standard User Management client accounts exist
    When the admin sends a request to deactivate client "kasun_dev"
    Then the response status code should be 200
    And the module response should be JSON
    And the response should be successful with message "User deactivated successfully."
    And the returned user record should be "kasun_dev" with status "INACTIVE" and role "CLIENT"
    And the returned user record should keep full name "Kasun Perera" and email "kasun.dev@mail.com"

  @TC_API_USR_007
  Scenario: Deactivate returns 409 when the client is already Inactive
    Given the admin is authenticated with the API
    And the standard User Management client accounts exist
    When the admin sends a request to deactivate client "ruwan_88"
    Then the response status code should be 409
    And the module response should be JSON
    And the response should fail with message "User is already inactive"
    And client "ruwan_88" should have status "INACTIVE" in the user list

  @TC_API_USR_008
  Scenario: Deactivate returns 404 for the Admin account
    Given the admin is authenticated with the API
    When the admin sends a request to deactivate their own admin account
    Then the response status code should be 404
    And the module response should be JSON
    And the response should fail with message "User not found"
    And the module response should not contain a data field

  @TC_API_USR_009
  Scenario: A Client token issued before deactivation is rejected with the inactive-account message
    Given the admin is authenticated with the API
    And the standard User Management client accounts exist
    And client "nimali_qa" holds a token issued before deactivation
    When the admin sends a request to deactivate client "nimali_qa"
    Then the response status code should be 200
    And the response should be successful with message "User deactivated successfully."
    When the earlier client token is used to request the client profile
    Then the response status code should be 401
    And the module response should be JSON
    And the response should fail with message "Your account is inactive. Please contact support."

  @TC_API_USR_010
  Scenario: Activate changes an Inactive client to ACTIVE
    Given the admin is authenticated with the API
    And the standard User Management client accounts exist
    When the admin sends a request to activate client "ruwan_88"
    Then the response status code should be 200
    And the module response should be JSON
    And the response should be successful with message "User activated successfully."
    And the returned user record should be "ruwan_88" with status "ACTIVE" and role "CLIENT"

  @TC_API_USR_011
  Scenario: Activate returns 409 when the client is already Active
    Given the admin is authenticated with the API
    And the standard User Management client accounts exist
    When the admin sends a request to activate client "user"
    Then the response status code should be 409
    And the module response should be JSON
    And the response should fail with message "User is already active"
    And the module response should not contain a data field

  # Current quantities after the two sales are 0, 4, 5 and 12.
  @TC_API_DSH_012
  Scenario: Dashboard summary matches the current store data
    Given the admin is authenticated with the API
    And the standard User Management client accounts exist
    And the store has 2 more main categories and 3 more sub-categories for the Dashboard
    And the store has these more plants for the Dashboard:
      | plant       | quantity | price |
      | Jade Mini   | 0        | 8.00  |
      | Pothos Gold | 4        | 10.00 |
      | Rubber Fig  | 7        | 25.00 |
      | Croton Red  | 15       | 12.50 |
    And these more sales are made for the Dashboard:
      | plant      | quantity | total | customer  |
      | Rubber Fig | 2        | 50.00 | Admin     |
      | Croton Red | 3        | 37.50 | kasun_dev |
    When the admin requests the dashboard summary
    Then the response status code should be 200
    And the module response should be JSON
    And the response should be successful with message "Dashboard summary retrieved successfully"
    And the dashboard summary should match the store records
    And the dashboard summary user counts should match the client accounts

  @TC_API_DSH_013
  Scenario: Dashboard summary rejects an invalid token
    When the dashboard summary is requested with token "abc.invalid.token"
    Then the response status code should be 401
    And the module response should be JSON
    And the response should fail with message "Invalid or expired token"
    And the module response should not contain a data field

  @TC_API_HLT_014
  Scenario: Health reports UP without a token
    When the health endpoint is requested without a token
    Then the response status code should be 200
    And the module response should be JSON
    And the response should be successful with message "Application is running"
    And the health data should show status "UP" and database "UP"

  # Skipped unless DB_STOP_COMMAND and DB_START_COMMAND are set, for example in .env:
  #   DB_STOP_COMMAND=net stop MySQL80
  #   DB_START_COMMAND=net start MySQL80
  # Controlling a Windows service needs a terminal opened with "Run as administrator".
  @TC_API_HLT_015 @db_outage
  Scenario: Health reports DOWN while the database is not reachable
    Given the database service can be stopped and started by the tests
    And the database service is stopped while the application is running
    When the health endpoint is requested without a token
    Then the response status code should be 503
    And the module response should be JSON
    And the response should fail with message "Database is not reachable"
    And the health data should show status "DOWN" and database "DOWN"
    When the database service is started again and the health endpoint recovers
    Then the response status code should be 200
    And the health data should show status "UP" and database "UP"
