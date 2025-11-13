package com.itheima.springstart.schedule.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 专业数据实体类
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "major_data")
public class MajorDataEntity {

    /**
     * 专业编号
     */
    @Id
    @NotBlank(message = "专业编号不能为空")
    @Size(max = 255, message = "专业编号长度不能超过255个字符")
    @Column(name = "major_id", length = 255, nullable = false)
    private String majorId;

    /**
     * 专业名称
     */
    @Size(max = 255, message = "专业名称长度不能超过255个字符")
    @Column(name = "name", length = 255)
    private String name;

    /**
     * 专业英文名称
     */
    @Size(max = 255, message = "专业英文名称长度不能超过255个字符")
    @Column(name = "english_name", length = 255)
    private String englishName;

    /**
     * 学制
     */
    @NotNull(message = "学制不能为空")
    @Min(value = 0, message = "学制不能为负数")
    @Max(value = 10, message = "学制不能超过10年")
    @Column(name = "study_duration")
    private Integer studyDuration;

    /**
     * 专业设立状态
     */
    @Size(max = 255, message = "专业设立状态长度不能超过255个字符")
    @Column(name = "establishment_status", length = 255)
    private String establishmentStatus;

    /**
     * 所属院系
     */
    @Size(max = 255, message = "所属院系长度不能超过255个字符")
    @Column(name = "affiliated_department", length = 255)
    private String affiliatedDepartment;

    /**
     * 学历层次
     */
    @Size(max = 255, message = "学历层次长度不能超过255个字符")
    @Column(name = "education_level", length = 255)
    private String educationLevel;
}