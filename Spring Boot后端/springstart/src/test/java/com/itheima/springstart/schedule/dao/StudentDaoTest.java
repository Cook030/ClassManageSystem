package com.itheima.springstart.schedule.dao;

import com.itheima.springstart.schedule.model.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentDaoTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private TypedQuery<Student> typedQuery;

    @InjectMocks
    private StudentDao studentDao;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student("S001", "张三", "男", "计算机1班", "计算机科学", "人工智能", "计算机学院");
    }

    @Test
    void testFindStudentByName() {
        when(entityManager.createQuery(anyString(), eq(Student.class))).thenReturn(typedQuery);
        when(typedQuery.setParameter("studentName", "张三")).thenReturn(typedQuery);
        when(typedQuery.getResultList()).thenReturn(List.of(student));

        List<Student> result = studentDao.findStudentByName("张三");
        assertEquals(1, result.size());
        assertEquals("张三", result.get(0).getStudentName());

        verify(entityManager, times(1)).createQuery(anyString(), eq(Student.class));
        verify(typedQuery, times(1)).setParameter("studentName", "张三");
        verify(typedQuery, times(1)).getResultList();
    }
}
