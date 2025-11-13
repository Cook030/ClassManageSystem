package com.itheima.springstart.schedule.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@Data
@AllArgsConstructor // 生成全参数构造方法
@NoArgsConstructor  // 生成无参数构造方法（JPA 需要）
@Table(name = "teachers") // 对应数据库中的 teachers 表
public class Teacher {

    @Id
    @NotBlank(message = "教师编号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{4,12}$", message = "教师编号必须是4-12位字母或数字")
    @Column(name = "id", length = 225, nullable = false)
    private String id;

    @NotBlank(message = "教师姓名不能为空")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5]{2,20}$", message = "姓名必须是2-20个汉字")
    @Column(name = "name", length = 20, nullable = false)
    private String name;

    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^[男女]$", message = "性别只能是'男'或'女'")
    @Column(name = "gender", length = 2, nullable = false)
    private String gender;

    @NotBlank(message = "民族不能为空")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5]{1,4}$", message = "民族必须是1-4个汉字")
    @Column(name = "ethnic", length = 4, nullable = false)
    private String ethnic;

    @NotBlank(message = "单位不能为空")
    @Size(min = 2, max = 20, message = "单位名称长度必须在2-20个字符之间")
    @Column(name = "unit", length = 20, nullable = false)
    private String unit;

    @NotBlank(message = "是否外聘不能为空")
    @Pattern(regexp = "^[YN]$", message = "是否外聘只能是'Y'或'N'")
    @Column(name = "external", length = 1, nullable = false)
    private String external;


    @Size(max = 50, message = "职称长度不能超过50个字符")
    @Column(name = "title", length = 50)
    private String title; // 职称

    @Size(max = 20, message = "电话号码长度不能超过20个字符")
    @Column(name = "phone", length = 20)
    private String phone; // 电话号码

    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    @Column(name = "email", length = 100)
    private String email; // 邮箱

    @Column(name = "user_id", length = 25)
    private String userId; // 关联的用户ID
} 