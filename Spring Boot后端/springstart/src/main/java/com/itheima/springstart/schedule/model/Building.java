package com.itheima.springstart.schedule.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 教学楼实体类
 */
@Entity
@Data
@AllArgsConstructor // 生成全参数构造方法
@NoArgsConstructor  // 生成无参数构造方法（JPA 需要）
@Table(name = "buildings") // 对应数据库中的 building 表
public class Building {

    @Id
    @NotBlank(message = "教学楼编号不能为空")
    @Size(max = 20, message = "教学楼编号长度不能超过20个字符")
    @Column(name = "id", length = 20, nullable = false)
    private String id; // 教学楼编号（主键）

    @NotBlank(message = "教学楼名称不能为空")
    @Size(max = 20, message = "教学楼名称长度不能超过20个字符")
    @Column(name = "name", length = 20, nullable = false)
    private String name; // 教学楼名称

    @NotBlank(message = "校区名称不能为空")
    @Size(max = 5, message = "校区名称长度不能超过5个字符")
    @Column(name = "campus", length = 5, nullable = false)
    private String campus; // 校区名称

    @NotBlank(message = "可用状态不能为空")
    @Pattern(regexp = "^[YN]$", message = "可用状态只能是Y或N")
    @Size(max = 2, message = "可用状态长度不能超过2个字符")
    @Column(name = "available", length = 2, nullable = false)
    private String available; // 可用状态（Y:可用; N:不可用）

}
