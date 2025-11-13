package com.itheima.springstart.schedule.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.Teacher;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, String> {
    Optional<Teacher> findByName(String name);
    Optional<Teacher> findByUserId(String userId);
    List<Teacher> findByNameContaining(String name);
}
