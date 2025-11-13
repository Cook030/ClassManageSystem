package com.itheima.springstart.schedule.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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
@Table(name = "class")
public class ClassEntity {

    @Id
    @NotBlank(message = "班级编号不能为空")
    @Size(max = 20, message = "班级编号长度不能超过20个字符")
    @Column(name = "id", length = 20, nullable = false)
    private String id;

    @NotBlank(message = "班级名称不能为空")
    @Size(max = 20, message = "班级名称长度不能超过20个字符")
    @Column(name = "name", length = 20, nullable = false)
    private String name;

    @NotNull(message = "学制不能为空")
    @Min(value = 1, message = "学制必须大于等于1")
    @Column(name = "academic", nullable = false)
    private Integer academic;

    @Size(max = 2, message = "培养层次长度不能超过2个字符")
    @Column(name = "cultivation_level", length = 2)
    private String cultivationLevel;

    @Size(max = 4, message = "班级类别长度不能超过4个字符")
    @Column(name = "class_category", length = 4)
    private String classCategory;

    @Column(name = "ex_year")
    private Integer exYear;

    @Size(max = 3, message = "毕业状态长度不能超过3个字符")
    @Pattern(regexp = "^(YES|NO)$", message = "毕业状态只能是YES或NO")
    @Column(name = "gra_or_not", length = 3)
    private String graOrNot;

    @NotNull(message = "班级人数不能为空")
    @Min(value = 1, message = "班级人数必须大于等于1")
    @Column(name = "class_size", nullable = false)
    private Integer classSize;

    @NotNull(message = "班级最大人数不能为空")
    @Min(value = 1, message = "班级最大人数必须大于等于1")
    @Column(name = "maxclass_size", nullable = false)
    private Integer maxClassSize;

    @Column(name = "admission_year")
    private Integer admissionYear;

    @Size(max = 20, message = "所属院系长度不能超过20个字符")
    @Column(name = "affiliation", length = 20)
    private String affiliation;

    @Size(max = 20, message = "专业编号长度不能超过20个字符")
    @Column(name = "professional_id", length = 20)
    private String professionalId;

    @Size(max = 20, message = "专业名称长度不能超过20个字符")
    @Column(name = "professional_name", length = 20)
    private String professionalName;

    @Size(max = 5, message = "校区长度不能超过5个字符")
    @Column(name = "campus", length = 5)
    private String campus;

    @Size(max = 50, message = "固定教室长度不能超过50个字符")
    @Column(name = "fixed_classrooms", length = 50)
    private String fixedClassrooms;
}
