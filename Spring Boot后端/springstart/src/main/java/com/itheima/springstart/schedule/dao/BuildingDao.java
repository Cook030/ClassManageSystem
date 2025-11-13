package com.itheima.springstart.schedule.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.Building;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class BuildingDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 通过校区名称查找该校区的所有教学楼
    public List<Building> findBuildingsByCampus(String campus) {
        String jpql = "SELECT b FROM Building b WHERE b.campus = :campus ORDER BY b.id";
        TypedQuery<Building> query = entityManager.createQuery(jpql, Building.class);
        query.setParameter("campus", campus);
        return query.getResultList();
    }

    // 通过教学楼名称查询其信息
    public Optional<Building> findBuildingByName(String name) {
        try {
            String jpql = "SELECT b FROM Building b WHERE b.name = :name";
            TypedQuery<Building> query = entityManager.createQuery(jpql, Building.class);
            query.setParameter("name", name);
            return Optional.ofNullable(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    // 查找所有可用的教学楼
    public List<Building> findAvailableBuildings() {
        String jpql = "SELECT b FROM Building b WHERE b.available = 'Y' ORDER BY b.campus, b.name";
        return entityManager.createQuery(jpql, Building.class).getResultList();
    }

    // 根据校区和可用状态查询教学楼
    public List<Building> findBuildingsByCampusAndAvailable(String campus, String available) {
        String jpql = "SELECT b FROM Building b WHERE b.campus = :campus AND b.available = :available ORDER BY b.name";
        TypedQuery<Building> query = entityManager.createQuery(jpql, Building.class);
        query.setParameter("campus", campus);
        query.setParameter("available", available);
        return query.getResultList();
    }

    // 模糊查询教学楼
    public List<Building> searchBuildings(String keyword) {
        String jpql = "SELECT b FROM Building b WHERE b.name LIKE :keyword OR b.campus LIKE :keyword ORDER BY b.campus, b.name";
        TypedQuery<Building> query = entityManager.createQuery(jpql, Building.class);
        query.setParameter("keyword", "%" + keyword + "%");
        return query.getResultList();
    }
}
