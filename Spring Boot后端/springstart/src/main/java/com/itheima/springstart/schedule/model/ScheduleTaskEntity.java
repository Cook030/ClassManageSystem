package com.itheima.springstart.schedule.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "schedule_task")
public class ScheduleTaskEntity {

    @Id
    @NotBlank(message = "学年学期不能为空")
    @Size(max = 11, message = "学年学期长度不能超过11个字符")
    @Column(name = "academic_year_and_semester", length = 11, nullable = false)
    private String academicYearAndSemester;

    @NotBlank(message = "课程编号不能为空")
    @Size(max = 20, message = "课程编号长度不能超过20个字符")
    @Column(name = "course_id", length = 20, nullable = false)
    private String courseId;

    @Size(max = 50, message = "课程名称长度不能超过50个字符")
    @Column(name = "course_name", length = 50)
    private String courseName;

    @Size(max = 4, message = "教师工号长度不能超过4个字符")
    @Column(name = "teacher_id", length = 4)
    private String teacherId;

    @Size(max = 20, message = "任课教师长度不能超过20个字符")
    @Column(name = "teacher", length = 20)
    private String teacher;

    @Size(max = 100, message = "教学班组成长度不能超过100个字符")
    @Column(name = "teach_team", length = 100)
    private String teachTeam;

    @Size(max = 50, message = "教学班编号长度不能超过50个字符")
    @Column(name = "class_id", length = 50)
    private String classId;

    @Column(name = "credits")
    private Double credits;

    @Size(max = 50, message = "教学班名称长度不能超过50个字符")
    @Column(name = "class_name", length = 50)
    private String className;

    @Size(max = 2, message = "学时类型长度不能超过2个字符")
    @Column(name = "hour_type", length = 2)
    private String hourType;

    @Column(name = "offering_hours")
    private Integer offeringHours;

    @Column(name = "schedul_hours")
    private Integer schedulHours;

    @Column(name = "total_hours")
    private Integer totalHours;

    @Column(name = "schedul_priority")
    private Integer schedulPriority;

    @Column(name = "class_number")
    private Integer classNumber;

    @Size(max = 5, message = "课程性质长度不能超过5个字符")
    @Column(name = "course_nature", length = 5)
    private String courseNature;

    @Size(max = 5, message = "开课校区长度不能超过5个字符")
    @Column(name = "campus", length = 5)
    private String campus;

    @Size(max = 1, message = "是否外聘字段长度不能超过1个字符")
    @Column(name = "external_hire", length = 1)
    private String externalHire;

    @Size(max = 20, message = "开课院系长度不能超过20个字符")
    @Column(name = "offer_depart", length = 20)
    private String offerDepart;

    @Size(max = 20, message = "开课周学时长度不能超过20个字符")
    @Column(name = "weekly_class", length = 20)
    private String weeklyClass;

    @Column(name = "consecutive_class")
    private Integer consecutiveClass;

    @Size(max = 20, message = "指定教室类型长度不能超过20个字符")
    @Column(name = "specified_type", length = 20)
    private String specifiedType;

    @Size(max = 50, message = "指定教室长度不能超过50个字符")
    @Column(name = "specified_classroom", length = 50)
    private String specifiedClassroom;
}
