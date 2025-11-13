package com.itheima.springstart.schedule.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.itheima.springstart.schedule.model.ScheduleTaskEntity;
import com.itheima.springstart.schedule.repository.ScheduleTaskRepository;

@Service
public class ScheduleTaskExcelUploadService {

    @Autowired
    private ScheduleTaskRepository scheduleTaskRepository;

    // 处理 Excel 并存入数据库
    public void saveScheduleTasksFromExcel(MultipartFile file) {
        try {
            List<ScheduleTaskEntity> scheduleTaskList = parseExcel(file.getInputStream());
            scheduleTaskRepository.saveAll(scheduleTaskList);
        } catch (IOException e) {
            throw new RuntimeException("Excel 解析失败：" + e.getMessage());
        }
    }

    // 解析 Excel 文件
    private List<ScheduleTaskEntity> parseExcel(InputStream inputStream) throws IOException {
        List<ScheduleTaskEntity> scheduleTaskList = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        Iterator<Row> rowIterator = sheet.iterator();

        // 跳过表头
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        // 解析数据
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            ScheduleTaskEntity scheduleTask = new ScheduleTaskEntity();

            scheduleTask.setAcademicYearAndSemester(getCellValueAsString(row.getCell(0))); // 学年学期
            scheduleTask.setCourseId(getCellValueAsString(row.getCell(1))); // 课程编号
            scheduleTask.setCourseName(getCellValueAsString(row.getCell(2))); // 课程名称
            scheduleTask.setTeacherId(getCellValueAsString(row.getCell(3))); // 教师工号
            scheduleTask.setTeacher(getCellValueAsString(row.getCell(4))); // 任课教师
            scheduleTask.setTeachTeam(getCellValueAsString(row.getCell(5))); // 教学班组成
            scheduleTask.setClassId(getCellValueAsString(row.getCell(6))); // 教学班编号
            scheduleTask.setCredits(getDoubleCellValue(row.getCell(7))); // 课程学分
            scheduleTask.setClassName(getCellValueAsString(row.getCell(8))); // 教学班名称
            scheduleTask.setHourType(getCellValueAsString(row.getCell(9))); // 学时类型
            scheduleTask.setOfferingHours(getIntCellValue(row.getCell(10))); // 开课学时
            scheduleTask.setSchedulHours(getIntCellValue(row.getCell(11))); // 排课学时
            scheduleTask.setTotalHours(getIntCellValue(row.getCell(12))); // 总学时
            scheduleTask.setSchedulPriority(getIntCellValue(row.getCell(13))); // 排课优先级
            scheduleTask.setClassNumber(getIntCellValue(row.getCell(14))); // 教学班人数
            scheduleTask.setCourseNature(getCellValueAsString(row.getCell(15))); // 课程性质
            scheduleTask.setCampus(getCellValueAsString(row.getCell(16))); // 开课校区
            scheduleTask.setExternalHire(getCellValueAsString(row.getCell(17))); // 是否外聘
            scheduleTask.setOfferDepart(getCellValueAsString(row.getCell(18))); // 开课院系
            scheduleTask.setWeeklyClass(getCellValueAsString(row.getCell(19))); // 开课周学时
            scheduleTask.setConsecutiveClass(getIntCellValue(row.getCell(20))); // 连排节次
            scheduleTask.setSpecifiedType(getCellValueAsString(row.getCell(21))); // 指定教室类型
            scheduleTask.setSpecifiedClassroom(getCellValueAsString(row.getCell(22))); // 指定教室

            scheduleTaskList.add(scheduleTask);
        }
        workbook.close();
        return scheduleTaskList;
    }

    // 获取单元格字符串值
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue().trim();
                } catch (IllegalStateException e) {
                    return String.valueOf((int) cell.getNumericCellValue());
                }
            default:
                return null;
        }
    }

    // 获取单元格整数值
    private Integer getIntCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return (int) cell.getNumericCellValue();
                case STRING:
                    String value = cell.getStringCellValue().trim();
                    if (value.isEmpty()) {
                        return null;
                    }
                    return Integer.parseInt(value);
                case FORMULA:
                    try {
                        return (int) cell.getNumericCellValue();
                    } catch (IllegalStateException e) {
                        String formulaValue = cell.getStringCellValue().trim();
                        if (formulaValue.isEmpty()) {
                            return null;
                        }
                        return Integer.parseInt(formulaValue);
                    }
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("无法将单元格值转换为整数：" + e.getMessage());
        }
    }

    // 获取单元格浮点数值
    private Double getDoubleCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return cell.getNumericCellValue();
                case STRING:
                    String value = cell.getStringCellValue().trim();
                    if (value.isEmpty()) {
                        return null;
                    }
                    return Double.parseDouble(value);
                case FORMULA:
                    try {
                        return cell.getNumericCellValue();
                    } catch (IllegalStateException e) {
                        String formulaValue = cell.getStringCellValue().trim();
                        if (formulaValue.isEmpty()) {
                            return null;
                        }
                        return Double.parseDouble(formulaValue);
                    }
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("无法将单元格值转换为浮点数：" + e.getMessage());
        }
    }
}
