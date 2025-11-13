package com.itheima.springstart.schedule.dao;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.User;
import com.itheima.springstart.schedule.model.Teacher;
import com.itheima.springstart.schedule.model.Student;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class UserDao {

    @PersistenceContext
    private EntityManager entityManager;

    // 根据 id 查询用户信息（不显示密码）
    public Optional<User> findUserById(String id) {
        String jpql = """
            SELECT u FROM User u 
            WHERE u.id = :id
        """;
        TypedQuery<User> query = entityManager.createQuery(jpql, User.class);
        query.setParameter("id", id);
        List<User> result = query.getResultList();
        return result.stream().findFirst();
    }

    // 查询所有用户信息（不显示密码）
    public List<User> findAllUsers() {
        String jpql = """
            SELECT u FROM User u 
            ORDER BY u.createdAt DESC
        """;
        return entityManager.createQuery(jpql, User.class).getResultList();
    }

    // 根据姓名查询用户信息（不显示密码）
    public Optional<User> findUserByName(String name) {
        String jpql = """
            SELECT u FROM User u 
            WHERE u.name = :name
        """;
        TypedQuery<User> query = entityManager.createQuery(jpql, User.class);
        query.setParameter("name", name);
        List<User> result = query.getResultList();
        return result.stream().findFirst();
    }

    // 根据用户名查询用户信息（不显示密码）
    public Optional<User> findUserByUsername(String username) {
        String jpql = """
            SELECT u FROM User u 
            WHERE u.username = :username
        """;
        TypedQuery<User> query = entityManager.createQuery(jpql, User.class);
        query.setParameter("username", username);
        List<User> result = query.getResultList();
        return result.stream().findFirst();
    }

    // 根据角色查询用户
    public List<User> findUsersByRole(String role) {
        String jpql = """
            SELECT u FROM User u 
            WHERE u.role = :role 
            ORDER BY u.createdAt DESC
        """;
        TypedQuery<User> query = entityManager.createQuery(jpql, User.class);
        query.setParameter("role", role);
        return query.getResultList();
    }

    // 查询锁定的用户
    public List<User> findLockedUsers() {
        String jpql = """
            SELECT u FROM User u 
            WHERE u.accountLocked = true 
            ORDER BY u.lastLoginTime DESC
        """;
        return entityManager.createQuery(jpql, User.class).getResultList();
    }

    // 查询最近活跃的用户
    public List<User> findRecentlyActiveUsers(int days) {
        String jpql = """
            SELECT u FROM User u 
            WHERE u.lastLoginTime >= :cutoffDate 
            ORDER BY u.lastLoginTime DESC
        """;
        TypedQuery<User> query = entityManager.createQuery(jpql, User.class);
        query.setParameter("cutoffDate", LocalDateTime.now().minusDays(days));
        return query.getResultList();
    }

    // 高级搜索用户
    public List<User> searchUsers(String keyword, String role, Boolean enabled) {
        StringBuilder jpql = new StringBuilder("SELECT u FROM User u WHERE 1=1");
        Map<String, Object> parameters = new HashMap<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            jpql.append(" AND (u.name LIKE :keyword OR u.id LIKE :keyword OR u.username LIKE :keyword)");
            parameters.put("keyword", "%" + keyword + "%");
        }
        
        if (role != null && !role.trim().isEmpty()) {
            jpql.append(" AND u.role = :role");
            parameters.put("role", role);
        }
        
        if (enabled != null) {
            jpql.append(" AND u.enabled = :enabled");
            parameters.put("enabled", enabled);
        }
        
        jpql.append(" ORDER BY u.createdAt DESC");
        
        TypedQuery<User> query = entityManager.createQuery(jpql.toString(), User.class);
        parameters.forEach(query::setParameter);
        
        return query.getResultList();
    }

    // 获取用户统计信息
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总用户数
        String countJpql = "SELECT COUNT(u) FROM User u";
        Long totalCount = entityManager.createQuery(countJpql, Long.class).getSingleResult();
        statistics.put("totalUsers", totalCount);
        
        // 按角色统计
        String roleJpql = """
            SELECT u.role, COUNT(u) 
            FROM User u 
            GROUP BY u.role
        """;
        List<Object[]> roleStats = entityManager.createQuery(roleJpql).getResultList();
        roleStats.forEach(stat -> statistics.put("role_" + stat[0], (Long) stat[1]));
        
        // 锁定用户数
        String lockedJpql = "SELECT COUNT(u) FROM User u WHERE u.accountLocked = true";
        Long lockedCount = entityManager.createQuery(lockedJpql, Long.class).getSingleResult();
        statistics.put("lockedUsers", lockedCount);
        
        // 最近30天活跃用户数
        String activeJpql = """
            SELECT COUNT(u) FROM User u 
            WHERE u.lastLoginTime >= :cutoffDate
        """;
        TypedQuery<Long> activeQuery = entityManager.createQuery(activeJpql, Long.class);
        activeQuery.setParameter("cutoffDate", LocalDateTime.now().minusDays(30));
        Long activeCount = activeQuery.getSingleResult();
        statistics.put("activeUsers30Days", activeCount);
        
        return statistics;
    }

    // 查询不活跃的用户
    public List<User> findInactiveUsers(int days) {
        String jpql = """
            SELECT u FROM User u 
            WHERE u.lastLoginTime < :cutoffDate OR u.lastLoginTime IS NULL 
            ORDER BY u.lastLoginTime DESC NULLS LAST
        """;
        TypedQuery<User> query = entityManager.createQuery(jpql, User.class);
        query.setParameter("cutoffDate", LocalDateTime.now().minusDays(days));
        return query.getResultList();
    }

    // 查询登录尝试次数过多的用户
    public List<User> findUsersWithHighLoginAttempts(int threshold) {
        String jpql = """
            SELECT u FROM User u 
            WHERE u.loginAttempts >= :threshold 
            ORDER BY u.loginAttempts DESC
        """;
        TypedQuery<User> query = entityManager.createQuery(jpql, User.class);
        query.setParameter("threshold", threshold);
        return query.getResultList();
    }
    
    // 查询教师信息
    public Optional<Teacher> findTeacherById(String id) {
        String jpql = """
            SELECT t FROM Teacher t 
            WHERE t.id = :id
        """;
        TypedQuery<Teacher> query = entityManager.createQuery(jpql, Teacher.class);
        query.setParameter("id", id);
        List<Teacher> result = query.getResultList();
        return result.stream().findFirst();
    }
    
    // 查询学生信息
    public Optional<Student> findStudentById(String id) {
        String jpql = """
            SELECT s FROM Student s 
            WHERE s.studentId = :id
        """;
        TypedQuery<Student> query = entityManager.createQuery(jpql, Student.class);
        query.setParameter("id", id);
        List<Student> result = query.getResultList();
        return result.stream().findFirst();
    }
    
    // 根据用户ID查询教师信息
    public Optional<Teacher> findTeacherByUserId(String userId) {
        String jpql = """
            SELECT t FROM Teacher t 
            WHERE t.userId = :userId
        """;
        TypedQuery<Teacher> query = entityManager.createQuery(jpql, Teacher.class);
        query.setParameter("userId", userId);
        List<Teacher> result = query.getResultList();
        return result.stream().findFirst();
    }
    
    // 根据用户ID查询学生信息
    public Optional<Student> findStudentByUserId(String userId) {
        String jpql = """
            SELECT s FROM Student s 
            WHERE s.studentId = :userId
        """;
        TypedQuery<Student> query = entityManager.createQuery(jpql, Student.class);
        query.setParameter("userId", userId);
        List<Student> result = query.getResultList();
        return result.stream().findFirst();
    }
}