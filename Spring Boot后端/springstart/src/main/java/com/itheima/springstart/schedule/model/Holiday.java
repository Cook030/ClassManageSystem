package com.itheima.springstart.schedule.model;

import java.util.Date;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "holiday")
public class Holiday {

    @Id
    @NotBlank(message = "ID不能为空")
    @Size(max = 20, message = "ID长度不能超过20个字符")
    @Column(name = "id", length = 20, nullable = false)
    private String id;

    @Column(name = "date")
    @Temporal(TemporalType.DATE)
    private Date date;

    @Size(max = 255, message = "星期几字段长度不能超过255个字符")
    @Column(name = "weekdays", length = 255)
    private String weekdays;

    @Size(max = 255, message = "课程日期字段长度不能超过255个字符")
    @Column(name = "classdays", length = 255)
    private String classdays;
}