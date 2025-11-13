package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.Department;
import com.itheima.springstart.schedule.service.DepartmentService;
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
class DepartmentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DepartmentService departmentService;

    @InjectMocks
    private DepartmentController departmentController;

    @Test
    void getDepartmentById_ShouldReturnEntity() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(departmentController).build();
        when(departmentService.getDepartmentById("D001")).thenReturn(Optional.of(new Department()));

        mockMvc.perform(get("/departments/D001"))
                .andExpect(status().isOk());
    }
}
