package com.itheima.springstart.schedule.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.MajorDataEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class MajorDataDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 通过专业名称查询专业信息
    public Optional<MajorDataEntity> findMajorByName(String name) {
        String jpql = "SELECT m FROM MajorDataEntity m WHERE m.name = :name";
        TypedQuery<MajorDataEntity> query = entityManager.createQuery(jpql, MajorDataEntity.class);
        query.setParameter("name", name);
        List<MajorDataEntity> results = query.getResultList();
        return results.stream().findFirst();
    }

    // 通过院系名称查询该院系下所有专业
    public List<MajorDataEntity> findMajorsByDepartment(String department) {
        String jpql = "SELECT m FROM MajorDataEntity m WHERE m.affiliatedDepartment = :department ORDER BY m.majorId";
        TypedQuery<MajorDataEntity> query = entityManager.createQuery(jpql, MajorDataEntity.class);
        query.setParameter("department", department);
        return query.getResultList();
    }

    // 根据学制查询专业
    public List<MajorDataEntity> findMajorsByStudyDuration(Integer duration) {
        String jpql = "SELECT m FROM MajorDataEntity m WHERE m.studyDuration = :duration ORDER BY m.majorId";
        TypedQuery<MajorDataEntity> query = entityManager.createQuery(jpql, MajorDataEntity.class);
        query.setParameter("duration", duration);
        return query.getResultList();
    }

    // 根据学历层次查询专业
    public List<MajorDataEntity> findMajorsByEducationLevel(String level) {
        String jpql = "SELECT m FROM MajorDataEntity m WHERE m.educationLevel = :level ORDER BY m.majorId";
        TypedQuery<MajorDataEntity> query = entityManager.createQuery(jpql, MajorDataEntity.class);
        query.setParameter("level", level);
        return query.getResultList();
    }

    // 根据专业设立状态查询专业
    public List<MajorDataEntity> findMajorsByEstablishmentStatus(String status) {
        String jpql = "SELECT m FROM MajorDataEntity m WHERE m.establishmentStatus = :status ORDER BY m.majorId";
        TypedQuery<MajorDataEntity> query = entityManager.createQuery(jpql, MajorDataEntity.class);
        query.setParameter("status", status);
        return query.getResultList();
    }

    // 模糊查询专业（支持专业名称和英文名称）
    public List<MajorDataEntity> searchMajors(String keyword) {
        String jpql = "SELECT m FROM MajorDataEntity m WHERE m.name LIKE :keyword OR m.englishName LIKE :keyword ORDER BY m.majorId";
        TypedQuery<MajorDataEntity> query = entityManager.createQuery(jpql, MajorDataEntity.class);
        query.setParameter("keyword", "%" + keyword + "%");
        return query.getResultList();
    }
}
