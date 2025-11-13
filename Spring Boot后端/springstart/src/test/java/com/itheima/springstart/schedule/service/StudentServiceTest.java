package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.dao.StudentDao;
import com.itheima.springstart.schedule.model.Student;
import com.itheima.springstart.schedule.repository.StudentRepository;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentDao studentDao;

    @InjectMocks
    private StudentService studentService;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student("S001", "张三", "男", "计算机1班", "计算机科学", "人工智能", "计算机学院");
    }

    @Test
    void testAddStudent() {
        when(studentRepository.save(student)).thenReturn(student);

        Student savedStudent = studentService.addStudent(student);
        assertNotNull(savedStudent);
        assertEquals("S001", savedStudent.getStudentId());
        assertEquals("张三", savedStudent.getStudentName());

        verify(studentRepository, times(1)).save(student);
    }

    @Test
    void testGetAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(student));

        List<Student> students = studentService.getAllStudents();
        assertEquals(1, students.size());
        assertEquals("张三", students.get(0).getStudentName());

        verify(studentRepository, times(1)).findAll();
    }

    @Test
    void testGetStudentById() {
        when(studentRepository.findById("S001")).thenReturn(Optional.of(student));

        Optional<Student> foundStudent = studentService.getStudentById("S001");
        assertTrue(foundStudent.isPresent());
        assertEquals("张三", foundStudent.get().getStudentName());

        verify(studentRepository, times(1)).findById("S001");
    }

    @Test
    void testUpdateStudent() {
        when(studentRepository.save(student)).thenReturn(student);

        Student updatedStudent = studentService.updateStudent(student);
        assertNotNull(updatedStudent);
        assertEquals("张三", updatedStudent.getStudentName());

        verify(studentRepository, times(1)).save(student);
    }

    @Test
    void testDeleteStudent() {
        doNothing().when(studentRepository).deleteById("S001");

        studentService.deleteStudent("S001");

        verify(studentRepository, times(1)).deleteById("S001");
    }

    @Test
    void testGetStudentByName() {
        when(studentDao.findStudentByName("张三")).thenReturn(List.of(student));

        List<Student> students = studentService.getStudentByName("张三");
        assertEquals(1, students.size());
        assertEquals("张三", students.get(0).getStudentName());

        verify(studentDao, times(1)).findStudentByName("张三");
    }

    @Test
    void testGetScheduleByStudentName() {
        // 模拟返回的课程信息列表
        List<Object> rawList = List.of(new Object[]{"操作系统", "计算机1班", "李老师", "周一", "10:00", "C301"});
        List<Object[]> convertedList = rawList.stream()
                .map(obj -> (Object[]) obj)
                .toList();
        when(studentDao.findScheduleByStudentName("张三")).thenReturn(convertedList);


        // 调用 service 方法
        List<Object[]> schedule = studentService.getScheduleByStudentName("张三");

        // 断言结果
        assertEquals(1, schedule.size()); // 确保返回了一条数据
        assertEquals("操作系统", schedule.get(0)[0]); // 课程名称是否匹配
        assertEquals("计算机1班", schedule.get(0)[1]); // 班级是否匹配
        assertEquals("李老师", schedule.get(0)[2]); // 教师名称是否匹配
        assertEquals("周一", schedule.get(0)[3]); // 星期几是否匹配
        assertEquals("10:00", schedule.get(0)[4]); // 时间是否匹配
        assertEquals("C301", schedule.get(0)[5]); // 教室是否匹配

        // 验证 DAO 方法被调用了一次
        verify(studentDao, times(1)).findScheduleByStudentName("张三");
    }

}
