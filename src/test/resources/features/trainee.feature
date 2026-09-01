@Smoke @Component @Trainee
Feature: Trainee Profile Management

  @Positive @Registration
  Scenario: Successfully register a new trainee
    When I request registration for a trainee with first name "Beka" and last name "Test"
    Then the registration should succeed with status 200
    And I should receive a valid username "Beka.Test" and a random password

  @Negative @Registration
  Scenario: Fail to register a trainee with missing fields
    When I request registration for a trainee with blank first name
    Then the registration should fail with status 400

  @NFR @Security @Authentication
  Scenario: Accessing secured trainee profile without credentials fails
    When I request profile details for "John.Doe" without authorization
    Then the request should fail with status 401

  @NFR @Security @Authentication
  Scenario: Accessing secured trainee profile with valid credentials succeeds
    When I request profile details for "John.Doe" with valid authorization
    Then the request should succeed with status 200