package com.itheima.springstart.schedule.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itheima.springstart.schedule.dao.StudentDao;
import com.itheima.springstart.schedule.model.Student;
import com.itheima.springstart.schedule.repository.StudentRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private StudentDao studentDao;

    @Transactional
    public Student addStudent(Student student) {
        if (studentRepository.existsById(student.getStudentId())) {
            throw new IllegalArgumentException("学生已存在：" + student.getStudentId());
        }
        log.info("新增学生: {}", student);
        return studentRepository.save(student);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(String id) {
        return studentRepository.findById(id);
    }

    public boolean existsById(String id) {
        return studentRepository.existsById(id);
    }

    @Transactional
    public Student updateStudent(Student student) {
        if (!studentRepository.existsById(student.getStudentId())) {
            throw new IllegalArgumentException("学生不存在：" + student.getStudentId());
        }
        log.info("更新学生信息: {}", student);
        return studentRepository.save(student);
    }

    @Transactional
    public void deleteStudent(String id) {
        if (!studentRepository.existsById(id)) {
            throw new IllegalArgumentException("学生不存在：" + id);
        }
        log.info("删除学生: {}", id);
        studentRepository.deleteById(id);
    }

    public List<Student> getStudentByName(String studentName) {
        return studentDao.findStudentByName(studentName);
    }

    public List<Student> getStudentsByClassName(String className) {
        return studentDao.findStudentsByClassName(className);
    }

    public List<Student> getStudentsByMajor(String major) {
        return studentDao.findStudentsByMajor(major);
    }

    public List<Student> getStudentsByDepartment(String department) {
        return studentDao.findStudentsByDepartment(department);
    }

    public List<Student> searchStudents(String keyword, String department, String major) {
        return studentDao.searchStudents(keyword, department, major);
    }

    public Map<String, Object> getStudentStatistics() {
        List<Student> allStudents = getAllStudents();
        Map<String, Object> statistics = new HashMap<>();
        
        // 总学生数
        statistics.put("totalStudents", allStudents.size());
        
        // 按院系统计
        Map<String, Long> departmentStats = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getDepartment, Collectors.counting()));
        statistics.put("departmentDistribution", departmentStats);
        
        // 按专业统计
        Map<String, Long> majorStats = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getMajor, Collectors.counting()));
        statistics.put("majorDistribution", majorStats);
        
        // 按性别统计
        Map<String, Long> genderStats = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getGender, Collectors.counting()));
        statistics.put("genderDistribution", genderStats);
        
        // 按班级统计
        Map<String, Long> classStats = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getClassName, Collectors.counting()));
        statistics.put("classDistribution", classStats);
        
        return statistics;
    }


    @Transactional
    public List<Student> batchAddStudents(List<Student> students) {
        for (Student student : students) {
            if (studentRepository.existsById(student.getStudentId())) {
                throw new IllegalArgumentException("学生已存在：" + student.getStudentId());
            }
        }
        log.info("批量新增学生, 数量: {}", students.size());
        return studentRepository.saveAll(students);
    }

    @Transactional
    public void batchDeleteStudents(List<String> ids) {
        for (String id : ids) {
            if (!studentRepository.existsById(id)) {
                throw new IllegalArgumentException("学生不存在：" + id);
            }
        }
        log.info("批量删除学生, 数量: {}", ids.size());
        studentRepository.deleteAllById(ids);
    }

    public Map<String, Object> getAdvancedStatistics() {
        List<Student> allStudents = getAllStudents();
        Map<String, Object> statistics = new HashMap<>();
        
        // 基础统计
        statistics.putAll(getStudentStatistics());
        
        // 专业方向分布
        Map<String, Long> directionStats = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getMajorDirection, Collectors.counting()));
        statistics.put("majorDirectionDistribution", directionStats);
        
        // 院系-专业组合分布
        Map<String, Map<String, Long>> deptMajorStats = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getDepartment,
                        Collectors.groupingBy(Student::getMajor, Collectors.counting())));
        statistics.put("departmentMajorDistribution", deptMajorStats);
        
        // 性别比例
        double totalStudents = allStudents.size();
        Map<String, Double> genderRatio = allStudents.stream()
                .collect(Collectors.groupingBy(Student::getGender,
                        Collectors.collectingAndThen(Collectors.counting(),
                                count -> count / totalStudents * 100)));
        statistics.put("genderRatio", genderRatio);
        
        return statistics;
    }

    public boolean validateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("学生信息不能为空");
        }
        
        // 学号格式验证
        if (!student.getStudentId().matches("^\\d{8,12}$")) {
            throw new IllegalArgumentException("学号必须是8-12位数字");
        }
        
        // 姓名格式验证
        if (!student.getStudentName().matches("^[\\u4e00-\\u9fa5]{2,20}$")) {
            throw new IllegalArgumentException("姓名必须是2-20个汉字");
        }
        
        // 性别验证
        if (!student.getGender().matches("^[男女]$")) {
            throw new IllegalArgumentException("性别只能是'男'或'女'");
        }
        
        // 班级格式验证
        if (!student.getClassName().matches("^[\\w-]{4,50}$")) {
            throw new IllegalArgumentException("班级格式不正确");
        }
        
        // 专业长度验证
        if (student.getMajor().length() < 2 || student.getMajor().length() > 50) {
            throw new IllegalArgumentException("专业名称长度必须在2-50个字符之间");
        }
        
        // 专业方向长度验证
        if (student.getMajorDirection().length() < 2 || student.getMajorDirection().length() > 50) {
            throw new IllegalArgumentException("专业方向长度必须在2-50个字符之间");
        }
        
        // 院系长度验证
        if (student.getDepartment().length() < 2 || student.getDepartment().length() > 50) {
            throw new IllegalArgumentException("院系名称长度必须在2-50个字符之间");
        }
        
        return true;
    }

    public List<Student> getStudentsByMajorDirection(String majorDirection) {
        return getAllStudents().stream()
                .filter(s -> s.getMajorDirection().equals(majorDirection))
                .collect(Collectors.toList());
    }

    public Map<String, List<Student>> getStudentsByGrade() {
        return getAllStudents().stream()
                .collect(Collectors.groupingBy(s -> s.getClassName().substring(0, 4)));
    }
}
