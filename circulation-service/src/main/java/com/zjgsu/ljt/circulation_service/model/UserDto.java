package com.zjgsu.ljt.circulation_service.model;

import java.time.LocalDateTime;

public class UserDto {
    private String id;
    private String userId;
    private String username;  // 添加 username 字段
    private String name;
    private String role; // 用户角色：读者、管理员等
    private String email;
    private String phone;
    private Integer maxLoans; // 最大借阅数量
    private Integer currentLoans; // 当前借阅数量
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 默认构造函数
    public UserDto() {
    }

    // 更新后的全参构造函数（包含username）
    public UserDto(String id, String userId, String username, String name, String role,
                   String email, String phone, Integer maxLoans,
                   Integer currentLoans, LocalDateTime createdAt,
                   LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.name = name;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.maxLoans = maxLoans;
        this.currentLoans = currentLoans;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getter和Setter方法
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getMaxLoans() {
        return maxLoans;
    }

    public void setMaxLoans(Integer maxLoans) {
        this.maxLoans = maxLoans;
    }

    public Integer getCurrentLoans() {
        return currentLoans;
    }

    public void setCurrentLoans(Integer currentLoans) {
        this.currentLoans = currentLoans;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "UserDto{" +
                "id='" + id + '\'' +
                ", userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", name='" + name + '\'' +
                ", role='" + role + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", maxLoans=" + maxLoans +
                ", currentLoans=" + currentLoans +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}