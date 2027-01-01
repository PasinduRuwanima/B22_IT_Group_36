# Area: USR/DSH - SRS 2.1, 2.4, 2.5, 3.5, 6.2, 6.6, 7.1, 8; UI_Test_Cases_224185X
@ui @users_dashboard_health @224185X
Feature: User Management and Dashboard pages

  Background:
    Given the admin is logged in to the Admin App
    And the standard User Management client accounts exist

  @TC_UI_USR_001
  Scenario: User Management lists Client accounts and not the Admin
    Given the admin is on the page "/admin/dashboard"
    When the admin clicks "Users" in the left navigation panel
    Then the admin should be on "/admin/users" with "Users" highlighted in the navigation panel
    And the user list should show every client account and not "admin"
    And each client row should show the username, full name, email, registered date, status and one action

  @TC_UI_USR_002
  Scenario: An Active client has a green badge and a Deactivate action
    When the admin opens the User Management page at client "kasun_dev"
    Then the row of "kasun_dev" should show a green "Active" badge and only the "Deactivate" action

  @TC_UI_USR_003
  Scenario: Search finds a client by a partial email in uppercase
    Given the admin opens the User Management page
    When the admin types "NIMALI.Q" in the user search box
    Then the user search box should show "NIMALI.Q"
    When the admin clicks the user Search button
    Then the user list should show only "nimali_qa"

  @TC_UI_USR_004
  Scenario: Search without a match shows the empty state
    Given the admin opens the User Management page
    When the admin types "zx9q" in the user search box
    Then the user search box should show "zx9q"
    When the admin presses Enter in the user search box
    Then the user list should be empty with the message "No users found"
    And the user list should have no summary line and no paging controls

  @TC_UI_USR_005
  Scenario: Status filter Inactive applies immediately
    Given the admin opens the User Management page
    And the user Status filter should show "All"
    When the admin selects "Inactive" in the user Status filter
    Then the user list should show only the Inactive clients
    And the row of "ruwan_88" should show a grey "Inactive" badge and only the "Activate" action
    And "user" should not be in the user list
    And "kasun_dev" should not be in the user list
    And "nimali_qa" should not be in the user list

  @TC_UI_USR_006
  Scenario: Clients are listed by Registered Date, newest first, by default
    Given the admin is on the page "/admin/dashboard"
    When the admin opens the User Management page
    Then the user Status filter should show "All"
    And the registered date column should be sorted in descending order
    And the user list should show the client accounts newest first, with the standard clients in this order:
      | ruwan_88  |
      | nimali_qa |
      | kasun_dev |
      | user      |
    And the registered dates should be shown as Sri Lanka dates

  # Accounts cannot be deleted, so the 11 accounts are isolated with the search "user"
  # instead of requiring a database that holds exactly 11 clients.
  @TC_UI_USR_007
  Scenario: Eleven clients are shown as 10 on page 1 and 1 on page 2
    Given exactly 11 client accounts match the search "user", from "pg_user10" down to the oldest "user"
    And the admin opens the User Management page
    When the admin types "user" in the user search box
    And the admin clicks the user Search button
    Then the user list should show exactly:
      | pg_user10 |
      | pg_user09 |
      | pg_user08 |
      | pg_user07 |
      | pg_user06 |
      | pg_user05 |
      | pg_user04 |
      | pg_user03 |
      | pg_user02 |
      | pg_user01 |
    And the user list summary should read "Showing 1–10 of 11 users"
    And the user list paging controls should be:
      | Previous |
      | 1        |
      | 2        |
      | Next     |
    When the admin opens page 2 of the user list
    Then the user list should show only "user"
    And the user list summary should read "Showing 11 of 11 users"
    When the admin refreshes the User Management page
    Then the user list should show only "user"
    And the user list summary should read "Showing 11 of 11 users"

  @TC_UI_USR_008
  Scenario: Confirming the prompt deactivates an Active client
    Given the admin opens the User Management page at client "kasun_dev"
    When the admin clicks Deactivate on the row of "kasun_dev"
    Then the "Deactivate user" dialog should ask "Are you sure you want to deactivate kasun_dev?"
    When the admin confirms the deactivation
    Then the User Management page should show the success message "User deactivated successfully."
    And the row of "kasun_dev" should show a grey "Inactive" badge and only the "Activate" action

  @TC_UI_USR_009
  Scenario: Cancelling the prompt keeps the client Active
    Given the admin opens the User Management page at client "nimali_qa"
    When the admin clicks Deactivate on the row of "nimali_qa"
    Then the "Deactivate user" dialog should ask "Are you sure you want to deactivate nimali_qa?"
    When the admin cancels the deactivation
    Then no confirmation dialog should be displayed
    And the User Management page should show no message
    And the row of "nimali_qa" should show a green "Active" badge and only the "Deactivate" action
    And client "nimali_qa" should have status "ACTIVE" in the user list

  @TC_UI_USR_010
  Scenario: An Inactive client is activated without a prompt
    Given the admin opens the User Management page at client "ruwan_88"
    When the admin clicks Activate on the row of "ruwan_88"
    Then no confirmation dialog should be displayed
    And the User Management page should show the success message "User activated successfully."
    And the row of "ruwan_88" should show a green "Active" badge and only the "Deactivate" action

  @TC_UI_USR_011
  Scenario: Client rows offer no Edit, Delete or Reset Password
    When the admin opens the User Management page at client "kasun_dev"
    Then the row of "kasun_dev" should show a green "Active" badge and only the "Deactivate" action
    And the row of "kasun_dev" should have no editable fields

  @TC_UI_USR_012
  Scenario: A logged-in Client is logged out when the Admin deactivates them
    Given client "nimali_qa" is logged in to the Client App in another browser
    And the admin opens the User Management page at client "nimali_qa"
    When the admin clicks Deactivate on the row of "nimali_qa"
    Then the "Deactivate user" dialog should ask "Are you sure you want to deactivate nimali_qa?"
    When the admin confirms the deactivation
    Then the User Management page should show the success message "User deactivated successfully."
    When the client clicks My Purchases in the other browser
    Then the client should be on the Client login page with the message "Your account is inactive. Please contact support."
    And the client should be logged out in the other browser

  @TC_UI_DSH_013
  Scenario: Low stock counts quantities 0 and 4 but not 5
    Given the store has 1 more main categories and 1 more sub-categories for the Dashboard
    And the store has these more plants for the Dashboard:
      | plant       | quantity | price |
      | Jade Mini   | 0        | 8.00  |
      | Pothos Gold | 4        | 10.00 |
      | Rubber Fig  | 5        | 25.00 |
      | Croton Red  | 12       | 12.50 |
    And the admin is on the page "/admin/plants"
    When the admin clicks "Dashboard" in the left navigation panel
    Then the admin should be on "/admin/dashboard" with "Dashboard" highlighted in the navigation panel
    And the Plants card should count the store plants and the plants below 5 as Low stock
    And the "Plants" card should have a "View plants" link

  @TC_UI_DSH_014
  Scenario: Sales card counts Admin sales and Client purchases
    Given the store has 1 more main categories and 1 more sub-categories for the Dashboard
    And the store has these more plants for the Dashboard:
      | plant      | quantity | price |
      | Rubber Fig | 7        | 25.00 |
      | Croton Red | 15       | 12.50 |
    And these more sales are made for the Dashboard:
      | plant      | quantity | total | customer  |
      | Rubber Fig | 2        | 50.00 | Admin     |
      | Croton Red | 3        | 37.50 | kasun_dev |
    And the admin is on the page "/admin/sales"
    When the admin clicks "Dashboard" in the left navigation panel
    Then the Sales card should count the Admin and Client sales and their total revenue
    And the "Sales" card should have a "View sales" link

  @TC_UI_DSH_015
  Scenario: Client Users counts match the User Management list
    Given the admin is on the page "/admin/dashboard"
    Then the Client Users card should count the client accounts without the Admin
    When the admin clicks "View users" on the "Client Users" card
    Then the admin should be on "/admin/users" with "Users" highlighted in the navigation panel
    And the user list should show every client account and not "admin"
    When the admin selects "Active" in the user Status filter
    Then the user list should show only the Active clients
    When the admin selects "Inactive" in the user Status filter
    Then the user list should show only the Inactive clients
