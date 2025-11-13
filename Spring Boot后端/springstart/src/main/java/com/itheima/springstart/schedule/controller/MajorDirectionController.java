package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.MajorDirectionEntity;
import com.itheima.springstart.schedule.service.MajorDirectionService;
import com.itheima.springstart.schedule.service.MajorDirectionExcelUploadService;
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
@RequestMapping("/majordirections")
public class MajorDirectionController {

    private final MajorDirectionService majorDirectionService;
    private final MajorDirectionExcelUploadService majorDirectionExcelUploadService;

    @Autowired
    public MajorDirectionController(MajorDirectionService majorDirectionService, 
                                  MajorDirectionExcelUploadService majorDirectionExcelUploadService) {
        this.majorDirectionService = majorDirectionService;
        this.majorDirectionExcelUploadService = majorDirectionExcelUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            log.warn("上传的文件为空");
            return ResponseEntity.badRequest().body(Map.of("error", "文件为空，请上传有效的 Excel 文件"));
        }
        try {
            majorDirectionExcelUploadService.saveMajorDirectionsFromExcel(file);
            log.info("Excel数据已成功导入");
            return ResponseEntity.ok(Map.of("message", "Excel 数据已成功导入"));
        } catch (Exception e) {
            log.error("导入Excel数据时出现错误", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "导入数据失败：" + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> addMajorDirection(@Valid @RequestBody MajorDirectionEntity majorDirection) {
        try {
            MajorDirectionEntity savedDirection = majorDirectionService.addMajorDirection(majorDirection);
            log.info("专业方向已成功添加: {}", savedDirection.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedDirection);
        } catch (IllegalArgumentException e) {
            log.error("添加专业方向失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<MajorDirectionEntity>> getAllMajorDirections() {
        log.info("获取所有专业方向");
        return ResponseEntity.ok(majorDirectionService.getAllMajorDirections());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMajorDirectionById(@PathVariable String id) {
        log.info("获取专业方向: {}", id);
        Optional<MajorDirectionEntity> direction = majorDirectionService.getMajorDirectionById(id);
        if (direction.isPresent()) {
            return ResponseEntity.ok(direction.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "未找到ID为 " + id + " 的专业方向"));
        }
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Map<String, Boolean>> existsById(@PathVariable String id) {
        log.info("检查专业方向是否存在: {}", id);
        return ResponseEntity.ok(Map.of("exists", majorDirectionService.existsById(id)));
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getMajorDirectionCount() {
        log.info("获取专业方向总数");
        return ResponseEntity.ok(Map.of("count", majorDirectionService.getMajorDirectionCount()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateMajorDirection(@PathVariable String id, 
                                                @Valid @RequestBody MajorDirectionEntity majorDirection) {
        try {
            majorDirection.setId(id);
            MajorDirectionEntity updatedDirection = majorDirectionService.updateMajorDirection(majorDirection);
            log.info("专业方向已成功更新: {}", id);
            return ResponseEntity.ok(updatedDirection);
        } catch (IllegalArgumentException e) {
            log.error("更新专业方向失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMajorDirection(@PathVariable String id) {
        try {
            majorDirectionService.deleteMajorDirection(id);
            log.info("专业方向已成功删除: {}", id);
            return ResponseEntity.ok(Map.of("message", "专业方向已成功删除"));
        } catch (IllegalArgumentException e) {
            log.error("删除专业方向失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<?> deleteAllMajorDirections() {
        try {
            majorDirectionService.deleteAllMajorDirections();
            log.info("所有专业方向已成功删除");
            return ResponseEntity.ok(Map.of("message", "所有专业方向已成功删除"));
        } catch (Exception e) {
            log.error("删除所有专业方向失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/grade/{grade}")
    public ResponseEntity<List<MajorDirectionEntity>> getMajorDirectionsByGrade(@PathVariable String grade) {
        log.info("根据年级查询专业方向: {}", grade);
        return ResponseEntity.ok(majorDirectionService.getMajorDirectionsByGrade(grade));
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<MajorDirectionEntity>> getMajorDirectionsByDepartment(@PathVariable String department) {
        log.info("根据院系查询专业方向: {}", department);
        return ResponseEntity.ok(majorDirectionService.getMajorDirectionsByDepartment(department));
    }

    @GetMapping("/major-id/{majorId}")
    public ResponseEntity<List<MajorDirectionEntity>> getMajorDirectionsByMajorId(@PathVariable String majorId) {
        log.info("根据专业ID查询专业方向: {}", majorId);
        return ResponseEntity.ok(majorDirectionService.getMajorDirectionsByMajorId(majorId));
    }

    @GetMapping("/major-name/{majorName}")
    public ResponseEntity<List<MajorDirectionEntity>> getMajorDirectionsByMajorName(@PathVariable String majorName) {
        log.info("根据专业名称查询专业方向: {}", majorName);
        return ResponseEntity.ok(majorDirectionService.getMajorDirectionsByMajorName(majorName));
    }

    @GetMapping("/search")
    public ResponseEntity<List<MajorDirectionEntity>> searchMajorDirections(@RequestParam String keyword) {
        log.info("搜索专业方向，关键词: {}", keyword);
        return ResponseEntity.ok(majorDirectionService.searchMajorDirections(keyword));
    }
}
