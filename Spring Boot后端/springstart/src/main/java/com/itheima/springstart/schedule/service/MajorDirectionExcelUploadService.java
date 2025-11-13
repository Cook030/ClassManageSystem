package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.MajorDirectionEntity;
import com.itheima.springstart.schedule.repository.MajorDirectionRepository;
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
public class MajorDirectionExcelUploadService {

    @Autowired
    private MajorDirectionRepository majorDirectionRepository;

    // 处理 Excel 并存入数据库
    public void saveMajorDirectionsFromExcel(MultipartFile file) {
        try {
            List<MajorDirectionEntity> majorDirectionList = parseExcel(file.getInputStream());
            majorDirectionRepository.saveAll(majorDirectionList); // 批量插入数据库
        } catch (IOException e) {
            throw new RuntimeException("Excel 解析失败：" + e.getMessage());
        }
    }

    // 解析 Excel 文件
    private List<MajorDirectionEntity> parseExcel(InputStream inputStream) throws IOException {
        List<MajorDirectionEntity> majorDirectionList = new ArrayList<>();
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
            MajorDirectionEntity majorDirection = new MajorDirectionEntity();

            majorDirection.setId(row.getCell(0).getStringCellValue()); // 方向编号
            majorDirection.setName(row.getCell(1).getStringCellValue()); // 方向名称
            majorDirection.setGrade(row.getCell(2).getStringCellValue()); // 年级
            majorDirection.setDepartment(row.getCell(3).getStringCellValue()); // 所属院系
            majorDirection.setMajorId(row.getCell(4).getStringCellValue()); // 所属专业编号
            majorDirection.setMajorName(row.getCell(5).getStringCellValue()); // 所属专业名称

            majorDirectionList.add(majorDirection);
        }
        workbook.close();
        return majorDirectionList;
    }
}
