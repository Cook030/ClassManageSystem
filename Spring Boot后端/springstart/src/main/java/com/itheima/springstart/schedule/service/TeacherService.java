package com.itheima.springstart.schedule.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.dao.TeacherDao;
import com.itheima.springstart.schedule.model.Teacher;
import com.itheima.springstart.schedule.repository.TeacherRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TeacherService {

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private TeacherDao teacherDao;

    @Transactional
    public Teacher addTeacher(Teacher teacher) {
        validateTeacher(teacher);
        if (teacherRepository.existsById(teacher.getId())) {
            throw new IllegalArgumentException("教师编号已存在：" + teacher.getId());
        }
        log.info("新增教师: {}", teacher);
        return teacherRepository.save(teacher);
    }

    @Transactional
    public List<Teacher> batchAddTeachers(List<Teacher> teachers) {
        for (Teacher teacher : teachers) {
            validateTeacher(teacher);
            if (teacherRepository.existsById(teacher.getId())) {
                throw new IllegalArgumentException("教师编号已存在：" + teacher.getId());
            }
        }
        log.info("批量新增教师, 数量: {}", teachers.size());
        return teacherRepository.saveAll(teachers);
    }

    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    public Optional<Teacher> getTeacherById(String id) {
        return teacherRepository.findById(id);
    }

    public boolean existsById(String id) {
        return teacherRepository.existsById(id);
    }

    public long getTeacherCount() {
        return teacherRepository.count();
    }

    @Transactional
    public Teacher updateTeacher(Teacher teacher) {
        validateTeacher(teacher);
        if (!teacherRepository.existsById(teacher.getId())) {
            throw new IllegalArgumentException("教师不存在：" + teacher.getId());
        }
        log.info("更新教师信息: {}", teacher);
        return teacherRepository.save(teacher);
    }

    @Transactional
    public void deleteTeacher(String id) {
        if (!teacherRepository.existsById(id)) {
            throw new IllegalArgumentException("教师不存在：" + id);
        }
        log.info("删除教师: {}", id);
        teacherRepository.deleteById(id);
    }

    @Transactional
    public void deleteAllTeachers() {
        log.info("删除所有教师");
        teacherRepository.deleteAll();
    }

    @Transactional
    public void batchDeleteTeachers(List<String> ids) {
        for (String id : ids) {
            if (!teacherRepository.existsById(id)) {
                throw new IllegalArgumentException("教师不存在：" + id);
            }
        }
        log.info("批量删除教师, 数量: {}", ids.size());
        teacherRepository.deleteAllById(ids);
    }

    public Optional<Teacher> getTeacherByName(String name) {
        return teacherDao.findTeacherByName(name);
    }

    public List<Teacher> getTeachersByUnit(String unit) {
        return teacherDao.findTeachersByUnit(unit);
    }

    public List<Teacher> getTeachersByGender(String gender) {
        return teacherDao.findTeachersByGender(gender);
    }

    public List<Teacher> getTeachersByEthnic(String ethnic) {
        return teacherDao.findTeachersByEthnic(ethnic);
    }

    public List<Teacher> getExternalTeachers() {
        return teacherDao.findExternalTeachers();
    }

    public List<Teacher> getInternalTeachers() {
        return teacherDao.findInternalTeachers();
    }

    public List<Teacher> searchTeachers(String keyword, String unit, String ethnic) {
        return teacherDao.searchTeachers(keyword, unit, ethnic);
    }

    public Map<String, Long> getTeacherStatistics() {
        return teacherDao.getTeacherStatistics();
    }

    public List<Teacher> searchTeachersByName(String name) {
        return teacherRepository.findByNameContaining(name);
    }

    private void validateTeacher(Teacher teacher) {
        if (teacher == null) {
            throw new IllegalArgumentException("教师信息不能为空");
        }

        // 教师编号验证
        if (teacher.getId() == null || !teacher.getId().matches("^[A-Za-z0-9]{4,12}$")) {
            throw new IllegalArgumentException("教师编号必须是4-12位字母或数字");
        }

        // 姓名验证
        if (teacher.getName() == null || !teacher.getName().matches("^[\\u4e00-\\u9fa5]{2,20}$")) {
            throw new IllegalArgumentException("姓名必须是2-20个汉字");
        }

        // 性别验证
        if (teacher.getGender() == null || !teacher.getGender().matches("^[男女]$")) {
            throw new IllegalArgumentException("性别只能是'男'或'女'");
        }

        // 民族验证
        if (teacher.getEthnic() == null || !teacher.getEthnic().matches("^[\\u4e00-\\u9fa5]{1,4}$")) {
            throw new IllegalArgumentException("民族必须是1-4个汉字");
        }

        // 单位验证
        if (teacher.getUnit() == null || teacher.getUnit().length() < 2 || teacher.getUnit().length() > 20) {
            throw new IllegalArgumentException("单位名称长度必须在2-20个字符之间");
        }

        // 是否外聘验证
        if (teacher.getExternal() == null || !teacher.getExternal().matches("^[YN]$")) {
            throw new IllegalArgumentException("是否外聘只能是'Y'或'N'");
        }
    }
}
