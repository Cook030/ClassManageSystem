package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.Course;
import com.itheima.springstart.schedule.repository.CourseRepository;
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
public class CourseExcelUploadService {

    @Autowired
    private CourseRepository courseRepository;

    // 处理 Excel 并存入数据库
    public void saveCoursesFromExcel(MultipartFile file) {
        try {
            List<Course> courseList = parseExcel(file.getInputStream());
            courseRepository.saveAll(courseList); // 批量插入数据库
        } catch (IOException e) {
            throw new RuntimeException("Excel 解析失败：" + e.getMessage());
        }
    }

    // 解析 Excel 文件
    private List<Course> parseExcel(InputStream inputStream) throws IOException {
        List<Course> courseList = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0); // 读取第一张工作表
        Iterator<Row> rowIterator = sheet.iterator();

        // 跳过表头
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        // 解析数据
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            Course course = new Course();

            course.setId(row.getCell(0).getStringCellValue()); // 课程编号
            course.setName(row.getCell(1).getStringCellValue()); // 课程名称
            course.setCategory(row.getCell(2).getStringCellValue()); // 课程类别
            course.setAttribute(row.getCell(3).getStringCellValue()); // 课程属性
            course.setType(row.getCell(4).getStringCellValue()); // 课程类型
            course.setNature(row.getCell(5).getStringCellValue()); // 课程性质
            course.setOfferDepart(row.getCell(6).getStringCellValue()); // 开课院系
            course.setEnabled(row.getCell(7).getStringCellValue()); // 是否启用
            course.setTotalHours((int) row.getCell(8).getNumericCellValue()); // 总学时
            course.setTheoreticalHours((int) row.getCell(9).getNumericCellValue()); // 理论学时
            course.setExperimentalHours((int) row.getCell(10).getNumericCellValue()); // 实验学时
            course.setComputerHours((int) row.getCell(11).getNumericCellValue()); // 上机学时
            course.setPracticalHours((int) row.getCell(12).getNumericCellValue()); // 实践学时
            course.setOtherHours((int) row.getCell(13).getNumericCellValue()); // 其他学时
            course.setCredits(row.getCell(14).getNumericCellValue()); // 学分
            course.setWeeklyHours((int) row.getCell(15).getNumericCellValue()); // 周学时
            course.setPracticalLink(row.getCell(16).getStringCellValue()); // 是否纯实践环节

            courseList.add(course);
        }
        workbook.close();
        return courseList;
    }
}
