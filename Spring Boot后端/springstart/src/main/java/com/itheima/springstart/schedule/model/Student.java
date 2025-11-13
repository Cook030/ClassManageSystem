package com.itheima.springstart.schedule.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor // 生成全参数构造方法
@NoArgsConstructor  // 生成无参数构造方法（JPA 需要）
@Table(name = "students") // 对应数据库中的 student 表
public class Student {

    @Id
    @Column(name = "student_id", length = 255, nullable = false)
    private String studentId; // 学生编号（主键）

    @NotBlank(message = "学生姓名不能为空")
    @Size(max = 255, message = "学生姓名长度不能超过255个字符")
    @Column(name = "student_name", length = 255)
    private String studentName; // 学生姓名

    @NotBlank(message = "性别不能为空")
    @Size(max = 255, message = "性别长度不能超过255个字符")
    @Column(name = "gender", length = 255)
    private String gender; // 性别

    @NotBlank(message = "班级不能为空")
    @Size(max = 255, message = "班级长度不能超过255个字符")
    @Column(name = "class", length = 255)
    private String className; // 班级

    @NotBlank(message = "专业不能为空")
    @Size(max = 255, message = "专业长度不能超过255个字符")
    @Column(name = "major", length = 255)
    private String major; // 专业

    @NotBlank(message = "专业方向不能为空")
    @Size(max = 255, message = "专业方向长度不能超过255个字符")
    @Column(name = "major_direction", length = 255)
    private String majorDirection; // 专业方向

    @NotBlank(message = "所属院系不能为空")
    @Size(max = 255, message = "院系名称长度不能超过255个字符")
    @Column(name = "department", length = 255)
    private String department; // 所属院系
    
    @Column(name = "user_id", length = 25)
    private String userId; // 关联的用户ID
}
