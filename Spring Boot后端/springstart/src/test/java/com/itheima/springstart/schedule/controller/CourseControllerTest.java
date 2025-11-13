package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.Course;
import com.itheima.springstart.schedule.service.CourseService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CourseControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private CourseController courseController;

    @Test
    void getCourseById_ShouldReturnEntity() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(courseController).build();
        when(courseService.getCourseById("C001")).thenReturn(Optional.of(new Course()));

        mockMvc.perform(get("/courses/C001"))
                .andExpect(status().isOk());
    }
}
