Feature: Login Verification Function (CC00 Transaction)
  As a CardDemo system user
  I want to authenticate with my credentials
  So that I can access the system with appropriate privileges

  Background:
    Given the CardDemo system is running
    And the user security database is available

  @authentication @happy-path
  Scenario: Admin user successful login
    Given an admin user exists with ID "ADMIN001" and password "ADMIN123"
    When the user submits login credentials with ID "ADMIN001" and password "ADMIN123"
    Then the login should succeed
    And the user should receive an admin access token
    And the user type should be "A"
    And a secure httpOnly cookie should be set

  @authentication @happy-path
  Scenario: Regular user successful login
    Given a regular user exists with ID "USER0001" and password "USER1234"
    When the user submits login credentials with ID "USER0001" and password "USER1234"
    Then the login should succeed
    And the user should receive a user access token
    And the user type should be "U"
    And a secure httpOnly cookie should be set

  @authentication @legacy-migration
  Scenario: Legacy password migration on first login
    Given a legacy user exists with ID "LEGACY01" and plaintext password "LEGACY99"
    When the user submits login credentials with ID "LEGACY01" and password "LEGACY99"
    Then the login should succeed
    And the password should be migrated to BCrypt format
    And the user should receive a valid access token

  @validation @error-handling
  Scenario Outline: Input validation failures
    Given the login form is displayed
    When the user submits login credentials with ID "<userId>" and password "<password>"
    Then the login should fail with validation error
    And the error message should contain "<errorMessage>"

    Examples:
      | userId   | password | errorMessage        |
      |          | PASSWORD | 請輸入使用者ID      |
      | USER0001 |          | 請輸入密碼          |
      | TOOLONGID| PASSWORD | 使用者ID不可超過8字元|
      | USER0001 | TOOLONGPASSWORD | 密碼不可超過8字元 |

  @authentication @error-handling
  Scenario: User not found error
    Given no user exists with ID "NOTFOUND"
    When the user submits login credentials with ID "NOTFOUND" and password "PASSWORD"
    Then the login should fail with authentication error
    And the error message should be "Invalid user ID or password"

  @authentication @error-handling
  Scenario: Wrong password error
    Given a user exists with ID "TESTUSER" and password "CORRECT1"
    When the user submits login credentials with ID "TESTUSER" and password "WRONG123"
    Then the login should fail with authentication error
    And the error message should be "Invalid user ID or password"

  @authentication @case-handling
  Scenario Outline: Case insensitive login handling
    Given a user exists with ID "CASETEST" and password "TESTPASS"
    When the user submits login credentials with ID "<inputUserId>" and password "<inputPassword>"
    Then the login should succeed
    And the returned user ID should be "CASETEST"

    Examples:
      | inputUserId | inputPassword |
      | casetest    | TESTPASS      |
      | CASETEST    | testpass      |
      | casetest    | testpass      |

  @authentication @boundary-conditions
  Scenario: Maximum length credentials
    Given a user exists with ID "MAXLNGTH" and password "MAXPASS1"
    When the user submits login credentials with ID "MAXLNGTH" and password "MAXPASS1"
    Then the login should succeed
    And the user should receive a valid access token

  @security @jwt-token
  Scenario: JWT token generation and cookie security
    Given a user exists with ID "TOKENTEST" and password "TOKEN123"
    When the user submits login credentials with ID "TOKENTEST" and password "TOKEN123"
    Then the login should succeed
    And a JWT token should be generated
    And the token should be set in an httpOnly cookie
    And the cookie should have secure attributes
    And the cookie should have a 15-minute expiration

  @authentication @user-types
  Scenario Outline: User type authorization
    Given a user exists with ID "<userId>" and type "<userType>"
    When the user successfully logs in
    Then the user should be authorized with type "<userType>"
    And the appropriate menu should be accessible

    Examples:
      | userId   | userType |
      | ADMIN001 | A        |
      | USER0001 | U        |

  @business-logic @cobol-correspondence
  Scenario: COBOL business logic correspondence
    Given the system implements COSGN00C program logic
    When a user attempts to login
    Then the following COBOL paragraphs should be executed:
      | Paragraph           | Function                    |
      | PROCESS-ENTER-KEY   | Input validation           |
      | READ-USER-SEC-FILE  | User lookup                |
      | Password comparison | BCrypt verification        |
      | User type check     | Authorization determination |

  @error-handling @system-errors
  Scenario: System error handling
    Given the user security database is unavailable
    When the user submits valid login credentials
    Then the login should fail with system error
    And the user should be notified of the system issue
    And the error should be logged for investigation
