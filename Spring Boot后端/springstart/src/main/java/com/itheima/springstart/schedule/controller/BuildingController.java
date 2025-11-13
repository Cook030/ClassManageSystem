package com.itheima.springstart.schedule.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

import com.itheima.springstart.schedule.model.Building;
import com.itheima.springstart.schedule.service.BuildingExcelUploadService;
import com.itheima.springstart.schedule.service.BuildingService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@CrossOrigin(origins = "http://localhost:8001")
@RequestMapping("/buildings")
public class BuildingController {

    private final BuildingService buildingService;
    private final BuildingExcelUploadService buildingExcelUploadService;

    public BuildingController(BuildingService buildingService, BuildingExcelUploadService buildingExcelUploadService) {
        this.buildingService = buildingService;
        this.buildingExcelUploadService = buildingExcelUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadExcel(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        try {
            if (file.isEmpty()) {
                log.warn("上传的文件为空");
                return ResponseEntity.badRequest().body(Map.of("error", "文件为空，请上传有效的Excel文件！"));
            }
            buildingExcelUploadService.saveBuildingsFromExcel(file);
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
    public ResponseEntity<?> addBuilding(@Valid @RequestBody Building building) {
        try {
            Building savedBuilding = buildingService.addBuilding(building);
            log.info("教学楼已成功添加: {}", savedBuilding.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedBuilding);
        } catch (IllegalArgumentException e) {
            log.error("添加教学楼失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Building>> getAllBuildings() {
        log.info("获取所有教学楼信息");
        return ResponseEntity.ok(buildingService.getAllBuildings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Building> getBuildingById(@PathVariable String id) {
        Optional<Building> building = buildingService.getBuildingById(id);
        if (building.isPresent()) {
            log.info("获取教学楼信息: {}", id);
            return ResponseEntity.ok(building.get());
        }
        log.warn("未找到ID为 {} 的教学楼", id);
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/available")
    public ResponseEntity<List<Building>> getAvailableBuildings() {
        log.info("获取所有可用教学楼信息");
        return ResponseEntity.ok(buildingService.getAvailableBuildings());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Building>> searchBuildings(@RequestParam String keyword) {
        log.info("搜索教学楼，关键字: {}", keyword);
        return ResponseEntity.ok(buildingService.searchBuildings(keyword));
    }

    @GetMapping("/campus/{campus}/available/{available}")
    public ResponseEntity<List<Building>> getBuildingsByCampusAndAvailable(
            @PathVariable String campus,
            @PathVariable String available) {
        log.info("获取校区为 {} 且可用状态为 {} 的教学楼", campus, available);
        return ResponseEntity.ok(buildingService.getBuildingsByCampusAndAvailable(campus, available));
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> existsById(@PathVariable String id) {
        log.info("检查教学楼是否存在: {}", id);
        return ResponseEntity.ok(buildingService.existsById(id));
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getBuildingCount() {
        log.info("获取教学楼总数");
        return ResponseEntity.ok(Map.of("count", buildingService.getBuildingCount()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBuilding(@PathVariable String id, @Valid @RequestBody Building building) {
        try {
            building.setId(id);
            Building updatedBuilding = buildingService.updateBuilding(building);
            log.info("教学楼已成功更新: {}", id);
            return ResponseEntity.ok(updatedBuilding);
        } catch (IllegalArgumentException e) {
            log.error("更新教学楼失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBuilding(@PathVariable String id) {
        try {
            buildingService.deleteBuilding(id);
            log.info("教学楼已成功删除: {}", id);
            return ResponseEntity.ok(Map.of("message", "教学楼已成功删除"));
        } catch (IllegalArgumentException e) {
            log.error("删除教学楼失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteAllBuildings() {
        buildingService.deleteAllBuildings();
        log.info("所有教学楼已成功删除");
        return ResponseEntity.ok(Map.of("message", "所有教学楼已成功删除"));
    }

    @GetMapping("/campus/{campus}")
    public ResponseEntity<List<Building>> getBuildingsByCampus(@PathVariable String campus) {
        log.info("获取校区为 {} 的教学楼", campus);
        return ResponseEntity.ok(buildingService.getBuildingsByCampus(campus));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<Building> getBuildingByName(@PathVariable String name) {
        Optional<Building> building = buildingService.getBuildingByName(name);
        if (building.isPresent()) {
            log.info("获取教学楼信息: {}", name);
            return ResponseEntity.ok(building.get());
        }
        log.warn("未找到名称为 {} 的教学楼", name);
        return ResponseEntity.notFound().build();
    }
}