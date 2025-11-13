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

import com.itheima.springstart.schedule.model.Building;
import com.itheima.springstart.schedule.repository.BuildingRepository;

@Service
public class BuildingExcelUploadService {

    @Autowired
    private BuildingRepository buildingRepository;

    /**
     * 处理 Excel 文件并保存数据到数据库
     *
     * @param file 上传的 Excel 文件
     * @throws IllegalArgumentException 如果文件为空或格式不正确
     * @throws RuntimeException        如果解析或保存数据失败
     */
    public void saveBuildingsFromExcel(MultipartFile file) {
        validateFile(file);

        try (InputStream inputStream = file.getInputStream()) {
            List<Building> buildingList = parseExcel(inputStream);
            buildingRepository.saveAll(buildingList);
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
     * 解析 Excel 文件并转换为 Building 对象列表
     *
     * @param inputStream Excel 文件输入流
     * @return Building 对象列表
     * @throws IOException             如果读取文件失败
     * @throws IllegalArgumentException 如果 Excel 数据格式不正确
     */
    private List<Building> parseExcel(InputStream inputStream) throws IOException {
        List<Building> buildingList = new ArrayList<>();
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
            Building building = parseRowToBuilding(row);
            buildingList.add(building);
        }

        workbook.close();
        return buildingList;
    }

    /**
     * 将 Excel 行数据解析为 Building 对象
     *
     * @param row Excel 行数据
     * @return Building 对象
     * @throws IllegalArgumentException 如果数据格式不正确
     */
    private Building parseRowToBuilding(Row row) {
        Building building = new Building();

        String id = getCellValueAsString(row.getCell(0));
        String name = getCellValueAsString(row.getCell(1));
        String campus = getCellValueAsString(row.getCell(2));
        String available = getCellValueAsString(row.getCell(3));

        validateBuildingData(row.getRowNum(), id, name, campus, available);

        building.setId(id);
        building.setName(name);
        building.setCampus(campus);
        building.setAvailable(available);

        return building;
    }

    /**
     * 验证 Building 数据是否符合要求
     *
     * @param rowNum   行号（用于错误提示）
     * @param id       教学楼编号
     * @param name     教学楼名称
     * @param campus   校区名称
     * @param available 可用状态
     * @throws IllegalArgumentException 如果数据不符合要求
     */
    private void validateBuildingData(int rowNum, String id, String name, String campus, String available) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：教学楼编号不能为空");
        }
        if (id.length() > 20) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：教学楼编号长度不能超过 20 个字符");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：教学楼名称不能为空");
        }
        if (name.length() > 20) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：教学楼名称长度不能超过 20 个字符");
        }
        if (campus == null || campus.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：校区名称不能为空");
        }
        if (campus.length() > 5) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：校区名称长度不能超过 5 个字符");
        }
        if (available == null || available.trim().isEmpty()) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：可用状态不能为空");
        }
        if (!available.matches("^[YN]$")) {
            throw new IllegalArgumentException("第 " + rowNum + " 行：可用状态只能是 Y 或 N");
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