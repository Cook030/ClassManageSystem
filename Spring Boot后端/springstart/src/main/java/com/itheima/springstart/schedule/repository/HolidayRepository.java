package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, String> {

}
