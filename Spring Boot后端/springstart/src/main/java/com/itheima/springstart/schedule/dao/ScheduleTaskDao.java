package com.itheima.springstart.schedule.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.ScheduleTaskEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class ScheduleTaskDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 通过课程名称查询课程信息
    public List<ScheduleTaskEntity> findTasksByCourseName(String courseName) {
        String jpql = "SELECT s FROM ScheduleTaskEntity s WHERE s.courseName = :courseName ORDER BY s.academicYearAndSemester";
        TypedQuery<ScheduleTaskEntity> query = entityManager.createQuery(jpql, ScheduleTaskEntity.class);
        query.setParameter("courseName", courseName);
        return query.getResultList();
    }

    // 通过院系名称查询该院系下所有课程
    public List<ScheduleTaskEntity> findTasksByDepartment(String department) {
        String jpql = "SELECT s FROM ScheduleTaskEntity s WHERE s.offerDepart = :department ORDER BY s.academicYearAndSemester";
        TypedQuery<ScheduleTaskEntity> query = entityManager.createQuery(jpql, ScheduleTaskEntity.class);
        query.setParameter("department", department);
        return query.getResultList();
    }

    // 通过教学班名称查询该教学班的全部课程
    public List<ScheduleTaskEntity> findTasksByClassName(String className) {
        String jpql = "SELECT s FROM ScheduleTaskEntity s WHERE s.className = :className";
        TypedQuery<ScheduleTaskEntity> query = entityManager.createQuery(jpql, ScheduleTaskEntity.class);
        query.setParameter("className", className);
        return query.getResultList();
    }

    // 通过任课教师查询其教学班的全部课程
    public List<ScheduleTaskEntity> findTasksByTeacherName(String teacherName) {
        String jpql = "SELECT s FROM ScheduleTaskEntity s WHERE s.teacher = :teacherName ORDER BY s.academicYearAndSemester";
        TypedQuery<ScheduleTaskEntity> query = entityManager.createQuery(jpql, ScheduleTaskEntity.class);
        query.setParameter("teacherName", teacherName);
        return query.getResultList();
    }

    public List<ScheduleTaskEntity> findTasksByCampus(String campus) {
        String jpql = "SELECT s FROM ScheduleTaskEntity s WHERE s.campus = :campus ORDER BY s.academicYearAndSemester";
        TypedQuery<ScheduleTaskEntity> query = entityManager.createQuery(jpql, ScheduleTaskEntity.class);
        query.setParameter("campus", campus);
        return query.getResultList();
    }

    public List<ScheduleTaskEntity> findTasksByCourseNature(String courseNature) {
        String jpql = "SELECT s FROM ScheduleTaskEntity s WHERE s.courseNature = :courseNature ORDER BY s.academicYearAndSemester";
        TypedQuery<ScheduleTaskEntity> query = entityManager.createQuery(jpql, ScheduleTaskEntity.class);
        query.setParameter("courseNature", courseNature);
        return query.getResultList();
    }

    public List<ScheduleTaskEntity> searchTasks(String keyword, Integer minCredits, Integer maxCredits) {
        StringBuilder jpql = new StringBuilder("SELECT s FROM ScheduleTaskEntity s WHERE 1=1");
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            jpql.append(" AND (s.courseName LIKE :keyword OR s.teacher LIKE :keyword OR s.offerDepart LIKE :keyword)");
        }
        
        if (minCredits != null) {
            jpql.append(" AND s.credits >= :minCredits");
        }
        
        if (maxCredits != null) {
            jpql.append(" AND s.credits <= :maxCredits");
        }
        
        jpql.append(" ORDER BY s.academicYearAndSemester");
        
        TypedQuery<ScheduleTaskEntity> query = entityManager.createQuery(jpql.toString(), ScheduleTaskEntity.class);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            query.setParameter("keyword", "%" + keyword + "%");
        }
        
        if (minCredits != null) {
            query.setParameter("minCredits", minCredits);
        }
        
        if (maxCredits != null) {
            query.setParameter("maxCredits", maxCredits);
        }
        
        return query.getResultList();
    }
}
