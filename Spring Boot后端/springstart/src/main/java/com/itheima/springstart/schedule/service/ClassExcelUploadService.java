package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.ClassEntity;
import com.itheima.springstart.schedule.repository.ClassRepository;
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
public class ClassExcelUploadService {

    @Autowired
    private ClassRepository classRepository;

    /**
     * 处理 Excel 文件并保存数据到数据库
     *
     * @param file 上传的 Excel 文件
     * @throws IllegalArgumentException 如果文件为空或格式不正确
     * @throws RuntimeException        如果解析或保存数据失败
     */
    public void saveClassesFromExcel(MultipartFile file) {
        validateFile(file);

        try (InputStream inputStream = file.getInputStream()) {
            List<ClassEntity> classList = parseExcel(inputStream);
            classRepository.saveAll(classList);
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
     * 解析 Excel 文件并转换为 ClassEntity 对象列表
     *
     * @param inputStream Excel 文件输入流
     * @return ClassEntity 对象列表
     * @throws IOException             如果读取文件失败
     * @throws IllegalArgumentException 如果 Excel 数据格式不正确
     */
    private List<ClassEntity> parseExcel(InputStream inputStream) throws IOException {
        List<ClassEntity> classList = new ArrayList<>();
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
                ClassEntity classEntity = parseRowToClassEntity(row);
                classList.add(classEntity);
            } catch (IllegalArgumentException e) {
                workbook.close();
                throw new IllegalArgumentException("第 " + rowNum + " 行数据错误: " + e.getMessage());
            }
        }

        workbook.close();
        return classList;
    }

    /**
     * 将 Excel 行数据解析为 ClassEntity 对象
     *
     * @param row Excel 行数据
     * @return ClassEntity 对象
     * @throws IllegalArgumentException 如果数据格式不正确
     */
    private ClassEntity parseRowToClassEntity(Row row) {
        ClassEntity classEntity = new ClassEntity();

        // 解析单元格数据
        String id = getCellValueAsString(row.getCell(0));
        String name = getCellValueAsString(row.getCell(1));
        Integer academic = getIntCellValue(row.getCell(2));
        String cultivationLevel = getCellValueAsString(row.getCell(3));
        String classCategory = getCellValueAsString(row.getCell(4));
        Integer exYear = getIntCellValue(row.getCell(5));
        String graOrNot = getCellValueAsString(row.getCell(6));
        Integer classSize = getIntCellValue(row.getCell(7));
        Integer maxClassSize = getIntCellValue(row.getCell(8));
        Integer admissionYear = getIntCellValue(row.getCell(9));
        String affiliation = getCellValueAsString(row.getCell(10));
        String professionalId = getCellValueAsString(row.getCell(11));
        String professionalName = getCellValueAsString(row.getCell(12));
        String campus = getCellValueAsString(row.getCell(13));
        String fixedClassrooms = getCellValueAsString(row.getCell(14));

        // 数据验证
        validateField(id, "班级编号", 20, true);
        validateField(name, "班级名称", 20, true);
        validateNumber(academic, "学制", 1, null, true);
        validateField(cultivationLevel, "培养层次", 2, false);
        validateField(classCategory, "班级类别", 4, false);
        validateGraduationStatus(graOrNot);
        validateNumber(classSize, "班级人数", 1, null, true);
        validateNumber(maxClassSize, "班级最大人数", 1, null, true);
        validateField(affiliation, "所属院系", 20, false);
        validateField(professionalId, "专业编号", 20, false);
        validateField(professionalName, "专业名称", 20, false);
        validateField(campus, "校区", 5, false);

        // 设置实体属性
        classEntity.setId(id);
        classEntity.setName(name);
        classEntity.setAcademic(academic);
        classEntity.setCultivationLevel(cultivationLevel);
        classEntity.setClassCategory(classCategory);
        classEntity.setExYear(exYear);
        classEntity.setGraOrNot(graOrNot);
        classEntity.setClassSize(classSize);
        classEntity.setMaxClassSize(maxClassSize);
        classEntity.setAdmissionYear(admissionYear);
        classEntity.setAffiliation(affiliation);
        classEntity.setProfessionalId(professionalId);
        classEntity.setProfessionalName(professionalName);
        classEntity.setCampus(campus);
        classEntity.setFixedClassrooms(fixedClassrooms);

        return classEntity;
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
     * 验证毕业状态字段值是否符合要求
     *
     * @param value 字段值
     * @throws IllegalArgumentException 如果字段值不符合要求
     */
    private void validateGraduationStatus(String value) {
        if (value != null && !value.matches("^(YES|NO)$")) {
            throw new IllegalArgumentException("毕业状态只能是 YES 或 NO");
        }
    }
}