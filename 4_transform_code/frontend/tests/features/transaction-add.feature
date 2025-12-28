Feature: Transaction Add (CT02/COTRN02C)
  As a CardDemo system user
  I want to add new transactions
  So that I can record transaction data in the system

  Background:
    Given I am logged in as a user
    And I visit the transaction add page

  # FR-001: 接受使用者輸入交易資料
  Scenario: Display transaction add form
    Then I should see the transaction form elements
    And all required fields should be marked as required
    And the form should be ready for input

  # FR-002, FR-003, FR-004: 驗證帳戶 ID 或卡號必須輸入其一，且為數值格式
  Scenario: Validate account ID or card number required
    When I enter "01" in the transaction type field
    And I enter "100.00" in the amount field
    And I click the submit button
    Then I should see a validation error for card number
    And I should remain on the transaction add page

  # FR-004: 驗證卡號為數值格式
  Scenario: Validate card number numeric format
    When I enter "ABCD1234567890EF" in the card number field
    And I enter "01" in the transaction type field
    And I enter "100.00" in the amount field
    And I click the submit button
    Then I should see a validation error for card number format
    And I should remain on the transaction add page

  # FR-009-FR-019: 驗證必填欄位
  Scenario: Validate required fields - transaction type
    When I enter "1234567890123456" in the card number field
    And I enter "100.00" in the amount field
    And I click the submit button
    Then I should see a validation error for transaction type
    And I should remain on the transaction add page

  # FR-013: 驗證交易金額必填
  Scenario: Validate required amount field
    When I enter "1234567890123456" in the card number field
    And I enter "01" in the transaction type field
    And I click the submit button
    Then I should see a validation error for amount
    And I should remain on the transaction add page

  # FR-020, FR-021: 驗證交易類型和類別代碼為數值
  Scenario: Validate transaction type selection required
    When I enter "1234567890123456" in the card number field
    And I enter "100.00" in the amount field
    And I click the submit button
    Then I should see a validation error for transaction type
    And I should remain on the transaction add page

  # FR-022: 驗證交易金額格式
  Scenario: Validate amount format
    When I enter "1234567890123456" in the card number field
    And I enter "01" in the transaction type field
    And I enter "invalid_amount" in the amount field
    And I click the submit button
    Then I should see a validation error for amount format
    And I should remain on the transaction add page

  # FR-030, FR-031: 成功新增交易
  Scenario: Successfully add transaction with minimum required fields
    Given the card number "1234567890123456" exists in the system
    When I enter "1234567890123456" in the card number field
    And I enter "01" in the transaction type field
    And I enter "100.00" in the amount field
    And I click the submit button
    Then I should see a success message
    And I should be redirected to the transaction list page

  # 完整交易資料新增
  Scenario: Successfully add transaction with all fields
    Given the card number "1234567890123456" exists in the system
    When I enter "1234567890123456" in the card number field
    And I enter "01" in the transaction type field
    And I enter "1001" in the transaction category field
    And I enter "ONLINE" in the transaction source field
    And I enter "Test transaction description" in the transaction description field
    And I enter "250.75" in the amount field
    And I enter "123456789" in the merchant ID field
    And I enter "Test Merchant" in the merchant name field
    And I enter "New York" in the merchant city field
    And I enter "10001" in the merchant zip field
    And I click the submit button
    Then I should see a success message
    And I should be redirected to the transaction list page

  # 取消操作
  Scenario: Cancel transaction creation
    When I enter "1234567890123456" in the card number field
    And I enter "01" in the transaction type field
    And I enter "100.00" in the amount field
    And I click the cancel button
    Then I should be redirected to the transaction list page
    And no transaction should be created

  # 表單重置
  Scenario: Clear form data
    When I enter "1234567890123456" in the card number field
    And I enter "01" in the transaction type field
    And I enter "100.00" in the amount field
    And I click the clear button
    Then all form fields should be empty
    And I should remain on the transaction add page

  # 錯誤處理 - 卡號不存在
  Scenario: Handle non-existent card number
    Given the card number "9999999999999999" does not exist in the system
    When I enter "9999999999999999" in the card number field
    And I enter "01" in the transaction type field
    And I enter "100.00" in the amount field
    And I click the submit button
    Then I should see an error message about card not found
    And I should remain on the transaction add page

  # 錯誤處理 - 系統錯誤
  Scenario: Handle system error during transaction creation
    Given the system will return an error for transaction creation
    When I enter "1234567890123456" in the card number field
    And I enter "01" in the transaction type field
    And I enter "100.00" in the amount field
    And I click the submit button
    Then I should see a system error message
    And I should remain on the transaction add page
