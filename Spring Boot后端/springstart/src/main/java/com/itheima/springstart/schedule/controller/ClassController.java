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

import com.itheima.springstart.schedule.model.ClassEntity;
import com.itheima.springstart.schedule.service.ClassExcelUploadService;
import com.itheima.springstart.schedule.service.ClassService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@CrossOrigin(origins = "http://localhost:8001")
@RequestMapping("/classes")
public class ClassController {

    private final ClassService classService;
    private final ClassExcelUploadService classExcelUploadService;

    public ClassController(ClassService classService, ClassExcelUploadService classExcelUploadService) {
        this.classService = classService;
        this.classExcelUploadService = classExcelUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadExcel(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        try {
            if (file.isEmpty()) {
                log.warn("上传的文件为空");
                return ResponseEntity.badRequest().body(Map.of("error", "文件为空，请上传有效的Excel文件！"));
            }
            classExcelUploadService.saveClassesFromExcel(file);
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
    public ResponseEntity<?> addClass(@Valid @RequestBody ClassEntity classEntity) {
        try {
            ClassEntity savedClass = classService.addClass(classEntity);
            log.info("班级已成功添加: {}", savedClass.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedClass);
        } catch (IllegalArgumentException e) {
            log.error("添加班级失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<ClassEntity>> getAllClasses() {
        log.info("获取所有班级信息");
        List<ClassEntity> classes = classService.getAllClasses();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClassById(@PathVariable String id) {
        return classService.getClassById(id)
                .map(classEntity -> {
                    log.info("获取班级信息: {}", id);
                    return ResponseEntity.ok(classEntity);
                })
                .orElseGet(() -> {
                    log.warn("未找到ID为 {} 的班级", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping("/search")
    public ResponseEntity<List<ClassEntity>> searchClasses(@RequestParam String keyword) {
        log.info("搜索班级，关键字: {}", keyword);
        return ResponseEntity.ok(classService.searchClasses(keyword));
    }

    @GetMapping("/admission-year/{year}")
    public ResponseEntity<List<ClassEntity>> getClassesByAdmissionYear(@PathVariable Integer year) {
        log.info("获取入学年份为 {} 的班级", year);
        List<ClassEntity> classes = classService.getClassesByAdmissionYear(year);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/campus/{campus}")
    public ResponseEntity<List<ClassEntity>> getClassesByCampus(@PathVariable String campus) {
        log.info("获取校区为 {} 的班级", campus);
        List<ClassEntity> classes = classService.getClassesByCampus(campus);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/graduated")
    public ResponseEntity<List<ClassEntity>> getGraduatedClasses() {
        log.info("获取已毕业班级");
        List<ClassEntity> classes = classService.getGraduatedClasses();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/professional/{professionalId}")
    public ResponseEntity<List<ClassEntity>> getClassesByProfessionalId(@PathVariable String professionalId) {
        log.info("获取专业编号为 {} 的班级", professionalId);
        List<ClassEntity> classes = classService.getClassesByProfessionalId(professionalId);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/professional-name/{professionalName}")
    public ResponseEntity<List<ClassEntity>> getClassesByProfessionalName(@PathVariable String professionalName) {
        log.info("获取专业名称为 {} 的班级", professionalName);
        List<ClassEntity> classes = classService.getClassesByProfessionalName(professionalName);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/affiliation/{affiliation}")
    public ResponseEntity<List<ClassEntity>> getClassesByAffiliation(@PathVariable String affiliation) {
        log.info("获取院系为 {} 的班级", affiliation);
        List<ClassEntity> classes = classService.getClassesByAffiliation(affiliation);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getClassByName(@PathVariable String name) {
        return classService.getClassByName(name)
                .map(classEntity -> {
                    log.info("获取班级信息: {}", name);
                    return ResponseEntity.ok(classEntity);
                })
                .orElseGet(() -> {
                    log.warn("未找到名称为 {} 的班级", name);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateClass(@PathVariable String id, @Valid @RequestBody ClassEntity classEntity) {
        try {
            classEntity.setId(id);
            ClassEntity updatedClass = classService.updateClass(classEntity);
            log.info("班级已成功更新: {}", id);
            return ResponseEntity.ok(updatedClass);
        } catch (IllegalArgumentException e) {
            log.error("更新班级失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteClass(@PathVariable String id) {
        try {
            classService.deleteClass(id);
            log.info("班级已成功删除: {}", id);
            return ResponseEntity.ok(Map.of("message", "班级已成功删除"));
        } catch (IllegalArgumentException e) {
            log.error("删除班级失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteAllClasses() {
        classService.deleteAllClasses();
        log.info("所有班级已成功删除");
        return ResponseEntity.ok(Map.of("message", "所有班级已成功删除"));
    }
}
