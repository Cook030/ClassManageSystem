package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.repository.TeacherRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherExcelUploadServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @InjectMocks
    private TeacherExcelUploadService teacherExcelUploadService;

    private MockMultipartFile excelFile;

    @BeforeEach
    void setUp() throws IOException {
        excelFile = createMockExcelFile();
    }

    @Test
    void testSaveTeachersFromExcel() throws IOException {
        // Call the method to be tested
        teacherExcelUploadService.saveTeachersFromExcel(excelFile);

        // Verify that the repository's saveAll method was called once
        verify(teacherRepository, times(1)).saveAll(any(List.class));
    }

    /**
     * Creates a mock Excel file with sample teacher data.
     */
    private MockMultipartFile createMockExcelFile() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Teachers");

        // Creating Header Row
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("工号");
        headerRow.createCell(1).setCellValue("姓名");
        headerRow.createCell(2).setCellValue("性别");
        headerRow.createCell(3).setCellValue("民族");
        headerRow.createCell(4).setCellValue("单位");
        headerRow.createCell(5).setCellValue("是否外聘");

        // Creating a sample teacher row
        Row row = sheet.createRow(1);
        row.createCell(0).setCellValue("T001");
        row.createCell(1).setCellValue("李四");
        row.createCell(2).setCellValue("男");
        row.createCell(3).setCellValue("汉族");
        row.createCell(4).setCellValue("计算机学院");
        row.createCell(5).setCellValue("N");

        // Write to output stream and close
        workbook.write(out);
        workbook.close();

        return new MockMultipartFile(
                "file", "teachers.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new ByteArrayInputStream(out.toByteArray())
        );
    }
}
