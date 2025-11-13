package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.Holiday;
import com.itheima.springstart.schedule.service.HolidayService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@WebMvcTest(HolidayController.class)
public class HolidayControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private HolidayService holidayService;

    @InjectMocks
    private HolidayController holidayController;

    private Holiday holiday;

    @BeforeEach
    void setUp() throws Exception {
        // 将字符串日期转换为 Date 类型
        String dateString = "2023-12-25";
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Date date = format.parse(dateString);

        holiday = new Holiday("H001", date, "Monday", "Class1");  // 假期实例
    }

    // 测试根据日期查询假期，假期存在
    @Test
    void getHolidayByDate_ShouldReturn200OK() throws Exception {
        // 模拟服务层返回一个假期
        when(holidayService.getHolidayByDate("2023-12-25")).thenReturn(Optional.of(holiday));

        mockMvc.perform(get("/holidays/2023-12-25"))
                .andExpect(status().isOk())  // 期望返回 200 OK
                .andExpect(jsonPath("$.date").value("2023-12-25"))
                .andExpect(jsonPath("$.weekdays").value("Monday"))
                .andExpect(jsonPath("$.classdays").value("Class1"));
    }

    // 测试根据日期查询假期，假期不存在
    @Test
    void getHolidayByDate_ShouldReturn404NotFound() throws Exception {
        // 模拟服务层没有找到假期
        when(holidayService.getHolidayByDate("2023-12-25")).thenReturn(Optional.empty());

        mockMvc.perform(get("/holidays/2023-12-25"))
                .andExpect(status().isNotFound());  // 期望返回 404 Not Found
    }

    // 测试获取所有假期信息，假期存在
    @Test
    void getAllHolidays_ShouldReturn200OK() throws Exception {
        List<Holiday> holidays = Arrays.asList(holiday);  // 创建一个假期列表
        when(holidayService.getAllHolidays()).thenReturn(holidays);

        mockMvc.perform(get("/holidays"))
                .andExpect(status().isOk())  // 期望返回 200 OK
                .andExpect(jsonPath("$.size()").value(1))  // 期望返回 1 个假期
                .andExpect(jsonPath("$[0].date").value("2023-12-25"))
                .andExpect(jsonPath("$[0].weekdays").value("Monday"))
                .andExpect(jsonPath("$[0].classdays").value("Class1"));
    }
    
    // 测试获取所有假期信息，假期不存在
    @Test
    void getAllHolidays_ShouldReturn404NotFound() throws Exception {
        // 模拟服务层返回空列表
        when(holidayService.getAllHolidays()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/holidays"))
                .andExpect(status().isNotFound());  // 期望返回 404 Not Found
    }
}
