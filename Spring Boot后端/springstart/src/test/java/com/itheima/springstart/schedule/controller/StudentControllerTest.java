package com.itheima.springstart.schedule.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itheima.springstart.schedule.model.Student;
import com.itheima.springstart.schedule.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
@ExtendWith({SpringExtension.class, MockitoExtension.class})
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private StudentService studentService;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student("S001", "张三", "男", "计算机1班", "计算机科学", "人工智能", "计算机学院");
    }

    @Test
    void testGetAllStudents() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of(student));

        mockMvc.perform(MockMvcRequestBuilders.get("/students")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())  // 期望返回 200 OK
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].studentName").value("张三"));

        verify(studentService, times(1)).getAllStudents();
    }

    @Test
    void testGetStudentById() throws Exception {
        when(studentService.getStudentById("S001")).thenReturn(Optional.of(student));

        mockMvc.perform(MockMvcRequestBuilders.get("/students/S001")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())  // 期望返回 200 OK
                .andExpect(jsonPath("$.studentName").value("张三"));

        verify(studentService, times(1)).getStudentById("S001");
    }

    @Test
    void testGetStudentByIdNotFound() throws Exception {
        when(studentService.getStudentById("S002")).thenReturn(Optional.empty());

        mockMvc.perform(MockMvcRequestBuilders.get("/students/S002")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());  // 期望返回 404 Not Found

        verify(studentService, times(1)).getStudentById("S002");
    }

    @Test
    void testCreateStudent() throws Exception {
        when(studentService.addStudent(any(Student.class))).thenReturn(student);

        mockMvc.perform(MockMvcRequestBuilders.post("/students")
                        .content(new ObjectMapper().writeValueAsString(student))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())  // 期望返回 201 Created
                .andExpect(jsonPath("$.studentName").value("张三"));

        verify(studentService, times(1)).addStudent(any(Student.class));
    }

    @Test
    void testUpdateStudent() throws Exception {
        when(studentService.getStudentById("S001")).thenReturn(Optional.of(student));
        when(studentService.updateStudent(any(Student.class))).thenReturn(student);

        mockMvc.perform(MockMvcRequestBuilders.put("/students/S001")
                        .content(new ObjectMapper().writeValueAsString(student))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())  // 期望返回 200 OK
                .andExpect(jsonPath("$.studentName").value("张三"));

        verify(studentService, times(1)).updateStudent(any(Student.class));
    }

    @Test
    void testDeleteStudent() throws Exception {
        when(studentService.existsById("S001")).thenReturn(true);
        doNothing().when(studentService).deleteStudent("S001");

        mockMvc.perform(MockMvcRequestBuilders.delete("/students/S001")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());  // 期望返回 204 No Content

        verify(studentService, times(1)).deleteStudent("S001");
    }

}
