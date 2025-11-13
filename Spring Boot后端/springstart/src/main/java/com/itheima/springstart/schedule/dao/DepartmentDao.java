package com.itheima.springstart.schedule.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.Department;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class DepartmentDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 通过部门名称查询部门信息
    public Optional<Department> findDepartmentByName(String name) {
        try {
            String jpql = "SELECT d FROM Department d WHERE d.name = :name";
            TypedQuery<Department> query = entityManager.createQuery(jpql, Department.class);
            query.setParameter("name", name);
            return Optional.ofNullable(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    // 查询所有启用的部门
    public List<Department> findEnabledDepartments() {
        String jpql = "SELECT d FROM Department d WHERE d.use = 'Y' ORDER BY d.typeClass, d.id";
        return entityManager.createQuery(jpql, Department.class).getResultList();
    }

    // 查询所有实体部门
    public List<Department> findEntityDepartments() {
        String jpql = "SELECT d FROM Department d WHERE d.eno = 'Y' ORDER BY d.typeClass, d.id";
        return entityManager.createQuery(jpql, Department.class).getResultList();
    }

    // 根据部门类别查询部门
    public List<Department> findDepartmentsByTypeClass(String typeClass) {
        String jpql = "SELECT d FROM Department d WHERE d.typeClass = :typeClass ORDER BY d.id";
        TypedQuery<Department> query = entityManager.createQuery(jpql, Department.class);
        query.setParameter("typeClass", typeClass);
        return query.getResultList();
    }

    // 根据单位办别查询部门
    public List<Department> findDepartmentsByTypeDepart(String typeDepart) {
        String jpql = "SELECT d FROM Department d WHERE d.typeDepart = :typeDepart ORDER BY d.typeClass, d.id";
        TypedQuery<Department> query = entityManager.createQuery(jpql, Department.class);
        query.setParameter("typeDepart", typeDepart);
        return query.getResultList();
    }

    // 查询所有开课院系
    public List<Department> findTeachingDepartments() {
        String jpql = "SELECT d FROM Department d WHERE d.course = 'Y' AND d.use = 'Y' ORDER BY d.typeClass, d.id";
        return entityManager.createQuery(jpql, Department.class).getResultList();
    }

    // 查询所有上课院系
    public List<Department> findLearningDepartments() {
        String jpql = "SELECT d FROM Department d WHERE d.classDept = 'Y' AND d.use = 'Y' ORDER BY d.typeClass, d.id";
        return entityManager.createQuery(jpql, Department.class).getResultList();
    }

    // 根据上级部门查询下级部门
    public List<Department> findDepartmentsBySuperDepart(String superDepart) {
        String jpql = "SELECT d FROM Department d WHERE d.superDepart = :superDepart ORDER BY d.typeClass, d.id";
        TypedQuery<Department> query = entityManager.createQuery(jpql, Department.class);
        query.setParameter("superDepart", superDepart);
        return query.getResultList();
    }

    // 查询所有开课部门
    public List<Department> findDepartmentsWithCourse() {
        String jpql = "SELECT d FROM Department d WHERE d.depart = 'Y' AND d.use = 'Y' ORDER BY d.typeClass, d.id";
        return entityManager.createQuery(jpql, Department.class).getResultList();
    }

    // 模糊搜索部门
    public List<Department> searchDepartments(String keyword) {
        String jpql = "SELECT d FROM Department d WHERE (d.name LIKE :keyword OR d.id LIKE :keyword) AND d.use = 'Y' ORDER BY d.typeClass, d.id";
        TypedQuery<Department> query = entityManager.createQuery(jpql, Department.class);
        query.setParameter("keyword", "%" + keyword + "%");
        return query.getResultList();
    }

    // 查询指定类型的所有子部门
    public List<Department> findSubDepartmentsByTypeClass(String superDepart, String typeClass) {
        String jpql = "SELECT d FROM Department d WHERE d.superDepart = :superDepart AND d.typeClass = :typeClass AND d.use = 'Y' ORDER BY d.id";
        TypedQuery<Department> query = entityManager.createQuery(jpql, Department.class);
        query.setParameter("superDepart", superDepart);
        query.setParameter("typeClass", typeClass);
        return query.getResultList();
    }
}