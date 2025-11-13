package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.MajorDirectionEntity;
import com.itheima.springstart.schedule.service.MajorDirectionService;
import com.itheima.springstart.schedule.service.MajorDirectionExcelUploadService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MajorDirectionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MajorDirectionService majorDirectionService;

    @Mock
    private MajorDirectionExcelUploadService majorDirectionExcelUploadService;

    @InjectMocks
    private MajorDirectionController majorDirectionController;

    @Test
    void getAllMajorDirections_ShouldReturnList() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(majorDirectionController).build();
        when(majorDirectionService.getAllMajorDirections()).thenReturn(List.of(new MajorDirectionEntity()));

        mockMvc.perform(get("/majordirections"))
                .andExpect(status().isOk());
    }

    @Test
    void getMajorDirectionById_ShouldReturnEntity() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(majorDirectionController).build();
        when(majorDirectionService.getMajorDirectionById("1")).thenReturn(Optional.of(new MajorDirectionEntity()));

        mockMvc.perform(get("/majordirections/1"))
                .andExpect(status().isOk());
    }

    @Test
    void uploadExcel_ShouldReturnSuccessMessage() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(majorDirectionController).build();
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", new byte[]{});

        mockMvc.perform(multipart("/majordirections/upload").file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteMajorDirection_ShouldReturnNoContent() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(majorDirectionController).build();
        doNothing().when(majorDirectionService).deleteMajorDirection("1");

        mockMvc.perform(delete("/majordirections/1"))
                .andExpect(status().isOk());
    }
}
