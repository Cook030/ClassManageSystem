package com.itheima.springstart.schedule.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.dao.ScheduleDao;
import com.itheima.springstart.schedule.model.ClassEntity;
import com.itheima.springstart.schedule.model.Classroom;
import com.itheima.springstart.schedule.model.Course;
import com.itheima.springstart.schedule.model.Schedule;
import com.itheima.springstart.schedule.model.Teacher;
import com.itheima.springstart.schedule.repository.ClassRepository;
import com.itheima.springstart.schedule.repository.ClassroomRepository;
import com.itheima.springstart.schedule.repository.CourseRepository;
import com.itheima.springstart.schedule.repository.ScheduleRepository;
import com.itheima.springstart.schedule.repository.TeacherRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * 课程表服务类
 */
@Service
@Slf4j
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private ClassroomRepository classroomRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private ClassRepository classRepository;
    
    @Autowired
    private ScheduleDao scheduleDao;
    
    /**
     * 保存课程表
     * 
     * @param schedule 课程表信息
     * @return 保存后的课程表信息
     */
    @Transactional
    public Schedule saveSchedule(Schedule schedule) {
        log.info("保存课程表: {}", schedule);
        
        // 验证并关联课程信息
        validateAndLinkCourse(schedule);
        
        // 验证并关联教室信息
        validateAndLinkClassroom(schedule);
        
        // 验证并关联教师信息
        validateAndLinkTeacher(schedule);
        
        // 验证并关联班级信息
        validateAndLinkClass(schedule);
        
        // 同步数据
        schedule.syncDataBeforeSave();
        
        return scheduleRepository.save(schedule);
    }
    
    /**
     * 批量保存课程表
     * 
     * @param schedules 课程表列表
     * @return 保存后的课程表列表
     */
    @Transactional
    public List<Schedule> saveAllSchedules(List<Schedule> schedules) {
        log.info("批量保存课程表: {} 条记录", schedules.size());
        
        for (Schedule schedule : schedules) {
            // 验证并关联课程信息
            validateAndLinkCourse(schedule);
            
            // 验证并关联教室信息
            validateAndLinkClassroom(schedule);
            
            // 验证并关联教师信息
            validateAndLinkTeacher(schedule);
            
            // 验证并关联班级信息
            validateAndLinkClass(schedule);
            
            // 同步数据
            schedule.syncDataBeforeSave();
        }
        
        return scheduleRepository.saveAll(schedules);
    }
    
    /**
     * 根据课程编号查询课程表
     * 
     * @param courseId 课程编号
     * @return 对应的课程表信息
     */
    public Optional<Schedule> getScheduleById(String courseId) {
        log.info("根据课程编号查询课程表: {}", courseId);
        return scheduleRepository.findById(courseId);
    }
    
    /**
     * 查询所有课程表
     * 
     * @return 所有课程表列表
     */
    public List<Schedule> getAllSchedules() {
        log.info("查询所有课程表");
        return scheduleRepository.findAll();
    }
    
    /**
     * 根据课程编号删除课程表
     * 
     * @param courseId 课程编号
     */
    @Transactional
    public void deleteScheduleById(String courseId) {
        log.info("删除课程表: {}", courseId);
        scheduleRepository.deleteById(courseId);
    }
    
    /**
     * 批量删除课程表
     * 
     * @param courseIds 课程编号列表
     */
    @Transactional
    public void deleteAllSchedulesById(List<String> courseIds) {
        log.info("批量删除课程表: {} 条记录", courseIds.size());
        scheduleRepository.deleteAllById(courseIds);
    }
    
    /**
     * 根据教师名称查询课表
     * 
     * @param teacher 教师名称
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByTeacher(String teacher) {
        log.info("根据教师查询课表: {}", teacher);
        return scheduleDao.findByTeacher(teacher);
    }
    
    /**
     * 根据班级名称查询课表
     * 
     * @param className 班级名称
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByClassName(String className) {
        log.info("根据班级查询课表: {}", className);
        return scheduleDao.findByClassName(className);
    }
    
    /**
     * 根据上课地点查询课表
     * 
     * @param location 上课地点
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByLocation(String location) {
        log.info("根据地点查询课表: {}", location);
        return scheduleDao.findByLocation(location);
    }
    
    /**
     * 根据教师名称和班级名称查询课表
     * 
     * @param teacher    教师名称
     * @param className 班级名称
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByTeacherAndClassName(String teacher, String className) {
        log.info("根据教师和班级查询课表: 教师={}, 班级={}", teacher, className);
        return scheduleDao.findByTeacherAndClassName(teacher, className);
    }
    
    /**
     * 根据教师名称和上课地点查询课表
     * 
     * @param teacher  教师名称
     * @param location 上课地点
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByTeacherAndLocation(String teacher, String location) {
        log.info("根据教师和地点查询课表: 教师={}, 地点={}", teacher, location);
        return scheduleDao.findByTeacherAndLocation(teacher, location);
    }
    
    /**
     * 根据班级名称和上课地点查询课表
     * 
     * @param className 班级名称
     * @param location  上课地点
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByClassNameAndLocation(String className, String location) {
        log.info("根据班级和地点查询课表: 班级={}, 地点={}", className, location);
        return scheduleDao.findByClassNameAndLocation(className, location);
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
        log.info("高级搜索课程: keyword={}, time={}, location={}, week={}", keyword, time, location, week);
        return scheduleDao.searchSchedules(keyword, time, location, week);
    }
    
    /**
     * 获取课程统计信息
     * 
     * @return 课程统计信息
     */
    public Map<String, Object> getScheduleStatistics() {
        log.info("获取课程统计信息");
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 统计不同教师的数量
        statistics.put("teacherCount", scheduleDao.countDistinctTeachers());
        
        // 统计不同班级的数量
        statistics.put("classCount", scheduleDao.countDistinctClasses());
        
        // 统计不同教室的数量
        statistics.put("locationCount", scheduleDao.countDistinctLocations());
        
        // 获取按星期分布的课程数量
        statistics.put("weekdayDistribution", scheduleDao.getWeekdayDistribution());
        
        // 获取按节次分布的课程数量
        statistics.put("periodDistribution", scheduleDao.getPeriodDistribution());
        
        return statistics;
    }
    
    /**
     * 检查课程冲突
     * 
     * @param schedule 待检查的课程
     * @return 冲突信息
     */
    public Map<String, Object> checkScheduleConflict(Schedule schedule) {
        log.info("检查课程冲突: {}", schedule);
        
        Map<String, Object> conflictInfo = new HashMap<>();
        boolean hasConflict = false;
        
        // 检查教师冲突
        List<Schedule> teacherConflicts = scheduleDao.findTeacherConflicts(
                schedule.getTeacher(), schedule.getTime(), schedule.getWeek(), schedule.getCourseId());
        if (!teacherConflicts.isEmpty()) {
            conflictInfo.put("teacherConflict", true);
            conflictInfo.put("teacherConflictCourses", teacherConflicts);
            hasConflict = true;
        } else {
            conflictInfo.put("teacherConflict", false);
        }
        
        // 检查班级冲突
        List<Schedule> classConflicts = scheduleDao.findClassConflicts(
                schedule.getClassName(), schedule.getTime(), schedule.getWeek(), schedule.getCourseId());
        if (!classConflicts.isEmpty()) {
            conflictInfo.put("classConflict", true);
            conflictInfo.put("classConflictCourses", classConflicts);
            hasConflict = true;
        } else {
            conflictInfo.put("classConflict", false);
        }
        
        // 检查教室冲突
        List<Schedule> locationConflicts = scheduleDao.findLocationConflicts(
                schedule.getLocation(), schedule.getTime(), schedule.getWeek(), schedule.getCourseId());
        if (!locationConflicts.isEmpty()) {
            conflictInfo.put("locationConflict", true);
            conflictInfo.put("locationConflictCourses", locationConflicts);
            hasConflict = true;
        } else {
            conflictInfo.put("locationConflict", false);
        }
        
        conflictInfo.put("hasConflict", hasConflict);
        
        return conflictInfo;
    }
    
    /**
     * 验证并关联课程信息
     * 
     * @param schedule 课程表信息
     */
    private void validateAndLinkCourse(Schedule schedule) {
        if (schedule.getCourseId() != null) {
            Optional<Course> courseOpt = courseRepository.findById(schedule.getCourseId());
            if (courseOpt.isPresent()) {
                Course course = courseOpt.get();
                schedule.setCourse(course);
                schedule.setCourseName(course.getName());
            } else {
                log.warn("课程不存在: {}", schedule.getCourseId());
            }
        }
    }
    
    /**
     * 验证并关联教室信息
     * 
     * @param schedule 课程表信息
     */
    private void validateAndLinkClassroom(Schedule schedule) {
        if (schedule.getLocation() != null) {
            Optional<Classroom> classroomOpt = classroomRepository.findByName(schedule.getLocation());
            if (classroomOpt.isPresent()) {
                Classroom classroom = classroomOpt.get();
                schedule.setClassroom(classroom);
            } else {
                log.warn("教室不存在: {}", schedule.getLocation());
            }
        }
    }
    
    /**
     * 验证并关联教师信息
     * 
     * @param schedule 课程表信息
     */
    private void validateAndLinkTeacher(Schedule schedule) {
        if (schedule.getTeacher() != null) {
            Optional<Teacher> teacherOpt = teacherRepository.findByName(schedule.getTeacher());
            if (teacherOpt.isPresent()) {
                Teacher teacher = teacherOpt.get();
                schedule.setTeacherEntity(teacher);
            } else {
                log.warn("教师不存在: {}", schedule.getTeacher());
            }
        }
    }
    
    /**
     * 验证并关联班级信息
     * 
     * @param schedule 课程表信息
     */
    private void validateAndLinkClass(Schedule schedule) {
        if (schedule.getClassName() != null) {
            Optional<ClassEntity> classOpt = classRepository.findByName(schedule.getClassName());
            if (classOpt.isPresent()) {
                ClassEntity classEntity = classOpt.get();
                schedule.setClassEntity(classEntity);
            } else {
                log.warn("班级不存在: {}", schedule.getClassName());
            }
        }
    }
    
    /**
     * 获取指定时间段的教室使用数量
     * 
     * @param week 周次（示例：3）
     * @param weekday 星期几（示例：1）
     * @param period 节次（示例：1-2）
     * @return 教室使用数量
     */
    public long getClassroomUsage(String week, String weekday, String period) {
        log.info("查询教室使用情况: 周次={}, 星期={}, 节次={}", week, weekday, period);
        
        // 参数验证
        if (week == null || !week.matches("\\d+")) {
            log.error("周次参数无效: {}", week);
            throw new IllegalArgumentException("周次必须是数字，例如：3");
        }
        
        if (weekday == null || !weekday.matches("[1-7]")) {
            log.error("星期几参数无效: {}", weekday);
            throw new IllegalArgumentException("星期几必须是1-7之间的数字，例如：1表示周一");
        }
        
        if (period == null || !period.matches("\\d+(-\\d+)?")) {
            log.error("节次参数无效: {}", period);
            throw new IllegalArgumentException("节次格式不正确，例如：1 或 1-2");
        }
        
        long count = scheduleDao.countClassroomsInUse(week, weekday, period);
        log.info("第{}周星期{}第{}节有{}个教室在使用中", week, weekday, period, count);
        
        return count;
    }
    
    /**
     * 获取月份到周次的映射关系
     * 注意：这里使用的是示例映射，实际应用中应根据学校的学期安排进行配置
     * 
     * @return 月份到周次的映射
     */
    public Map<Integer, List<Integer>> getMonthToWeekMapping() {
        Map<Integer, List<Integer>> mapping = new HashMap<>();
        // 示例：2023-2024学年第一学期
        mapping.put(9, List.of(1, 2, 3, 4)); // 9月对应第1-4周
        mapping.put(10, List.of(5, 6, 7, 8)); // 10月对应第5-8周
        mapping.put(11, List.of(9, 10, 11, 12)); // 11月对应第9-12周
        mapping.put(12, List.of(13, 14, 15, 16)); // 12月对应第13-16周
        mapping.put(1, List.of(17, 18, 19, 20)); // 1月对应第17-20周
        
        // 示例：2023-2024学年第二学期
        mapping.put(2, List.of(1, 2)); // 2月对应第1-2周
        mapping.put(3, List.of(3, 4, 5, 6)); // 3月对应第3-6周
        mapping.put(4, List.of(7, 8, 9, 10)); // 4月对应第7-10周
        mapping.put(5, List.of(11, 12, 13, 14)); // 5月对应第11-14周
        mapping.put(6, List.of(15, 16, 17, 18)); // 6月对应第15-18周
        mapping.put(7, List.of(19, 20)); // 7月对应第19-20周
        
        return mapping;
    }
    
    /**
     * 根据周次查询课表
     *
     * @param weekNumber 周次
     * @return 该周的课表列表
     */
    public List<Schedule> getSchedulesByWeek(String weekNumber) {
        log.info("根据周次查询课表: 第{}周", weekNumber);
        
        // 参数验证
        if (weekNumber == null || !weekNumber.matches("\\d+")) {
            log.error("周次参数无效: {}", weekNumber);
            throw new IllegalArgumentException("周次必须是数字，例如：3");
        }
        
        return scheduleDao.findByWeek(weekNumber);
    }
    
    /**
     * 根据月份查询课表
     *
     * @param month 月份（1-12）
     * @return 该月的课表列表
     */
    public List<Schedule> getSchedulesByMonth(int month) {
        log.info("根据月份查询课表: 第{}月", month);
        
        // 参数验证
        if (month < 1 || month > 12) {
            log.error("月份参数无效: {}", month);
            throw new IllegalArgumentException("月份必须在1-12之间");
        }
        
        Map<Integer, List<Integer>> weekMapping = getMonthToWeekMapping();
        return scheduleDao.findByMonth(month, weekMapping);
    }
    
    /**
     * 根据班级名称和周次查询课表
     *
     * @param className 班级名称
     * @param weekNumber 周次
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByClassNameAndWeek(String className, String weekNumber) {
        log.info("根据班级和周次查询课表: 班级={}, 第{}周", className, weekNumber);
        
        // 参数验证
        if (className == null || className.trim().isEmpty()) {
            log.error("班级名称参数无效: {}", className);
            throw new IllegalArgumentException("班级名称不能为空");
        }
        
        if (weekNumber == null || !weekNumber.matches("\\d+")) {
            log.error("周次参数无效: {}", weekNumber);
            throw new IllegalArgumentException("周次必须是数字，例如：3");
        }
        
        return scheduleDao.findByClassNameAndWeek(className, weekNumber);
    }
    
    /**
     * 根据班级名称和月份查询课表
     *
     * @param className 班级名称
     * @param month 月份（1-12）
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByClassNameAndMonth(String className, int month) {
        log.info("根据班级和月份查询课表: 班级={}, 第{}月", className, month);
        
        // 参数验证
        if (className == null || className.trim().isEmpty()) {
            log.error("班级名称参数无效: {}", className);
            throw new IllegalArgumentException("班级名称不能为空");
        }
        
        if (month < 1 || month > 12) {
            log.error("月份参数无效: {}", month);
            throw new IllegalArgumentException("月份必须在1-12之间");
        }
        
        Map<Integer, List<Integer>> weekMapping = getMonthToWeekMapping();
        return scheduleDao.findByClassNameAndMonth(className, month, weekMapping);
    }
    
    /**
     * 根据学生姓名查询其所在班级的课表（按周次）
     *
     * @param studentName 学生姓名
     * @param weekNumber 周次
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByStudentAndWeek(String studentName, String weekNumber) {
        log.info("根据学生和周次查询课表: 学生={}, 第{}周", studentName, weekNumber);
        
        // 参数验证
        if (studentName == null || studentName.trim().isEmpty()) {
            log.error("学生姓名参数无效: {}", studentName);
            throw new IllegalArgumentException("学生姓名不能为空");
        }
        
        if (weekNumber == null || !weekNumber.matches("\\d+")) {
            log.error("周次参数无效: {}", weekNumber);
            throw new IllegalArgumentException("周次必须是数字，例如：3");
        }
        
        // 根据学生姓名查询所在班级
        // 注意：这里假设有一个方法可以根据学生姓名查询班级，实际应用中需要实现该方法
        String className = getClassNameByStudentName(studentName);
        if (className == null) {
            log.error("未找到学生{}所在的班级", studentName);
            throw new IllegalArgumentException("未找到该学生所在的班级");
        }
        
        return scheduleDao.findByClassNameAndWeek(className, weekNumber);
    }
    
    /**
     * 根据学生姓名查询其所在班级的课表（按月份）
     *
     * @param studentName 学生姓名
     * @param month 月份（1-12）
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByStudentAndMonth(String studentName, int month) {
        log.info("根据学生和月份查询课表: 学生={}, 第{}月", studentName, month);
        
        // 参数验证
        if (studentName == null || studentName.trim().isEmpty()) {
            log.error("学生姓名参数无效: {}", studentName);
            throw new IllegalArgumentException("学生姓名不能为空");
        }
        
        if (month < 1 || month > 12) {
            log.error("月份参数无效: {}", month);
            throw new IllegalArgumentException("月份必须在1-12之间");
        }
        
        // 根据学生姓名查询所在班级
        String className = getClassNameByStudentName(studentName);
        if (className == null) {
            log.error("未找到学生{}所在的班级", studentName);
            throw new IllegalArgumentException("未找到该学生所在的班级");
        }
        
        Map<Integer, List<Integer>> weekMapping = getMonthToWeekMapping();
        return scheduleDao.findByClassNameAndMonth(className, month, weekMapping);
    }
    
    /**
     * 根据教师名称和周次查询课表
     *
     * @param teacher 教师名称
     * @param weekNumber 周次
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByTeacherAndWeek(String teacher, String weekNumber) {
        log.info("根据教师和周次查询课表: 教师={}, 第{}周", teacher, weekNumber);
        
        // 参数验证
        if (teacher == null || teacher.trim().isEmpty()) {
            log.error("教师名称参数无效: {}", teacher);
            throw new IllegalArgumentException("教师名称不能为空");
        }
        
        if (weekNumber == null || !weekNumber.matches("\\d+")) {
            log.error("周次参数无效: {}", weekNumber);
            throw new IllegalArgumentException("周次必须是数字，例如：3");
        }
        
        return scheduleDao.findByTeacherAndWeek(teacher, weekNumber);
    }
    
    /**
     * 根据教师名称和月份查询课表
     *
     * @param teacher 教师名称
     * @param month 月份（1-12）
     * @return 对应的课表列表
     */
    public List<Schedule> getSchedulesByTeacherAndMonth(String teacher, int month) {
        log.info("根据教师和月份查询课表: 教师={}, 第{}月", teacher, month);
        
        // 参数验证
        if (teacher == null || teacher.trim().isEmpty()) {
            log.error("教师名称参数无效: {}", teacher);
            throw new IllegalArgumentException("教师名称不能为空");
        }
        
        if (month < 1 || month > 12) {
            log.error("月份参数无效: {}", month);
            throw new IllegalArgumentException("月份必须在1-12之间");
        }
        
        Map<Integer, List<Integer>> weekMapping = getMonthToWeekMapping();
        return scheduleDao.findByTeacherAndMonth(teacher, month, weekMapping);
    }
    
    /**
     * 根据学生姓名查询所在班级
     * 注意：这是一个示例方法，实际应用中需要根据数据库结构实现
     * 
     * @param studentName 学生姓名
     * @return 班级名称
     */
    private String getClassNameByStudentName(String studentName) {
        // 这里应该实现根据学生姓名查询班级的逻辑
        // 例如：查询学生表，获取班级ID，然后查询班级表获取班级名称
        // 由于没有具体的学生表结构，这里仅返回null作为示例
        log.warn("getClassNameByStudentName方法需要实现：根据学生姓名'{}'查询班级", studentName);
        return null;
    }
}