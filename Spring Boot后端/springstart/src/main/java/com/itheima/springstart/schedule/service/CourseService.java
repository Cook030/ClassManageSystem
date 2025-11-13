package com.itheima.springstart.schedule.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.dao.CourseDao;
import com.itheima.springstart.schedule.model.Course;
import com.itheima.springstart.schedule.repository.CourseRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseDao courseDao;

    @Autowired
    public CourseService(CourseRepository courseRepository, CourseDao courseDao) {
        this.courseRepository = courseRepository;
        this.courseDao = courseDao;
    }

    // 添加课程
    @Transactional
    public Course addCourse(Course course) {
        // 检查ID是否已存在
        if (courseRepository.existsById(course.getId())) {
            throw new IllegalArgumentException("课程编号已存在：" + course.getId());
        }
        // 检查名称是否已存在
        if (getCourseByName(course.getName()).isPresent()) {
            throw new IllegalArgumentException("课程名称已存在：" + course.getName());
        }
        log.info("新增课程: {}", course);
        return courseRepository.save(course);
    }

    // 获取所有课程
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // 根据ID获取课程
    public Optional<Course> getCourseById(String id) {
        return courseRepository.findById(id);
    }

    // 检查课程是否存在
    public boolean existsById(String id) {
        return courseRepository.existsById(id);
    }

    // 获取课程总数
    public long getCourseCount() {
        return courseRepository.count();
    }

    // 更新课程信息
    @Transactional
    public Course updateCourse(Course course) {
        if (!courseRepository.existsById(course.getId())) {
            throw new IllegalArgumentException("课程不存在：" + course.getId());
        }
        // 检查更新后的名称是否与其他课程冲突
        Optional<Course> existingCourse = getCourseByName(course.getName());
        if (existingCourse.isPresent() && !existingCourse.get().getId().equals(course.getId())) {
            throw new IllegalArgumentException("课程名称已被其他课程使用：" + course.getName());
        }
        log.info("更新课程: {}", course);
        return courseRepository.save(course);
    }

    // 删除课程
    @Transactional
    public void deleteCourse(String id) {
        if (!courseRepository.existsById(id)) {
            throw new IllegalArgumentException("课程不存在：" + id);
        }
        log.info("删除课程: {}", id);
        courseRepository.deleteById(id);
    }

    // 删除所有课程
    @Transactional
    public void deleteAllCourses() {
        log.warn("删除所有课程");
        courseRepository.deleteAll();
    }

    // 通过课程名称查询课程信息
    public Optional<Course> getCourseByName(String name) {
        return courseDao.findCourseByName(name);
    }

    // 通过院系名称查询该院系下所有课程
    public List<Course> getCoursesByDepartment(String department) {
        return courseDao.findCoursesByDepartment(department);
    }

    // 根据课程类别查询课程
    public List<Course> getCoursesByCategory(String category) {
        return courseDao.findCoursesByCategory(category);
    }

    // 根据课程类型查询课程
    public List<Course> getCoursesByType(String type) {
        return courseDao.findCoursesByType(type);
    }

    // 根据课程性质查询课程
    public List<Course> getCoursesByNature(String nature) {
        return courseDao.findCoursesByNature(nature);
    }

    // 查询所有启用的课程
    public List<Course> getEnabledCourses() {
        return courseDao.findEnabledCourses();
    }

    // 查询纯实践环节课程
    public List<Course> getPracticalLinkCourses() {
        return courseDao.findPracticalLinkCourses();
    }

    // 根据最小学分查询课程
    public List<Course> getCoursesByMinCredits(double minCredits) {
        return courseDao.findCoursesByMinCredits(minCredits);
    }

    // 根据总学时范围查询课程
    public List<Course> getCoursesByTotalHoursRange(int minHours, int maxHours) {
        return courseDao.findCoursesByTotalHoursRange(minHours, maxHours);
    }

    // 搜索课程
    public List<Course> searchCourses(String keyword) {
        return courseDao.searchCourses(keyword);
    }

    // 验证课程学时
    public boolean validateCourseHours(Course course) {
        int totalCalculatedHours = course.getTheoreticalHours() + 
                                 course.getExperimentalHours() + 
                                 course.getComputerHours() + 
                                 course.getPracticalHours() + 
                                 course.getOtherHours();
        return totalCalculatedHours == course.getTotalHours();
    }
}
