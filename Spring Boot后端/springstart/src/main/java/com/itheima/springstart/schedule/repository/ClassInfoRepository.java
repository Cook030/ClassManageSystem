package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.ClassInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ClassInfoRepository extends JpaRepository<ClassInfo, String> {
    @Query("SELECT DISTINCT c.affiliation FROM ClassInfo c")
    List<String> findAllAffiliations();

    @Query("SELECT DISTINCT c.professionalName FROM ClassInfo c WHERE c.affiliation = ?1")
    List<String> findProfessionalsByAffiliation(String affiliation);

    @Query("SELECT c.name FROM ClassInfo c WHERE c.affiliation = ?1 AND c.professionalName = ?2")
    List<String> findClassNamesByAffiliationAndProfessional(String affiliation, String professionalName);
} 