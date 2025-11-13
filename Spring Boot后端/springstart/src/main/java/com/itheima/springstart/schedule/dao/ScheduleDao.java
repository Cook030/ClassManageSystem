package com.itheima.springstart.schedule.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.itheima.springstart.schedule.model.Schedule;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

/**
 * 课程表数据访问类
 */
@Repository
public class ScheduleDao {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * 根据教师名称查询课表
     *
     * @param teacher 教师名称
     * @return 对应的课表列表
     */
    public List<Schedule> findByTeacher(String teacher) {
        String jpql = "SELECT s FROM Schedule s WHERE s.teacher = :teacher";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("teacher", teacher);
        return query.getResultList();
    }

    /**
     * 根据班级名称查询课表
     *
     * @param className 班级名称
     * @return 对应的课表列表
     */
    public List<Schedule> findByClassName(String className) {
        String jpql = "SELECT s FROM Schedule s WHERE s.className = :className";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("className", className);
        return query.getResultList();
    }

    /**
     * 根据上课地点查询课表
     *
     * @param location 上课地点
     * @return 对应的课表列表
     */
    public List<Schedule> findByLocation(String location) {
        String jpql = "SELECT s FROM Schedule s WHERE s.location = :location";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("location", location);
        return query.getResultList();
    }

    /**
     * 根据教师名称和班级名称查询课表
     *
     * @param teacher    教师名称
     * @param className 班级名称
     * @return 对应的课表列表
     */
    public List<Schedule> findByTeacherAndClassName(String teacher, String className) {
        String jpql = "SELECT s FROM Schedule s WHERE s.teacher = :teacher AND s.className = :className";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("teacher", teacher);
        query.setParameter("className", className);
        return query.getResultList();
    }

    /**
     * 根据教师名称和上课地点查询课表
     *
     * @param teacher  教师名称
     * @param location 上课地点
     * @return 对应的课表列表
     */
    public List<Schedule> findByTeacherAndLocation(String teacher, String location) {
        String jpql = "SELECT s FROM Schedule s WHERE s.teacher = :teacher AND s.location = :location";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("teacher", teacher);
        query.setParameter("location", location);
        return query.getResultList();
    }

    /**
     * 根据班级名称和上课地点查询课表
     *
     * @param className 班级名称
     * @param location  上课地点
     * @return 对应的课表列表
     */
    public List<Schedule> findByClassNameAndLocation(String className, String location) {
        String jpql = "SELECT s FROM Schedule s WHERE s.className = :className AND s.location = :location";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("className", className);
        query.setParameter("location", location);
        return query.getResultList();
    }

    /**
     * 高级搜索课程
     *
     * @param keyword  关键字（课程名称、教师名称、班级名称）
     * @param time     上课时间
     * @param location 上课地点
     * @param week     周次
     * @return 符合条件的课程列表
     */
    public List<Schedule> searchSchedules(String keyword, String time, String location, String week) {
        StringBuilder jpql = new StringBuilder("SELECT s FROM Schedule s WHERE 1=1");
        Map<String, Object> parameters = new HashMap<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            jpql.append(" AND (s.courseName LIKE :keyword OR s.teacher LIKE :keyword OR s.className LIKE :keyword)");
            parameters.put("keyword", "%" + keyword + "%");
        }

        if (time != null && !time.trim().isEmpty()) {
            jpql.append(" AND s.time = :time");
            parameters.put("time", time);
        }

        if (location != null && !location.trim().isEmpty()) {
            jpql.append(" AND s.location = :location");
            parameters.put("location", location);
        }

        if (week != null && !week.trim().isEmpty()) {
            jpql.append(" AND s.week = :week");
            parameters.put("week", week);
        }

        TypedQuery<Schedule> query = entityManager.createQuery(jpql.toString(), Schedule.class);
        for (Map.Entry<String, Object> entry : parameters.entrySet()) {
            query.setParameter(entry.getKey(), entry.getValue());
        }

