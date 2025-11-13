package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.ClassEntity;
import com.itheima.springstart.schedule.repository.ClassRepository;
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
class ClassExcelUploadServiceTest {

    @Mock
    private ClassRepository classRepository;

    @InjectMocks
    private ClassExcelUploadService classExcelUploadService;

    @Test
    void saveClassesFromExcel_ShouldParseAndSaveData() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XSSFWorkbook workbook = new XSSFWorkbook();
        var sheet = workbook.createSheet("TestSheet");

        var row = sheet.createRow(0);
        row.createCell(0).setCellValue("C101");
        row.createCell(1).setCellValue("Software Engineering");

        workbook.write(out);
        workbook.close();

        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", out.toByteArray());

        classExcelUploadService.saveClassesFromExcel(file);

        verify(classRepository, times(1)).saveAll(any(List.class));
    }
}
