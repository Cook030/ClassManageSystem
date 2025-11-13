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

import com.itheima.springstart.schedule.model.Course;
import com.itheima.springstart.schedule.service.CourseExcelUploadService;
import com.itheima.springstart.schedule.service.CourseService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@CrossOrigin(origins = "http://localhost:8001")
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;
    private final CourseExcelUploadService courseExcelUploadService;

    public CourseController(CourseService courseService, CourseExcelUploadService courseExcelUploadService) {
        this.courseService = courseService;
        this.courseExcelUploadService = courseExcelUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadExcel(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        try {
            if (file.isEmpty()) {
                log.warn("上传的文件为空");
                return ResponseEntity.badRequest().body(Map.of("error", "文件为空，请上传有效的Excel文件！"));
            }
            courseExcelUploadService.saveCoursesFromExcel(file);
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
    public ResponseEntity<?> addCourse(@Valid @RequestBody Course course) {
        try {
            if (!courseService.validateCourseHours(course)) {
                return ResponseEntity.badRequest().body(Map.of("error", "课程各类学时之和必须等于总学时"));
            }
            Course savedCourse = courseService.addCourse(course);
            log.info("课程已成功添加: {}", savedCourse.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCourse);
        } catch (IllegalArgumentException e) {
            log.error("添加课程失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        log.info("获取所有课程信息");
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCourseById(@PathVariable String id) {
        return courseService.getCourseById(id)
                .map(course -> {
                    log.info("获取课程信息: {}", id);
                    return ResponseEntity.ok(course);
                })
                .orElseGet(() -> {
                    log.warn("未找到ID为 {} 的课程", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping("/search")
    public ResponseEntity<List<Course>> searchCourses(@RequestParam String keyword) {
        log.info("搜索课程，关键字: {}", keyword);
        return ResponseEntity.ok(courseService.searchCourses(keyword));
    }

    @GetMapping("/enabled")
    public ResponseEntity<List<Course>> getEnabledCourses() {
        log.info("获取所有启用的课程");
        return ResponseEntity.ok(courseService.getEnabledCourses());
    }

    @GetMapping("/practical")
    public ResponseEntity<List<Course>> getPracticalLinkCourses() {
        log.info("获取所有纯实践环节课程");
        return ResponseEntity.ok(courseService.getPracticalLinkCourses());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Course>> getCoursesByCategory(@PathVariable String category) {
        log.info("获取类别为 {} 的课程", category);
        return ResponseEntity.ok(courseService.getCoursesByCategory(category));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Course>> getCoursesByType(@PathVariable String type) {
        log.info("获取类型为 {} 的课程", type);
        return ResponseEntity.ok(courseService.getCoursesByType(type));
    }

    @GetMapping("/nature/{nature}")
    public ResponseEntity<List<Course>> getCoursesByNature(@PathVariable String nature) {
        log.info("获取性质为 {} 的课程", nature);
        return ResponseEntity.ok(courseService.getCoursesByNature(nature));
    }

    @GetMapping("/credits/{minCredits}")
    public ResponseEntity<List<Course>> getCoursesByMinCredits(@PathVariable double minCredits) {
        log.info("获取最小学分为 {} 的课程", minCredits);
        return ResponseEntity.ok(courseService.getCoursesByMinCredits(minCredits));
    }

    @GetMapping("/hours")
    public ResponseEntity<List<Course>> getCoursesByTotalHoursRange(
            @RequestParam int minHours,
            @RequestParam int maxHours) {
        log.info("获取总学时在 {} 到 {} 之间的课程", minHours, maxHours);
        return ResponseEntity.ok(courseService.getCoursesByTotalHoursRange(minHours, maxHours));
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<Course>> getCoursesByDepartment(@PathVariable String department) {
        log.info("获取开课院系为 {} 的课程", department);
        return ResponseEntity.ok(courseService.getCoursesByDepartment(department));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getCourseByName(@PathVariable String name) {
        return courseService.getCourseByName(name)
                .map(course -> {
                    log.info("获取课程信息: {}", name);
                    return ResponseEntity.ok(course);
                })
                .orElseGet(() -> {
                    log.warn("未找到名称为 {} 的课程", name);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCourse(@PathVariable String id, @Valid @RequestBody Course course) {
        try {
            if (!courseService.validateCourseHours(course)) {
                return ResponseEntity.badRequest().body(Map.of("error", "课程各类学时之和必须等于总学时"));
            }
            course.setId(id);
            Course updatedCourse = courseService.updateCourse(course);
            log.info("课程已成功更新: {}", id);
            return ResponseEntity.ok(updatedCourse);
        } catch (IllegalArgumentException e) {
            log.error("更新课程失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable String id) {
        try {
            courseService.deleteCourse(id);
            log.info("课程已成功删除: {}", id);
            return ResponseEntity.ok(Map.of("message", "课程已成功删除"));
        } catch (IllegalArgumentException e) {
            log.error("删除课程失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteAllCourses() {
        courseService.deleteAllCourses();
        log.info("所有课程已成功删除");
        return ResponseEntity.ok(Map.of("message", "所有课程已成功删除"));
    }
}
