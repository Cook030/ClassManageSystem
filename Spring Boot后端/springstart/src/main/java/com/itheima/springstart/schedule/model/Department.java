package com.itheima.springstart.schedule.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "department")
public class Department {

    @Id
    @NotBlank(message = "部门代码不能为空")
    @Size(max = 20, message = "部门代码长度不能超过20个字符")
    @Column(name = "id", length = 20, nullable = false)
    private String id;

    @Size(max = 20, message = "部门名称长度不能超过20个字符")
    @Column(name = "name", length = 20)
    private String name;

    @Pattern(regexp = "^[YN]$", message = "是否实体标志只能是Y或N")
    @Column(name = "eno", length = 1)
    private String eno;

    @Column(name = "date")
    @Temporal(TemporalType.DATE)
    private Date date;

    @Size(max = 20, message = "所属单位类别长度不能超过20个字符")
    @Column(name = "type_class", length = 20)
    private String typeClass;

    @Size(max = 20, message = "所属单位办别长度不能超过20个字符")
    @Column(name = "type_depart", length = 20)
    private String typeDepart;

    @Size(max = 20, message = "上级部门长度不能超过20个字符")
    @Column(name = "super_depart", length = 20)
    private String superDepart;

    @Pattern(regexp = "^[YN]$", message = "开课院系标志只能是Y或N")
    @Column(name = "course", length = 1)
    private String course;

    @Pattern(regexp = "^[YN]$", message = "上课院系标志只能是Y或N")
    @Column(name = "class", length = 1)
    private String classDept;

    @Pattern(regexp = "^[YN]$", message = "是否启用标志只能是Y或N")
    @Column(name = "use", length = 1, columnDefinition = "char(1)")
    private String use;

    @Pattern(regexp = "^[YN]$", message = "是否开课标志只能是Y或N")
    @Column(name = "depart", length = 1)
    private String depart;
}
