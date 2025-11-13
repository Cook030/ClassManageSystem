package com.itheima.springstart.schedule.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.ClassEntity;

@Repository
public interface ClassRepository extends JpaRepository<ClassEntity, String> {
    // JpaRepository 提供标准的 CRUD 方法
    Optional<ClassEntity> findByName(String name);
}
