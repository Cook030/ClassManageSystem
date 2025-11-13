package com.itheima.springstart.schedule.controller;

import java.util.List;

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

import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import com.itheima.springstart.schedule.service.ScheduleTaskExcelUploadService;
import com.itheima.springstart.schedule.service.ScheduleTaskService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/schedule-tasks")
@CrossOrigin(origins = "http://localhost:8001")
public class ScheduleTaskController {

    @Autowired
    private ScheduleTaskService scheduleTaskService;

    @Autowired
    private ScheduleTaskExcelUploadService scheduleTaskExcelUploadService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExcel(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("文件为空，请上传有效的 Excel 文件！");
            }
            scheduleTaskExcelUploadService.saveScheduleTasksFromExcel(file);
            return ResponseEntity.ok("Excel 数据已成功存入数据库！");
        } catch (Exception e) {
            log.error("上传Excel文件失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("上传失败：" + e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<ScheduleTaskEntity> addScheduleTask(@Valid @RequestBody ScheduleTaskEntity scheduleTask) {
        try {
            ScheduleTaskEntity createdTask = scheduleTaskService.addScheduleTask(scheduleTask);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
        } catch (IllegalArgumentException e) {
            log.error("添加排课任务失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ScheduleTaskEntity>> getAllScheduleTasks(
            @RequestParam(required = false) String campus,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String courseNature) {
        try {
            List<ScheduleTaskEntity> tasks;
            if (campus != null) {
                tasks = scheduleTaskService.getTasksByCampus(campus);
            } else if (department != null) {
                tasks = scheduleTaskService.getTasksByDepartment(department);
            } else if (courseNature != null) {
                tasks = scheduleTaskService.getTasksByCourseNature(courseNature);
            } else {
                tasks = scheduleTaskService.getAllScheduleTasks();
            }
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            log.error("获取排课任务列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScheduleTaskEntity> getScheduleTaskById(@PathVariable String id) {
        try {
            return scheduleTaskService.getScheduleTaskById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("获取排课任务详情失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ScheduleTaskEntity> updateScheduleTask(
            @PathVariable String id,
            @Valid @RequestBody ScheduleTaskEntity scheduleTask) {
        try {
            if (!scheduleTaskService.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            scheduleTask.setAcademicYearAndSemester(id);
            return ResponseEntity.ok(scheduleTaskService.updateScheduleTask(scheduleTask));
        } catch (IllegalArgumentException e) {
            log.error("更新排课任务失败", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScheduleTask(@PathVariable String id) {
        try {
            if (!scheduleTaskService.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            scheduleTaskService.deleteScheduleTask(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("删除排课任务失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<ScheduleTaskEntity>> searchTasks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer minCredits,
            @RequestParam(required = false) Integer maxCredits) {
        try {
            List<ScheduleTaskEntity> tasks = scheduleTaskService.searchTasks(keyword, minCredits, maxCredits);
            return ResponseEntity.ok(tasks);
        } catch (Exception e) {
            log.error("搜索排课任务失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/course/{courseName}")
    public ResponseEntity<List<ScheduleTaskEntity>> getTasksByCourseName(@PathVariable String courseName) {
        try {
            return ResponseEntity.ok(scheduleTaskService.getTasksByCourseName(courseName));
        } catch (Exception e) {
            log.error("按课程名称查询失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/teacher/{teacherName}")
    public ResponseEntity<List<ScheduleTaskEntity>> getTasksByTeacherName(@PathVariable String teacherName) {
        try {
            return ResponseEntity.ok(scheduleTaskService.getTasksByTeacherName(teacherName));
        } catch (Exception e) {
            log.error("按教师名称查询失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/statistics")
    public ResponseEntity<Object> getTaskStatistics() {
        try {
            return ResponseEntity.ok(scheduleTaskService.getTaskStatistics());
        } catch (Exception e) {
            log.error("获取统计信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
