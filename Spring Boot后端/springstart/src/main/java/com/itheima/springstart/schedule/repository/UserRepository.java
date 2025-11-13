package com.itheima.springstart.schedule.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    // 可以添加自定义查询方法
}
