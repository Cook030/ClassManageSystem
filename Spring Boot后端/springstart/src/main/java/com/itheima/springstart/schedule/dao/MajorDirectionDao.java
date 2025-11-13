package com.itheima.springstart.schedule.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.MajorDirectionEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class MajorDirectionDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 根据名称查询方向
    public Optional<MajorDirectionEntity> findByName(String name) {
        String jpql = "SELECT m FROM MajorDirectionEntity m WHERE m.name = :name";
        TypedQuery<MajorDirectionEntity> query = entityManager.createQuery(jpql, MajorDirectionEntity.class);
        query.setParameter("name", name);
        List<MajorDirectionEntity> results = query.getResultList();
        return results.stream().findFirst();
    }

    // 根据年级查询方向
    public List<MajorDirectionEntity> findByGrade(String grade) {
        String jpql = "SELECT m FROM MajorDirectionEntity m WHERE m.grade = :grade ORDER BY m.id";
        TypedQuery<MajorDirectionEntity> query = entityManager.createQuery(jpql, MajorDirectionEntity.class);
        query.setParameter("grade", grade);
        return query.getResultList();
    }

    // 根据院系查询方向
    public List<MajorDirectionEntity> findByDepartment(String department) {
        String jpql = "SELECT m FROM MajorDirectionEntity m WHERE m.department = :department ORDER BY m.id";
        TypedQuery<MajorDirectionEntity> query = entityManager.createQuery(jpql, MajorDirectionEntity.class);
        query.setParameter("department", department);
        return query.getResultList();
    }

    // 根据专业ID查询方向
    public List<MajorDirectionEntity> findByMajorId(String majorId) {
        String jpql = "SELECT m FROM MajorDirectionEntity m WHERE m.majorId = :majorId ORDER BY m.id";
        TypedQuery<MajorDirectionEntity> query = entityManager.createQuery(jpql, MajorDirectionEntity.class);
        query.setParameter("majorId", majorId);
        return query.getResultList();
    }

    // 根据专业名称查询方向
    public List<MajorDirectionEntity> findByMajorName(String majorName) {
        String jpql = "SELECT m FROM MajorDirectionEntity m WHERE m.majorName = :majorName ORDER BY m.id";
        TypedQuery<MajorDirectionEntity> query = entityManager.createQuery(jpql, MajorDirectionEntity.class);
        query.setParameter("majorName", majorName);
        return query.getResultList();
    }

    // 模糊搜索方向
    public List<MajorDirectionEntity> searchDirections(String keyword) {
        String jpql = "SELECT m FROM MajorDirectionEntity m WHERE m.name LIKE :keyword OR m.department LIKE :keyword OR m.majorName LIKE :keyword ORDER BY m.id";
        TypedQuery<MajorDirectionEntity> query = entityManager.createQuery(jpql, MajorDirectionEntity.class);
        query.setParameter("keyword", "%" + keyword + "%");
        return query.getResultList();
    }
}
