package com.carddemo.repository;

import com.carddemo.entity.UserSecurity;
import com.carddemo.entity.UserSecurity.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UserSecurityRepository
 * 
 * Spring Data JPA Repository for UserSecurity entity
 * 提供使用者安全資料的資料庫存取方法
 * 
 * 對應 COBOL 程式中的 USRSEC 檔案操作：
 * - READ FILE('USRSEC') INTO(SEC-USER-DATA)
 * - STARTBR FILE('USRSEC')
 * 
 * Requirements: 2.2
 */
@Repository
public interface UserSecurityRepository extends JpaRepository<UserSecurity, String> {
    
    /**
     * 根據使用者ID和密碼查詢使用者
     * 
     * 對應 COBOL 登入驗證邏輯：
     * READ FILE('USRSEC') INTO(SEC-USER-DATA)
     * IF SEC-USR-ID = WS-USER-ID AND SEC-USR-PWD = WS-USER-PWD
     * 
     * 用於使用者登入驗證，同時檢查使用者ID和密碼是否匹配
     * 
     * @param secUsrId 使用者ID (最大8字元)
     * @param secUsrPwd 使用者密碼 (最大8字元)
     * @return Optional containing UserSecurity if found, empty otherwise
     * 
     * Requirements: 2.2 - 後端查詢使用者資料
     */
    Optional<UserSecurity> findBySecUsrIdAndSecUsrPwd(String secUsrId, String secUsrPwd);
    
    /**
     * 檢查使用者ID是否存在
     * 
     * 用於驗證使用者是否存在於系統中，不需要密碼驗證
     * 可用於註冊時檢查使用者ID是否已被使用，或登入時提供更精確的錯誤訊息
     * 
     * @param secUsrId 使用者ID (最大8字元)
     * @return true if user exists, false otherwise
     * 
     * Requirements: 2.2 - 後端查詢使用者資料
     */
    boolean existsBySecUsrId(String secUsrId);
    
    /**
     * 根據使用者類型查詢所有使用者，並按使用者ID排序
     * 
     * 對應 COBOL 程式中的使用者列表查詢：
     * STARTBR FILE('USRSEC') RIDFLD(SEC-USR-TYPE)
     * 
     * 用於管理功能，例如：
     * - 列出所有管理員
     * - 列出所有一般使用者
     * - 使用者管理報表
     * 
     * @param secUsrType 使用者類型 (A=Admin, U=User)
     * @return List of UserSecurity ordered by user ID
     * 
     * Requirements: 2.2 - 後端查詢使用者資料
     */
    List<UserSecurity> findBySecUsrTypeOrderBySecUsrId(UserType secUsrType);
}
