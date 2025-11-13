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
import org.springframework.web.multipart.MultipartFile;

import com.itheima.springstart.schedule.model.Student;
import com.itheima.springstart.schedule.service.StudentExcelUploadService;
import com.itheima.springstart.schedule.service.StudentService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "http://localhost:8001")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentExcelUploadService studentExcelUploadService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExcel(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("文件为空，请上传有效的Excel文件");
            }
            studentExcelUploadService.uploadExcelFile(file);
            return ResponseEntity.ok("Excel文件上传成功，数据已导入数据库");
        } catch (Exception e) {
            log.error("上传Excel文件失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("文件上传失败：" + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String className) {
        try {
            List<Student> students;
            if (department != null) {
                students = studentService.getStudentsByDepartment(department);
            } else if (major != null) {
                students = studentService.getStudentsByMajor(major);
            } else if (className != null) {
                students = studentService.getStudentsByClassName(className);
            } else {
                students = studentService.getAllStudents();
            }
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            log.error("获取学生列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable String id) {
        try {
            return studentService.getStudentById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("获取学生详情失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        try {
            Student createdStudent = studentService.addStudent(student);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdStudent);
        } catch (IllegalArgumentException e) {
            log.error("创建学生失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable String id,
            @Valid @RequestBody Student student) {
        try {
            if (!studentService.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            student.setStudentId(id);
            return ResponseEntity.ok(studentService.updateStudent(student));
        } catch (IllegalArgumentException e) {
            log.error("更新学生信息失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable String id) {
        try {
            if (!studentService.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            studentService.deleteStudent(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("删除学生失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Student>> searchStudents(
            @RequestParam String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String major) {
        try {
            List<Student> students = studentService.searchStudents(keyword, department, major);
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            log.error("搜索学生失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStudentStatistics() {
        try {
            return ResponseEntity.ok(studentService.getStudentStatistics());
        } catch (Exception e) {
            log.error("获取学生统计信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }



    @PostMapping("/batch")
    public ResponseEntity<List<Student>> batchCreateStudents(@Valid @RequestBody List<Student> students) {
        try {
            List<Student> createdStudents = studentService.batchAddStudents(students);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdStudents);
        } catch (IllegalArgumentException e) {
            log.error("批量创建学生失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/batch")
    public ResponseEntity<Void> batchDeleteStudents(@RequestBody List<String> ids) {
        try {
            studentService.batchDeleteStudents(ids);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("批量删除学生失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/statistics/advanced")
    public ResponseEntity<Map<String, Object>> getAdvancedStatistics() {
        try {
            return ResponseEntity.ok(studentService.getAdvancedStatistics());
        } catch (Exception e) {
            log.error("获取高级统计信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<String> validateStudent(@Valid @RequestBody Student student) {
        try {
            studentService.validateStudent(student);
            return ResponseEntity.ok("学生信息验证通过");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/by-major-direction/{majorDirection}")
    public ResponseEntity<List<Student>> getStudentsByMajorDirection(@PathVariable String majorDirection) {
        try {
            List<Student> students = studentService.getStudentsByMajorDirection(majorDirection);
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            log.error("获取专业方向学生列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/by-grade")
    public ResponseEntity<Map<String, List<Student>>> getStudentsByGrade() {
        try {
            Map<String, List<Student>> students = studentService.getStudentsByGrade();
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            log.error("按年级获取学生列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}


