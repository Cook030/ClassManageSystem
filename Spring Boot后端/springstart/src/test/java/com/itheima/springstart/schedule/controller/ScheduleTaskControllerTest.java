package com.itheima.springstart.schedule.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import com.itheima.springstart.schedule.service.ScheduleTaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ScheduleTaskControllerTest {

    @InjectMocks
    private ScheduleTaskController scheduleTaskController;

    @Mock
    private ScheduleTaskService scheduleTaskService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Test
    void testGetAllScheduleTasks() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(scheduleTaskController).build();

        ScheduleTaskEntity scheduleTask = new ScheduleTaskEntity("2023-2024-1", "C001", "操作系统", "T001", "李老师",
                "计算机1班", "CL001", 3.0, "计算机1班", "理论", 48, 48, 48, 1, 60,
                "必修", "北校区", "N", "计算机学院", "2-17", 2, "普通教室", "C301");

        when(scheduleTaskService.getAllScheduleTasks()).thenReturn(List.of(scheduleTask));

        mockMvc.perform(get("/schedule-tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void testGetScheduleTaskById() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(scheduleTaskController).build();
        ScheduleTaskEntity scheduleTask = new ScheduleTaskEntity("2023-2024-1", "C001", "操作系统", "T001", "李老师",
                "计算机1班", "CL001", 3.0, "计算机1班", "理论", 48, 48, 48, 1, 60,
                "必修", "北校区", "N", "计算机学院", "2-17", 2, "普通教室", "C301");

        when(scheduleTaskService.getScheduleTaskById("C001")).thenReturn(Optional.of(scheduleTask));

        mockMvc.perform(get("/schedule-tasks/C001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value("C001"));
    }

    @Test
    void testGetScheduleTaskByIdNotFound() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(scheduleTaskController).build();

        when(scheduleTaskService.getScheduleTaskById("C999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/schedule-tasks/C999"))
                .andExpect(status().isNotFound());
    }

    @BeforeEach
    void setUp() {
        // 初始化 MockMvc 对象，用于模拟 HTTP 请求
        mockMvc = MockMvcBuilders.standaloneSetup(scheduleTaskController).build();
        // 手动初始化 ObjectMapper，如果没有使用 @Autowired 注入的话
        objectMapper = new ObjectMapper();
    }

    @Test
    void testAddScheduleTask() throws Exception {
        // 先设置好 MockMvc 和 ObjectMapper
        mockMvc = MockMvcBuilders.standaloneSetup(scheduleTaskController).build();
        objectMapper = new ObjectMapper(); // 初始化 ObjectMapper

        // 创建一个 ScheduleTaskEntity 对象，用于测试添加的排课任务
        ScheduleTaskEntity scheduleTask = new ScheduleTaskEntity("2023-2024-1", "C001", "操作系统", "T001", "李老师",
                "计算机1班", "CL001", 3.0, "计算机1班", "理论", 48, 48, 48, 1, 60,
                "必修", "北校区", "N", "计算机学院", "2-17", 2, "普通教室", "C301");

        // 模拟 scheduleTaskService.addScheduleTask 方法的返回值
        when(scheduleTaskService.addScheduleTask(Mockito.any(ScheduleTaskEntity.class))).thenReturn(scheduleTask);

        // 执行 POST 请求，向 /schedule-tasks 接口发送添加排课任务请求
        mockMvc.perform(post("/schedule-tasks")
                        .contentType(MediaType.APPLICATION_JSON) // 请求体格式为 JSON
                        .content(objectMapper.writeValueAsString(scheduleTask))) // 把 ScheduleTaskEntity 转为 JSON 字符串
                .andExpect(status().isCreated())  // 验证返回状态码是 201 Created，表示创建成功
                .andExpect(jsonPath("$.courseId").value("C001")); // 验证返回的 JSON 中 courseId 是否为 "C001"
    }

}
