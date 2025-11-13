package com.itheima.springstart.schedule.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 课程实体类
 */
@Entity
@Data
@AllArgsConstructor // 生成全参数构造方法
@NoArgsConstructor  // 生成无参数构造方法（JPA 需要）
@Table(name = "schedule") // 对应数据库中的 schdule 表
public class Schedule {

    @Id
    @NotBlank(message = "课程编号不能为空")
    @Size(max = 20, message = "课程编号长度不能超过20个字符")
    @Column(name = "course_id", length = 20, nullable = false)
    @JsonProperty("course_id")
    private String courseId; // 课程编号（主键）

    @NotBlank(message = "课程名称不能为空")
    @Size(max = 25, message = "课程名称长度不能超过25个字符")
    @Column(name = "course", length = 25, nullable = false)
    @JsonProperty("course")
    private String courseName; // 课程名称

    @NotBlank(message = "上课时间不能为空")
    @Size(max = 20, message = "上课时间长度不能超过20个字符")
    @Pattern(regexp = "^[1-7]-[1-9]|1[0-2]$", message = "上课时间格式应为'星期-节次'，如1-1表示周一第1节")
    @Column(name = "time", length = 20, nullable = false)
    @JsonProperty("time")
    private String time; // 上课时间

    @NotBlank(message = "上课地点不能为空")
    @Size(max = 25, message = "上课地点长度不能超过25个字符")
    @Column(name = "location", length = 25, nullable = false)
    @JsonProperty("location")
    private String location; // 上课地点

    @NotBlank(message = "教师名称不能为空")
    @Size(max = 25, message = "教师名称长度不能超过25个字符")
    @Column(name = "teacher", length = 25, nullable = false)
    @JsonProperty("teacher")
    private String teacher; // 教师名称

    @NotBlank(message = "周次不能为空")
    @Size(max = 20, message = "周次长度不能超过20个字符")
    @Pattern(regexp = "^([1-9]|1[0-9]|20)(-([1-9]|1[0-9]|20))?$", message = "周次格式应为'起始周-结束周'或单周，如1-16或8")
    @Column(name = "week", length = 20, nullable = false)
    @JsonProperty("week")
    private String week; // 周次

    @NotBlank(message = "班级名称不能为空")
    @Size(max = 25, message = "班级名称长度不能超过25个字符")
    @Column(name = "class", length = 25, nullable = false)
    @JsonProperty("class")
    private String className; // 班级名称
    
    // 关联到 Course 实体
    @ManyToOne
    @JoinColumn(name = "course_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Course course;
    
    // 关联到 Classroom 实体
    @ManyToOne
    @JoinColumn(name = "location", referencedColumnName = "name", insertable = false, updatable = false)
    private Classroom classroom;
    
    // 关联到 Teacher 实体
    @ManyToOne
    @JoinColumn(name = "teacher", referencedColumnName = "name", insertable = false, updatable = false)
    private Teacher teacherEntity;
    
    // 关联到 ClassEntity 实体
    @ManyToOne
    @JoinColumn(name = "class", referencedColumnName = "name", insertable = false, updatable = false)
    private ClassEntity classEntity;
    
    // 在保存前同步数据
    @Transient
    public void syncDataBeforeSave() {
        // 如果 course 不为空，同步课程信息
        if (course != null) {
            this.courseId = course.getId();
            this.courseName = course.getName();
        }
        
        // 如果 classroom 不为空，同步教室信息
        if (classroom != null) {
            this.location = classroom.getName();
        }
        
        // 如果 teacherEntity 不为空，同步教师信息
        if (teacherEntity != null) {
            this.teacher = teacherEntity.getName();
        }
        
        // 如果 classEntity 不为空，同步班级信息
        if (classEntity != null) {
            this.className = classEntity.getName();
        }
    }
}