package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.MajorDataEntity;
import com.itheima.springstart.schedule.service.MajorDataService;
import com.itheima.springstart.schedule.service.MajorDataExcelUploadService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@CrossOrigin(origins = "http://localhost:8001")
@RequestMapping("/majors")
public class MajorDataController {

    private final MajorDataService majorDataService;
    private final MajorDataExcelUploadService majorDataExcelUploadService;

    @Autowired
    public MajorDataController(MajorDataService majorDataService, MajorDataExcelUploadService majorDataExcelUploadService) {
        this.majorDataService = majorDataService;
        this.majorDataExcelUploadService = majorDataExcelUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            log.warn("上传的文件为空");
            return ResponseEntity.badRequest().body(Map.of("error", "文件为空，请上传有效的 Excel 文件"));
        }
        try {
            majorDataExcelUploadService.saveMajorDataFromExcel(file);
            log.info("Excel数据已成功导入");
            return ResponseEntity.ok(Map.of("message", "Excel 数据已成功导入"));
        } catch (Exception e) {
            log.error("导入Excel数据时出现错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "导入数据失败：" + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> addMajor(@Valid @RequestBody MajorDataEntity major) {
        try {
            MajorDataEntity savedMajor = majorDataService.addMajor(major);
            log.info("专业信息已成功添加: {}", savedMajor.getMajorId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMajor);
        } catch (IllegalArgumentException e) {
            log.error("添加专业信息失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<MajorDataEntity>> getAllMajors() {
        log.info("获取所有专业信息");
        return ResponseEntity.ok(majorDataService.getAllMajors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMajorById(@PathVariable String id) {
        log.info("获取专业信息: {}", id);
        Optional<MajorDataEntity> major = majorDataService.getMajorById(id);
        if (major.isPresent()) {
            return ResponseEntity.ok(major.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "未找到ID为 " + id + " 的专业"));
        }
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Map<String, Boolean>> existsById(@PathVariable String id) {
        log.info("检查专业是否存在: {}", id);
        return ResponseEntity.ok(Map.of("exists", majorDataService.existsById(id)));
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getMajorCount() {
        log.info("获取专业总数");
        return ResponseEntity.ok(Map.of("count", majorDataService.getMajorCount()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateMajor(@PathVariable String id, @Valid @RequestBody MajorDataEntity major) {
        try {
            if (!majorDataService.existsById(id)) {
                log.warn("专业不存在: {}", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "未找到ID为 " + id + " 的专业"));
            }
            major.setMajorId(id);
            MajorDataEntity updatedMajor = majorDataService.updateMajor(major);
            log.info("专业信息已成功更新: {}", id);
            return ResponseEntity.ok(updatedMajor);
        } catch (IllegalArgumentException e) {
            log.error("更新专业信息失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMajor(@PathVariable String id) {
        try {
            if (!majorDataService.existsById(id)) {
                log.warn("专业不存在: {}", id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "未找到ID为 " + id + " 的专业"));
            }
            majorDataService.deleteMajor(id);
            log.info("专业信息已成功删除: {}", id);
            return ResponseEntity.ok(Map.of("message", "专业已成功删除"));
        } catch (Exception e) {
            log.error("删除专业信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<?> deleteAllMajors() {
        try {
            majorDataService.deleteAllMajors();
            log.info("所有专业信息已成功删除");
            return ResponseEntity.ok(Map.of("message", "所有专业已成功删除"));
        } catch (Exception e) {
            log.error("删除所有专业信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getMajorByName(@PathVariable String name) {
        log.info("通过名称查询专业: {}", name);
        Optional<MajorDataEntity> major = majorDataService.getMajorByName(name);
        if (major.isPresent()) {
            return ResponseEntity.ok(major.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "未找到名称为 " + name + " 的专业"));
        }
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<MajorDataEntity>> getMajorsByDepartment(@PathVariable String department) {
        log.info("查询院系下的所有专业: {}", department);
        return ResponseEntity.ok(majorDataService.getMajorsByDepartment(department));
    }

    @GetMapping("/duration/{duration}")
    public ResponseEntity<List<MajorDataEntity>> getMajorsByStudyDuration(@PathVariable Integer duration) {
        log.info("查询学制为 {} 年的专业", duration);
        return ResponseEntity.ok(majorDataService.getMajorsByStudyDuration(duration));
    }

    @GetMapping("/education-level/{level}")
    public ResponseEntity<List<MajorDataEntity>> getMajorsByEducationLevel(@PathVariable String level) {
        log.info("查询学历层次为 {} 的专业", level);
        return ResponseEntity.ok(majorDataService.getMajorsByEducationLevel(level));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<MajorDataEntity>> getMajorsByEstablishmentStatus(@PathVariable String status) {
        log.info("查询设立状态为 {} 的专业", status);
        return ResponseEntity.ok(majorDataService.getMajorsByEstablishmentStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<List<MajorDataEntity>> searchMajors(@RequestParam String keyword) {
        log.info("搜索专业，关键词: {}", keyword);
        return ResponseEntity.ok(majorDataService.searchMajors(keyword));
    }
}
