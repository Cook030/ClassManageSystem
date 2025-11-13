package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.Classroom;
import com.itheima.springstart.schedule.repository.ClassroomRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class ClassroomExcelUploadService {

    @Autowired
    private ClassroomRepository classroomRepository;

    /**
     * 处理 Excel 文件并保存数据到数据库
     *
     * @param file 上传的 Excel 文件
     * @throws IllegalArgumentException 如果文件为空或格式不正确
     * @throws RuntimeException        如果解析或保存数据失败
     */
    public void saveClassroomsFromExcel(MultipartFile file) {
        validateFile(file);

        try (InputStream inputStream = file.getInputStream()) {
            List<Classroom> classroomList = parseExcel(inputStream);
            classroomRepository.saveAll(classroomList);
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
     * 解析 Excel 文件并转换为 Classroom 对象列表
     *
     * @param inputStream Excel 文件输入流
     * @return Classroom 对象列表
     * @throws IOException             如果读取文件失败
     * @throws IllegalArgumentException 如果 Excel 数据格式不正确
     */
    private List<Classroom> parseExcel(InputStream inputStream) throws IOException {
        List<Classroom> classroomList = new ArrayList<>();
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
                Classroom classroom = parseRowToClassroom(row);
                classroomList.add(classroom);
            } catch (IllegalArgumentException e) {
                workbook.close();
                throw new IllegalArgumentException("第 " + rowNum + " 行数据错误: " + e.getMessage());
            }
        }

        workbook.close();
        return classroomList;
    }

    /**
     * 将 Excel 行数据解析为 Classroom 对象
     *
     * @param row Excel 行数据
     * @return Classroom 对象
     * @throws IllegalArgumentException 如果数据格式不正确
     */
    private Classroom parseRowToClassroom(Row row) {
        Classroom classroom = new Classroom();

        // 解析单元格数据
        String id = getCellValueAsString(row.getCell(0));
        String name = getCellValueAsString(row.getCell(1));
        String campus = getCellValueAsString(row.getCell(2));
        String building = getCellValueAsString(row.getCell(3));
        Integer floor = getIntCellValue(row.getCell(4));
        String classroomType = getCellValueAsString(row.getCell(5));
        Integer maxOccupancy = getIntCellValue(row.getCell(6));
        String airCondit = getCellValueAsString(row.getCell(7));
        String inUse = getCellValueAsString(row.getCell(8));
        String manageDepart = getCellValueAsString(row.getCell(9));

        // 数据验证
        validateField(id, "教室编号", 20, true);
        validateField(name, "教室名称", 50, true);
        validateField(campus, "校区", 5, true);
        validateField(building, "教学楼", 20, true);
        validateNumber(floor, "楼层", 1, null, true);
        validateField(classroomType, "教室类型", 20, true);
        validateNumber(maxOccupancy, "最大容纳人数", 1, null, true);
        validateStatus(airCondit, "空调状态");
        validateStatus(inUse, "使用状态");
        validateField(manageDepart, "管理部门", 20, true);

        // 设置实体属性
        classroom.setId(id);
        classroom.setName(name);
        classroom.setCampus(campus);
        classroom.setBuilding(building);
        classroom.setFloor(floor);
        classroom.setClassroomType(classroomType);
        classroom.setMaxOccupancy(maxOccupancy);
        classroom.setAirCondit(airCondit);
        classroom.setInUse(inUse);
        classroom.setManageDepart(manageDepart);

        return classroom;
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
     * 获取单元格的整数值
     *
     * @param cell 单元格
     * @return 单元格的整数值（如果单元格为空则返回 null）
     */
    private Integer getIntCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                return (int) cell.getNumericCellValue();
            case STRING:
                try {
                    return Integer.parseInt(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("单元格值不是有效的整数");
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
     * @throws IllegalArgumentException 如果字段值不符合要求
     */
    private void validateField(String value, String fieldName, int maxLength, boolean required) {
        if (required && (value == null || value.trim().isEmpty())) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
        if (value != null && value.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + "长度不能超过" + maxLength + "个字符");
        }
    }

    /**
     * 验证数字字段值是否符合要求
     *
     * @param value      字段值
     * @param fieldName  字段名称
     * @param min        最小值
     * @param max        最大值
     * @param required   是否必填
     * @throws IllegalArgumentException 如果字段值不符合要求
     */
    private void validateNumber(Integer value, String fieldName, Integer min, Integer max, boolean required) {
        if (required && value == null) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
        if (value != null) {
            if (min != null && value < min) {
                throw new IllegalArgumentException(fieldName + "必须大于等于" + min);
            }
            if (max != null && value > max) {
                throw new IllegalArgumentException(fieldName + "必须小于等于" + max);
            }
        }
    }

    /**
     * 验证状态字段值是否符合要求
     *
     * @param value     字段值
     * @param fieldName 字段名称
     * @throws IllegalArgumentException 如果字段值不符合要求
     */
    private void validateStatus(String value, String fieldName) {
        if (value == null || !value.matches("^[YN]$")) {
            throw new IllegalArgumentException(fieldName + "只能是 Y 或 N");
        }
    }
}