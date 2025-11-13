package com.itheima.springstart.schedule.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.dao.UserDao;
import com.itheima.springstart.schedule.model.Student;
import com.itheima.springstart.schedule.model.StudentUser;
import com.itheima.springstart.schedule.model.Teacher;
import com.itheima.springstart.schedule.model.TeacherUser;
import com.itheima.springstart.schedule.model.User;
import com.itheima.springstart.schedule.repository.StudentRepository;
import com.itheima.springstart.schedule.repository.TeacherRepository;
import com.itheima.springstart.schedule.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDao userDao;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;

    // 创建新用户
    @Transactional
    public User createUser(User user) {
        log.info("创建新用户: {}", user.getUsername());
        
        // 检查用户ID是否已存在
        if (userDao.findUserById(user.getId()).isPresent()) {
            throw new IllegalArgumentException("用户ID已存在: " + user.getId());
        }
        
        // 检查用户名是否已存在
        if (userDao.findUserByUsername(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("用户名已存在: " + user.getUsername());
        }
        
        // 密码加密
        user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
        
        // 设置创建和更新时间
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        // 根据用户类型处理特殊逻辑
        if (user instanceof TeacherUser) {
            TeacherUser teacherUser = (TeacherUser) user;
            if (teacherUser.getTeacher() != null) {
                // 确保教师信息与用户信息一致
                teacherUser.getTeacher().setUserId(user.getId());
                if (user.getName() != null) {
                    teacherUser.getTeacher().setName(user.getName());
                } else if (teacherUser.getTeacher().getName() != null) {
                    user.setName(teacherUser.getTeacher().getName());
                }
            }
        } else if (user instanceof StudentUser) {
            StudentUser studentUser = (StudentUser) user;
            if (studentUser.getStudent() != null) {
                // 确保学生信息与用户信息一致
                studentUser.getStudent().setStudentId(user.getId());
                if (user.getName() != null) {
                    studentUser.getStudent().setStudentName(user.getName());
                } else if (studentUser.getStudent().getStudentName() != null) {
                    user.setName(studentUser.getStudent().getStudentName());
                }
            }
        }
        
        return userRepository.save(user);
    }

    // 批量创建用户
    @Transactional
    public List<User> batchCreateUsers(List<User> users) {
        log.info("批量创建用户: {} 条记录", users.size());
        
        List<User> createdUsers = new ArrayList<>();
        for (User user : users) {
            // 密码加密
            user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
            
            // 设置创建和更新时间
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            
            // 根据用户类型处理特殊逻辑
            if (user instanceof TeacherUser) {
                TeacherUser teacherUser = (TeacherUser) user;
                if (teacherUser.getTeacher() != null) {
                    // 确保教师信息与用户信息一致
                    teacherUser.getTeacher().setUserId(user.getId());
                    if (user.getName() != null) {
                        teacherUser.getTeacher().setName(user.getName());
                    } else if (teacherUser.getTeacher().getName() != null) {
                        user.setName(teacherUser.getTeacher().getName());
                    }
                }
            } else if (user instanceof StudentUser) {
                StudentUser studentUser = (StudentUser) user;
                if (studentUser.getStudent() != null) {
                    // 确保学生信息与用户信息一致
                    studentUser.getStudent().setStudentId(user.getId());
                    if (user.getName() != null) {
                        studentUser.getStudent().setStudentName(user.getName());
                    } else if (studentUser.getStudent().getStudentName() != null) {
                        user.setName(studentUser.getStudent().getStudentName());
                    }
                }
            }
            
            createdUsers.add(user);
        }
        
        return userRepository.saveAll(createdUsers);
    }

    // 获取所有用户
    public List<User> getAllUsers() {
        log.info("获取所有用户");
        return userDao.findAllUsers();
    }

    // 根据 ID 查询用户
    public Optional<User> getUserById(String id) {
        log.info("根据ID查询用户: {}", id);
        return userDao.findUserById(id);
    }

    // 根据姓名查询用户
    public Optional<User> getUserByName(String name) {
        log.info("根据姓名查询用户: {}", name);
        return userDao.findUserByName(name);
    }

    // 更新用户信息
    @Transactional
    public User updateUser(String id, User userDetails) {
        log.info("更新用户信息: {}", id);
        
        Optional<User> userOpt = userDao.findUserById(id);
        if (userOpt.isPresent()) {
            User existingUser = userOpt.get();
            
            // 更新基本信息
            existingUser.setName(userDetails.getName());
            existingUser.setUsername(userDetails.getUsername());
            existingUser.setRole(userDetails.getRole());
            existingUser.setEnabled(userDetails.isEnabled());
            
            // 如果提供了新密码，则更新密码
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                existingUser.setPassword(BCrypt.hashpw(userDetails.getPassword(), BCrypt.gensalt()));
            }
            
            // 更新时间
            existingUser.setUpdatedAt(LocalDateTime.now());
            
            // 根据用户类型更新关联信息
            if (existingUser instanceof TeacherUser && userDetails instanceof TeacherUser) {
                TeacherUser existingTeacherUser = (TeacherUser) existingUser;
                TeacherUser newTeacherUser = (TeacherUser) userDetails;
                
                if (newTeacherUser.getTeacher() != null) {
                    if (existingTeacherUser.getTeacher() == null) {
                        existingTeacherUser.setTeacher(newTeacherUser.getTeacher());
                    } else {
                        // 更新教师信息
                        Teacher existingTeacher = existingTeacherUser.getTeacher();
                        Teacher newTeacher = newTeacherUser.getTeacher();
                        
                        if (newTeacher.getName() != null) existingTeacher.setName(newTeacher.getName());
                        if (newTeacher.getGender() != null) existingTeacher.setGender(newTeacher.getGender());
                        if (newTeacher.getEthnic() != null) existingTeacher.setEthnic(newTeacher.getEthnic());
                        if (newTeacher.getUnit() != null) existingTeacher.setUnit(newTeacher.getUnit());
                        if (newTeacher.getExternal() != null) existingTeacher.setExternal(newTeacher.getExternal());
                        if (newTeacher.getTitle() != null) existingTeacher.setTitle(newTeacher.getTitle());
                        if (newTeacher.getPhone() != null) existingTeacher.setPhone(newTeacher.getPhone());
                        if (newTeacher.getEmail() != null) existingTeacher.setEmail(newTeacher.getEmail());
                    }
                }
            } else if (existingUser instanceof StudentUser && userDetails instanceof StudentUser) {
                StudentUser existingStudentUser = (StudentUser) existingUser;
                StudentUser newStudentUser = (StudentUser) userDetails;
                
                if (newStudentUser.getStudent() != null) {
                    if (existingStudentUser.getStudent() == null) {
                        existingStudentUser.setStudent(newStudentUser.getStudent());
                    } else {
                        // 更新学生信息
                        Student existingStudent = existingStudentUser.getStudent();
                        Student newStudent = newStudentUser.getStudent();
                        
                        if (newStudent.getStudentName() != null) existingStudent.setStudentName(newStudent.getStudentName());
                        if (newStudent.getGender() != null) existingStudent.setGender(newStudent.getGender());
                        if (newStudent.getClassName() != null) existingStudent.setClassName(newStudent.getClassName());
                        if (newStudent.getMajor() != null) existingStudent.setMajor(newStudent.getMajor());
                        if (newStudent.getMajorDirection() != null) existingStudent.setMajorDirection(newStudent.getMajorDirection());
                        if (newStudent.getDepartment() != null) existingStudent.setDepartment(newStudent.getDepartment());
                    }
                }
            }
            
            return userRepository.save(existingUser);
        } else {
            throw new IllegalArgumentException("用户不存在: " + id);
        }
    }

    // 删除用户
    @Transactional
    public boolean deleteUser(String id) {
        log.info("删除用户: {}", id);
        
        Optional<User> userOpt = userDao.findUserById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // 根据用户类型删除关联信息
            if (user instanceof TeacherUser) {
                TeacherUser teacherUser = (TeacherUser) user;
                if (teacherUser.getTeacher() != null) {
                    teacherRepository.delete(teacherUser.getTeacher());
                }
            } else if (user instanceof StudentUser) {
                StudentUser studentUser = (StudentUser) user;
                if (studentUser.getStudent() != null) {
                    studentRepository.delete(studentUser.getStudent());
                }
            }
            
            userRepository.delete(user);
            return true;
        }
        throw new IllegalArgumentException("用户不存在: " + id);
    }
    
    // 批量删除用户
    @Transactional
    public void batchDeleteUsers(List<String> ids) {
        log.info("批量删除用户: {} 条记录", ids.size());
        
        for (String id : ids) {
            deleteUser(id);
        }
    }
    
    // 搜索用户
    public List<User> searchUsers(String keyword, String role, Boolean enabled) {
        log.info("搜索用户: keyword={}, role={}, enabled={}", keyword, role, enabled);
        return userDao.searchUsers(keyword, role, enabled);
    }
    
    // 验证登录
    @Transactional
    public boolean validateLogin(String name, String password) {
        log.info("验证用户登录: {}", name);
        
        Optional<User> userOpt = userDao.findUserByName(name);
        if (!userOpt.isPresent()) {
            userOpt = userDao.findUserByUsername(name);
        }
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // 检查账号是否锁定
            if (user.isAccountLocked()) {
                throw new IllegalStateException("账号已锁定，请联系管理员");
            }
            
            // 检查账号是否启用
            if (!user.isEnabled()) {
                throw new IllegalStateException("账号已禁用，请联系管理员");
            }
            
            // 验证密码
            boolean valid = BCrypt.checkpw(password, user.getPassword());
            
            if (valid) {
                // 登录成功，重置登录尝试次数并更新最后登录时间
                user.setLoginAttempts(0);
                user.setLastLoginTime(LocalDateTime.now());
                userRepository.save(user);
                return true;
            } else {
                // 登录失败，增加登录尝试次数
                user.setLoginAttempts(user.getLoginAttempts() + 1);
                
                // 如果登录尝试次数超过5次，锁定账号
                if (user.getLoginAttempts() >= 5) {
                    user.setAccountLocked(true);
                    log.warn("用户 {} 登录尝试次数过多，账号已锁定", name);
                }
                
                userRepository.save(user);
                return false;
            }
        }
        
        return false;
    }
    
    // 解锁用户
    @Transactional
    public void unlockUser(String id) {
        log.info("解锁用户: {}", id);
        
        Optional<User> userOpt = userDao.findUserById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setAccountLocked(false);
            user.setLoginAttempts(0);
            userRepository.save(user);
        } else {
            throw new IllegalArgumentException("用户不存在: " + id);
        }
    }
    
    // 修改密码
    @Transactional
    public void changePassword(String id, String oldPassword, String newPassword) {
        log.info("修改用户密码: {}", id);
        
        Optional<User> userOpt = userDao.findUserById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // 验证旧密码
            if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
                throw new IllegalArgumentException("旧密码不正确");
            }
            
            // 设置新密码
            user.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
            user.setUpdatedAt(LocalDateTime.now());
            
            userRepository.save(user);
        } else {
            throw new IllegalArgumentException("用户不存在: " + id);
        }
    }
    
    // 获取用户统计信息
    public Map<String, Object> getUserStatistics() {
        log.info("获取用户统计信息");
        return userDao.getUserStatistics();
    }
    
    // 获取不活跃用户
    public List<User> getInactiveUsers(int days) {
        log.info("获取 {} 天内不活跃的用户", days);
        return userDao.findInactiveUsers(days);
    }
    
    // 获取登录尝试次数过多的用户
    public List<User> getUsersWithHighLoginAttempts(int threshold) {
        log.info("获取登录尝试次数超过 {} 次的用户", threshold);
        return userDao.findUsersWithHighLoginAttempts(threshold);
    }
    
    // 获取用户详细信息（根据角色返回不同信息）
    public ResponseEntity<?> getUserInfo(String userId) {
        log.info("获取用户详细信息: {}", userId);
        
        Optional<User> userOpt = userDao.findUserById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("name", user.getName());
            userInfo.put("role", user.getRole());
            userInfo.put("enabled", user.isEnabled());
            userInfo.put("lastLoginTime", user.getLastLoginTime());
            
            // 根据用户类型返回不同的信息
            if (user instanceof TeacherUser) {
                TeacherUser teacherUser = (TeacherUser) user;
                if (teacherUser.getTeacher() != null) {
                    Teacher teacher = teacherUser.getTeacher();
                    userInfo.put("teacherId", teacher.getId());
                    userInfo.put("teacherName", teacher.getName());
                    userInfo.put("gender", teacher.getGender());
                    userInfo.put("ethnic", teacher.getEthnic());
                    userInfo.put("unit", teacher.getUnit());
                    userInfo.put("external", teacher.getExternal());
                    userInfo.put("title", teacher.getTitle());
                    userInfo.put("phone", teacher.getPhone());
                    userInfo.put("email", teacher.getEmail());
                }
            } else if (user instanceof StudentUser) {
                StudentUser studentUser = (StudentUser) user;
                if (studentUser.getStudent() != null) {
                    Student student = studentUser.getStudent();
                    userInfo.put("studentId", student.getStudentId());
                    userInfo.put("studentName", student.getStudentName());
                    userInfo.put("gender", student.getGender());
                    userInfo.put("className", student.getClassName());
                    userInfo.put("major", student.getMajor());
                    userInfo.put("majorDirection", student.getMajorDirection());
                    userInfo.put("department", student.getDepartment());
                }
            }
            
            return ResponseEntity.ok(userInfo);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "用户不存在: " + userId));
        }
    }

    // 创建教师用户
    @Transactional
    public TeacherUser createTeacherUser(TeacherUser teacherUser) {
        log.info("创建教师用户: {}", teacherUser.getUsername());

        // 获取教师信息
        Teacher teacher = teacherUser.getTeacher();
        if (teacher == null) {
            throw new IllegalArgumentException("教师信息不能为空");
        }

        // 设置角色
        teacherUser.setRole("TEACHER");

        // 同步姓名
        if (teacherUser.getName() == null && teacher.getName() != null) {
            teacherUser.setName(teacher.getName());
        } else if (teacher.getName() == null && teacherUser.getName() != null) {
            teacher.setName(teacherUser.getName());
        }

        // 设置关联ID
        teacher.setUserId(teacherUser.getId());

        // 保存教师信息
        teacherRepository.save(teacher);

        return (TeacherUser) createUser(teacherUser);
    }

    // 创建学生用户
    @Transactional
    public StudentUser createStudentUser(StudentUser studentUser) {
        log.info("创建学生用户: {}", studentUser.getUsername());

        // 获取学生信息
        Student student = studentUser.getStudent();
        if (student == null) {
            throw new IllegalArgumentException("学生信息不能为空");
        }

        // 设置角色
        studentUser.setRole("STUDENT");

        // 同步姓名
        if (studentUser.getName() == null && student.getStudentName() != null) {
            studentUser.setName(student.getStudentName());
        } else if (student.getStudentName() == null && studentUser.getName() != null) {
            student.setStudentName(studentUser.getName());
        }

        // 设置关联ID
        student.setStudentId(studentUser.getId());

        // 保存学生信息
        studentRepository.save(student);

        return (StudentUser) createUser(studentUser);
    }
}