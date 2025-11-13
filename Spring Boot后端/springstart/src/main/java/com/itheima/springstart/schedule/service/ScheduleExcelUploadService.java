package com.itheima.springstart.schedule.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.itheima.springstart.schedule.model.Schedule;
import com.itheima.springstart.schedule.repository.ScheduleRepository;

@Service
public class ScheduleExcelUploadService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    private static final Pattern TIME_PATTERN = Pattern.compile("^[1-7]-([1-9]|1[0-2])$");
    private static final Pattern WEEK_PATTERN = Pattern.compile("^([1-9]|1[0-9]|20)(-([1-9]|1[0-9]|20))?$");

    /**
     * 处理 Excel 文件并保存数据到数据库
     *
     * @param file 上传的 Excel 文件
     * @return 保存的课程列表
     * @throws IllegalArgumentException 如果文件为空或格式不正确
     * @throws RuntimeException        如果解析或保存数据失败
     */
    public List<Schedule> saveSchedulesFromExcel(MultipartFile file) {
        validateFile(file);

        try (InputStream inputStream = file.getInputStream()) {
            List<Schedule> scheduleList = parseExcel(inputStream);
            return scheduleRepository.saveAll(scheduleList);
        } catch (IOException e) {
            throw new RuntimeException("Excel 解析失败：" + e.getMessage(), e);
        }
    }

    /**
     * 验证上传的文件是否有效
     *
     * @param file 上传的文件
     * @throws IllegalArgumentException 如果文件为空或格式不正确
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传的文件不能为空");
        }
        if (!file.getOriginalFilename().endsWith(".xlsx")) {
            throw new IllegalArgumentException("请上传 .xlsx 格式的 Excel 文件");
        }
    }

    /**
     * 解析 Excel 文件并转换为 Schedule 对象列表
     *
     * @param inputStream Excel 文件输入流
     * @return Schedule 对象列表
     * @throws IOException             如果读取文件失败
     * @throws IllegalArgumentException 如果 Excel 数据格式不正确
     */
    private List<Schedule> parseExcel(InputStream inputStream) throws IOException {
        List<Schedule> scheduleList = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        Iterator<Row> rowIterator = sheet.iterator();

        // 跳过表头
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        // 解析数据行
        int rowNum = 1; // 从数据行开始计数
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            rowNum++;
            try {
                Schedule schedule = parseRowToSchedule(row, rowNum);
                scheduleList.add(schedule);
            } catch (IllegalArgumentException e) {
                workbook.close();
                throw new IllegalArgumentException("第 " + rowNum + " 行数据错误: " + e.getMessage());
            }
        }

        workbook.close();
        return scheduleList;
    }

    /**
     * 将 Excel 行数据解析为 Schedule 对象
     *
     * @param row Excel 行数据
     * @param rowNum 行号（用于错误提示）
     * @return Schedule 对象
     * @throws IllegalArgumentException 如果数据格式不正确
     */
    private Schedule parseRowToSchedule(Row row, int rowNum) {
        Schedule schedule = new Schedule();

        // 解析单元格数据
        String courseId = getCellValueAsString(row.getCell(0));
        String courseName = getCellValueAsString(row.getCell(1));
        String time = getCellValueAsString(row.getCell(2));
        String location = getCellValueAsString(row.getCell(3));
        String teacher = getCellValueAsString(row.getCell(4));
        String week = getCellValueAsString(row.getCell(5));
        String className = getCellValueAsString(row.getCell(6));

        // 数据验证
        validateField(courseId, "课程编号", 20, true, rowNum);
        validateField(courseName, "课程名称", 25, true, rowNum);
        validateField(time, "上课时间", 20, true, rowNum);
        validateTimeFormat(time, rowNum);
        validateField(location, "上课地点", 25, true, rowNum);
        validateField(teacher, "教师名称", 25, true, rowNum);
        validateField(week, "周次", 20, true, rowNum);
        validateWeekFormat(week, rowNum);
        validateField(className, "班级名称", 25, true, rowNum);

        // 设置实体属性
        schedule.setCourseId(courseId);
        schedule.setCourseName(courseName);
        schedule.setTime(time);
        schedule.setLocation(location);
        schedule.setTeacher(teacher);
        schedule.setWeek(week);
        schedule.setClassName(className);

        return schedule;
    }

    /**
     * 获取单元格的字符串值
     *
     * @param cell 单元格
     * @return 单元格的字符串值（如果单元格为空则返回 null）
     */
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

    /**
     * 验证字段值是否符合要求
     *
     * @param value      字段值
     * @param fieldName  字段名称
     * @param maxLength  最大长度
     * @param required   是否必填
     * @param rowNum     行号（用于错误提示）
     * @throws IllegalArgumentException 如果字段值不符合要求
     */
    private void validateField(String value, String fieldName, int maxLength, boolean required, int rowNum) {
        if (required && (value == null || value.trim().isEmpty())) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
        if (value != null && value.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + "长度不能超过" + maxLength + "个字符");
        }
    }

    /**
     * 验证上课时间格式是否符合要求
     *
     * @param time   上课时间
     * @param rowNum 行号（用于错误提示）
     * @throws IllegalArgumentException 如果上课时间格式不正确
     */
    private void validateTimeFormat(String time, int rowNum) {
        if (time != null && !TIME_PATTERN.matcher(time).matches()) {
            throw new IllegalArgumentException("上课时间格式应为'星期-节次'，如1-1表示周一第1节");
        }
    }

    /**
     * 验证周次格式是否符合要求
     *
     * @param week   周次
     * @param rowNum 行号（用于错误提示）
     * @throws IllegalArgumentException 如果周次格式不正确
     */
    private void validateWeekFormat(String week, int rowNum) {
        if (week != null && !WEEK_PATTERN.matcher(week).matches()) {
            throw new IllegalArgumentException("周次格式应为'起始周-结束周'或单周，如1-16或8");
        }
    }
} 