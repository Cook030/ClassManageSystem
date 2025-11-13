package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.ClassroomDao;
import com.itheima.springstart.schedule.model.Classroom;
import com.itheima.springstart.schedule.repository.ClassroomRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ClassroomService {

    private final ClassroomRepository classroomRepository;
    private final ClassroomDao classroomDao;

    @Autowired
    public ClassroomService(ClassroomRepository classroomRepository, ClassroomDao classroomDao) {
        this.classroomRepository = classroomRepository;
        this.classroomDao = classroomDao;
    }

    // 添加教室
    @Transactional
    public Classroom addClassroom(Classroom classroom) {
        // 检查ID是否已存在
        if (classroomRepository.existsById(classroom.getId())) {
            throw new IllegalArgumentException("教室编号已存在：" + classroom.getId());
        }
        // 检查名称是否已存在
        if (getClassroomByName(classroom.getName()).isPresent()) {
            throw new IllegalArgumentException("教室名称已存在：" + classroom.getName());
        }
        log.info("新增教室: {}", classroom);
        return classroomRepository.save(classroom);
    }

    // 获取所有教室
    public List<Classroom> getAllClassrooms() {
        return classroomRepository.findAll();
    }

    // 根据ID获取教室
    public Optional<Classroom> getClassroomById(String id) {
        return classroomRepository.findById(id);
    }

    // 检查教室是否存在
    public boolean existsById(String id) {
        return classroomRepository.existsById(id);
    }

    // 获取教室总数
    public long getClassroomCount() {
        return classroomRepository.count();
    }

    // 更新教室信息
    @Transactional
    public Classroom updateClassroom(Classroom classroom) {
        if (!classroomRepository.existsById(classroom.getId())) {
            throw new IllegalArgumentException("教室不存在：" + classroom.getId());
        }
        // 检查更新后的名称是否与其他教室冲突
        Optional<Classroom> existingClassroom = getClassroomByName(classroom.getName());
        if (existingClassroom.isPresent() && !existingClassroom.get().getId().equals(classroom.getId())) {
            throw new IllegalArgumentException("教室名称已被其他教室使用：" + classroom.getName());
        }
        log.info("更新教室: {}", classroom);
        return classroomRepository.save(classroom);
    }

    // 删除教室
    @Transactional
    public void deleteClassroom(String id) {
        if (!classroomRepository.existsById(id)) {
            throw new IllegalArgumentException("教室不存在：" + id);
        }
        log.info("删除教室: {}", id);
        classroomRepository.deleteById(id);
    }

    // 删除所有教室
    @Transactional
    public void deleteAllClassrooms() {
        log.warn("删除所有教室");
        classroomRepository.deleteAll();
    }

    // 通过教室名称查询教室信息
    public Optional<Classroom> getClassroomByName(String name) {
        return classroomDao.findClassroomByName(name);
    }

    // 通过教学楼名称查询该教学楼的所有教室
    public List<Classroom> getClassroomsByBuilding(String building) {
        return classroomDao.findClassroomsByBuilding(building);
    }

    // 根据校区查询教室
    public List<Classroom> getClassroomsByCampus(String campus) {
        return classroomDao.findClassroomsByCampus(campus);
    }

    // 根据教室类型查询教室
    public List<Classroom> getClassroomsByType(String classroomType) {
        return classroomDao.findClassroomsByType(classroomType);
    }

    // 查询所有可用教室
    public List<Classroom> getAvailableClassrooms() {
        return classroomDao.findAvailableClassrooms();
    }

    // 查询有空调的教室
    public List<Classroom> getClassroomsWithAirConditioning() {
        return classroomDao.findClassroomsWithAirConditioning();
    }

    // 根据管理部门查询教室
    public List<Classroom> getClassroomsByManageDepartment(String manageDepart) {
        return classroomDao.findClassroomsByManageDepartment(manageDepart);
    }

    // 根据最小容纳人数查询教室
    public List<Classroom> getClassroomsByMinCapacity(int minCapacity) {
        return classroomDao.findClassroomsByMinCapacity(minCapacity);
    }

    // 搜索教室
    public List<Classroom> searchClassrooms(String keyword) {
        return classroomDao.searchClassrooms(keyword);
    }

    public List<String> getAllBuildings() {
        return classroomRepository.findDistinctBuildings();
    }

    public List<Classroom> getRoomsByBuilding(String building) {
        return classroomRepository.findByBuilding(building);
    }
}
