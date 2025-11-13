package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.MajorDirectionEntity;
import com.itheima.springstart.schedule.repository.MajorDirectionRepository;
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

@ExtendWith(MockitoExtension.class)
class MajorDirectionExcelUploadServiceTest {

    @Mock
    private MajorDirectionRepository majorDirectionRepository;

    @InjectMocks
    private MajorDirectionExcelUploadService majorDirectionExcelUploadService;

    @Test
    void saveMajorDirectionsFromExcel_ShouldSaveData() throws IOException {
        // 创建一个模拟 Excel 文件
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XSSFWorkbook workbook = new XSSFWorkbook();
        var sheet = workbook.createSheet("TestSheet");
        var row = sheet.createRow(0);
        row.createCell(0).setCellValue("1");
        row.createCell(1).setCellValue("Software Engineering");
        row.createCell(2).setCellValue("2024");
        row.createCell(3).setCellValue("Computer Science");
        row.createCell(4).setCellValue("CS01");
        row.createCell(5).setCellValue("Computer Science Major");
        workbook.write(out);
        workbook.close();

        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", out.toByteArray());

        majorDirectionExcelUploadService.saveMajorDirectionsFromExcel(file);

        verify(majorDirectionRepository, times(1)).saveAll(any(List.class));
    }
}
