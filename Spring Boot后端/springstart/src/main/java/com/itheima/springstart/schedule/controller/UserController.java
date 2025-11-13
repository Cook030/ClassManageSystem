package com.itheima.springstart.schedule.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.itheima.springstart.schedule.service.UserExcelUploadService;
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

import com.itheima.springstart.schedule.model.User;
import com.itheima.springstart.schedule.model.TeacherUser;
import com.itheima.springstart.schedule.model.StudentUser;
import com.itheima.springstart.schedule.service.UserService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@CrossOrigin(origins = "http://localhost:8001")
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserExcelUploadService userExcelUploadService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadUserExcel(@RequestParam("file") MultipartFile file) {
        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "文件为空，请上传有效的Excel文件"));
            }

            // 调用 UserExcelUploadService 处理 Excel 文件
            List<User> users = userExcelUploadService.uploadUserData(file);

            // 返回成功响应
            return ResponseEntity.ok(Map.of(
                    "message", "Excel文件上传成功，数据已导入数据库",
                    "totalUsers", users.size()
            ));
        } catch (IOException e) {
            // 处理文件读取异常
            log.error("上传Excel文件失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "文件上传失败：" + e.getMessage()));
        } catch (Exception e) {
            // 处理其他异常
            log.error("上传Excel文件失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "文件上传失败：" + e.getMessage()));
        }
    }

    // 创建新用户
    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (IllegalArgumentException e) {
            log.error("创建用户失败", e);
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // 批量创建用户
    @PostMapping("/batch")
    public ResponseEntity<?> batchCreateUsers(@Valid @RequestBody List<User> users) {
        try {
            List<User> createdUsers = userService.batchCreateUsers(users);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUsers);
        } catch (IllegalArgumentException e) {
            log.error("批量创建用户失败", e);
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // 获取所有用户
    @GetMapping
    public ResponseEntity<?> getAllUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean enabled) {
        try {
            List<User> users;
            if (keyword != null || role != null || enabled != null) {
                users = userService.searchUsers(keyword, role, enabled);
            } else {
                users = userService.getAllUsers();
            }
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "获取用户列表失败：" + e.getMessage()));
        }
    }

    // 根据 ID 查询用户
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        log.info("根据ID查询用户: {}", id);
        return userService.getUserById(id)
                .map(user -> {
                    log.info("用户查询成功: {}", user);
                    return ResponseEntity.ok().body(user);
                })
                .orElseGet(() -> {
                    log.warn("用户不存在: {}", id);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body((User) Map.of("message", "用户不存在：" + id));
                });
    }

    // 根据姓名查询用户
    @GetMapping("/by-name/{name}")
    public ResponseEntity<?> getUserByName(@PathVariable String name) {
        log.info("根据姓名查询用户: {}", name);
        return userService.getUserByName(name)
                .map(user -> {
                    log.info("用户查询成功: {}", user);
                    return ResponseEntity.ok().body(user);
                })
                .orElseGet(() -> {
                    log.warn("用户不存在: {}", name);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body((User) Map.of("message", "用户不存在：" + name));
                });
    }

    // 更新用户信息
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @Valid @RequestBody User user) {
        try {
            User updatedUser = userService.updateUser(id, user);
            return ResponseEntity.ok(updatedUser);
        } catch (IllegalArgumentException e) {
            log.error("更新用户失败", e);
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // 删除用户
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable String id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("删除用户失败", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    // 批量删除用户
    @DeleteMapping("/batch")
    public ResponseEntity<?> batchDeleteUsers(@RequestBody List<String> ids) {
        try {
            userService.batchDeleteUsers(ids);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("批量删除用户失败", e);
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // 用户登录
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String name, @RequestParam String password) {
        try {
            boolean valid = userService.validateLogin(name, password);
            if (valid) {
                // 获取用户信息
                return userService.getUserByName(name)
                        .map(user -> {
                            Map<String, Object> response = new HashMap<>();
                            response.put("message", "登录成功");
                            response.put("userId", user.getId());
                            response.put("username", user.getUsername());
                            response.put("role", user.getRole());
                            
                            // 根据用户类型返回不同的信息
                            if (user instanceof TeacherUser) {
                                response.put("userType", "TEACHER");
                            } else if (user instanceof StudentUser) {
                                response.put("userType", "STUDENT");
                            }
                            
                            return ResponseEntity.ok(response);
                        })
                        .orElseGet(() -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(Map.of("message", "登录成功但获取用户信息失败")));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "用户名或密码错误"));
            }
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // 解锁用户
    @PostMapping("/{id}/unlock")
    public ResponseEntity<?> unlockUser(@PathVariable String id) {
        try {
            userService.unlockUser(id);
            return ResponseEntity.ok(Map.of("message", "用户解锁成功"));
        } catch (IllegalArgumentException e) {
            log.error("解锁用户失败", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // 修改密码
    @PostMapping("/{id}/change-password")
    public ResponseEntity<?> changePassword(
            @PathVariable String id,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        try {
            userService.changePassword(id, oldPassword, newPassword);
            return ResponseEntity.ok(Map.of("message", "密码修改成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // 获取用户统计信息
    @GetMapping("/statistics")
    public ResponseEntity<?> getUserStatistics() {
        try {
            return ResponseEntity.ok(userService.getUserStatistics());
        } catch (Exception e) {
            log.error("获取用户统计信息失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "获取用户统计信息失败：" + e.getMessage()));
        }
    }

    // 获取不活跃用户
    @GetMapping("/inactive")
    public ResponseEntity<?> getInactiveUsers(@RequestParam(defaultValue = "30") int days) {
        try {
            return ResponseEntity.ok(userService.getInactiveUsers(days));
        } catch (Exception e) {
            log.error("获取不活跃用户列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "获取不活跃用户列表失败：" + e.getMessage()));
        }
    }

    // 获取登录尝试次数过多的用户
    @GetMapping("/high-login-attempts")
    public ResponseEntity<?> getUsersWithHighLoginAttempts(
            @RequestParam(defaultValue = "3") int threshold) {
        try {
            return ResponseEntity.ok(userService.getUsersWithHighLoginAttempts(threshold));
        } catch (Exception e) {
            log.error("获取登录尝试次数过多的用户列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "获取登录尝试次数过多的用户列表失败：" + e.getMessage()));
        }
    }

    // 获取用户详细信息（包括角色特定信息）
    @GetMapping("/info")
    public ResponseEntity<?> getUserInfo(@RequestParam String userId) {
        return userService.getUserInfo(userId);
    }
    
    // 创建教师用户
    @PostMapping("/teacher")
    public ResponseEntity<?> createTeacherUser(@Valid @RequestBody Map<String, Object> requestBody) {
        try {
            // 从请求体中提取用户信息和教师信息
            TeacherUser teacherUser = new TeacherUser();
            
            // 设置用户基本信息
            if (requestBody.containsKey("id")) teacherUser.setId((String) requestBody.get("id"));
            if (requestBody.containsKey("username")) teacherUser.setUsername((String) requestBody.get("username"));
            if (requestBody.containsKey("password")) teacherUser.setPassword((String) requestBody.get("password"));
            if (requestBody.containsKey("name")) teacherUser.setName((String) requestBody.get("name"));
            
            // 创建教师用户
            TeacherUser createdUser = userService.createTeacherUser(teacherUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (IllegalArgumentException e) {
            log.error("创建教师用户失败", e);
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
    
    // 创建学生用户
    @PostMapping("/student")
    public ResponseEntity<?> createStudentUser(@Valid @RequestBody Map<String, Object> requestBody) {
        try {
            // 从请求体中提取用户信息和学生信息
            StudentUser studentUser = new StudentUser();
            
            // 设置用户基本信息
            if (requestBody.containsKey("id")) studentUser.setId((String) requestBody.get("id"));
            if (requestBody.containsKey("username")) studentUser.setUsername((String) requestBody.get("username"));
            if (requestBody.containsKey("password")) studentUser.setPassword((String) requestBody.get("password"));
            if (requestBody.containsKey("name")) studentUser.setName((String) requestBody.get("name"));
            
            // 创建学生用户
            StudentUser createdUser = userService.createStudentUser(studentUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (IllegalArgumentException e) {
            log.error("创建学生用户失败", e);
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}