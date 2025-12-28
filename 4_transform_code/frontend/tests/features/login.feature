Feature: User Login Authentication (CC00/COSGN00C)
  As a CardDemo system user
  I want to authenticate with my credentials
  So that I can access the system based on my user type

  Background:
    Given the CardDemo login page is displayed
    And the system is ready to accept login requests

  # FR-001, FR-002: 初始化登入畫面
  Scenario: Display initial login screen
    When I navigate to the login page
    Then I should see the login form with the following elements:
      | Element          | Visible | Enabled |
      | User ID field    | Yes     | Yes     |
      | Password field   | Yes     | Yes     |
      | Login button     | Yes     | Yes     |
      | System title     | Yes     | N/A     |
    And the cursor should be positioned in the User ID field
    And no error messages should be displayed

  # FR-005: 驗證使用者帳號必填
  Scenario Outline: Validate required User ID field
    When I enter "<userId>" in the User ID field
    And I enter "password123" in the Password field
    And I click the Login button
    Then I should see the error message "<errorMessage>"
    And the cursor should be positioned in the User ID field
    And I should remain on the login page

    Examples:
      | userId | errorMessage                    |
      |        | 請輸入使用者 ID                 |
      |        | Please enter user ID            |

  # FR-006: 驗證密碼必填
  Scenario Outline: Validate required Password field
    When I enter "USER0001" in the User ID field
    And I enter "<password>" in the Password field
    And I click the Login button
    Then I should see the error message "<errorMessage>"
    And the cursor should be positioned in the Password field
    And I should remain on the login page

    Examples:
      | password | errorMessage                    |
      |          | 請輸入密碼                      |
      |          | Please enter password           |

  # FR-007, FR-008: 轉換帳號和密碼為大寫 (Backend處理)
  Scenario: Case insensitive login
    Given a user "user0001" exists with password "password"
    When I enter "user0001" in the User ID field
    And I enter "password" in the Password field
    And I click the Login button
    Then the system should convert the user ID to uppercase
    And I should be successfully authenticated

  # FR-009, FR-014: 帳號不存在錯誤處理
  Scenario: Handle non-existent user account
    When I enter "NOTFOUND" in the User ID field
    And I enter "password123" in the Password field
    And I click the Login button
    Then I should see the error message "使用者 ID 或密碼錯誤"
    And the cursor should be positioned in the User ID field
    And I should remain on the login page

  # FR-010, FR-015: 密碼錯誤處理
  Scenario: Handle incorrect password
    Given a user "USER0001" exists with password "correctpass"
    When I enter "USER0001" in the User ID field
    And I enter "wrongpass" in the Password field
    And I click the Login button
    Then I should see the error message "使用者 ID 或密碼錯誤"
    And the cursor should be positioned in the Password field
    And I should remain on the login page

  # FR-011, FR-012: 管理員登入成功並轉向管理員選單
  Scenario: Successful admin user login
    Given an admin user "ADMIN001" exists with password "adminpass"
    When I enter "ADMIN001" in the User ID field
    And I enter "adminpass" in the Password field
    And I click the Login button
    Then I should see a success message "登入成功"
    And I should be redirected to the admin dashboard
    And the user type should be set to "A" (Admin)
    And a JWT token should be stored in httpOnly cookie

  # FR-011, FR-013: 一般使用者登入成功並轉向一般選單
  Scenario: Successful regular user login
    Given a regular user "USER0001" exists with password "userpass"
    When I enter "USER0001" in the User ID field
    And I enter "userpass" in the Password field
    And I click the Login button
    Then I should see a success message "登入成功"
    And I should be redirected to the user dashboard
    And the user type should be set to "U" (User)
    And a JWT token should be stored in httpOnly cookie

  # FR-017: PF3 結束功能 (在Web環境中對應為關閉瀏覽器或導航離開)
  Scenario: Handle page navigation away
    Given I am on the login page
    When I navigate away from the page
    Then the session should be properly cleaned up
    And no authentication state should persist

  # FR-018: 處理無效操作
  Scenario: Handle invalid form submission
    When I submit the form without entering any data
    Then I should see validation errors for required fields
    And the form should not be submitted to the server
    And I should remain on the login page

  # 邊界條件測試
  Scenario Outline: Validate field length limits
    When I enter "<input>" in the "<field>" field
    Then the field should accept only the first <maxLength> characters
    And any additional characters should be truncated or rejected

    Examples:
      | field    | input           | maxLength |
      | User ID  | VERYLONGUSER123 | 8         |
      | Password | verylongpassword| 100       |

  # 安全性測試
  Scenario: Prevent XSS attacks in input fields
    When I enter "<script>alert('xss')</script>" in the User ID field
    And I enter "password" in the Password field
    And I click the Login button
    Then the input should be sanitized
    And no script should be executed
    And I should see an appropriate error message

  # 網路錯誤處理
  Scenario: Handle network connectivity issues
    Given the backend server is unavailable
    When I enter "USER0001" in the User ID field
    And I enter "password" in the Password field
    And I click the Login button
    Then I should see the error message "登入失敗，請檢查網路連線"
    And the login button should be re-enabled after the error

  # 載入狀態測試
  Scenario: Display loading state during authentication
    When I enter "USER0001" in the User ID field
    And I enter "password" in the Password field
    And I click the Login button
    Then the login button should show "登入中..." text
    And the login button should be disabled
    And the form fields should be disabled

  # 多次登入失敗處理
  Scenario: Handle rate limiting after multiple failed attempts
    Given I have made 5 failed login attempts
    When I enter "USER0001" in the User ID field
    And I enter "password" in the Password field
    And I click the Login button
    Then I should see the error message "登入嘗試次數過多，請稍後再試"
    And the login form should be temporarily disabled

  # 伺服器錯誤處理
  Scenario: Handle server errors gracefully
    Given the backend server returns a 500 error
    When I enter "USER0001" in the User ID field
    And I enter "password" in the Password field
    And I click the Login button
    Then I should see the error message "伺服器錯誤，請稍後再試"
    And I should be able to retry the login

  # 響應式設計測試
  Scenario: Login form adapts to different screen sizes
    When I view the login page on a mobile device
    Then the login form should be responsive
    And all elements should be properly sized and accessible
    And the form should remain functional

  # 鍵盤導航測試
  Scenario: Support keyboard navigation
    When I navigate the login form using only the keyboard
    Then I should be able to tab between all interactive elements
    And I should be able to submit the form using the Enter key
    And the focus indicators should be clearly visible

  # 無障礙功能測試
  Scenario: Support accessibility features
    When I use a screen reader on the login page
    Then all form elements should have appropriate labels
    And error messages should be announced
    And the form should be fully accessible via assistive technologies
