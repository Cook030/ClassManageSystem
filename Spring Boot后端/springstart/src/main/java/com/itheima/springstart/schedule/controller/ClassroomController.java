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

import com.itheima.springstart.schedule.model.Classroom;
import com.itheima.springstart.schedule.service.ClassroomExcelUploadService;
import com.itheima.springstart.schedule.service.ClassroomService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@CrossOrigin(origins = {"http://localhost:8001", "http://localhost:3000", "http://localhost:5000"})
@RequestMapping("/classrooms")
public class ClassroomController {

    private final ClassroomService classroomService;
    private final ClassroomExcelUploadService classroomUploadService;

    public ClassroomController(ClassroomService classroomService, ClassroomExcelUploadService classroomUploadService) {
        this.classroomService = classroomService;
        this.classroomUploadService = classroomUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadExcel(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        try {
            if (file.isEmpty()) {
                log.warn("上传的文件为空");
                return ResponseEntity.badRequest().body(Map.of("error", "文件为空，请上传有效的Excel文件！"));
            }
            classroomUploadService.saveClassroomsFromExcel(file);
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
    public ResponseEntity<?> addClassroom(@Valid @RequestBody Classroom classroom) {
        try {
            Classroom savedClassroom = classroomService.addClassroom(classroom);
            log.info("教室已成功添加: {}", savedClassroom.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(savedClassroom);
        } catch (IllegalArgumentException e) {
            log.error("添加教室失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Classroom>> getAllClassrooms() {
        log.info("获取所有教室信息");
        return ResponseEntity.ok(classroomService.getAllClassrooms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClassroomById(@PathVariable String id) {
        return classroomService.getClassroomById(id)
                .map(classroom -> {
                    log.info("获取教室信息: {}", id);
                    return ResponseEntity.ok(classroom);
                })
                .orElseGet(() -> {
                    log.warn("未找到ID为 {} 的教室", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping("/search")
    public ResponseEntity<List<Classroom>> searchClassrooms(@RequestParam String keyword) {
        log.info("搜索教室，关键字: {}", keyword);
        return ResponseEntity.ok(classroomService.searchClassrooms(keyword));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Classroom>> getAvailableClassrooms() {
        log.info("获取所有可用教室");
        return ResponseEntity.ok(classroomService.getAvailableClassrooms());
    }

    @GetMapping("/air-conditioned")
    public ResponseEntity<List<Classroom>> getClassroomsWithAirConditioning() {
        log.info("获取所有带空调的教室");
        return ResponseEntity.ok(classroomService.getClassroomsWithAirConditioning());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Classroom>> getClassroomsByType(@PathVariable String type) {
        log.info("获取类型为 {} 的教室", type);
        return ResponseEntity.ok(classroomService.getClassroomsByType(type));
    }

    @GetMapping("/capacity/{minCapacity}")
    public ResponseEntity<List<Classroom>> getClassroomsByMinCapacity(@PathVariable int minCapacity) {
        log.info("获取最小容量为 {} 的教室", minCapacity);
        return ResponseEntity.ok(classroomService.getClassroomsByMinCapacity(minCapacity));
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<Classroom>> getClassroomsByManageDepartment(@PathVariable String department) {
        log.info("获取管理部门为 {} 的教室", department);
        return ResponseEntity.ok(classroomService.getClassroomsByManageDepartment(department));
    }

    @GetMapping("/campus/{campus}")
    public ResponseEntity<List<Classroom>> getClassroomsByCampus(@PathVariable String campus) {
        log.info("获取校区为 {} 的教室", campus);
        return ResponseEntity.ok(classroomService.getClassroomsByCampus(campus));
    }

    @GetMapping("/building/{building}")
    public ResponseEntity<List<Classroom>> getClassroomsByBuilding(@PathVariable String building) {
        log.info("获取教学楼为 {} 的教室", building);
        return ResponseEntity.ok(classroomService.getClassroomsByBuilding(building));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getClassroomByName(@PathVariable String name) {
        return classroomService.getClassroomByName(name)
                .map(classroom -> {
                    log.info("获取教室信息: {}", name);
                    return ResponseEntity.ok(classroom);
                })
                .orElseGet(() -> {
                    log.warn("未找到名称为 {} 的教室", name);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateClassroom(@PathVariable String id, @Valid @RequestBody Classroom classroom) {
        try {
            classroom.setId(id);
            Classroom updatedClassroom = classroomService.updateClassroom(classroom);
            log.info("教室已成功更新: {}", id);
            return ResponseEntity.ok(updatedClassroom);
        } catch (IllegalArgumentException e) {
            log.error("更新教室失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteClassroom(@PathVariable String id) {
        try {
            classroomService.deleteClassroom(id);
            log.info("教室已成功删除: {}", id);
            return ResponseEntity.ok(Map.of("message", "教室已成功删除"));
        } catch (IllegalArgumentException e) {
            log.error("删除教室失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteAllClassrooms() {
        classroomService.deleteAllClassrooms();
        log.info("所有教室已成功删除");
        return ResponseEntity.ok(Map.of("message", "所有教室已成功删除"));
    }

    @GetMapping("/buildings")
    public List<String> getAllBuildings() {
        log.info("获取所有教学楼列表");
        List<String> buildings = classroomService.getAllBuildings();
        log.info("返回教学楼列表: {}", buildings);
        return buildings;
    }

    @GetMapping("/rooms/{building}")
    public List<Classroom> getRoomsByBuilding(@PathVariable String building) {
        log.info("获取教学楼 {} 的所有教室", building);
        List<Classroom> rooms = classroomService.getRoomsByBuilding(building);
        log.info("返回教室数量: {}", rooms.size());
        return rooms;
    }
}
