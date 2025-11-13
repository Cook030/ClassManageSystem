package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScheduleTaskRepository extends JpaRepository<ScheduleTaskEntity, String> {
    // JpaRepository 提供标准的 CRUD 方法
}
