package com.itheima.springstart.schedule.model;

import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Data
@Entity
@Table(name = "class")
public class ClassInfo {
    @Id
    private String id;
    private String name;
    private Integer academic;
    @Column(name = "cultivation_level")
    private String cultivationLevel;
    @Column(name = "class_category")
    private String classCategory;
    @Column(name = "ex_year")
    private Integer exYear;
    @Column(name = "gra_or_not")
    private String graOrNot;
    @Column(name = "class_size")
    private Integer classSize;
    @Column(name = "maxclass_size")
    private Integer maxclassSize;
    @Column(name = "admission_year")
    private Integer admissionYear;
    private String affiliation;
    @Column(name = "professional_id")
    private String professionalId;
    @Column(name = "professional_name")
    private String professionalName;
    private String campus;
    @Column(name = "fixed_classrooms")
    private String fixedClassrooms;
} 