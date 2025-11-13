package com.itheima.springstart.schedule.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.itheima.springstart.schedule.model.Schedule;
import com.itheima.springstart.schedule.service.ScheduleExcelUploadService;
import com.itheima.springstart.schedule.service.ScheduleService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * 课程表控制器
 */
@RestController
@RequestMapping("/schedules")
@CrossOrigin(origins = "http://localhost:8001")
@Slf4j
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private ScheduleExcelUploadService scheduleExcelUploadService;

    /**
     * 保存或更新课程
     *
     * @param schedule 课程信息
     * @return 保存后的课程信息
     */
    @PostMapping
    public ResponseEntity<?> saveSchedule(@Valid @RequestBody Schedule schedule) {
        try {
            log.info("保存课程: {}", schedule);
            Schedule savedSchedule = scheduleService.saveSchedule(schedule);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedSchedule);
        } catch (Exception e) {
            log.error("保存课程失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "保存课程失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * 根据课程编号查询课程
     *
     * @param courseId 课程编号
     * @return 对应的课程信息
     */
    @GetMapping("/{courseId}")
    public ResponseEntity<?> getScheduleById(@PathVariable String courseId) {
        try {
            log.info("查询课程: {}", courseId);
            Optional<Schedule> schedule = scheduleService.getScheduleById(courseId);

            if (schedule.isPresent()) {
                return ResponseEntity.ok(schedule.get());
            } else {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "未找到课程: " + courseId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
        } catch (Exception e) {
            log.error("查询课程失败: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "查询课程失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * 查询所有课程
     *
     * @return 所有课程列表
     */
    @GetMapping
    public ResponseEntity<?> getAllSchedules() {
        try {
            log.info("查询所有课程");
            List<Schedule> schedules = scheduleService.getAllSchedules();
            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("查询所有课程失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "查询所有课程失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 根据课程编号删除课程
     *
     * @param courseId 课程编号
     * @return 无内容响应
     */
    @DeleteMapping("/{courseId}")
    public ResponseEntity<?> deleteScheduleById(@PathVariable String courseId) {
        try {
            log.info("删除课程: {}", courseId);
            scheduleService.deleteScheduleById(courseId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("删除课程失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "删除课程失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 根据教师名称查询课表
     *
     * @param teacher 教师名称
     * @return 对应的课表列表
     */
    @GetMapping("/by-teacher/{teacher}")
    public ResponseEntity<?> getSchedulesByTeacher(@PathVariable String teacher) {
        try {
            log.info("根据教师查询课表: {}", teacher);
            List<Schedule> schedules = scheduleService.getSchedulesByTeacher(teacher);
            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("根据教师查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据教师查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 根据班级名称查询课表
     *
     * @param className 班级名称
     * @return 对应的课表列表
     */
    @GetMapping("/by-class/{className}")
    public ResponseEntity<?> getSchedulesByClassName(@PathVariable String className) {
        try {
            log.info("根据班级查询课表: {}", className);
            List<Schedule> schedules = scheduleService.getSchedulesByClassName(className);
            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("根据班级查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据班级查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 根据上课地点查询课表
     *
     * @param location 上课地点
     * @return 对应的课表列表
     */
    @GetMapping("/by-location/{location}")
    public ResponseEntity<?> getSchedulesByLocation(@PathVariable String location) {
        try {
            log.info("根据地点查询课表: {}", location);
            List<Schedule> schedules = scheduleService.getSchedulesByLocation(location);
            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("根据地点查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据地点查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 根据教师名称和班级名称查询课表
     *
     * @param teacher    教师名称
     * @param className 班级名称
     * @return 对应的课表列表
     */
    @GetMapping("/by-teacher-and-class")
    public ResponseEntity<?> getSchedulesByTeacherAndClassName(
            @RequestParam String teacher,
            @RequestParam String className) {
        try {
            log.info("根据教师和班级查询课表: 教师={}, 班级={}", teacher, className);
            List<Schedule> schedules = scheduleService.getSchedulesByTeacherAndClassName(teacher, className);
            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("根据教师和班级查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据教师和班级查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 根据教师名称和上课地点查询课表
     *
     * @param teacher  教师名称
     * @param location 上课地点
     * @return 对应的课表列表
     */
    @GetMapping("/by-teacher-and-location")
    public ResponseEntity<?> getSchedulesByTeacherAndLocation(
            @RequestParam String teacher,
            @RequestParam String location) {
        try {
            log.info("根据教师和地点查询课表: 教师={}, 地点={}", teacher, location);
            List<Schedule> schedules = scheduleService.getSchedulesByTeacherAndLocation(teacher, location);
            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("根据教师和地点查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据教师和地点查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 根据班级名称和上课地点查询课表
     *
     * @param className 班级名称
     * @param location  上课地点
     * @return 对应的课表列表
     */
    @GetMapping("/by-class-and-location")
    public ResponseEntity<?> getSchedulesByClassNameAndLocation(
            @RequestParam String className,
            @RequestParam String location) {
        try {
            log.info("根据班级和地点查询课表: 班级={}, 地点={}", className, location);
            List<Schedule> schedules = scheduleService.getSchedulesByClassNameAndLocation(className, location);
            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("根据班级和地点查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据班级和地点查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 批量保存课程
     *
     * @param schedules 课程列表
     * @return 保存后的课程列表
     */
    @PostMapping("/batch")
    public ResponseEntity<?> saveAllSchedules(@Valid @RequestBody List<Schedule> schedules) {
        try {
            log.info("批量保存课程: {} 条记录", schedules.size());
            List<Schedule> savedSchedules = scheduleService.saveAllSchedules(schedules);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedSchedules);
        } catch (Exception e) {
            log.error("批量保存课程失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "批量保存课程失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * 批量删除课程
     *
     * @param courseIds 课程编号列表
     * @return 无内容响应
     */
    @DeleteMapping("/batch")
    public ResponseEntity<?> deleteAllSchedulesById(@RequestBody List<String> courseIds) {
        try {
            log.info("批量删除课程: {} 条记录", courseIds.size());
            scheduleService.deleteAllSchedulesById(courseIds);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("批量删除课程失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "批量删除课程失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 上传Excel文件导入课程
     *
     * @param file Excel文件
     * @return 导入的课程列表
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadSchedules(@RequestParam("file") MultipartFile file) {
        try {
            log.info("上传Excel文件导入课程: {}", file.getOriginalFilename());
            List<Schedule> savedSchedules = scheduleExcelUploadService.saveSchedulesFromExcel(file);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "成功导入 " + savedSchedules.size() + " 条课程记录");
            response.put("data", savedSchedules);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Excel文件验证失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("导入课程失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "导入课程失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 高级搜索课程
     *
     * @param keyword 关键字（课程名称、教师名称、班级名称）
     * @param time 上课时间
     * @param location 上课地点
     * @param week 周次
     * @return 符合条件的课程列表
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchSchedules(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String time,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String week) {
        try {
            log.info("高级搜索课程: keyword={}, time={}, location={}, week={}", keyword, time, location, week);
            List<Schedule> schedules = scheduleService.searchSchedules(keyword, time, location, week);
            return ResponseEntity.ok(schedules);
        } catch (Exception e) {
            log.error("搜索课程失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "搜索课程失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 获取课程统计信息
     *
     * @return 课程统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getScheduleStatistics() {
        try {
            log.info("获取课程统计信息");
            Map<String, Object> statistics = scheduleService.getScheduleStatistics();
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            log.error("获取课程统计信息失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "获取课程统计信息失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 检查课程冲突
     *
     * @param schedule 待检查的课程
     * @return 冲突信息
     */
    @PostMapping("/check-conflict")
    public ResponseEntity<?> checkScheduleConflict(@RequestBody Schedule schedule) {
        try {
            log.info("检查课程冲突: {}", schedule);
            Map<String, Object> conflictInfo = scheduleService.checkScheduleConflict(schedule);
            return ResponseEntity.ok(conflictInfo);
        } catch (Exception e) {
            log.error("检查课程冲突失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "检查课程冲突失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * 查询指定时间段的教室使用数量
     * 
     * @param week 周次（示例：3）
     * @param weekday 星期几（1=周一，7=周日）
     * @param period 节次（示例：1 或 1-2）
     * @return 教室使用数量
     */
    @GetMapping("/classroom-usage")
    public ResponseEntity<?> getClassroomUsage(
            @RequestParam String week,
            @RequestParam String weekday,
            @RequestParam String period) {
        try {
            // 验证参数
            if (!week.matches("\\d+")) {
                return ResponseEntity.badRequest().body(Map.of("message", "周次必须是数字，例如：3"));
            }
            
            if (!weekday.matches("[1-7]")) {
                return ResponseEntity.badRequest().body(Map.of("message", "星期几必须是1-7之间的数字，例如：1表示周一"));
            }
            
            if (!period.matches("\\d+(-\\d+)?")) {
                return ResponseEntity.badRequest().body(Map.of("message", "节次格式不正确，例如：1 或 1-2"));
            }
            
            log.info("查询教室使用情况: 周次={}, 星期={}, 节次={}", week, weekday, period);
            long count = scheduleService.getClassroomUsage(week, weekday, period);
            
            Map<String, Object> result = new HashMap<>();
            result.put("week", "第" + week + "周");
            result.put("weekday", convertWeekday(weekday));
            result.put("period", "第" + period + "节");
            result.put("classroomCount", count);
            result.put("message", String.format("第%s周%s第%s节有%d个教室在使用中", 
                    week, convertWeekday(weekday), period, count));
            
            return ResponseEntity.ok(result);
        } catch (NumberFormatException e) {
            log.error("参数格式错误: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "参数格式错误: 请确保周次是有效的数字"));
        } catch (Exception e) {
            log.error("查询教室使用情况失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "查询教室使用情况失败: " + e.getMessage()));
        }
    }

    // 星期数字转中文
    private String convertWeekday(String num) {
        switch (num) {
            case "1": return "周一";
            case "2": return "周二";
            case "3": return "周三";
            case "4": return "周四";
            case "5": return "周五";
            case "6": return "周六";
            case "7": return "周日";
            default: return "未知";
        }
    }
    
    /**
     * 根据周次查询课表
     *
     * @param week 周次（如：3）
     * @return 该周的课表列表
     */
    @GetMapping("/by-week/{week}")
    public ResponseEntity<?> getSchedulesByWeek(@PathVariable String week) {
        try {
            // 验证参数
            if (!week.matches("\\d+")) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "周次必须是数字，例如：3");
                return ResponseEntity.badRequest().body(error);
            }
            
            log.info("根据周次查询课表: 第{}周", week);
            List<Schedule> schedules = scheduleService.getSchedulesByWeek(week);
            
            Map<String, Object> response = new HashMap<>();
            response.put("week", "第" + week + "周");
            response.put("count", schedules.size());
            response.put("schedules", schedules);
            response.put("message", String.format("第%s周共有%d节课", week, schedules.size()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("根据周次查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据周次查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * 根据月份查询课表
     *
     * @param month 月份（1-12）
     * @return 该月的课表列表
     */
    @GetMapping("/by-month/{month}")
    public ResponseEntity<?> getSchedulesByMonth(@PathVariable int month) {
        try {
            // 验证参数
            if (month < 1 || month > 12) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "月份必须在1-12之间");
                return ResponseEntity.badRequest().body(error);
            }
            
            log.info("根据月份查询课表: 第{}月", month);
            List<Schedule> schedules = scheduleService.getSchedulesByMonth(month);
            
            Map<String, Object> response = new HashMap<>();
            response.put("month", month + "月");
            response.put("count", schedules.size());
            response.put("schedules", schedules);
            response.put("message", String.format("%d月共有%d节课", month, schedules.size()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("根据月份查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据月份查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * 根据班级名称和周次查询课表
     *
     * @param className 班级名称
     * @param week 周次
     * @return 对应的课表列表
     */
    @GetMapping("/by-class-and-week")
    public ResponseEntity<?> getSchedulesByClassNameAndWeek(
            @RequestParam String className,
            @RequestParam String week) {
        try {
            // 验证参数
            if (className == null || className.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "班级名称不能为空");
                return ResponseEntity.badRequest().body(error);
            }
            
            if (!week.matches("\\d+")) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "周次必须是数字，例如：3");
                return ResponseEntity.badRequest().body(error);
            }
            
            log.info("根据班级和周次查询课表: 班级={}, 第{}周", className, week);
            List<Schedule> schedules = scheduleService.getSchedulesByClassNameAndWeek(className, week);
            
            Map<String, Object> response = new HashMap<>();
            response.put("className", className);
            response.put("week", "第" + week + "周");
            response.put("count", schedules.size());
            response.put("schedules", schedules);
            response.put("message", String.format("%s班级第%s周共有%d节课", className, week, schedules.size()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("根据班级和周次查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据班级和周次查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * 根据班级名称和月份查询课表
     *
     * @param className 班级名称
     * @param month 月份（1-12）
     * @return 对应的课表列表
     */
    @GetMapping("/by-class-and-month")
    public ResponseEntity<?> getSchedulesByClassNameAndMonth(
            @RequestParam String className,
            @RequestParam int month) {
        try {
            // 验证参数
            if (className == null || className.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "班级名称不能为空");
                return ResponseEntity.badRequest().body(error);
            }
            
            if (month < 1 || month > 12) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "月份必须在1-12之间");
                return ResponseEntity.badRequest().body(error);
            }
            
            log.info("根据班级和月份查询课表: 班级={}, 第{}月", className, month);
            List<Schedule> schedules = scheduleService.getSchedulesByClassNameAndMonth(className, month);
            
            Map<String, Object> response = new HashMap<>();
            response.put("className", className);
            response.put("month", month + "月");
            response.put("count", schedules.size());
            response.put("schedules", schedules);
            response.put("message", String.format("%s班级%d月共有%d节课", className, month, schedules.size()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("根据班级和月份查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据班级和月份查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * 根据学生姓名和周次查询课表
     *
     * @param studentName 学生姓名
     * @param week 周次
     * @return 对应的课表列表
     */
    @GetMapping("/by-student-and-week")
    public ResponseEntity<?> getSchedulesByStudentAndWeek(
            @RequestParam String studentName,
            @RequestParam String week) {
        try {
            // 验证参数
            if (studentName == null || studentName.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "学生姓名不能为空");
                return ResponseEntity.badRequest().body(error);
            }
            
            if (!week.matches("\\d+")) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "周次必须是数字，例如：3");
                return ResponseEntity.badRequest().body(error);
            }
            
            log.info("根据学生和周次查询课表: 学生={}, 第{}周", studentName, week);
            
            try {
                List<Schedule> schedules = scheduleService.getSchedulesByStudentAndWeek(studentName, week);
                
                Map<String, Object> response = new HashMap<>();
                response.put("studentName", studentName);
                response.put("week", "第" + week + "周");
                response.put("count", schedules.size());
                response.put("schedules", schedules);
                response.put("message", String.format("学生%s第%s周共有%d节课", studentName, week, schedules.size()));
                
                return ResponseEntity.ok(response);
            } catch (IllegalArgumentException e) {
                // 处理未找到学生班级的情况
                Map<String, String> error = new HashMap<>();
                error.put("message", e.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        } catch (Exception e) {
            log.error("根据学生和周次查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据学生和周次查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * 根据学生姓名和月份查询课表
     *
     * @param studentName 学生姓名
     * @param month 月份（1-12）
     * @return 对应的课表列表
     */
    @GetMapping("/by-student-and-month")
    public ResponseEntity<?> getSchedulesByStudentAndMonth(
            @RequestParam String studentName,
            @RequestParam int month) {
        try {
            // 验证参数
            if (studentName == null || studentName.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "学生姓名不能为空");
                return ResponseEntity.badRequest().body(error);
            }
            
            if (month < 1 || month > 12) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "月份必须在1-12之间");
                return ResponseEntity.badRequest().body(error);
            }
            
            log.info("根据学生和月份查询课表: 学生={}, 第{}月", studentName, month);
            
            try {
                List<Schedule> schedules = scheduleService.getSchedulesByStudentAndMonth(studentName, month);
                
                Map<String, Object> response = new HashMap<>();
                response.put("studentName", studentName);
                response.put("month", month + "月");
                response.put("count", schedules.size());
                response.put("schedules", schedules);
                response.put("message", String.format("学生%s%d月共有%d节课", studentName, month, schedules.size()));
                
                return ResponseEntity.ok(response);
            } catch (IllegalArgumentException e) {
                // 处理未找到学生班级的情况
                Map<String, String> error = new HashMap<>();
                error.put("message", e.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        } catch (Exception e) {
            log.error("根据学生和月份查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据学生和月份查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * 根据教师名称和周次查询课表
     *
     * @param teacher 教师名称
     * @param week 周次
     * @return 对应的课表列表
     */
    @GetMapping("/by-teacher-and-week")
    public ResponseEntity<?> getSchedulesByTeacherAndWeek(
            @RequestParam String teacher,
            @RequestParam String week) {
        try {
            // 验证参数
            if (teacher == null || teacher.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "教师名称不能为空");
                return ResponseEntity.badRequest().body(error);
            }
            
            if (!week.matches("\\d+")) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "周次必须是数字，例如：3");
                return ResponseEntity.badRequest().body(error);
            }
            
            log.info("根据教师和周次查询课表: 教师={}, 第{}周", teacher, week);
            List<Schedule> schedules = scheduleService.getSchedulesByTeacherAndWeek(teacher, week);
            
            Map<String, Object> response = new HashMap<>();
            response.put("teacher", teacher);
            response.put("week", "第" + week + "周");
            response.put("count", schedules.size());
            response.put("schedules", schedules);
            response.put("message", String.format("教师%s第%s周共有%d节课", teacher, week, schedules.size()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("根据教师和周次查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据教师和周次查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    /**
     * 根据教师名称和月份查询课表
     *
     * @param teacher 教师名称
     * @param month 月份（1-12）
     * @return 对应的课表列表
     */
    @GetMapping("/by-teacher-and-month")
    public ResponseEntity<?> getSchedulesByTeacherAndMonth(
            @RequestParam String teacher,
            @RequestParam int month) {
        try {
            // 验证参数
            if (teacher == null || teacher.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "教师名称不能为空");
                return ResponseEntity.badRequest().body(error);
            }
            
            if (month < 1 || month > 12) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "月份必须在1-12之间");
                return ResponseEntity.badRequest().body(error);
            }
            
            log.info("根据教师和月份查询课表: 教师={}, 第{}月", teacher, month);
            List<Schedule> schedules = scheduleService.getSchedulesByTeacherAndMonth(teacher, month);
            
            Map<String, Object> response = new HashMap<>();
            response.put("teacher", teacher);
            response.put("month", month + "月");
            response.put("count", schedules.size());
            response.put("schedules", schedules);
            response.put("message", String.format("教师%s%d月共有%d节课", teacher, month, schedules.size()));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("根据教师和月份查询课表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", "根据教师和月份查询课表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}