package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.Student;
import com.itheima.springstart.schedule.repository.StudentRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentExcelUploadServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentExcelUploadService studentExcelUploadService;

    private MockMultipartFile excelFile;

    @BeforeEach
    void setUp() throws IOException {
        excelFile = createMockExcelFile();
    }

    @Test
    void testUploadExcelFile() throws IOException {
        studentExcelUploadService.uploadExcelFile(excelFile);

        verify(studentRepository, times(1)).saveAll(any(List.class));
    }

    private MockMultipartFile createMockExcelFile() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Students");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("学号");
        headerRow.createCell(1).setCellValue("姓名");
        headerRow.createCell(2).setCellValue("性别");
        headerRow.createCell(3).setCellValue("班级");
        headerRow.createCell(4).setCellValue("专业");
        headerRow.createCell(5).setCellValue("专业方向");
        headerRow.createCell(6).setCellValue("院系");

        Row row = sheet.createRow(1);
        row.createCell(0).setCellValue("S001");
        row.createCell(1).setCellValue("张三");
        row.createCell(2).setCellValue("男");
        row.createCell(3).setCellValue("计算机1班");
        row.createCell(4).setCellValue("计算机科学");
        row.createCell(5).setCellValue("人工智能");
        row.createCell(6).setCellValue("计算机学院");

        workbook.write(out);
        workbook.close();

        return new MockMultipartFile(
                "file", "students.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new ByteArrayInputStream(out.toByteArray())
        );
    }
}
