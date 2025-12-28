Feature: User Login Authentication (CC00/COSGN00C)
  As a CardDemo system user
  I want to authenticate with my credentials
  So that I can access the system based on my user type

  Background:
    Given I visit the login page

  # FR-001, FR-002: 初始化登入畫面
  Scenario: Display initial login screen
    Then I should see the login form elements
    And the User ID field should be focused
    And no error messages should be displayed

  # FR-005: 驗證使用者帳號必填
  Scenario: Validate required User ID field
    When I enter "" in the User ID field
    And I enter "password123" in the Password field
    And I click the Login button
    Then I should see an error message
    And I should remain on the login page

  # FR-006: 驗證密碼必填
  Scenario: Validate required Password field
    When I enter "USER0001" in the User ID field
    And I enter "" in the Password field
    And I click the Login button
    Then I should see an error message
    And I should remain on the login page

  # FR-011, FR-012: 管理員登入成功
  Scenario: Successful admin user login
    Given an admin user "ADMIN001" exists with password "PASSWORD"
    When I enter "ADMIN001" in the User ID field
    And I enter "PASSWORD" in the Password field
    And I click the Login button
    Then I should be redirected to the dashboard

  # FR-011, FR-013: 一般使用者登入成功
  Scenario: Successful regular user login
    Given a regular user "USER0001" exists with password "PASSWORD"
    When I enter "USER0001" in the User ID field
    And I enter "PASSWORD" in the Password field
    And I click the Login button
    Then I should be redirected to the dashboard
