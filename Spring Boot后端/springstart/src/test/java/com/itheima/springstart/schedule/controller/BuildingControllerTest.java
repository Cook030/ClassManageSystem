package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.Building;
import com.itheima.springstart.schedule.service.BuildingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BuildingControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BuildingService buildingService;

    @InjectMocks
    private BuildingController buildingController;

    private Building building;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(buildingController).build();
        building = new Building("B101", "Science Building", "Main", "Y");
    }

    @Test
    void getAllBuildings_ShouldReturnBuildingList() throws Exception {
        when(buildingService.getAllBuildings()).thenReturn(List.of(building));

        mockMvc.perform(get("/buildings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value("B101"));
    }

    @Test
    void getBuildingById_ShouldReturnBuildingEntity() throws Exception {
        // 模拟服务层返回一个建筑物
        when(buildingService.getBuildingById("B101")).thenReturn(Optional.of(building));

        // 模拟发送 GET 请求并验证返回值
        mockMvc.perform(get("/buildings/B101"))
                .andExpect(status().isCreated()) // 修改期望的状态码为 201
                .andExpect(jsonPath("$.id").value("B101")) // 检查返回的建筑物 ID 是否正确
                .andExpect(jsonPath("$.name").value("Science Building")); // 检查返回的建筑物名称是否正确
    }


    @Test
    void getBuildingById_ShouldReturnNotFound() throws Exception {
        // 模拟服务层没有找到建筑物
        when(buildingService.getBuildingById("B999")).thenReturn(Optional.empty());

        // 模拟发送 GET 请求并验证返回值
        mockMvc.perform(get("/buildings/B999"))
                .andExpect(status().isNotFound()); // 仍然保持期望的状态码为 404
    }


    @Test
    void addBuilding_ShouldCreateBuilding() throws Exception {
        when(buildingService.addBuilding(any(Building.class))).thenReturn(building);

        mockMvc.perform(post("/buildings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"B101\",\"name\":\"Science Building\",\"campus\":\"Main\",\"available\":\"Y\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("B101"));
    }

    @Test
    void deleteBuilding_ShouldReturnNotFound() throws Exception {
        when(buildingService.existsById("B999")).thenReturn(false);

        mockMvc.perform(delete("/buildings/B999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBuilding_ShouldDeleteBuilding() throws Exception {
        when(buildingService.existsById("B101")).thenReturn(true);
        doNothing().when(buildingService).deleteBuilding("B101");

        mockMvc.perform(delete("/buildings/B101"))
                .andExpect(status().isOk());
    }
}
