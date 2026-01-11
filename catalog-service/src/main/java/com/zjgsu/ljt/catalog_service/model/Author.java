package com.zjgsu.ljt.catalog_service.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

//作者实体类
@Embeddable
public class Author {
    @NotBlank(message = "作者ID不能为空")
    private String id;

    @NotBlank(message = "作者姓名不能为�?")
    private String name;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正�?")
    private String email;

    // Getter和Setter方法
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
