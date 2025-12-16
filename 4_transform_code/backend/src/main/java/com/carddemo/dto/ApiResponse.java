package com.carddemo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ApiResponse<T>
 * 
 * 統一的 API 回應格式包裝類別
 * 提供一致的回應結構，包含成功/失敗狀態、訊息、資料和時間戳記
 * 
 * 使用泛型 <T> 支援不同類型的回應資料
 * 
 * Requirements: 2.5, 2.6
 * 
 * @param <T> 回應資料的類型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    /**
     * 請求是否成功
     * 
     * true = 請求成功處理
     * false = 請求處理失敗
     * 
     * 對應 HTTP 狀態碼：
     * - 2xx 狀態碼時為 true
     * - 4xx/5xx 狀態碼時為 false
     */
    private boolean success;
    
    /**
     * 回應訊息
     * 
     * 成功時：描述操作結果（例如：「登入成功」）
     * 失敗時：描述錯誤原因（例如：「使用者ID或密碼錯誤」）
     * 
     * 對應 COBOL 程式的錯誤訊息顯示
     */
    private String message;
    
    /**
     * 回應資料
     * 
     * 成功時：包含實際的業務資料（例如：SigninResponseDto）
     * 失敗時：通常為 null
     * 
     * 使用 @JsonInclude(NON_NULL) 避免在 JSON 中顯示 null 值
     */
    private T data;
    
    /**
     * 錯誤代碼（可選）
     * 
     * 用於前端進行更精確的錯誤處理
     * 例如：AUTH_FAILED, VALIDATION_ERROR, SERVER_ERROR
     * 
     * 只在失敗時設定，成功時為 null
     */
    private String errorCode;
    
    /**
     * 回應時間戳記
     * 
     * 記錄 API 回應產生的時間
     * 用於除錯和日誌追蹤
     */
    private LocalDateTime timestamp;
    
    /**
     * 建立成功的 API 回應
     * 
     * 靜態工廠方法，用於建立成功的回應物件
     * 
     * @param <T> 資料類型
     * @param data 回應資料
     * @param message 成功訊息
     * @return 成功的 ApiResponse 物件
     * 
     * 使用範例：
     * <pre>
     * return ApiResponse.success(signinResponse, "登入成功");
     * </pre>
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * 建立成功的 API 回應（無資料）
     * 
     * 用於不需要回傳資料的成功操作（例如：登出）
     * 
     * @param message 成功訊息
     * @return 成功的 ApiResponse 物件（data 為 null）
     * 
     * 使用範例：
     * <pre>
     * return ApiResponse.success("登出成功");
     * </pre>
     */
    public static ApiResponse<Void> success(String message) {
        return ApiResponse.<Void>builder()
                .success(true)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * 建立失敗的 API 回應
     * 
     * 靜態工廠方法，用於建立失敗的回應物件
     * 
     * @param message 錯誤訊息
     * @return 失敗的 ApiResponse 物件
     * 
     * 使用範例：
     * <pre>
     * return ApiResponse.error("使用者ID或密碼錯誤");
     * </pre>
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * 建立失敗的 API 回應（包含錯誤代碼）
     * 
     * 用於需要更精確錯誤處理的情況
     * 
     * @param message 錯誤訊息
     * @param errorCode 錯誤代碼
     * @return 失敗的 ApiResponse 物件
     * 
     * 使用範例：
     * <pre>
     * return ApiResponse.error("認證失敗", "AUTH_FAILED");
     * </pre>
     */
    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * 建立失敗的 API 回應（包含錯誤資料）
     * 
     * 用於驗證錯誤等需要回傳詳細錯誤資訊的情況
     * 
     * @param <T> 錯誤資料類型
     * @param message 錯誤訊息
     * @param errorData 錯誤詳細資料（例如：欄位驗證錯誤清單）
     * @return 失敗的 ApiResponse 物件
     * 
     * 使用範例：
     * <pre>
     * Map&lt;String, String&gt; errors = new HashMap&lt;&gt;();
     * errors.put("userId", "使用者ID不可為空");
     * return ApiResponse.error("驗證失敗", errors);
     * </pre>
     */
    public static <T> ApiResponse<T> error(String message, T errorData) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(errorData)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
