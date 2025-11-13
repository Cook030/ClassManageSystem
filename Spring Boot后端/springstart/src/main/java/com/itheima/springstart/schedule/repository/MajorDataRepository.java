package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.MajorDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MajorDataRepository extends JpaRepository<MajorDataEntity, String> {
    // JpaRepository 提供标准的 CRUD 方法
}
