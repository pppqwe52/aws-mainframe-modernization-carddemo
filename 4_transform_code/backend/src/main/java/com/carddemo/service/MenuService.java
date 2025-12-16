package com.carddemo.service;

import com.carddemo.dto.MenuOptionDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MenuService
 * 
 * 選單服務，處理主選單選項的管理和權限控制
 * 對應 COBOL COMEN01C 程式的選單邏輯
 * 
 * 主要功能：
 * 1. 提供選單選項清單（對應 BUILD-MENU-OPTIONS 段落）
 * 2. 根據使用者類型過濾選項（對應權限檢查邏輯）
 * 3. 檢查使用者存取權限（對應 CDEMO-USRTYP-USER 檢查）
 * 
 * Requirements: 4.2, 4.3, 4.4, 4.8
 */
@Service
@Slf4j
public class MenuService {
    
    /**
     * 選單選項定義
     * 
     * 對應 COBOL COMEN02Y.cpy 選單選項資料定義
     * 
     * 選項結構：
     * - number: 選項編號 (對應 CDEMO-MENU-OPT-NUM)
     * - name: 選項名稱 (對應 CDEMO-MENU-OPT-NAME)
     * - programName: COBOL 程式名稱 (對應 CDEMO-MENU-OPT-PGMNAME)
     * - requiredUserType: 所需使用者類型 (對應 CDEMO-MENU-OPT-USRTYPE)
     * - route: 前端路由路徑
     * - isAvailable: 功能是否已實作
     * 
     * 使用者類型說明：
     * - "U": 一般使用者可存取
     * - "A": 管理員專用功能
     * 
     * Requirements: 4.2
     */
    private static final List<MenuOption> MENU_OPTIONS = Arrays.asList(
        // 選項 1: 帳戶查詢 (Account View)
        // 對應 COBOL: COACTVWC 程式
        new MenuOption(1, "Account View", "COACTVWC", "U", "/accounts", false),
        
        // 選項 2: 帳戶更新 (Account Update)
        // 對應 COBOL: COACTUPC 程式
        new MenuOption(2, "Account Update", "COACTUPC", "U", "/accounts/update", false),
        
        // 選項 3: 信用卡清單 (Card List)
        // 對應 COBOL: COCRDLIC 程式
        new MenuOption(3, "Card List", "COCRDLIC", "U", "/cards", false),
        
        // 選項 4: 信用卡查詢 (Card View)
        // 對應 COBOL: COCRDSLC 程式
        new MenuOption(4, "Card View", "COCRDSLC", "U", "/cards/view", false),
        
        // 選項 5: 信用卡更新 (Card Update)
        // 對應 COBOL: COCRDUPC 程式
        new MenuOption(5, "Card Update", "COCRDUPC", "U", "/cards/update", false),
        
        // 選項 6: 交易清單 (Transaction List)
        // 對應 COBOL: COTRN00C 程式
        new MenuOption(6, "Transaction List", "COTRN00C", "U", "/transactions", false),
        
        // 選項 7: 交易查詢 (Transaction View)
        // 對應 COBOL: COTRN01C 程式
        new MenuOption(7, "Transaction View", "COTRN01C", "U", "/transactions/view", false),
        
        // 選項 8: 交易新增 (Transaction Add)
        // 對應 COBOL: COTRN02C 程式
        new MenuOption(8, "Transaction Add", "COTRN02C", "U", "/transactions/add", false),
        
        // 選項 9: 交易報表 (Transaction Report)
        // 對應 COBOL: CORPT00C 程式
        new MenuOption(9, "Transaction Report", "CORPT00C", "U", "/transactions/report", false),
        
        // 選項 10: 帳單付款 (Bill Payment)
        // 對應 COBOL: COBIL00C 程式
        new MenuOption(10, "Bill Payment", "COBIL00C", "U", "/billing", false),
        
        // 選項 11: 待授權查詢 (Pending Auth)
        // 對應 COBOL: COPAUS0C 程式
        // 注意：此程式在某些環境可能未安裝
        new MenuOption(11, "Pending Auth", "COPAUS0C", "U", "/auth/pending", false)
    );
    
