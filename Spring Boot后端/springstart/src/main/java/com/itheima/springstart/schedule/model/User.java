package com.itheima.springstart.schedule.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Data
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)
public abstract class User {

    @Id
    @NotBlank(message = "用户ID不能为空")
    @Size(min = 4, max = 25, message = "用户ID长度必须在4-25个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户ID只能包含字母、数字和下划线")
    @Column(name = "id", length = 25, nullable = false, unique = true)
    private String id;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 255, message = "用户名长度必须在2-255个字符之间")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z0-9_]+$", message = "用户名只能包含中文、字母、数字和下划线")
    @Column(name = "username", length = 255, nullable = false)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 255, message = "密码长度必须在8-255个字符之间")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$", message = "密码必须包含字母和数字，且长度不少于8位")
    @Column(name = "password", length = 255, nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "^(ADMIN|TEACHER|STUDENT)$", message = "角色必须是ADMIN、TEACHER或STUDENT之一")
    @Column(name = "role", length = 20, nullable = false)
    private String role; // ADMIN, TEACHER, STUDENT

    @Column(name = "name", length = 50)
    private String name; // 用户真实姓名

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true; // 账号是否启用

    @Column(name = "account_locked", nullable = false)
    private boolean accountLocked = false; // 账号是否锁定

    @Column(name = "login_attempts", nullable = false)
    private int loginAttempts = 0; // 登录尝试次数

    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime; // 最后登录时间

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now(); // 创建时间

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now(); // 更新时间
    
    // 用户类型（教师或学生）
    @Column(name = "user_type", insertable = false, updatable = false)
    private String userType;
}
