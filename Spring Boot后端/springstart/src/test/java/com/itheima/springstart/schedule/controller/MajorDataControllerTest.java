package com.itheima.springstart.schedule.controller;

import com.itheima.springstart.schedule.model.MajorDataEntity;
import com.itheima.springstart.schedule.service.MajorDataService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MajorDataControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MajorDataService majorDataService;

    @InjectMocks
    private MajorDataController majorDataController;

    @Test
    void getMajorById_ShouldReturnEntity() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(majorDataController).build();
        when(majorDataService.getMajorById("CS01")).thenReturn(Optional.of(new MajorDataEntity()));

        mockMvc.perform(get("/majors/CS01"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteMajor_ShouldReturnNoContent() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(majorDataController).build();
        doNothing().when(majorDataService).deleteMajor("CS01");

        mockMvc.perform(delete("/majors/CS01"))
                .andExpect(status().isOk());
    }
}
