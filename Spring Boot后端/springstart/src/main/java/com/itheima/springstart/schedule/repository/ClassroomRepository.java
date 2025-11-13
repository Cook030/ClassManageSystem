package com.itheima.springstart.schedule.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.Classroom;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, String> {
    Optional<Classroom> findByName(String name);

    @Query("SELECT DISTINCT c.building FROM Classroom c WHERE c.building IS NOT NULL ORDER BY c.building")
    List<String> findDistinctBuildings();

    List<Classroom> findByBuilding(String building);
}
