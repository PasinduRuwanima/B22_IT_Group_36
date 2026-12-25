# Configuration smoke check only; not a scored Module 5 health case.
@api @setup
Feature: Shared framework connectivity
  Scenario: The local training application is reachable
    When the setup health check is requested
    Then the response status code should be 200
    And the setup health status should be UP
