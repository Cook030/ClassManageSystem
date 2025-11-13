package com.itheima.springstart.schedule.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Data
@Table(name = "major_direction")
public class MajorDirectionEntity {

    @Id
    @NotBlank(message = "ID不能为空")
    @Size(max = 255, message = "ID长度不能超过255个字符")
    @Column(name = "id", length = 255, nullable = false)
    private String id;

    @Size(max = 255, message = "方向名称长度不能超过255个字符")
    @Column(name = "name", length = 255)
    private String name;

    @Size(max = 255, message = "年级长度不能超过255个字符")
    @Column(name = "grade", length = 255)
    private String grade;

    @Size(max = 255, message = "所属院系长度不能超过255个字符")
    @Column(name = "department", length = 255)
    private String department;

    @Size(max = 255, message = "所属专业编号长度不能超过255个字符")
    @Column(name = "major_id", length = 255)
    private String majorId;

    @Size(max = 255, message = "所属专业名称长度不能超过255个字符")
    @Column(name = "major_name", length = 255)
    private String majorName;
}