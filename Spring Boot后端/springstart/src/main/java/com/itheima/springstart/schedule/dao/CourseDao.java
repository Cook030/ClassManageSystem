package com.itheima.springstart.schedule.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.Course;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class CourseDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 通过课程名称查询课程信息
    public Optional<Course> findCourseByName(String name) {
        try {
            String jpql = "SELECT c FROM Course c WHERE c.name = :name";
            TypedQuery<Course> query = entityManager.createQuery(jpql, Course.class);
            query.setParameter("name", name);
            return Optional.ofNullable(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    // 通过院系名称查询该院系下所有课程
    public List<Course> findCoursesByDepartment(String department) {
        String jpql = "SELECT c FROM Course c WHERE c.offerDepart = :department ORDER BY c.id";
        TypedQuery<Course> query = entityManager.createQuery(jpql, Course.class);
        query.setParameter("department", department);
        return query.getResultList();
    }

    // 根据课程类别查询课程
    public List<Course> findCoursesByCategory(String category) {
        String jpql = "SELECT c FROM Course c WHERE c.category = :category ORDER BY c.id";
        TypedQuery<Course> query = entityManager.createQuery(jpql, Course.class);
        query.setParameter("category", category);
        return query.getResultList();
    }

    // 根据课程类型查询课程
    public List<Course> findCoursesByType(String type) {
        String jpql = "SELECT c FROM Course c WHERE c.type = :type ORDER BY c.id";
        TypedQuery<Course> query = entityManager.createQuery(jpql, Course.class);
        query.setParameter("type", type);
        return query.getResultList();
    }

    // 根据课程性质查询课程
    public List<Course> findCoursesByNature(String nature) {
        String jpql = "SELECT c FROM Course c WHERE c.nature = :nature ORDER BY c.id";
        TypedQuery<Course> query = entityManager.createQuery(jpql, Course.class);
        query.setParameter("nature", nature);
        return query.getResultList();
    }

    // 查询所有启用的课程
    public List<Course> findEnabledCourses() {
        String jpql = "SELECT c FROM Course c WHERE c.enabled = 'Y' ORDER BY c.id";
        return entityManager.createQuery(jpql, Course.class).getResultList();
    }

    // 查询纯实践环节课程
    public List<Course> findPracticalLinkCourses() {
        String jpql = "SELECT c FROM Course c WHERE c.practicalLink = 'Y' ORDER BY c.id";
        return entityManager.createQuery(jpql, Course.class).getResultList();
    }

    // 根据最小学分查询课程
    public List<Course> findCoursesByMinCredits(double minCredits) {
        String jpql = "SELECT c FROM Course c WHERE c.credits >= :minCredits ORDER BY c.credits DESC";
        TypedQuery<Course> query = entityManager.createQuery(jpql, Course.class);
        query.setParameter("minCredits", minCredits);
        return query.getResultList();
    }

    // 根据总学时范围查询课程
    public List<Course> findCoursesByTotalHoursRange(int minHours, int maxHours) {
        String jpql = "SELECT c FROM Course c WHERE c.totalHours BETWEEN :minHours AND :maxHours ORDER BY c.totalHours";
        TypedQuery<Course> query = entityManager.createQuery(jpql, Course.class);
        query.setParameter("minHours", minHours);
        query.setParameter("maxHours", maxHours);
        return query.getResultList();
    }

    // 模糊搜索课程
    public List<Course> searchCourses(String keyword) {
        String jpql = "SELECT c FROM Course c WHERE c.name LIKE :keyword OR c.category LIKE :keyword OR c.type LIKE :keyword ORDER BY c.id";
        TypedQuery<Course> query = entityManager.createQuery(jpql, Course.class);
        query.setParameter("keyword", "%" + keyword + "%");
        return query.getResultList();
    }
}
