package com.itheima.springstart.schedule.service;
import com.itheima.springstart.schedule.dao.ScheduleTaskDao;
import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import com.itheima.springstart.schedule.repository.ScheduleTaskRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScheduleTaskService {
    @Autowired
    private ScheduleTaskRepository scheduleTaskRepository;

    @Autowired
    private ScheduleTaskDao scheduleTaskDao;

    @Transactional
    public ScheduleTaskEntity addScheduleTask(ScheduleTaskEntity scheduleTask) {
        if (scheduleTaskRepository.existsById(scheduleTask.getAcademicYearAndSemester())) {
            throw new IllegalArgumentException("排课任务已存在：" + scheduleTask.getAcademicYearAndSemester());
        }
        log.info("新增排课任务: {}", scheduleTask);
        return scheduleTaskRepository.save(scheduleTask);
    }

    // 获取所有排课任务（Read）
    public List<ScheduleTaskEntity> getAllScheduleTasks() {
        return scheduleTaskRepository.findAll();
    }

    // 根据 ID 获取排课任务（Read）
    public Optional<ScheduleTaskEntity> getScheduleTaskById(String id) {
        return scheduleTaskRepository.findById(id);
    }

    // 检查排课任务是否存在（Read）
    public boolean existsById(String id) {
        return scheduleTaskRepository.existsById(id);
    }

    // 获取排课任务总数（Read）
    public long getScheduleTaskCount() {
        return scheduleTaskRepository.count();
    }

    @Transactional
    public ScheduleTaskEntity updateScheduleTask(ScheduleTaskEntity scheduleTask) {
        if (!scheduleTaskRepository.existsById(scheduleTask.getAcademicYearAndSemester())) {
            throw new IllegalArgumentException("排课任务不存在：" + scheduleTask.getAcademicYearAndSemester());
        }
        log.info("更新排课任务: {}", scheduleTask);
        return scheduleTaskRepository.save(scheduleTask);
    }

    @Transactional
    public void deleteScheduleTask(String id) {
        if (!scheduleTaskRepository.existsById(id)) {
            throw new IllegalArgumentException("排课任务不存在：" + id);
        }
        log.info("删除排课任务: {}", id);
        scheduleTaskRepository.deleteById(id);
    }

    // 删除所有排课任务（Delete）
    public void deleteAllScheduleTasks() {
        scheduleTaskRepository.deleteAll();
    }

    // 通过课程名称查询课程信息
    public List<ScheduleTaskEntity> getTasksByCourseName(String courseName) {
        return scheduleTaskDao.findTasksByCourseName(courseName);
    }

    // 通过院系名称查询该院系下所有课程
    public List<ScheduleTaskEntity> getTasksByDepartment(String department) {
        return scheduleTaskDao.findTasksByDepartment(department);
    }

    // 通过教学班名称查询该教学班的全部课程
    public List<ScheduleTaskEntity> getTasksByClassName(String className) {
        return scheduleTaskDao.findTasksByClassName(className);
    }

    // 通过任课教师查询其教学班的全部课程
    public List<ScheduleTaskEntity> getTasksByTeacherName(String teacherName) {
        return scheduleTaskDao.findTasksByTeacherName(teacherName);
    }

    public List<ScheduleTaskEntity> getTasksByCampus(String campus) {
        return scheduleTaskDao.findTasksByCampus(campus);
    }

    public List<ScheduleTaskEntity> getTasksByCourseNature(String courseNature) {
        return scheduleTaskDao.findTasksByCourseNature(courseNature);
    }

    public List<ScheduleTaskEntity> searchTasks(String keyword, Integer minCredits, Integer maxCredits) {
        return scheduleTaskDao.searchTasks(keyword, minCredits, maxCredits);
    }

    public Map<String, Object> getTaskStatistics() {
        List<ScheduleTaskEntity> allTasks = getAllScheduleTasks();
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 总课程数
        statistics.put("totalTasks", allTasks.size());
        
        // 按校区统计
        Map<String, Long> campusStats = allTasks.stream()
                .collect(Collectors.groupingBy(ScheduleTaskEntity::getCampus, Collectors.counting()));
        statistics.put("campusDistribution", campusStats);
        
        // 按课程性质统计
        Map<String, Long> natureStats = allTasks.stream()
                .collect(Collectors.groupingBy(ScheduleTaskEntity::getCourseNature, Collectors.counting()));
        statistics.put("courseNatureDistribution", natureStats);
        
        // 学分统计
        DoubleSummaryStatistics creditStats = allTasks.stream()
                .map(ScheduleTaskEntity::getCredits)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .summaryStatistics();
        statistics.put("creditStatistics", Map.of(
                "average", creditStats.getAverage(),
                "max", creditStats.getMax(),
                "min", creditStats.getMin(),
                "total", creditStats.getSum()
        ));
        
        // 教师统计
        long teacherCount = allTasks.stream()
                .map(ScheduleTaskEntity::getTeacherId)
                .filter(Objects::nonNull)
                .distinct()
                .count();
        statistics.put("teacherCount", teacherCount);
        
        return statistics;
    }
}
