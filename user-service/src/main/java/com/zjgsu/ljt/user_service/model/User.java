package com.zjgsu.ljt.user_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// 用户（读者）实体
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username"),
        @UniqueConstraint(columnNames = "email")
})
@EntityListeners(AuditingEntityListener.class)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "用户名不能为kong")
    @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "用户名必须是3-20位的字母、数字或下划")
    private String username;

    @Column(nullable = false)
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Column(nullable = false)
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正que")
    private String email;

    @Column(nullable = false)
    @NotBlank(message = "密码不能为空")
    private String password;

    @Column(nullable = false)
    @NotBlank(message = "手机号不能为kong")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Column(nullable = false)
    @NotNull(message = "用户类型不能为空")
    private UserType userType = UserType.READER;

    @Column(nullable = false)
    private Integer maxBorrowLimit = 5;

    @Column(nullable = false)
    private Integer currentBorrowed = 0;

    @Column(nullable = false)
    private Boolean isActive = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (userType == null) {
            userType = UserType.READER;
        }
        if (maxBorrowLimit == null) {
            maxBorrowLimit = 5;
        }
        if (currentBorrowed == null) {
            currentBorrowed = 0;
        }
        if (isActive == null) {
            isActive = true;
        }
    }

    // 用户类型枚举
    public enum UserType {
        READER,      // 读�?
        LIBRARIAN,   // 图书管理�?
        ADMIN        // 系统管理�?
    }

    // Getter和Setter方法
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public UserType getUserType() { return userType; }
    public void setUserType(UserType userType) { this.userType = userType; }

    public Integer getMaxBorrowLimit() { return maxBorrowLimit; }
    public void setMaxBorrowLimit(Integer maxBorrowLimit) { this.maxBorrowLimit = maxBorrowLimit; }

    public Integer getCurrentBorrowed() { return currentBorrowed; }
    public void setCurrentBorrowed(Integer currentBorrowed) { this.currentBorrowed = currentBorrowed; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
