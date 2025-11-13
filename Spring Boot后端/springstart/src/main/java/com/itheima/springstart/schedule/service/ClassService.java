package com.itheima.springstart.schedule.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.dao.ClassDao;
import com.itheima.springstart.schedule.model.ClassEntity;
import com.itheima.springstart.schedule.repository.ClassRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ClassService {

    private final ClassRepository classRepository;
    private final ClassDao classDao;

    @Autowired
    public ClassService(ClassRepository classRepository, ClassDao classDao) {
        this.classRepository = classRepository;
        this.classDao = classDao;
    }

    // 添加班级
    @Transactional
    public ClassEntity addClass(ClassEntity classEntity) {
        // 检查ID是否已存在
        if (classRepository.existsById(classEntity.getId())) {
            throw new IllegalArgumentException("班级编号已存在：" + classEntity.getId());
        }
        // 检查名称是否已存在
        if (getClassByName(classEntity.getName()).isPresent()) {
            throw new IllegalArgumentException("班级名称已存在：" + classEntity.getName());
        }
        // 验证班级人数
        if (classEntity.getClassSize() > classEntity.getMaxClassSize()) {
            throw new IllegalArgumentException("班级人数不能大于最大人数");
        }
        log.info("新增班级: {}", classEntity);
        return classRepository.save(classEntity);
    }

    // 获取所有班级
    public List<ClassEntity> getAllClasses() {
        return classRepository.findAll();
    }

    // 根据ID获取班级
    public Optional<ClassEntity> getClassById(String id) {
        return classRepository.findById(id);
    }

    // 检查班级是否存在
    public boolean existsById(String id) {
        return classRepository.existsById(id);
    }

    // 获取班级总数
    public long getClassCount() {
        return classRepository.count();
    }

    // 更新班级信息
    @Transactional
    public ClassEntity updateClass(ClassEntity classEntity) {
        if (!classRepository.existsById(classEntity.getId())) {
            throw new IllegalArgumentException("班级不存在：" + classEntity.getId());
        }
        // 检查更新后的名称是否与其他班级冲突
        Optional<ClassEntity> existingClass = getClassByName(classEntity.getName());
        if (existingClass.isPresent() && !existingClass.get().getId().equals(classEntity.getId())) {
            throw new IllegalArgumentException("班级名称已被其他班级使用：" + classEntity.getName());
        }
        // 验证班级人数
        if (classEntity.getClassSize() > classEntity.getMaxClassSize()) {
            throw new IllegalArgumentException("班级人数不能大于最大人数");
        }
        log.info("更新班级: {}", classEntity);
        return classRepository.save(classEntity);
    }

    // 删除班级
    @Transactional
    public void deleteClass(String id) {
        if (!classRepository.existsById(id)) {
            throw new IllegalArgumentException("班级不存在：" + id);
        }
        log.info("删除班级: {}", id);
        classRepository.deleteById(id);
    }

    // 删除所有班级
    @Transactional
    public void deleteAllClasses() {
        log.warn("删除所有班级");
        classRepository.deleteAll();
    }

    // 通过专业名称查询所有班级
    public List<ClassEntity> getClassesByProfessionalName(String professionalName) {
        return classDao.findClassesByProfessionalName(professionalName);
    }

    // 通过院系名称查询所有班级
    public List<ClassEntity> getClassesByAffiliation(String affiliation) {
        return classDao.findClassesByAffiliation(affiliation);
    }

    // 通过班级名称查询班级信息
    public Optional<ClassEntity> getClassByName(String name) {
        return classDao.findClassByName(name);
    }

    // 根据入学年份查询班级
    public List<ClassEntity> getClassesByAdmissionYear(Integer admissionYear) {
        return classDao.findClassesByAdmissionYear(admissionYear);
    }

    // 根据校区查询班级
    public List<ClassEntity> getClassesByCampus(String campus) {
        return classDao.findClassesByCampus(campus);
    }

    // 查询已毕业的班级
    public List<ClassEntity> getGraduatedClasses() {
        return classDao.findGraduatedClasses();
    }

    // 根据专业编号查询班级
    public List<ClassEntity> getClassesByProfessionalId(String professionalId) {
        return classDao.findClassesByProfessionalId(professionalId);
    }

    // 搜索班级
    public List<ClassEntity> searchClasses(String keyword) {
        return classDao.searchClasses(keyword);
    }
}
