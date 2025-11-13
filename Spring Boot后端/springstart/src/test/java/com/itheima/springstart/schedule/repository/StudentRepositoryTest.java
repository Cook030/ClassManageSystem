package com.itheima.springstart.schedule.repository;

import com.itheima.springstart.schedule.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student("S001", "张三", "男", "计算机1班", "计算机科学", "人工智能", "计算机学院");
        studentRepository.save(student);
    }

    @Test
    void testFindById() {
        Optional<Student> foundStudent = studentRepository.findById("S001");
        assertTrue(foundStudent.isPresent());
        assertEquals("张三", foundStudent.get().getStudentName());
    }

    @Test
    void testSave() {
        Student newStudent = new Student("S002", "李四", "女", "计算机2班", "计算机科学", "数据科学", "计算机学院");
        studentRepository.save(newStudent);

        Optional<Student> foundStudent = studentRepository.findById("S002");
        assertTrue(foundStudent.isPresent());
        assertEquals("李四", foundStudent.get().getStudentName());
    }

    @Test
    void testDelete() {
        studentRepository.deleteById("S001");
        Optional<Student> foundStudent = studentRepository.findById("S001");
        assertFalse(foundStudent.isPresent());
    }
}
