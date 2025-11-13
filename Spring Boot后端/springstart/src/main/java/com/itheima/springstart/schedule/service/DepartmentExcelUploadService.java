package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.Department;
import com.itheima.springstart.schedule.repository.DepartmentRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

@Service
public class DepartmentExcelUploadService {

    @Autowired
    private DepartmentRepository departmentRepository;

    // 处理 Excel 并存入数据库
    public void saveDepartmentsFromExcel(MultipartFile file) {
        try {
            List<Department> departmentList = parseExcel(file.getInputStream());
            departmentRepository.saveAll(departmentList); // 批量插入数据库
        } catch (IOException e) {
            throw new RuntimeException("Excel 解析失败：" + e.getMessage());
        }
    }

    // 解析 Excel 文件
    private List<Department> parseExcel(InputStream inputStream) throws IOException {
        List<Department> departmentList = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0); // 读取第一张工作表
        Iterator<Row> rowIterator = sheet.iterator();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // 跳过表头
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        // 解析数据
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            Department department = new Department();

            department.setId(row.getCell(0).getStringCellValue()); // 部门代码
            department.setName(row.getCell(1).getStringCellValue()); // 部门名称
            department.setEno(row.getCell(2).getStringCellValue()); // 是否实体

            // 解析日期字段
            Cell dateCell = row.getCell(3);
            if (dateCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(dateCell)) {
                department.setDate(dateCell.getDateCellValue());
            } else {
                try {
                    department.setDate(sdf.parse(row.getCell(3).getStringCellValue()));
                } catch (Exception e) {
                    department.setDate(null);
                }
            }

            department.setTypeClass(row.getCell(4).getStringCellValue()); // 所属单位类别
            department.setTypeDepart(row.getCell(5).getStringCellValue()); // 所属单位办别
            department.setSuperDepart(row.getCell(6).getStringCellValue()); // 上级部门
            department.setCourse(row.getCell(7).getStringCellValue()); // 开课院系
            department.setClassDept(row.getCell(8).getStringCellValue()); // 上课院系
            department.setUse(row.getCell(9).getStringCellValue()); // 是否启用
            department.setDepart(row.getCell(10).getStringCellValue()); // 是否开课

            departmentList.add(department);
        }
        workbook.close();
        return departmentList;
    }
}
