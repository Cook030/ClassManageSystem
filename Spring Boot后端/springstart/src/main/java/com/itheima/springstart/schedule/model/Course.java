package com.itheima.springstart.schedule.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "course")
public class Course {

    @Id
    @NotBlank(message = "课程编号不能为空")
    @Size(max = 20, message = "课程编号长度不能超过20个字符")
    @Column(name = "id", length = 20, nullable = false)
    private String id;

    @NotBlank(message = "课程名称不能为空")
    @Size(max = 50, message = "课程名称长度不能超过50个字符")
    @Column(name = "name", length = 50)
    private String name;

    @Size(max = 20, message = "课程类别长度不能超过20个字符")
    @Column(name = "category", length = 20)
    private String category;

    @Size(max = 20, message = "课程属性长度不能超过20个字符")
    @Column(name = "attribute", length = 20)
    private String attribute;

    @Size(max = 20, message = "课程类型长度不能超过20个字符")
    @Column(name = "type", length = 20)
    private String type;

    @Size(max = 20, message = "课程性质长度不能超过20个字符")
    @Column(name = "nature", length = 20)
    private String nature;

    @Size(max = 20, message = "开课院系长度不能超过20个字符")
    @Column(name = "offer_depart", length = 20)
    private String offerDepart;

    @Pattern(regexp = "^[YN]$", message = "启用状态只能是Y或N")
    @Column(name = "enabled", length = 1)
    private String enabled;

    @Min(value = 0, message = "总学时不能为负数")
    @Column(name = "total_hours")
    private Integer totalHours;

    @Min(value = 0, message = "理论学时不能为负数")
    @Column(name = "theoretical_hours")
    private Integer theoreticalHours;

    @Min(value = 0, message = "实验学时不能为负数")
    @Column(name = "experimental_hours")
    private Integer experimentalHours;

    @Min(value = 0, message = "上机学时不能为负数")
    @Column(name = "computer_hours")
    private Integer computerHours;

    @Min(value = 0, message = "实践学时不能为负数")
    @Column(name = "practical_hours")
    private Integer practicalHours;

    @Min(value = 0, message = "其他学时不能为负数")
    @Column(name = "other_hours")
    private Integer otherHours;

    @DecimalMin(value = "0.0", message = "学分不能为负数")
    @Column(name = "credits")
    private Double credits;

    @Min(value = 0, message = "周学时不能为负数")
    @Column(name = "weekly_hours")
    private Integer weeklyHours;

    @Pattern(regexp = "^[YN]$", message = "实践环节标志只能是Y或N")
    @Column(name = "practical_link", length = 1)
    private String practicalLink;
}
