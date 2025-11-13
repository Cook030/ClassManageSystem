package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.MajorDataEntity;
import com.itheima.springstart.schedule.repository.MajorDataRepository;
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
class MajorDataExcelUploadServiceTest {

    @Mock
    private MajorDataRepository majorDataRepository;

    @InjectMocks
    private MajorDataExcelUploadService majorDataExcelUploadService;

    // 测试 Excel 解析功能
    @Test
    void saveMajorDataFromExcel_ShouldParseAndSaveData() throws IOException {
        // 创建一个模拟的 Excel 文件
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XSSFWorkbook workbook = new XSSFWorkbook();
        var sheet = workbook.createSheet("TestSheet");

        // 创建表头
        var headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Major_ID");
        headerRow.createCell(1).setCellValue("Name");
        headerRow.createCell(2).setCellValue("English_Name");
        headerRow.createCell(3).setCellValue("Study_Duration");
        headerRow.createCell(4).setCellValue("Establishment_Status");
        headerRow.createCell(5).setCellValue("Affiliated_Department");
        headerRow.createCell(6).setCellValue("Education_Level");

        // 创建测试数据行
        var dataRow = sheet.createRow(1);
        dataRow.createCell(0).setCellValue("CS01");
        dataRow.createCell(1).setCellValue("Computer Science");
        dataRow.createCell(2).setCellValue("CS");
        dataRow.createCell(3).setCellValue(4);
        dataRow.createCell(4).setCellValue("Active");
        dataRow.createCell(5).setCellValue("Engineering");
        dataRow.createCell(6).setCellValue("Undergraduate");

        workbook.write(out);
        workbook.close();

        // 创建 Mock 的 MultipartFile
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", out.toByteArray());

        // 执行方法
        majorDataExcelUploadService.saveMajorDataFromExcel(file);

        // 验证 majorDataRepository 是否被调用
        verify(majorDataRepository, times(1)).saveAll(any(List.class));
    }

    // 测试空文件处理
    @Test
    void saveMajorDataFromExcel_ShouldThrowException_WhenFileIsEmpty() {
        // 创建 Mock 的空 MultipartFile
        MockMultipartFile file = new MockMultipartFile("file", "empty.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", new byte[]{});

        // 断言解析异常
        Exception exception = assertThrows(RuntimeException.class, () -> {
            majorDataExcelUploadService.saveMajorDataFromExcel(file);
        });

        assertTrue(exception.getMessage().contains("Excel 解析失败"));
    }
}
