package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.ClassEntity;
import com.itheima.springstart.schedule.service.ClassService;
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
class ClassControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ClassService classService;

    @InjectMocks
    private ClassController classController;

    private ClassEntity classEntity;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(classController).build();
        classEntity = new ClassEntity("C101", "Software Engineering", 4, "UG", "Regular",
                2026, "N", 60, 80, 2022, "Engineering", "CS01", "Computer Science", "Main", "A1-101");
    }

    /**
     * 测试获取所有班级
     */
    @Test
    void getAllClasses_ShouldReturnClassList() throws Exception {
        when(classService.getAllClasses()).thenReturn(List.of(classEntity));

        mockMvc.perform(get("/classes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].id").value("C101"));
    }

    /**
     * 测试通过 ID 获取班级
     */
    @Test
    void getClassById_ShouldReturnClassEntity() throws Exception {
        when(classService.getClassById("C101")).thenReturn(Optional.of(classEntity));

        mockMvc.perform(get("/classes/C101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("C101"))
                .andExpect(jsonPath("$.name").value("Software Engineering"));
    }

    /**
     * 测试 ID 不存在时返回 404
     */
    @Test
    void getClassById_ShouldReturnNotFound() throws Exception {
        when(classService.getClassById("C999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/classes/C999"))
                .andExpect(status().isNotFound());
    }

    /**
     * 测试添加班级，返回 201 Created
     */
    @Test
    void addClass_ShouldCreateClass() throws Exception {
        when(classService.addClass(any(ClassEntity.class))).thenReturn(classEntity);

        mockMvc.perform(post("/classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"C101\",\"name\":\"Software Engineering\",\"academic\":4,\"cultivationLevel\":\"UG\",\"classCategory\":\"Regular\",\"exYear\":2026,\"graOrNot\":\"N\",\"classSize\":60,\"maxClassSize\":80,\"admissionYear\":2022,\"affiliation\":\"Engineering\",\"professionalId\":\"CS01\",\"professionalName\":\"Computer Science\",\"campus\":\"Main\",\"fixedClassrooms\":\"A1-101\"}"))
                .andExpect(status().isCreated()) // 201 Created
                .andExpect(jsonPath("$.id").value("C101"));
    }

    /**
     * 测试更新班级信息
     */
    @Test
    void updateClass_ShouldUpdateClass() throws Exception {
        when(classService.existsById("C101")).thenReturn(true);
        when(classService.updateClass(any(ClassEntity.class))).thenReturn(classEntity);

        mockMvc.perform(put("/classes/C101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"C101\",\"name\":\"Software Engineering\",\"academic\":4,\"cultivationLevel\":\"UG\",\"classCategory\":\"Regular\",\"exYear\":2026,\"graOrNot\":\"N\",\"classSize\":60,\"maxClassSize\":80,\"admissionYear\":2022,\"affiliation\":\"Engineering\",\"professionalId\":\"CS01\",\"professionalName\":\"Computer Science\",\"campus\":\"Main\",\"fixedClassrooms\":\"A1-101\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("C101"));
    }

    /**
     * 测试更新班级时，班级不存在，返回 404
     */
    @Test
    void updateClass_ShouldReturnNotFound() throws Exception {
        when(classService.existsById("C999")).thenReturn(false);

        mockMvc.perform(put("/classes/C999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    /**
     * 测试删除班级
     */
    @Test
    void deleteClass_ShouldDeleteClass() throws Exception {
        when(classService.existsById("C101")).thenReturn(true);
        doNothing().when(classService).deleteClass("C101");

        mockMvc.perform(delete("/classes/C101"))
                .andExpect(status().isOk());
    }

    /**
     * 测试删除班级，若班级不存在则返回 404
     */
    @Test
    void deleteClass_ShouldReturnNotFound() throws Exception {
        when(classService.existsById("C999")).thenReturn(false);

        mockMvc.perform(delete("/classes/C999"))
                .andExpect(status().isNotFound());
    }

    /**
     * 测试删除所有班级
     */
    @Test
    void deleteAllClasses_ShouldDeleteAll() throws Exception {
        doNothing().when(classService).deleteAllClasses();

        mockMvc.perform(delete("/classes"))
                .andExpect(status().isOk());
    }

    /**
     * 测试通过专业名称获取班级
     */
    @Test
    void getClassesByProfessionalName_ShouldReturnClassList() throws Exception {
        when(classService.getClassesByProfessionalName("Computer Science")).thenReturn(List.of(classEntity));

        mockMvc.perform(get("/classes/professional/Computer Science"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].professionalName").value("Computer Science"));
    }

    /**
     * 测试通过专业名称获取班级，若无结果返回 404
     */
    @Test
    void getClassesByProfessionalName_ShouldReturnNotFound() throws Exception {
        when(classService.getClassesByProfessionalName("Unknown")).thenReturn(List.of());

        mockMvc.perform(get("/classes/professional/Unknown"))
                .andExpect(status().isNotFound());
    }

    /**
     * 测试通过院系名称获取班级
     */
    @Test
    void getClassesByAffiliation_ShouldReturnClassList() throws Exception {
        when(classService.getClassesByAffiliation("Engineering")).thenReturn(List.of(classEntity));

        mockMvc.perform(get("/classes/affiliation/Engineering"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].affiliation").value("Engineering"));
    }

    /**
     * 测试通过院系名称获取班级，若无结果返回 404
     */
    @Test
    void getClassesByAffiliation_ShouldReturnNotFound() throws Exception {
        when(classService.getClassesByAffiliation("Unknown")).thenReturn(List.of());

        mockMvc.perform(get("/classes/affiliation/Unknown"))
                .andExpect(status().isNotFound());
    }
}
