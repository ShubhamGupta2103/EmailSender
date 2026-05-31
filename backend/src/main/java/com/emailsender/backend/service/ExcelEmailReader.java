package com.emailsender.backend.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ExcelEmailReader {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}",
            Pattern.CASE_INSENSITIVE
    );

    public Set<String> readEmails(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload an Excel file.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !(filename.endsWith(".xlsx") || filename.endsWith(".xls"))) {
            throw new IllegalArgumentException("Only .xlsx and .xls files are supported.");
        }

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            return collectEmails(workbook);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Could not read the uploaded Excel file.");
        }
    }

    private Set<String> collectEmails(Workbook workbook) {
        DataFormatter formatter = new DataFormatter();
        Set<String> emails = new LinkedHashSet<>();

        for (Sheet sheet : workbook) {
            for (Row row : sheet) {
                for (Cell cell : row) {
                    String value = formatter.formatCellValue(cell);
                    Matcher matcher = EMAIL_PATTERN.matcher(value);
                    while (matcher.find()) {
                        emails.add(matcher.group().toLowerCase());
                    }
                }
            }
        }

        if (emails.isEmpty()) {
            throw new IllegalArgumentException("No email addresses were found in the Excel file.");
        }

        return emails;
    }
}
