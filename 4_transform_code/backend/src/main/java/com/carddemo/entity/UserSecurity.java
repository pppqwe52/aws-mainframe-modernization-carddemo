package com.carddemo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * UserSecurity Entity
 * 
 * 對應 COBOL USRSEC VSAM 檔案和 CSUSR01Y.cpy Copybook
 * 儲存使用者安全資訊，包含使用者ID、密碼、姓名和使用者類型
 * 
 * Requirements: 5.1, 5.2, 5.5, 5.6
 */
@Entity
@Table(name = "user_security", indexes = {
    @Index(name = "idx_user_security_type", columnList = "sec_usr_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSecurity {
    
    /**
     * 使用者ID (主鍵)
     * 對應 COBOL: SEC-USR-ID PIC X(8)
     */
    @Id
    @Column(name = "sec_usr_id", length = 8, nullable = false)
    private String secUsrId;
    
    /**
     * 使用者密碼 (BCrypt hashed)
     * 對應 COBOL: SEC-USR-PWD PIC X(8)
     * Note: In modern system, password is BCrypt hashed (60 characters)
     * Requirement: 1.4 - BCrypt password hashing with strength 12
     */
    @Column(name = "sec_usr_pwd", length = 60, nullable = false)
    private String secUsrPwd;
    
    /**
     * 使用者名字
     * 對應 COBOL: SEC-USR-FNAME PIC X(20)
     */
    @Column(name = "sec_usr_fname", length = 20)
    private String secUsrFname;
    
    /**
     * 使用者姓氏
     * 對應 COBOL: SEC-USR-LNAME PIC X(20)
     */
    @Column(name = "sec_usr_lname", length = 20)
    private String secUsrLname;
    
    /**
     * 使用者類型
     * 對應 COBOL: SEC-USR-TYPE PIC X(1)
     * A = Admin (管理員)
     * U = User (一般使用者)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "sec_usr_type", length = 1, nullable = false)
    private UserType secUsrType;
    
    /**
     * 建立時間戳記
     * 自動設定為記錄建立時的時間
     * Requirement: 5.5
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新時間戳記
     * 自動更新為記錄最後修改的時間
     * Requirement: 5.6
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * 使用者類型列舉
     * 
     * A = Admin (管理員) - 可存取所有功能
     * U = User (一般使用者) - 只能存取一般使用者功能
     */
    public enum UserType {
        /**
         * 管理員 - 擁有完整系統權限
         */
        A,
        
        /**
         * 一般使用者 - 擁有基本功能權限
         */
        U
    }
    
    /**
     * 取得使用者全名
     * 
     * @return 名字 + 姓氏的組合，如果姓氏為空則只回傳名字
     */
    public String getFullName() {
        if (secUsrLname != null && !secUsrLname.trim().isEmpty()) {
            return secUsrFname + " " + secUsrLname;
        }
        return secUsrFname;
    }
    
    /**
     * 檢查是否為管理員
     * 
     * @return true 如果使用者類型為 Admin
     */
    public boolean isAdmin() {
        return UserType.A.equals(secUsrType);
    }
    
    /**
     * 檢查是否為一般使用者
     * 
     * @return true 如果使用者類型為 User
     */
    public boolean isRegularUser() {
        return UserType.U.equals(secUsrType);
    }
}
