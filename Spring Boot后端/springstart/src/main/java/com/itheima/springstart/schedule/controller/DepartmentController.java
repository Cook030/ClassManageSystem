package com.itheima.springstart.schedule.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.itheima.springstart.schedule.model.Department;
import com.itheima.springstart.schedule.service.DepartmentExcelUploadService;
import com.itheima.springstart.schedule.service.DepartmentService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@CrossOrigin(origins = "http://localhost:8001")
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DepartmentExcelUploadService departmentExcelUploadService;

    public DepartmentController(DepartmentService departmentService, DepartmentExcelUploadService departmentExcelUploadService) {
        this.departmentService = departmentService;
        this.departmentExcelUploadService = departmentExcelUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadExcel(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        try {
            if (file.isEmpty()) {
                log.warn("上传的文件为空");
                return ResponseEntity.badRequest().body(Map.of("error", "文件为空，请上传有效的Excel文件！"));
            }
            departmentExcelUploadService.saveDepartmentsFromExcel(file);
            log.info("Excel数据已成功导入");
            response.put("message", "Excel数据已成功导入！");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Excel导入失败", e);
            response.put("error", "Excel导入失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<?> addDepartment(@Valid @RequestBody Department department) {
        try {
            Department savedDepartment = departmentService.addDepartment(department);
            log.info("部门已成功添加: {}", savedDepartment.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedDepartment);
        } catch (IllegalArgumentException e) {
            log.error("添加部门失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        log.info("获取所有部门信息");
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDepartmentById(@PathVariable String id) {
        return departmentService.getDepartmentById(id)
                .map(department -> {
                    log.info("获取部门信息: {}", id);
                    return ResponseEntity.ok(department);
                })
                .orElseGet(() -> {
                    log.warn("未找到ID为 {} 的部门", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping("/search")
    public ResponseEntity<List<Department>> searchDepartments(@RequestParam String keyword) {
        log.info("搜索部门，关键字: {}", keyword);
        return ResponseEntity.ok(departmentService.searchDepartments(keyword));
    }

    @GetMapping("/enabled")
    public ResponseEntity<List<Department>> getEnabledDepartments() {
        log.info("获取所有启用的部门");
        return ResponseEntity.ok(departmentService.getEnabledDepartments());
    }

    @GetMapping("/entity")
    public ResponseEntity<List<Department>> getEntityDepartments() {
        log.info("获取所有实体部门");
        return ResponseEntity.ok(departmentService.getEntityDepartments());
    }

    @GetMapping("/type-class/{typeClass}")
    public ResponseEntity<List<Department>> getDepartmentsByTypeClass(@PathVariable String typeClass) {
        log.info("获取类别为 {} 的部门", typeClass);
        return ResponseEntity.ok(departmentService.getDepartmentsByTypeClass(typeClass));
    }

    @GetMapping("/type-depart/{typeDepart}")
    public ResponseEntity<List<Department>> getDepartmentsByTypeDepart(@PathVariable String typeDepart) {
        log.info("获取单位办别为 {} 的部门", typeDepart);
        return ResponseEntity.ok(departmentService.getDepartmentsByTypeDepart(typeDepart));
    }

    @GetMapping("/teaching")
    public ResponseEntity<List<Department>> getTeachingDepartments() {
        log.info("获取所有开课院系");
        return ResponseEntity.ok(departmentService.getTeachingDepartments());
    }

    @GetMapping("/learning")
    public ResponseEntity<List<Department>> getLearningDepartments() {
        log.info("获取所有上课院系");
        return ResponseEntity.ok(departmentService.getLearningDepartments());
    }

    @GetMapping("/sub/{superDepart}")
    public ResponseEntity<List<Department>> getDepartmentsBySuperDepart(@PathVariable String superDepart) {
        log.info("获取上级部门为 {} 的下级部门", superDepart);
        return ResponseEntity.ok(departmentService.getDepartmentsBySuperDepart(superDepart));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getDepartmentByName(@PathVariable String name) {
        return departmentService.getDepartmentByName(name)
                .map(department -> {
                    log.info("获取部门信息: {}", name);
                    return ResponseEntity.ok(department);
                })
                .orElseGet(() -> {
                    log.warn("未找到名称为 {} 的部门", name);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDepartment(@PathVariable String id, @Valid @RequestBody Department department) {
        try {
            department.setId(id);
            Department updatedDepartment = departmentService.updateDepartment(department);
            log.info("部门已成功更新: {}", id);
            return ResponseEntity.ok(updatedDepartment);
        } catch (IllegalArgumentException e) {
            log.error("更新部门失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDepartment(@PathVariable String id) {
        try {
            departmentService.deleteDepartment(id);
            log.info("部门已成功删除: {}", id);
            return ResponseEntity.ok(Map.of("message", "部门已成功删除"));
        } catch (IllegalArgumentException e) {
            log.error("删除部门失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteAllDepartments() {
        departmentService.deleteAllDepartments();
        log.info("所有部门已成功删除");
        return ResponseEntity.ok(Map.of("message", "所有部门已成功删除"));
    }

    @GetMapping("/with-course")
    public ResponseEntity<List<Department>> getDepartmentsWithCourse() {
        log.info("获取所有开课部门");
        return ResponseEntity.ok(departmentService.getDepartmentsWithCourse());
    }

    @GetMapping("/sub-type")
    public ResponseEntity<List<Department>> getSubDepartmentsByTypeClass(
            @RequestParam String superDepart,
            @RequestParam String typeClass) {
        log.info("获取上级部门为 {} 且类型为 {} 的子部门", superDepart, typeClass);
        return ResponseEntity.ok(departmentService.getSubDepartmentsByTypeClass(superDepart, typeClass));
    }
}
