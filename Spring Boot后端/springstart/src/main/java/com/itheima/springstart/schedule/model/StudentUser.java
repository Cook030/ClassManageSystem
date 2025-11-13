package com.itheima.springstart.schedule.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@DiscriminatorValue("student")
public class StudentUser extends User {
    
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "id", referencedColumnName = "user_id")
    private Student student;
    
    // 在保存前，将用户信息同步到学生信息
    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (student != null) {
            // 设置角色为STUDENT
            setRole("student");
            
            // 将用户ID设置为学生的userId
            student.setUserId(getId());
            
            // 将用户名同步到学生姓名
            if (getName() != null && !getName().isEmpty()) {
                student.setStudentName(getName());
            } else if (student.getStudentName() != null && !student.getStudentName().isEmpty()) {
                setName(student.getStudentName());
            }
        }
    }
    
    // 在加载后，将学生信息同步到用户信息
    @PostLoad
    public void postLoad() {
        if (student != null && student.getStudentName() != null) {
            setName(student.getStudentName());
        }
    }
    
    // 在保存后，确保学生ID与用户ID一致
    @PostPersist
    @PostUpdate
    public void postPersist() {
        if (student != null && student.getStudentId() == null) {
            student.setStudentId(getId());
        }
    }
} 