package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.Building;
import com.itheima.springstart.schedule.repository.BuildingRepository;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BuildingExcelUploadServiceTest {

    @Mock
    private BuildingRepository buildingRepository;

    @InjectMocks
    private BuildingExcelUploadService buildingExcelUploadService;

    @Test
    void saveBuildingsFromExcel_ShouldParseAndSaveData() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XSSFWorkbook workbook = new XSSFWorkbook();
        var sheet = workbook.createSheet("TestSheet");

        var row = sheet.createRow(0);
        row.createCell(0).setCellValue("B101");
        row.createCell(1).setCellValue("Science Building");

        workbook.write(out);
        workbook.close();

        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", out.toByteArray());

        buildingExcelUploadService.saveBuildingsFromExcel(file);

        verify(buildingRepository, times(1)).saveAll(any(List.class));
    }
}
