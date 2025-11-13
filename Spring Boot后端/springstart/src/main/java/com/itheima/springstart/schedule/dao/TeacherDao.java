package com.itheima.springstart.schedule.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.Teacher;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class TeacherDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 通过教师姓名查询教师信息
    public Optional<Teacher> findTeacherByName(String name) {
        String jpql = """
            SELECT t FROM TeacherEntity t 
            WHERE t.name = :name
        """;
        TypedQuery<Teacher> query = entityManager.createQuery(jpql, Teacher.class);
        query.setParameter("name", name);
        List<Teacher> results = query.getResultList();
        return results.stream().findFirst();
    }

    // 通过单位名称查询该单位下所有教师
    public List<Teacher> findTeachersByUnit(String unit) {
        String jpql = """
            SELECT t FROM TeacherEntity t 
            WHERE t.unit = :unit 
            ORDER BY t.id
        """;
        TypedQuery<Teacher> query = entityManager.createQuery(jpql, Teacher.class);
        query.setParameter("unit", unit);
        return query.getResultList();
    }

    public List<Teacher> findTeachersByGender(String gender) {
        String jpql = """
            SELECT t FROM TeacherEntity t 
            WHERE t.gender = :gender 
            ORDER BY t.id
        """;
        TypedQuery<Teacher> query = entityManager.createQuery(jpql, Teacher.class);
        query.setParameter("gender", gender);
        return query.getResultList();
    }

    public List<Teacher> findTeachersByEthnic(String ethnic) {
        String jpql = """
            SELECT t FROM TeacherEntity t 
            WHERE t.ethnic = :ethnic 
            ORDER BY t.id
        """;
        TypedQuery<Teacher> query = entityManager.createQuery(jpql, Teacher.class);
        query.setParameter("ethnic", ethnic);
        return query.getResultList();
    }

    public List<Teacher> findExternalTeachers() {
        String jpql = """
            SELECT t FROM TeacherEntity t 
            WHERE t.external = 'Y' 
            ORDER BY t.id
        """;
        return entityManager.createQuery(jpql, Teacher.class).getResultList();
    }

    public List<Teacher> findInternalTeachers() {
        String jpql = """
            SELECT t FROM TeacherEntity t 
            WHERE t.external = 'N' 
            ORDER BY t.id
        """;
        return entityManager.createQuery(jpql, Teacher.class).getResultList();
    }

    public List<Teacher> searchTeachers(String keyword, String unit, String ethnic) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM TeacherEntity t WHERE 1=1");
        Map<String, Object> parameters = new HashMap<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            jpql.append(" AND (t.name LIKE :keyword OR t.id LIKE :keyword)");
            parameters.put("keyword", "%" + keyword + "%");
        }
        
        if (unit != null && !unit.trim().isEmpty()) {
            jpql.append(" AND t.unit = :unit");
            parameters.put("unit", unit);
        }
        
        if (ethnic != null && !ethnic.trim().isEmpty()) {
            jpql.append(" AND t.ethnic = :ethnic");
            parameters.put("ethnic", ethnic);
        }
        
        jpql.append(" ORDER BY t.id");
        
        TypedQuery<Teacher> query = entityManager.createQuery(jpql.toString(), Teacher.class);
        parameters.forEach(query::setParameter);
        
        return query.getResultList();
    }

    public Map<String, Long> getTeacherStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        
        // 总教师数
        String countJpql = "SELECT COUNT(t) FROM TeacherEntity t";
        Long totalCount = entityManager.createQuery(countJpql, Long.class).getSingleResult();
        statistics.put("totalTeachers", totalCount);
        
        // 按性别统计
        String genderJpql = """
            SELECT t.gender, COUNT(t) 
            FROM TeacherEntity t 
            GROUP BY t.gender
        """;
        List<Object[]> genderStats = entityManager.createQuery(genderJpql).getResultList();
        genderStats.forEach(stat -> statistics.put("gender_" + stat[0], (Long) stat[1]));
        
        // 按单位统计
        String unitJpql = """
            SELECT t.unit, COUNT(t) 
            FROM TeacherEntity t 
            GROUP BY t.unit
        """;
        List<Object[]> unitStats = entityManager.createQuery(unitJpql).getResultList();
        unitStats.forEach(stat -> statistics.put("unit_" + stat[0], (Long) stat[1]));
        
        // 外聘教师比例
        String externalJpql = """
            SELECT t.external, COUNT(t) 
            FROM TeacherEntity t 
            GROUP BY t.external
        """;
        List<Object[]> externalStats = entityManager.createQuery(externalJpql).getResultList();
        externalStats.forEach(stat -> statistics.put("external_" + stat[0], (Long) stat[1]));
        
        return statistics;
    }
}