    /**
     * 取得選單選項清單
     * 
     * 對應 COBOL COMEN01C 程式的 BUILD-MENU-OPTIONS 段落
     * 
     * 處理邏輯：
     * 1. 根據使用者類型過濾選項
     * 2. 管理員 (A) 可以看到所有選項
     * 3. 一般使用者 (U) 只能看到標記為 "U" 的選項
     * 
     * 對應 COBOL 邏輯：
     * IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A'
     *     THEN 不顯示該選項
     * 
     * @param userType 使用者類型 ("A" = Admin, "U" = User)
     * @return 過濾後的選單選項清單
     * 
     * Requirements: 4.2, 4.3, 4.4
     */
    public List<MenuOptionDto> getMenuOptions(String userType) {
        log.info("取得選單選項: userType={}", userType);
        
        // 過濾選單選項
        // 管理員 (A) 可以看到所有選項
        // 一般使用者 (U) 只能看到標記為 "U" 的選項
        List<MenuOptionDto> filteredOptions = MENU_OPTIONS.stream()
            .filter(option -> {
                // 如果是管理員，顯示所有選項
                if ("A".equals(userType)) {
                    return true;
                }
                // 如果是一般使用者，只顯示標記為 "U" 的選項
                // 對應 COBOL: IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE = 'A'
                return "U".equals(option.requiredUserType);
            })
            .map(this::toDto)
            .collect(Collectors.toList());
        
        log.info("選單選項過濾完成: userType={}, optionCount={}", 
            userType, filteredOptions.size());
        
        return filteredOptions;
    }
    
    /**
     * 檢查使用者是否有權限存取指定選項
     * 
     * 對應 COBOL 程式的權限檢查邏輯：
     * IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE(WS-OPTION) = 'A'
     *     THEN 顯示 'No access - Admin Only option'
     * 
     * @param userType 使用者類型 ("A" = Admin, "U" = User)
     * @param optionNumber 選項編號 (1-11)
     * @return true 如果使用者有權限存取該選項
     * 
     * Requirements: 4.8
     */
    public boolean hasAccess(String userType, int optionNumber) {
        log.debug("檢查存取權限: userType={}, optionNumber={}", userType, optionNumber);
        
        // 查找指定編號的選項
        boolean hasAccess = MENU_OPTIONS.stream()
            .filter(opt -> opt.number == optionNumber)
            .findFirst()
            .map(opt -> {
                // 管理員可以存取所有選項
                if ("A".equals(userType)) {
                    return true;
                }
                // 一般使用者只能存取標記為 "U" 的選項
                // 對應 COBOL: IF CDEMO-USRTYP-USER AND CDEMO-MENU-OPT-USRTYPE = 'A'
                return "U".equals(opt.requiredUserType);
            })
            .orElse(false);  // 選項不存在時回傳 false
        
        if (!hasAccess) {
            log.warn("存取權限不足: userType={}, optionNumber={}", userType, optionNumber);
        }
        
        return hasAccess;
    }
    
    /**
     * 將內部 MenuOption 轉換為 DTO
     * 
     * @param option 內部選單選項物件
     * @return MenuOptionDto
     */
    private MenuOptionDto toDto(MenuOption option) {
        return MenuOptionDto.builder()
            .number(option.number)
            .name(option.name)
            .programName(option.programName)
            .requiredUserType(option.requiredUserType)
            .route(option.route)
            .isAvailable(option.isAvailable)
            .build();
    }
    
    /**
     * 內部選單選項類別
     * 
     * 用於定義選單選項的靜態資料
     * 對應 COBOL COMEN02Y.cpy 的資料結構
     */
    private static class MenuOption {
        final int number;              // 選項編號
        final String name;             // 選項名稱
        final String programName;      // COBOL 程式名稱
        final String requiredUserType; // 所需使用者類型 (A/U)
        final String route;            // 前端路由路徑
        final boolean isAvailable;     // 功能是否已實作
        
        MenuOption(int number, String name, String programName, 
                   String requiredUserType, String route, boolean isAvailable) {
            this.number = number;
            this.name = name;
            this.programName = programName;
            this.requiredUserType = requiredUserType;
            this.route = route;
            this.isAvailable = isAvailable;
        }
    }
}
