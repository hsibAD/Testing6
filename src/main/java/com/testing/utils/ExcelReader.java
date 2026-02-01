package com.testing.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelReader {
    
    private String filePath;
    
    public ExcelReader(String filePath) {
        this.filePath = filePath;
    }
    
    public List<Map<String, String>> readTestData() throws IOException {
        List<Map<String, String>> testData = new ArrayList<>();
        
        FileInputStream fis = new FileInputStream(filePath);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);
        
        Row headerRow = sheet.getRow(0);
        List<String> headers = new ArrayList<>();
        
        for (Cell cell : headerRow) {
            headers.add(cell.getStringCellValue());
        }
        
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            Map<String, String> rowData = new HashMap<>();
            
            for (int j = 0; j < headers.size(); j++) {
                Cell cell = row.getCell(j);
                String value = "";
                if (cell != null) {
                    switch (cell.getCellType()) {
                        case STRING:
                            value = cell.getStringCellValue();
                            break;
                        case NUMERIC:
                            value = String.valueOf(cell.getNumericCellValue());
                            break;
                        default:
                            value = "";
                    }
                }
                rowData.put(headers.get(j), value);
            }
            testData.add(rowData);
        }
        
        workbook.close();
        fis.close();
        
        return testData;
    }
    
    public void writeResults(List<Map<String, String>> results, String outputFile) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Results");
        
        if (results.isEmpty()) {
            workbook.close();
            return;
        }
        
        Map<String, String> firstRow = results.get(0);
        List<String> headers = new ArrayList<>(firstRow.keySet());
        
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers.get(i));
        }
        
        for (int i = 0; i < results.size(); i++) {
            Row row = sheet.createRow(i + 1);
            Map<String, String> data = results.get(i);
            for (int j = 0; j < headers.size(); j++) {
                Cell cell = row.createCell(j);
                cell.setCellValue(data.get(headers.get(j)));
            }
        }
        
        FileOutputStream fos = new FileOutputStream(outputFile);
        workbook.write(fos);
        workbook.close();
        fos.close();
    }
}
