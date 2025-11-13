package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.Student;
import com.itheima.springstart.schedule.repository.StudentRepository;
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
public class StudentExcelUploadService {

    @Autowired
    private StudentRepository studentRepository;

    /**
     * 解析Excel并保存到数据库
     */
    public void uploadExcelFile(MultipartFile file) throws IOException {
        List<Student> students = parseExcel(file.getInputStream());
        studentRepository.saveAll(students); // 批量保存数据
    }

    /**
     * 解析Excel数据
     */
    private List<Student> parseExcel(InputStream inputStream) throws IOException {
        List<Student> students = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0); // 读取第一个Sheet
        Iterator<Row> rowIterator = sheet.iterator();

        boolean isFirstRow = true; // 跳过标题行
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            if (isFirstRow) {
                isFirstRow = false;
                continue;
            }

            Student student = new Student();
            student.setStudentId(getCellValue(row.getCell(0)));
            student.setStudentName(getCellValue(row.getCell(1)));
            student.setGender(getCellValue(row.getCell(2)));
            student.setClassName(getCellValue(row.getCell(3)));
            student.setMajor(getCellValue(row.getCell(4)));
            student.setMajorDirection(getCellValue(row.getCell(5)));
            student.setDepartment(getCellValue(row.getCell(6)));

            students.add(student);
        }
        workbook.close();
        return students;
    }

    /**
     * 获取单元格的字符串值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue().trim();
        } else if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }
        return "";
    }
}
