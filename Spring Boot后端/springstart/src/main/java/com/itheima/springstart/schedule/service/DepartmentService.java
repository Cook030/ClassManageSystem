package com.itheima.springstart.schedule.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.dao.DepartmentDao;
import com.itheima.springstart.schedule.model.Department;
import com.itheima.springstart.schedule.repository.DepartmentRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentDao departmentDao;

    @Autowired
    public DepartmentService(DepartmentRepository departmentRepository, DepartmentDao departmentDao) {
        this.departmentRepository = departmentRepository;
        this.departmentDao = departmentDao;
    }

    // 添加部门
    @Transactional
    public Department addDepartment(Department department) {
        validateDepartment(department);
        // 检查ID是否已存在
        if (departmentRepository.existsById(department.getId())) {
            throw new IllegalArgumentException("部门代码已存在：" + department.getId());
        }
        // 检查名称是否已存在
        if (getDepartmentByName(department.getName()).isPresent()) {
            throw new IllegalArgumentException("部门名称已存在：" + department.getName());
        }
        log.info("新增部门: {}", department);
        return departmentRepository.save(department);
    }

    // 获取所有部门
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    // 根据ID获取部门
    public Optional<Department> getDepartmentById(String id) {
        return departmentRepository.findById(id);
    }

    // 检查部门是否存在
    public boolean existsById(String id) {
        return departmentRepository.existsById(id);
    }

    // 获取部门总数
    public long getDepartmentCount() {
        return departmentRepository.count();
    }

    // 更新部门信息
    @Transactional
    public Department updateDepartment(Department department) {
        validateDepartment(department);
        if (!departmentRepository.existsById(department.getId())) {
            throw new IllegalArgumentException("部门不存在：" + department.getId());
        }
        // 检查更新后的名称是否与其他部门冲突
        Optional<Department> existingDepartment = getDepartmentByName(department.getName());
        if (existingDepartment.isPresent() && !existingDepartment.get().getId().equals(department.getId())) {
            throw new IllegalArgumentException("部门名称已被其他部门使用：" + department.getName());
        }
        log.info("更新部门: {}", department);
        return departmentRepository.save(department);
    }

    // 删除部门
    @Transactional
    public void deleteDepartment(String id) {
        if (!departmentRepository.existsById(id)) {
            throw new IllegalArgumentException("部门不存在：" + id);
        }
        // 检查是否有下级部门
        List<Department> subDepartments = departmentDao.findDepartmentsBySuperDepart(id);
        if (!subDepartments.isEmpty()) {
            throw new IllegalArgumentException("无法删除部门，存在下级部门");
        }
        log.info("删除部门: {}", id);
        departmentRepository.deleteById(id);
    }

    // 删除所有部门
    @Transactional
    public void deleteAllDepartments() {
        log.warn("删除所有部门");
        departmentRepository.deleteAll();
    }

    // 通过部门名称查询部门信息
    public Optional<Department> getDepartmentByName(String name) {
        return departmentDao.findDepartmentByName(name);
    }

    // 查询所有启用的部门
    public List<Department> getEnabledDepartments() {
        return departmentDao.findEnabledDepartments();
    }

    // 查询所有实体部门
    public List<Department> getEntityDepartments() {
        return departmentDao.findEntityDepartments();
    }

    // 根据部门类别查询部门
    public List<Department> getDepartmentsByTypeClass(String typeClass) {
        return departmentDao.findDepartmentsByTypeClass(typeClass);
    }

    // 根据单位办别查询部门
    public List<Department> getDepartmentsByTypeDepart(String typeDepart) {
        return departmentDao.findDepartmentsByTypeDepart(typeDepart);
    }

    // 查询所有开课院系
    public List<Department> getTeachingDepartments() {
        return departmentDao.findTeachingDepartments();
    }

    // 查询所有上课院系
    public List<Department> getLearningDepartments() {
        return departmentDao.findLearningDepartments();
    }

    // 根据上级部门查询下级部门
    public List<Department> getDepartmentsBySuperDepart(String superDepart) {
        return departmentDao.findDepartmentsBySuperDepart(superDepart);
    }

    // 搜索部门
    public List<Department> searchDepartments(String keyword) {
        return departmentDao.searchDepartments(keyword);
    }

    // 查询所有开课部门
    public List<Department> getDepartmentsWithCourse() {
        return departmentDao.findDepartmentsWithCourse();
    }

    // 查询指定类型的所有子部门
    public List<Department> getSubDepartmentsByTypeClass(String superDepart, String typeClass) {
        return departmentDao.findSubDepartmentsByTypeClass(superDepart, typeClass);
    }

    // 验证部门数据
    public void validateDepartment(Department department) {
        // 验证必填字段
        if (department.getId() == null || department.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("部门代码不能为空");
        }

        // 验证Y/N字段
        validateYNField(department.getEno(), "是否实体");
        validateYNField(department.getCourse(), "开课院系");
        validateYNField(department.getClassDept(), "上课院系");
        validateYNField(department.getUse(), "是否启用");
        validateYNField(department.getDepart(), "是否开课");

        // 验证上级部门是否存在
        if (department.getSuperDepart() != null && !department.getSuperDepart().trim().isEmpty()) {
            if (!existsById(department.getSuperDepart())) {
                throw new IllegalArgumentException("上级部门不存在：" + department.getSuperDepart());
            }
        }

        // 验证部门类型
        if (department.getTypeClass() != null && !department.getTypeClass().trim().isEmpty()) {
            validateDepartmentType(department.getTypeClass());
        }
    }

    // 验证Y/N字段
    private void validateYNField(String value, String fieldName) {
        if (value != null && !value.matches("^[YN]$")) {
            throw new IllegalArgumentException(fieldName + "字段只能是Y或N");
        }
    }

    // 验证部门类型
    private void validateDepartmentType(String typeClass) {
        List<String> validTypes = List.of("院系", "科研机构", "行政类", "设计类", "其它");
        if (!validTypes.contains(typeClass)) {
            throw new IllegalArgumentException("无效的部门类型：" + typeClass);
        }
    }
}
