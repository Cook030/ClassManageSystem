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
@Table(name = "classroom")
public class Classroom {

    @Id
    @NotBlank(message = "教室编号不能为空")
    @Size(max = 20, message = "教室编号长度不能超过20个字符")
    @Column(name = "id", length = 20, nullable = false)
    private String id;

    @NotBlank(message = "教室名称不能为空")
    @Size(max = 50, message = "教室名称长度不能超过50个字符")
    @Column(name = "name", length = 50)
    private String name;

    @NotBlank(message = "校区不能为空")
    @Size(max = 5, message = "校区长度不能超过5个字符")
    @Column(name = "campus", length = 5)
    private String campus;

    @NotBlank(message = "教学楼不能为空")
    @Size(max = 20, message = "教学楼长度不能超过20个字符")
    @Column(name = "building", length = 20)
    private String building;

    @NotNull(message = "楼层不能为空")
    @Min(value = 1, message = "楼层必须大于等于1")
    @Column(name = "floor")
    private Integer floor;

    @NotBlank(message = "教室类型不能为空")
    @Size(max = 20, message = "教室类型长度不能超过20个字符")
    @Column(name = "classroom_type", length = 20)
    private String classroomType;

    @NotNull(message = "最大容纳人数不能为空")
    @Min(value = 1, message = "最大容纳人数必须大于等于1")
    @Column(name = "max_occupancy")
    private Integer maxOccupancy;

    @NotBlank(message = "空调状态不能为空")
    @Pattern(regexp = "^[YN]$", message = "空调状态只能是Y或N")
    @Column(name = "air_condit", length = 1)
    private String airCondit;

    @NotBlank(message = "使用状态不能为空")
    @Pattern(regexp = "^[YN]$", message = "使用状态只能是Y或N")
    @Column(name = "in_use", length = 1)
    private String inUse;

    @NotBlank(message = "管理部门不能为空")
    @Size(max = 20, message = "管理部门长度不能超过20个字符")
    @Column(name = "manage_depart", length = 20)
    private String manageDepart;
}
