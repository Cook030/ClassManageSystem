package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.MajorDataEntity;
import com.itheima.springstart.schedule.repository.MajorDataRepository;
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
public class MajorDataExcelUploadService {

    @Autowired
    private MajorDataRepository majorDataRepository;

    // 处理 Excel 并存入数据库
    public void saveMajorDataFromExcel(MultipartFile file) {
        try {
            List<MajorDataEntity> majorDataList = parseExcel(file.getInputStream());
            majorDataRepository.saveAll(majorDataList);
        } catch (IOException e) {
            throw new RuntimeException("Excel 解析失败：" + e.getMessage());
        }
    }

    // 解析 Excel 文件
    private List<MajorDataEntity> parseExcel(InputStream inputStream) throws IOException {
        List<MajorDataEntity> majorDataList = new ArrayList<>();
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
            MajorDataEntity majorData = new MajorDataEntity();

            // 使用getCellValueAsString方法安全地获取单元格值
            majorData.setMajorId(getCellValueAsString(row.getCell(0))); // 专业编号
            majorData.setName(getCellValueAsString(row.getCell(1))); // 专业名称
            majorData.setEnglishName(getCellValueAsString(row.getCell(2))); // 专业英文名称
            majorData.setStudyDuration(getIntCellValue(row.getCell(3))); // 学制（年）
            majorData.setEstablishmentStatus(getCellValueAsString(row.getCell(4))); // 专业设立状态
            majorData.setAffiliatedDepartment(getCellValueAsString(row.getCell(5))); // 所属院系
            majorData.setEducationLevel(getCellValueAsString(row.getCell(6))); // 学历层次

            majorDataList.add(majorData);
        }
        workbook.close();
        return majorDataList;
    }

    // 获取单元格字符串值
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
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
                    return Integer.parseInt(cell.getStringCellValue().trim());
                case FORMULA:
                    try {
                        return (int) cell.getNumericCellValue();
                    } catch (IllegalStateException e) {
                        return Integer.parseInt(cell.getStringCellValue().trim());
                    }
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("无法将单元格值转换为整数：" + e.getMessage());
        }
    }
}
