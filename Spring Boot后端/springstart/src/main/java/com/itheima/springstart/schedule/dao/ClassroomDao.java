package com.itheima.springstart.schedule.dao;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.model.Classroom;

@Repository
@Transactional
public class ClassroomDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 通过教室名称查询教室信息
    public Optional<Classroom> findClassroomByName(String name) {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.name = :name", Classroom.class);
        query.setParameter("name", name);
        List<Classroom> classrooms = query.getResultList();
        return classrooms.isEmpty() ? Optional.empty() : Optional.of(classrooms.get(0));
    }

    // 通过教学楼名称查询该教学楼下的所有教室
    public List<Classroom> findClassroomsByBuilding(String building) {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.building = :building", Classroom.class);
        query.setParameter("building", building);
        return query.getResultList();
    }

    // 根据校区查询教室
    public List<Classroom> findClassroomsByCampus(String campus) {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.campus = :campus ORDER BY c.id", Classroom.class);
        query.setParameter("campus", campus);
        return query.getResultList();
    }

    // 根据教室类型查询教室
    public List<Classroom> findClassroomsByType(String classroomType) {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.classroomType = :type ORDER BY c.id", Classroom.class);
        query.setParameter("type", classroomType);
        return query.getResultList();
    }

    // 查询所有可用教室
    public List<Classroom> findAvailableClassrooms() {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.inUse = 'Y' ORDER BY c.id", Classroom.class);
        return query.getResultList();
    }

    // 查询有空调的教室
    public List<Classroom> findClassroomsWithAirConditioning() {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.airCondit = 'Y' ORDER BY c.id", Classroom.class);
        return query.getResultList();
    }

    // 根据管理部门查询教室
    public List<Classroom> findClassroomsByManageDepartment(String manageDepart) {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.manageDepart = :manageDepart ORDER BY c.id", Classroom.class);
        query.setParameter("manageDepart", manageDepart);
        return query.getResultList();
    }

    // 根据最大容纳人数查询教室
    public List<Classroom> findClassroomsByMinCapacity(int minCapacity) {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.maxOccupancy >= :minCapacity ORDER BY c.id", Classroom.class);
        query.setParameter("minCapacity", minCapacity);
        return query.getResultList();
    }

    // 模糊搜索教室
    public List<Classroom> searchClassrooms(String keyword) {
        TypedQuery<Classroom> query = entityManager.createQuery(
                "SELECT c FROM Classroom c WHERE c.name LIKE :keyword OR c.building LIKE :keyword OR c.campus LIKE :keyword ORDER BY c.id", Classroom.class);
        query.setParameter("keyword", "%" + keyword + "%");
        return query.getResultList();
    }
}