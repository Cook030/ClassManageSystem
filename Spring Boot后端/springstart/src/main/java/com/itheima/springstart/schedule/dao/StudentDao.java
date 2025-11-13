package com.itheima.springstart.schedule.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class StudentDao {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * 通过学生姓名查询该学生的详细信息
     */
    public List<Student> findStudentByName(String studentName) {
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new IllegalArgumentException("学生姓名不能为空");
        }

        String jpql = "SELECT s FROM Student s WHERE s.studentName = :studentName ORDER BY s.studentId";
        TypedQuery<Student> query = entityManager.createQuery(jpql, Student.class);
        query.setParameter("studentName", studentName);
        return query.getResultList();
    }

    /**
     * 通过班级查询该班级的所有学生信息
     */
    public List<Student> findStudentsByClassName(String className) {
        if (className == null || className.trim().isEmpty()) {
            throw new IllegalArgumentException("班级名称不能为空");
        }

        String jpql = "SELECT s FROM Student s WHERE s.className = :className ORDER BY s.studentId";
        TypedQuery<Student> query = entityManager.createQuery(jpql, Student.class);
        query.setParameter("className", className);
        return query.getResultList();
    }

    /**
     * 通过专业查询该专业的所有学生信息
     */
    public List<Student> findStudentsByMajor(String major) {
        if (major == null || major.trim().isEmpty()) {
            throw new IllegalArgumentException("专业名称不能为空");
        }

        String jpql = "SELECT s FROM Student s WHERE s.major = :major ORDER BY s.studentId";
        TypedQuery<Student> query = entityManager.createQuery(jpql, Student.class);
        query.setParameter("major", major);
        return query.getResultList();
    }

    /**
     * 通过院系查询该院系的所有学生信息
     */
    public List<Student> findStudentsByDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("院系名称不能为空");
        }

        String jpql = "SELECT s FROM Student s WHERE s.department = :department ORDER BY s.studentId";
        TypedQuery<Student> query = entityManager.createQuery(jpql, Student.class);
        query.setParameter("department", department);
        return query.getResultList();
    }

    /**
     * 根据关键字、院系和专业组合查询学生信息
     */
    public List<Student> searchStudents(String keyword, String department, String major) {
        StringBuilder jpql = new StringBuilder("SELECT s FROM Student s WHERE 1=1");

        if (keyword != null && !keyword.trim().isEmpty()) {
            jpql.append(" AND (s.studentName LIKE :keyword OR s.studentId LIKE :keyword)");
        }
        if (department != null && !department.trim().isEmpty()) {
            jpql.append(" AND s.department = :department");
        }
        if (major != null && !major.trim().isEmpty()) {
            jpql.append(" AND s.major = :major");
        }
        jpql.append(" ORDER BY s.studentId");

        TypedQuery<Student> query = entityManager.createQuery(jpql.toString(), Student.class);

        if (keyword != null && !keyword.trim().isEmpty()) {
            query.setParameter("keyword", "%" + keyword + "%");
        }
        if (department != null && !department.trim().isEmpty()) {
            query.setParameter("department", department);
        }
        if (major != null && !major.trim().isEmpty()) {
            query.setParameter("major", major);
        }

        return query.getResultList();
    }

}