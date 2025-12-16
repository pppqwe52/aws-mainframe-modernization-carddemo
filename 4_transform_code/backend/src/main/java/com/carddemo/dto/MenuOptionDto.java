package com.carddemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * MenuOptionDto
 * 
 * 選單選項 DTO，對應 COBOL COMEN02Y.cpy 選單選項定義
 * 用於傳遞主選單的選項資訊給前端
 * 
 * Requirements: 4.2
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuOptionDto {
    
    /**
     * 選單選項編號
     * 
     * 對應 COBOL: CDEMO-MENU-OPT-NUM (選單選項編號)
     * 範圍：1-11
     * 
     * Requirements: 4.2
     */
    private Integer number;
    
    /**
     * 選單選項名稱
     * 
     * 對應 COBOL: CDEMO-MENU-OPT-NAME (選單選項名稱)
     * 例如："Account View", "Card List", "Transaction Report"
     * 
     * Requirements: 4.2
     */
    private String name;
    
    /**
     * 對應的 COBOL 程式名稱
     * 
     * 對應 COBOL: CDEMO-MENU-OPT-PGMNAME (程式名稱)
     * 例如："COACTVWC", "COCRDLIC", "CORPT00C"
     * 
     * Requirements: 4.2
     */
    private String programName;
    
    /**
     * 所需的使用者權限類型
     * 
     * 對應 COBOL: CDEMO-MENU-OPT-USRTYPE (使用者類型)
     * 值：
     * - "A": 管理員專用功能
     * - "U": 一般使用者可存取功能
     * 
     * Requirements: 4.2, 4.3, 4.4
     */
    private String requiredUserType;
    
    /**
     * 前端路由路徑
     * 
     * 用於前端導航的路由路徑
     * 例如："/accounts", "/cards", "/transactions"
     * 
     * Requirements: 4.2, 4.5
     */
    private String route;
    
    /**
     * 功能是否已實作
     * 
     * 標記該功能是否已經實作完成
     * - true: 功能已實作，可以導航
     * - false: 功能未實作，顯示「即將推出」
     * 
     * Requirements: 4.7
     */
    private Boolean isAvailable;
}
