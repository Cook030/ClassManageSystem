package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import com.itheima.springstart.schedule.repository.ScheduleTaskRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleTaskExcelUploadServiceTest {

    @InjectMocks
    private ScheduleTaskExcelUploadService scheduleTaskExcelUploadService;

    @Mock
    private ScheduleTaskRepository scheduleTaskRepository;

    private MultipartFile mockExcelFile;

    @BeforeEach
    void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);
        mockExcelFile = createMockExcelFile();
    }

    @Test
    void testSaveScheduleTasksFromExcel() throws IOException {
        scheduleTaskExcelUploadService.saveScheduleTasksFromExcel(mockExcelFile);

        // 验证 saveAll 方法是否被调用
        verify(scheduleTaskRepository, times(1)).saveAll(anyList());
    }

    /**
     * 生成一个 Excel 文件用于测试
     */
    private MultipartFile createMockExcelFile() throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "学年学期", "课程编号", "课程名称", "教师工号", "任课教师", "教学班组成", "教学班编号", "课程学分",
                "教学班名称", "学时类型", "开课学时", "排课学时", "总学时", "排课优先级", "教学班人数",
                "课程性质", "开课校区", "是否外聘", "开课院系", "开课周学时", "连排节次", "指定教室类型", "指定教室"
        };

        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        // 添加测试数据
        Row dataRow = sheet.createRow(1);
        Object[] rowData = {
                "2023-2024-1", "C001", "操作系统", "T001", "李老师", "计算机1班", "CL001", 3.0,
                "计算机1班", "理论", 48, 48, 48, 1, 60,
                "必修", "北校区", "N", "计算机学院", "2-17", 2, "普通教室", "C301"
        };

        for (int i = 0; i < rowData.length; i++) {
            if (rowData[i] instanceof String) {
                dataRow.createCell(i).setCellValue((String) rowData[i]);
            } else if (rowData[i] instanceof Integer) {
                dataRow.createCell(i).setCellValue((Integer) rowData[i]);
            } else if (rowData[i] instanceof Double) {
                dataRow.createCell(i).setCellValue((Double) rowData[i]);
            }
        }

        workbook.write(outputStream);
        workbook.close();

        return new MockMultipartFile(
                "file",
                "schedule_tasks.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new ByteArrayInputStream(outputStream.toByteArray())
        );
    }
}
