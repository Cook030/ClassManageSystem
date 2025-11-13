package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.Holiday;
import com.itheima.springstart.schedule.repository.HolidayRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

@Service
public class HolidayExcelUploadService {

    @Autowired
    private HolidayRepository holidayRepository;

    // 处理 Excel 并存入数据库
    public void saveHolidaysFromExcel(MultipartFile file) {
        try {
            List<Holiday> holidayList = parseExcel(file.getInputStream());
            holidayRepository.saveAll(holidayList);
        } catch (IOException e) {
            throw new RuntimeException("Excel 解析失败：" + e.getMessage());
        }
    }

    // 解析 Excel 文件
    private List<Holiday> parseExcel(InputStream inputStream) throws IOException {
        List<Holiday> holidayList = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);
        Iterator<Row> rowIterator = sheet.iterator();

        // 跳过表头
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        // 解析数据
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy - MM - dd");
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            Holiday holiday = new Holiday();

            // 处理 ID
            Cell idCell = row.getCell(0);
            holiday.setId(getCellValueAsString(idCell));

            // 处理日期
            Cell dateCell = row.getCell(1);
            try {
                holiday.setDate(dateFormat.parse(getCellValueAsString(dateCell)));
            } catch (ParseException e) {
                // 这里可以根据需求进行更详细的日志记录或抛出特定异常
                throw new RuntimeException("日期解析失败", e);
            }

            // 处理星期几
            Cell weekdaysCell = row.getCell(2);
            holiday.setWeekdays(getCellValueAsString(weekdaysCell));

            // 处理课程日期
            Cell classdaysCell = row.getCell(3);
            holiday.setClassdays(getCellValueAsString(classdaysCell));

            holidayList.add(holiday);
        }
        workbook.close();
        return holidayList;
    }

    // 获取单元格数据，自动处理 String 和 Numeric 类型
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
}