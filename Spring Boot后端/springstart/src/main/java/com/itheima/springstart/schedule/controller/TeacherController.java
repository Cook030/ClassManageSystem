package com.itheima.springstart.schedule.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.itheima.springstart.schedule.model.Teacher;
//import com.itheima.springstart.schedule.service.TeacherExcelUploadService;
import com.itheima.springstart.schedule.service.TeacherService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/teachers")
@CrossOrigin(origins = "http://localhost:8001")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    /*@Autowired
    private TeacherExcelUploadService teacherExcelUploadService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExcel(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("文件为空，请上传有效的Excel文件");
            }
            teacherExcelUploadService.saveTeachersFromExcel(file);
            return ResponseEntity.ok("Excel文件上传成功，数据已导入数据库");
        } catch (Exception e) {
            log.error("上传Excel文件失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("文件上传失败：" + e.getMessage());
        }
    }*/

    @PostMapping
    public ResponseEntity<Teacher> addTeacher(@Valid @RequestBody Teacher teacher) {
        try {
            Teacher createdTeacher = teacherService.addTeacher(teacher);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTeacher);
        } catch (IllegalArgumentException e) {
            log.error("创建教师失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/batch")
    public ResponseEntity<List<Teacher>> batchAddTeachers(@Valid @RequestBody List<Teacher> teachers) {
        try {
            List<Teacher> createdTeachers = teacherService.batchAddTeachers(teachers);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTeachers);
        } catch (IllegalArgumentException e) {
            log.error("批量创建教师失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Teacher>> getAllTeachers() {
        List<Teacher> teachers = teacherService.getAllTeachers();
        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Teacher> getTeacherById(@PathVariable String id) {
        return teacherService.getTeacherById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> existsById(@PathVariable String id) {
        return ResponseEntity.ok(teacherService.existsById(id));
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getTeacherCount() {
        return ResponseEntity.ok(teacherService.getTeacherCount());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Teacher> updateTeacher(
            @PathVariable String id,
            @Valid @RequestBody Teacher teacher) {
        try {
            if (!teacherService.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            teacher.setId(id);
            return ResponseEntity.ok(teacherService.updateTeacher(teacher));
        } catch (IllegalArgumentException e) {
            log.error("更新教师信息失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable String id) {
        try {
            if (!teacherService.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            teacherService.deleteTeacher(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("删除教师失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/batch")
    public ResponseEntity<Void> batchDeleteTeachers(@RequestBody List<String> ids) {
        try {
            teacherService.batchDeleteTeachers(ids);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("批量删除教师失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllTeachers() {
        try {
            teacherService.deleteAllTeachers();
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("删除所有教师失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Teacher>> searchTeachers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) String ethnic) {
        try {
            List<Teacher> teachers = teacherService.searchTeachers(keyword, unit, ethnic);
            return ResponseEntity.ok(teachers);
        } catch (Exception e) {
            log.error("搜索教师失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getTeacherStatistics() {
        try {
            return ResponseEntity.ok(teacherService.getTeacherStatistics());
        } catch (Exception e) {
            log.error("获取教师统计信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/by-name/{name}")
    public ResponseEntity<Teacher> getTeacherByName(@PathVariable String name) {
        return teacherService.getTeacherByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-unit/{unit}")
    public ResponseEntity<List<Teacher>> getTeachersByUnit(@PathVariable String unit) {
        return ResponseEntity.ok(teacherService.getTeachersByUnit(unit));
    }

    @GetMapping("/by-gender/{gender}")
    public ResponseEntity<List<Teacher>> getTeachersByGender(@PathVariable String gender) {
        return ResponseEntity.ok(teacherService.getTeachersByGender(gender));
    }

    @GetMapping("/by-ethnic/{ethnic}")
    public ResponseEntity<List<Teacher>> getTeachersByEthnic(@PathVariable String ethnic) {
        return ResponseEntity.ok(teacherService.getTeachersByEthnic(ethnic));
    }

    @GetMapping("/external")
    public ResponseEntity<List<Teacher>> getExternalTeachers() {
        return ResponseEntity.ok(teacherService.getExternalTeachers());
    }

    @GetMapping("/internal")
    public ResponseEntity<List<Teacher>> getInternalTeachers() {
        return ResponseEntity.ok(teacherService.getInternalTeachers());
    }

    @GetMapping("/search/by-name")
    public List<Teacher> searchTeachersByName(@RequestParam String name) {
        return teacherService.searchTeachersByName(name);
    }
}

