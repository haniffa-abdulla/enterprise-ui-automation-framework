package com.automation.core.utils;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ExcelUtilsTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private String createSampleWorkbook() throws IOException {
        File excelFile = tempFolder.newFile("sample_testdata.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(excelFile)) {

            Sheet employees = workbook.createSheet("Employees");
            Row header = employees.createRow(0);
            header.createCell(0).setCellValue("FirstName");
            header.createCell(1).setCellValue("LastName");
            header.createCell(2).setCellValue("BaseSalary");
            header.createCell(3).setCellValue("AnnualBonus");

            Row row1 = employees.createRow(1);
            row1.createCell(0).setCellValue("Alice");
            row1.createCell(1).setCellValue("Tester");
            row1.createCell(2).setCellValue(1000);
            row1.createCell(3).setCellFormula("C2*2");

            // Row 2 intentionally blank to test blank-row skipping
            employees.createRow(2);

            Row row3 = employees.createRow(3);
            row3.createCell(0).setCellValue("Bob");
            row3.createCell(1).setCellValue("Automation");
            row3.createCell(2).setCellValue(2500);
            // Cell 3 intentionally omitted (blank)

            Sheet roles = workbook.createSheet("Roles");
            Row roleHeader = roles.createRow(0);
            roleHeader.createCell(0).setCellValue("RoleName");
            Row roleRow = roles.createRow(1);
            roleRow.createCell(0).setCellValue("Admin");

            workbook.write(fos);
        }
        return excelFile.getAbsolutePath();
    }

    @Test
    public void readsMultipleSheetsAndCountsNonEmptyRows() throws IOException {
        String path = createSampleWorkbook();

        List<String> sheets = ExcelUtils.getSheetNames(path);
        assertEquals(2, sheets.size());
        assertTrue(sheets.contains("Employees"));
        assertTrue(sheets.contains("Roles"));

        // Header + 2 non-empty data rows (blank row 2 excluded)
        assertEquals(3, ExcelUtils.getRowCount(path, "Employees"));
        assertEquals("Admin", ExcelUtils.getCellData(path, "Roles", 1, 0));
    }

    @Test
    public void readsCellsByColumnNameAndEvaluatesFormulas() throws IOException {
        String path = createSampleWorkbook();

        assertEquals("Alice", ExcelUtils.getCellDataByColumnName(path, "Employees", 1, "FirstName"));
        assertEquals("2000", ExcelUtils.getCellDataByColumnName(path, "Employees", 1, "annualbonus"));
        assertEquals("", ExcelUtils.getCellDataByColumnName(path, "Employees", 3, "AnnualBonus"));
        assertEquals("", ExcelUtils.getCellDataByColumnName(path, "Employees", 2, "FirstName"));
    }

    @Test
    public void returnsNonEmptyRowsAsMapList() throws IOException {
        String path = createSampleWorkbook();

        List<Map<String, String>> rows = ExcelUtils.getSheetDataAsMapList(path, "Employees");
        assertEquals(2, rows.size());
        assertEquals("Alice", rows.get(0).get("FirstName"));
        assertEquals("2000", rows.get(0).get("AnnualBonus"));
        assertEquals("Bob", rows.get(1).get("FirstName"));
        assertEquals("", rows.get(1).get("AnnualBonus"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwsOnMissingColumn() throws IOException {
        String path = createSampleWorkbook();
        ExcelUtils.getCellDataByColumnName(path, "Employees", 1, "NonExistentColumn");
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwsOnMissingSheet() throws IOException {
        String path = createSampleWorkbook();
        ExcelUtils.getRowCount(path, "UnknownSheet");
    }
}
