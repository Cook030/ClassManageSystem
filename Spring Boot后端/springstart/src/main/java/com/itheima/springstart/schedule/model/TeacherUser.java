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
@DiscriminatorValue("teacher")
public class TeacherUser extends User {
    
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "id", referencedColumnName = "user_id")
    private Teacher teacher;
    
    // 在保存前，将用户信息同步到教师信息
    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (teacher != null) {
            // 设置角色为TEACHER
            setRole("teacher");
            
            // 将用户ID设置为教师的userId
            teacher.setUserId(getId());
            
            // 将用户名同步到教师姓名
            if (getName() != null && !getName().isEmpty()) {
                teacher.setName(getName());
            } else if (teacher.getName() != null && !teacher.getName().isEmpty()) {
                setName(teacher.getName());
            }
        }
    }
    
    // 在加载后，将教师信息同步到用户信息
    @PostLoad
    public void postLoad() {
        if (teacher != null && teacher.getName() != null) {
            setName(teacher.getName());
        }
    }
    
    // 在保存后，确保教师ID与用户ID一致
    @PostPersist
    @PostUpdate
    public void postPersist() {
        if (teacher != null && teacher.getId() == null) {
            teacher.setId(getId());
        }
    }
} 