        return query.getResultList();
    }

    /**
     * 统计不同教师的数量
     *
     * @return 教师数量
     */
    public long countDistinctTeachers() {
        String jpql = "SELECT COUNT(DISTINCT s.teacher) FROM Schedule s";
        return entityManager.createQuery(jpql, Long.class).getSingleResult();
    }

    /**
     * 统计不同班级的数量
     *
     * @return 班级数量
     */
    public long countDistinctClasses() {
        String jpql = "SELECT COUNT(DISTINCT s.className) FROM Schedule s";
        return entityManager.createQuery(jpql, Long.class).getSingleResult();
    }

    /**
     * 统计不同教室的数量
     *
     * @return 教室数量
     */
    public long countDistinctLocations() {
        String jpql = "SELECT COUNT(DISTINCT s.location) FROM Schedule s";
        return entityManager.createQuery(jpql, Long.class).getSingleResult();
    }

    /**
     * 获取按星期分布的课程数量
     *
     * @return 星期分布统计
     */
    public Map<String, Long> getWeekdayDistribution() {
        String jpql = "SELECT SUBSTRING(s.time, 1, 1) as weekday, COUNT(s) as count FROM Schedule s GROUP BY weekday";
        List<Object[]> results = entityManager.createQuery(jpql, Object[].class).getResultList();
        
        Map<String, Long> distribution = new HashMap<>();
        for (Object[] result : results) {
            String weekday = (String) result[0];
            Long count = (Long) result[1];
            
            // 将数字转换为星期几
            String weekdayName;
            switch (weekday) {
                case "1": weekdayName = "周一"; break;
                case "2": weekdayName = "周二"; break;
                case "3": weekdayName = "周三"; break;
                case "4": weekdayName = "周四"; break;
                case "5": weekdayName = "周五"; break;
                case "6": weekdayName = "周六"; break;
                case "7": weekdayName = "周日"; break;
                default: weekdayName = "未知"; break;
            }
            
            distribution.put(weekdayName, count);
        }
        
        return distribution;
    }

    /**
     * 获取按节次分布的课程数量
     *
     * @return 节次分布统计
     */
    public Map<String, Long> getPeriodDistribution() {
        String jpql = "SELECT SUBSTRING(s.time, 3) as period, COUNT(s) as count FROM Schedule s GROUP BY period";
        List<Object[]> results = entityManager.createQuery(jpql, Object[].class).getResultList();
        
        Map<String, Long> distribution = new HashMap<>();
        for (Object[] result : results) {
            String period = (String) result[0];
            Long count = (Long) result[1];
            distribution.put("第" + period + "节", count);
        }
        
        return distribution;
    }

    /**
     * 查找教师冲突的课程
     *
     * @param teacher  教师名称
     * @param time     上课时间
     * @param week     周次
     * @param courseId 当前课程ID（排除自身）
     * @return 冲突的课程列表
     */
    public List<Schedule> findTeacherConflicts(String teacher, String time, String week, String courseId) {
        String jpql = "SELECT s FROM Schedule s WHERE s.teacher = :teacher AND s.time = :time " +
                "AND s.week = :week AND s.courseId != :courseId";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("teacher", teacher);
        query.setParameter("time", time);
        query.setParameter("week", week);
        query.setParameter("courseId", courseId);
        return query.getResultList();
    }

    /**
     * 查找班级冲突的课程
     *
     * @param className 班级名称
     * @param time      上课时间
     * @param week      周次
     * @param courseId  当前课程ID（排除自身）
     * @return 冲突的课程列表
     */
    public List<Schedule> findClassConflicts(String className, String time, String week, String courseId) {
        String jpql = "SELECT s FROM Schedule s WHERE s.className = :className AND s.time = :time " +
                "AND s.week = :week AND s.courseId != :courseId";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("className", className);
        query.setParameter("time", time);
        query.setParameter("week", week);
        query.setParameter("courseId", courseId);
        return query.getResultList();
    }

    /**
     * 查找教室冲突的课程
     *
     * @param location 教室位置
     * @param time     上课时间
     * @param week     周次
     * @param courseId 当前课程ID（排除自身）
     * @return 冲突的课程列表
     */
    public List<Schedule> findLocationConflicts(String location, String time, String week, String courseId) {
        String jpql = "SELECT s FROM Schedule s WHERE s.location = :location AND s.time = :time " +
                "AND s.week = :week AND s.courseId != :courseId";
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("location", location);
        query.setParameter("time", time);
        query.setParameter("week", week);
        query.setParameter("courseId", courseId);
        return query.getResultList();
    }

    /**
     * 统计指定时间段的教室使用数量
     * 
     * @param week 周次（格式：3）
     * @param weekday 星期几（1-7）
     * @param period 节次（格式：1 或 1-2）
     * @return 使用中的教室数量
     */
    public long countClassroomsInUse(String week, String weekday, String period) {
        // 构建查询条件
        StringBuilder jpql = new StringBuilder("SELECT COUNT(DISTINCT s.location) FROM Schedule s WHERE ");
        
        // 处理周次条件
        jpql.append("(");
        // 情况1：完全匹配（如week="3"）
        jpql.append("s.week = :exactWeek OR ");
        // 情况2：范围匹配（如week="1-18"包含查询的"3"）
        jpql.append("(s.week LIKE '%--%' AND :weekNum BETWEEN ");
        jpql.append("CAST(SUBSTRING(s.week, 1, LOCATE('-', s.week) - 1) AS int), ");
        jpql.append("CAST(SUBSTRING(s.week, LOCATE('-', s.week) + 1) AS int))");
        jpql.append(") ");
        
        // 处理时间条件（星期几和节次）
        jpql.append("AND s.time LIKE :timePattern");
        
        TypedQuery<Long> query = entityManager.createQuery(jpql.toString(), Long.class);
        query.setParameter("exactWeek", week);
        query.setParameter("weekNum", Integer.parseInt(week));
        query.setParameter("timePattern", weekday + "-" + period + "%");
        
        return query.getSingleResult();
    }

    /**
     * 根据周次查询课表
     *
     * @param weekNumber 周次（如：3）
     * @return 该周的课表列表
     */
    public List<Schedule> findByWeek(String weekNumber) {
        String jpql = "SELECT s FROM Schedule s WHERE s.week = :exactWeek OR " +
                "(s.week LIKE '%--%' AND :weekNum BETWEEN " +
                "CAST(SUBSTRING(s.week, 1, LOCATE('-', s.week) - 1) AS int), " +
                "CAST(SUBSTRING(s.week, LOCATE('-', s.week) + 1) AS int))";
        
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("exactWeek", weekNumber);
        query.setParameter("weekNum", Integer.parseInt(weekNumber));
        
        return query.getResultList();
    }
    
    /**
     * 根据月份查询课表（通过周次范围映射到月份）
     *
     * @param month 月份（1-12）
     * @param weekMapping 月份到周次的映射
     * @return 该月的课表列表
     */
    public List<Schedule> findByMonth(int month, Map<Integer, List<Integer>> weekMapping) {
        List<Integer> weeks = weekMapping.get(month);
        if (weeks == null || weeks.isEmpty()) {
            return List.of();
        }
        
        StringBuilder jpql = new StringBuilder("SELECT s FROM Schedule s WHERE ");
        
        // 构建周次条件
        jpql.append("(");
        for (int i = 0; i < weeks.size(); i++) {
            if (i > 0) {
                jpql.append(" OR ");
            }
            
            String weekNumber = String.valueOf(weeks.get(i));
            jpql.append("(s.week = :week").append(i).append(" OR ");
            jpql.append("(s.week LIKE '%--%' AND :weekNum").append(i).append(" BETWEEN ");
            jpql.append("CAST(SUBSTRING(s.week, 1, LOCATE('-', s.week) - 1) AS int), ");
            jpql.append("CAST(SUBSTRING(s.week, LOCATE('-', s.week) + 1) AS int)))");
        }
        jpql.append(")");
        
        TypedQuery<Schedule> query = entityManager.createQuery(jpql.toString(), Schedule.class);
        
        // 设置参数
        for (int i = 0; i < weeks.size(); i++) {
            String weekNumber = String.valueOf(weeks.get(i));
            query.setParameter("week" + i, weekNumber);
            query.setParameter("weekNum" + i, weeks.get(i));
        }
        
        return query.getResultList();
    }
    
    /**
     * 根据班级名称和周次查询课表
     *
     * @param className 班级名称
     * @param weekNumber 周次
     * @return 对应的课表列表
     */
    public List<Schedule> findByClassNameAndWeek(String className, String weekNumber) {
        String jpql = "SELECT s FROM Schedule s WHERE s.className = :className AND (s.week = :exactWeek OR " +
                "(s.week LIKE '%--%' AND :weekNum BETWEEN " +
                "CAST(SUBSTRING(s.week, 1, LOCATE('-', s.week) - 1) AS int), " +
                "CAST(SUBSTRING(s.week, LOCATE('-', s.week) + 1) AS int)))";
        
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("className", className);
        query.setParameter("exactWeek", weekNumber);
        query.setParameter("weekNum", Integer.parseInt(weekNumber));
        
        return query.getResultList();
    }
    
    /**
     * 根据班级名称和月份查询课表
     *
     * @param className 班级名称
     * @param month 月份（1-12）
     * @param weekMapping 月份到周次的映射
     * @return 对应的课表列表
     */
    public List<Schedule> findByClassNameAndMonth(String className, int month, Map<Integer, List<Integer>> weekMapping) {
        List<Integer> weeks = weekMapping.get(month);
        if (weeks == null || weeks.isEmpty()) {
            return List.of();
        }
        
        StringBuilder jpql = new StringBuilder("SELECT s FROM Schedule s WHERE s.className = :className AND (");
        
        // 构建周次条件
        for (int i = 0; i < weeks.size(); i++) {
            if (i > 0) {
                jpql.append(" OR ");
            }
            
            String weekNumber = String.valueOf(weeks.get(i));
            jpql.append("(s.week = :week").append(i).append(" OR ");
            jpql.append("(s.week LIKE '%--%' AND :weekNum").append(i).append(" BETWEEN ");
            jpql.append("CAST(SUBSTRING(s.week, 1, LOCATE('-', s.week) - 1) AS int), ");
            jpql.append("CAST(SUBSTRING(s.week, LOCATE('-', s.week) + 1) AS int)))");
        }
        jpql.append(")");
        
        TypedQuery<Schedule> query = entityManager.createQuery(jpql.toString(), Schedule.class);
        query.setParameter("className", className);
        
        // 设置参数
        for (int i = 0; i < weeks.size(); i++) {
            String weekNumber = String.valueOf(weeks.get(i));
            query.setParameter("week" + i, weekNumber);
            query.setParameter("weekNum" + i, weeks.get(i));
        }
        
        return query.getResultList();
    }
    
    /**
     * 根据教师名称和周次查询课表
     *
     * @param teacher 教师名称
     * @param weekNumber 周次
     * @return 对应的课表列表
     */
    public List<Schedule> findByTeacherAndWeek(String teacher, String weekNumber) {
        String jpql = "SELECT s FROM Schedule s WHERE s.teacher = :teacher AND (s.week = :exactWeek OR " +
                "(s.week LIKE '%--%' AND :weekNum BETWEEN " +
                "CAST(SUBSTRING(s.week, 1, LOCATE('-', s.week) - 1) AS int), " +
                "CAST(SUBSTRING(s.week, LOCATE('-', s.week) + 1) AS int)))";
        
        TypedQuery<Schedule> query = entityManager.createQuery(jpql, Schedule.class);
        query.setParameter("teacher", teacher);
        query.setParameter("exactWeek", weekNumber);
        query.setParameter("weekNum", Integer.parseInt(weekNumber));
        
        return query.getResultList();
    }
    
    /**
     * 根据教师名称和月份查询课表
     *
     * @param teacher 教师名称
     * @param month 月份（1-12）
     * @param weekMapping 月份到周次的映射
     * @return 对应的课表列表
     */
    public List<Schedule> findByTeacherAndMonth(String teacher, int month, Map<Integer, List<Integer>> weekMapping) {
        List<Integer> weeks = weekMapping.get(month);
        if (weeks == null || weeks.isEmpty()) {
            return List.of();
        }
        
        StringBuilder jpql = new StringBuilder("SELECT s FROM Schedule s WHERE s.teacher = :teacher AND (");
        
        // 构建周次条件
        for (int i = 0; i < weeks.size(); i++) {
            if (i > 0) {
                jpql.append(" OR ");
            }
            
            String weekNumber = String.valueOf(weeks.get(i));
            jpql.append("(s.week = :week").append(i).append(" OR ");
            jpql.append("(s.week LIKE '%--%' AND :weekNum").append(i).append(" BETWEEN ");
            jpql.append("CAST(SUBSTRING(s.week, 1, LOCATE('-', s.week) - 1) AS int), ");
            jpql.append("CAST(SUBSTRING(s.week, LOCATE('-', s.week) + 1) AS int)))");
        }
        jpql.append(")");
        
        TypedQuery<Schedule> query = entityManager.createQuery(jpql.toString(), Schedule.class);
        query.setParameter("teacher", teacher);
        
        // 设置参数
        for (int i = 0; i < weeks.size(); i++) {
            String weekNumber = String.valueOf(weeks.get(i));
            query.setParameter("week" + i, weekNumber);
            query.setParameter("weekNum" + i, weeks.get(i));
        }
        
        return query.getResultList();
    }
}