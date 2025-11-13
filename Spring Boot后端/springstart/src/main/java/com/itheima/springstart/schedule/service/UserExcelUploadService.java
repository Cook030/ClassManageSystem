package com.itheima.springstart.schedule.service;

import com.itheima.springstart.schedule.model.User;
import com.itheima.springstart.schedule.repository.UserRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class UserExcelUploadService {

    @Autowired
    private UserRepository userRepository;

    public List<User> uploadUserData(MultipartFile file) throws IOException {
        List<User> users = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            // Skip header row
            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                User user = new User() {
                    // Implement abstract methods if any
                };

                user.setId(getStringCellValue(row.getCell(0)));
                user.setUsername(getStringCellValue(row.getCell(1)));
                user.setPassword(getStringCellValue(row.getCell(2)));
                user.setRole(getStringCellValue(row.getCell(3)));
                user.setName(getStringCellValue(row.getCell(4)));
                user.setEnabled(getBooleanCellValue(row.getCell(5)));
                user.setAccountLocked(getBooleanCellValue(row.getCell(6)));
                user.setLoginAttempts(getNumericCellValue(row.getCell(7)));
                user.setLastLoginTime(getLocalDateTimeCellValue(row.getCell(8)));
                user.setCreatedAt(LocalDateTime.now());
                user.setUpdatedAt(LocalDateTime.now());

                users.add(user);
            }
        }

        // Save users to database
        userRepository.saveAll(users);

        return users;
    }

    private String getStringCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue();
    }

    private boolean getBooleanCellValue(Cell cell) {
        if (cell == null) {
            return false;
        }
        return cell.getBooleanCellValue();
    }

    private int getNumericCellValue(Cell cell) {
        if (cell == null) {
            return 0;
        }
        return (int) cell.getNumericCellValue();
    }

    private LocalDateTime getLocalDateTimeCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        return cell.getLocalDateTimeCellValue();
    }
}