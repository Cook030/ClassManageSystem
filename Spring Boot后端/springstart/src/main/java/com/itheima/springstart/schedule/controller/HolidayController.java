package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.Holiday;
import com.itheima.springstart.schedule.service.HolidayExcelUploadService;
import com.itheima.springstart.schedule.service.HolidayService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@CrossOrigin(origins = "http://localhost:8001") // 允许来自 http://localhost:3000 的跨域请求
@RequestMapping("/holidays")
public class HolidayController {

    private final HolidayService holidayService;
    private final HolidayExcelUploadService holidayExcelUploadService;

    @Autowired
    public HolidayController(HolidayService holidayService, HolidayExcelUploadService holidayExcelUploadService) {
        this.holidayService = holidayService;
        this.holidayExcelUploadService = holidayExcelUploadService;
    }

    // 上传 Excel 文件并保存假期数据
    @PostMapping("/upload")
    public ResponseEntity<?> uploadHolidayExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            log.warn("上传的文件为空");
            return ResponseEntity.badRequest().body(Map.of("error", "文件为空，请上传有效的 Excel 文件"));
        }
        try {
            holidayExcelUploadService.saveHolidaysFromExcel(file);
            log.info("假期数据已成功从 Excel 文件中导入");
            return ResponseEntity.ok(Map.of("message", "假期数据已成功导入"));
        } catch (Exception e) {
            log.error("导入假期数据时出现错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "导入数据失败：" + e.getMessage()));
        }
    }

    // 添加假期
    @PostMapping
    public ResponseEntity<?> addHoliday(@Valid @RequestBody Holiday holiday) {
        try {
            Holiday savedHoliday = holidayService.addHoliday(holiday);
            log.info("假期信息已成功添加: {}", savedHoliday.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedHoliday);
        } catch (IllegalArgumentException e) {
            log.error("添加假期信息失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 获取所有假期信息
    @GetMapping
    public ResponseEntity<List<Holiday>> getAllHolidays() {
        log.info("获取所有假期信息");
        return ResponseEntity.ok(holidayService.getAllHolidays());
    }

    // 根据 ID 查询假期
    @GetMapping("/{id}")
    public ResponseEntity<?> getHolidayById(@PathVariable String id) {
        log.info("获取假期信息: {}", id);
        Optional<Holiday> holiday = holidayService.getHolidayById(id);
        if (holiday.isPresent()) {
            return ResponseEntity.ok(holiday.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "未找到ID为 " + id + " 的假期"));
        }
    }

    // 更新假期
    @PutMapping("/{id}")
    public ResponseEntity<?> updateHoliday(@PathVariable String id, @Valid @RequestBody Holiday holiday) {
        try {
            holiday.setId(id);
            Holiday updatedHoliday = holidayService.updateHoliday(holiday);
            log.info("假期信息已成功更新: {}", id);
            return ResponseEntity.ok(updatedHoliday);
        } catch (IllegalArgumentException e) {
            log.error("更新假期信息失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 删除假期
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteHoliday(@PathVariable String id) {
        try {
            holidayService.deleteHoliday(id);
            log.info("假期信息已成功删除: {}", id);
            return ResponseEntity.ok(Map.of("message", "假期已成功删除"));
        } catch (IllegalArgumentException e) {
            log.error("删除假期信息失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 根据日期查询假期
    @GetMapping("/date/{date}")
    public ResponseEntity<?> getHolidayByDate(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        Optional<Holiday> holiday = holidayService.getHolidayByDate(date);
        if (holiday.isPresent()) {
            log.info("获取假期信息: {}", date);
            return ResponseEntity.ok(holiday.get());
        } else {
            log.warn("未找到日期为 {} 的假期信息", date);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "未找到指定日期的假期"));
        }
    }

    // 根据星期几查询假期
    @GetMapping("/weekdays/{weekdays}")
    public ResponseEntity<List<Holiday>> getHolidaysByWeekdays(@PathVariable String weekdays) {
        log.info("获取星期为 {} 的假期信息", weekdays);
        return ResponseEntity.ok(holidayService.getHolidaysByWeekdays(weekdays));
    }

    // 根据课程日期查询假期
    @GetMapping("/classdays/{classdays}")
    public ResponseEntity<List<Holiday>> getHolidaysByClassdays(@PathVariable String classdays) {
        log.info("获取课程日期为 {} 的假期信息", classdays);
        return ResponseEntity.ok(holidayService.getHolidaysByClassdays(classdays));
    }

    // 查询指定日期范围内的假期
    @GetMapping("/between")
    public ResponseEntity<List<Holiday>> getHolidaysBetweenDates(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        log.info("获取 {} 到 {} 之间的假期信息", startDate, endDate);
        return ResponseEntity.ok(holidayService.getHolidaysBetweenDates(startDate, endDate));
    }
}