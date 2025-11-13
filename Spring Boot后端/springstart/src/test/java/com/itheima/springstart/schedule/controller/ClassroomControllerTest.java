package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.Classroom;
import com.itheima.springstart.schedule.service.ClassroomService;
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
class ClassroomControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ClassroomService classroomService;

    @InjectMocks
    private ClassroomController classroomController;

    @Test
    void getClassroomById_ShouldReturnEntity() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(classroomController).build();
        when(classroomService.getClassroomById("R101")).thenReturn(Optional.of(new Classroom()));

        mockMvc.perform(get("/classrooms/R101"))
                .andExpect(status().isOk());
    }
}
