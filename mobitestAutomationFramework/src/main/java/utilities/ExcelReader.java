package utilities;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;


public class ExcelReader {
    private final String filePath;
    private Workbook workbook;

    public ExcelReader(String filePath) {
        this.filePath = filePath;
        try (FileInputStream fis = new FileInputStream(new File(filePath))) {
            workbook = new XSSFWorkbook(fis);
        } catch (IOException e) {
            throw new RuntimeException("Error loading Excel file: " + filePath, e);
        }
    }

    /**
     *  Get data using Column Index & Row Index
     */
    public String getDataByIndex(String sheetName, int rowIndex, int colIndex) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);

        Row row = sheet.getRow(rowIndex);
        if (row == null) return null;

        Cell cell = row.getCell(colIndex);
        return (cell != null) ? cell.toString() : null;
    }

    /**
     *  Get data using Column Name & Row Header Name
     */
    public String getDataByName(String sheetName, String rowHeader, String colHeader) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);

        // Find the column index for the given column header
        Row headerRow = sheet.getRow(0);
        int colIndex = -1;
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            if (headerRow.getCell(i).getStringCellValue().equalsIgnoreCase(colHeader)) {
                colIndex = i;
                break;
            }
        }
        if (colIndex == -1) throw new IllegalArgumentException("Column header not found: " + colHeader);

        // Find the row index for the given row header
        int rowIndex = -1;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row.getCell(0).getStringCellValue().equalsIgnoreCase(rowHeader)) {
                rowIndex = i;
                break;
            }
        }
        if (rowIndex == -1) throw new IllegalArgumentException("Row header not found: " + rowHeader);

        return getDataByIndex(sheetName, rowIndex, colIndex);
    }

    /**
     *  Write data using Column Index & Row Index
     */
    public void setDataByIndex(String sheetName, int rowIndex, int colIndex, String value) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);

        Row row = sheet.getRow(rowIndex);
        if (row == null) row = sheet.createRow(rowIndex);

        Cell cell = row.getCell(colIndex);
        if (cell == null) cell = row.createCell(colIndex);

        cell.setCellValue(value);
        saveWorkbook();
    }

    /**
     *  Write data using Column Name & Row Header Name
     */
    public void setDataByName(String sheetName, String rowHeader, String colHeader, String value) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);

        // Find the column index for the given column header
        Row headerRow = sheet.getRow(0);
        int colIndex = -1;
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            if (headerRow.getCell(i).getStringCellValue().equalsIgnoreCase(colHeader)) {
                colIndex = i;
                break;
            }
        }
        if (colIndex == -1) throw new IllegalArgumentException("Column header not found: " + colHeader);

        // Find the row index for the given row header
        int rowIndex = -1;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row.getCell(0).getStringCellValue().equalsIgnoreCase(rowHeader)) {
                rowIndex = i;
                break;
            }
        }
        if (rowIndex == -1) throw new IllegalArgumentException("Row header not found: " + rowHeader);

        setDataByIndex(sheetName, rowIndex, colIndex, value);
    }

    /**
     * Saves workbook after modification
     */
    private void saveWorkbook() {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            workbook.write(fos);
            workbook.close();
        } catch (IOException e) {
            throw new RuntimeException("Error saving Excel file: " + filePath, e);
        }
    }
}
