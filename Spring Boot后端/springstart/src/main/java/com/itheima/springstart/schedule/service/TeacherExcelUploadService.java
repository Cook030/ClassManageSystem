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

import com.itheima.springstart.schedule.model.Teacher;
import com.itheima.springstart.schedule.repository.TeacherRepository;

@Service
public class TeacherExcelUploadService {

    @Autowired
    private TeacherRepository teacherRepository;

    /**
     * 处理 Excel 文件并保存教师数据到数据库
     *
     * @param file 上传的 Excel 文件
     * @throws IllegalArgumentException 如果文件为空或格式不正确
     * @throws RuntimeException        如果解析或保存数据失败
     */
    public void saveTeachersFromExcel(MultipartFile file) {
        validateFile(file);

        try (InputStream inputStream = file.getInputStream()) {
            List<Teacher> teacherList = parseExcel(inputStream);
            teacherRepository.saveAll(teacherList);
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
     * 解析 Excel 文件并转换为 Teacher 对象列表
     *
     * @param inputStream Excel 文件输入流
     * @return Teacher 对象列表
     * @throws IOException             如果读取文件失败
     * @throws IllegalArgumentException 如果 Excel 数据格式不正确
     */
    private List<Teacher> parseExcel(InputStream inputStream) throws IOException {
        List<Teacher> teacherList = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        Iterator<Row> rowIterator = sheet.iterator();

        // 跳过表头
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        // 解析数据行
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            Teacher teacher = parseRowToTeacher(row);
            teacherList.add(teacher);
        }

        workbook.close();
        return teacherList;
    }

    /**
     * 将 Excel 行数据解析为 Teacher 对象
     *
     * @param row Excel 行数据
     * @return Teacher 对象
     * @throws IllegalArgumentException 如果数据格式不正确
     */
    private Teacher parseRowToTeacher(Row row) {
        Teacher teacher = new Teacher();

        String id = getCellValueAsString(row.getCell(0));
        String name = getCellValueAsString(row.getCell(1));
        String gender = getCellValueAsString(row.getCell(2));
        String ethnic = getCellValueAsString(row.getCell(3));
        String unit = getCellValueAsString(row.getCell(4));
        String external = getCellValueAsString(row.getCell(5));
        String title = getCellValueAsString(row.getCell(6));
        String phone = getCellValueAsString(row.getCell(7));
        String email = getCellValueAsString(row.getCell(8));
        String userId = getCellValueAsString(row.getCell(9));

        validateTeacherData(row.getRowNum(), id, name, gender, ethnic, unit, external);

        teacher.setId(id);
        teacher.setName(name);
        teacher.setGender(gender);
        teacher.setEthnic(ethnic);
        teacher.setUnit(unit);
        teacher.setExternal(external);
        teacher.setTitle(title);
        teacher.setPhone(phone);
        teacher.setEmail(email);
        teacher.setUserId(userId);

        return teacher;
    }

    /**
     * 验证 Teacher 数据是否符合要求
     *
     * @param rowNum  行号（用于错误提示）
     * @param id      教师编号
     * @param name    教师姓名
     * @param gender  性别
     * @param ethnic  民族
     * @param unit    单位
     * @param external 是否外聘
     * @throws IllegalArgumentException 如果数据不符合要求
     */
    private void validateTeacherData(int rowNum, String id, String name, String gender, String ethnic, String unit, String external) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：教师编号不能为空");
        }
        if (!id.matches("^[A-Za-z0-9]{4,12}$")) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：教师编号必须是4-12位字母或数字");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：教师姓名不能为空");
        }
        if (!name.matches("^[\\u4e00-\\u9fa5]{2,20}$")) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：教师姓名必须是2-20个汉字");
        }
        if (gender == null || gender.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：性别不能为空");
        }
        if (!gender.matches("^[男女]$")) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：性别只能是'男'或'女'");
        }
        if (ethnic == null || ethnic.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：民族不能为空");
        }
        if (!ethnic.matches("^[\\u4e00-\\u9fa5]{1,4}$")) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：民族必须是1-4个汉字");
        }
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：单位不能为空");
        }
        if (unit.length() < 2 || unit.length() > 20) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：单位名称长度必须在2-20个字符之间");
        }
        if (external == null || external.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：是否外聘不能为空");
        }
        if (!external.matches("^[YN]$")) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：是否外聘只能是'Y'或'N'");
        }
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
}