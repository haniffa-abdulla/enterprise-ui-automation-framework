package com.automation.core.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Thread-safe, stateless Apache POI utility for reading Excel workbooks ({@code .xlsx} / {@code .xls}).
 *
 * <p>All streams and workbooks are managed via {@code try-with-resources} with zero mutable static state.
 * Excel test data remains an optional reusable capability.
 */
public final class ExcelUtils {

    private ExcelUtils() {
    }

    /**
     * Returns all worksheet names present in the specified workbook.
     *
     * @param filePath filesystem path to the Excel workbook
     * @return ordered list of worksheet names
     */
    public static List<String> getSheetNames(String filePath) {
        Path path = validateFilePath(filePath);
        try (InputStream is = Files.newInputStream(path);
             Workbook workbook = WorkbookFactory.create(is)) {
            List<String> names = new ArrayList<>();
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                names.add(workbook.getSheetName(i));
            }
            return names;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read worksheet names from Excel file: " + filePath, e);
        }
    }

    /**
     * Counts non-empty rows in the specified worksheet (including the header row if non-empty).
     *
     * @param filePath  filesystem path to the Excel workbook
     * @param sheetName target worksheet name
     * @return count of non-empty rows
     */
    public static int getRowCount(String filePath, String sheetName) {
        Path path = validateFilePath(filePath);
        try (InputStream is = Files.newInputStream(path);
             Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = getRequiredSheet(workbook, sheetName, filePath);
            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

            int nonEmptyCount = 0;
            for (int i = sheet.getFirstRowNum(); i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (!isRowEmpty(row, formatter, evaluator)) {
                    nonEmptyCount++;
                }
            }
            return nonEmptyCount;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to count rows in Excel file: " + filePath, e);
        }
    }

    /**
     * Reads a single formatted cell value by zero-based row and column index.
     * Evaluates Excel formulas and returns {@code ""} for blank or missing rows/cells.
     *
     * @param filePath  filesystem path to the Excel workbook
     * @param sheetName target worksheet name
     * @param rowIndex  zero-based row index
     * @param colIndex  zero-based column index
     * @return trimmed string cell value, or empty string if blank
     */
    public static String getCellData(String filePath, String sheetName, int rowIndex, int colIndex) {
        if (rowIndex < 0 || colIndex < 0) {
            throw new IllegalArgumentException(
                    "Row and column indices must be non-negative (row=" + rowIndex + ", col=" + colIndex + ").");
        }
        Path path = validateFilePath(filePath);
        try (InputStream is = Files.newInputStream(path);
             Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = getRequiredSheet(workbook, sheetName, filePath);
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                return "";
            }
            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            return formatCellValue(row.getCell(colIndex), formatter, evaluator);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read cell data from Excel file: " + filePath, e);
        }
    }

    /**
     * Reads a cell value from a specific data row using the header column name in row 0.
     *
     * @param filePath   filesystem path to the Excel workbook
     * @param sheetName  target worksheet name
     * @param rowIndex   zero-based row index (typically >= 1 for data rows)
     * @param columnName case-insensitive column header name
     * @return trimmed cell value, or empty string if the row or cell is blank
     * @throws IllegalArgumentException if the sheet has no header row or the column does not exist
     */
    public static String getCellDataByColumnName(String filePath, String sheetName, int rowIndex, String columnName) {
        if (columnName == null || columnName.trim().isEmpty()) {
            throw new IllegalArgumentException("Column name must not be null or blank.");
        }
        if (rowIndex < 0) {
            throw new IllegalArgumentException("Row index must be non-negative: " + rowIndex);
        }
        Path path = validateFilePath(filePath);
        try (InputStream is = Files.newInputStream(path);
             Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = getRequiredSheet(workbook, sheetName, filePath);
            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException(
                        "Header row (row 0) is missing in sheet '" + sheetName + "' of file: " + filePath);
            }

            int targetCol = findColumnIndex(headerRow, columnName, formatter, evaluator);
            if (targetCol < 0) {
                throw new IllegalArgumentException(
                        "Column '" + columnName + "' not found in sheet '" + sheetName + "' of file: " + filePath);
            }

            Row dataRow = sheet.getRow(rowIndex);
            if (dataRow == null) {
                return "";
            }
            return formatCellValue(dataRow.getCell(targetCol), formatter, evaluator);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read column '" + columnName + "' from Excel file: " + filePath, e);
        }
    }

    /**
     * Reads all non-empty data rows (starting at row 1) as a list of {@code Map<Header, Value>}.
     * Preserves header column ordering using {@link LinkedHashMap}.
     *
     * @param filePath  filesystem path to the Excel workbook
     * @param sheetName target worksheet name
     * @return list of row maps keyed by trimmed column header name
     */
    public static List<Map<String, String>> getSheetDataAsMapList(String filePath, String sheetName) {
        Path path = validateFilePath(filePath);
        try (InputStream is = Files.newInputStream(path);
             Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = getRequiredSheet(workbook, sheetName, filePath);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return Collections.emptyList();
            }

            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

            int totalCols = headerRow.getLastCellNum();
            List<String> headers = new ArrayList<>(Math.max(totalCols, 0));
            for (int c = 0; c < totalCols; c++) {
                headers.add(formatCellValue(headerRow.getCell(c), formatter, evaluator));
            }

            List<Map<String, String>> rows = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row dataRow = sheet.getRow(r);
                if (isRowEmpty(dataRow, formatter, evaluator)) {
                    continue;
                }
                Map<String, String> rowMap = new LinkedHashMap<>();
                for (int c = 0; c < headers.size(); c++) {
                    String header = headers.get(c);
                    if (!header.isEmpty()) {
                        rowMap.put(header, formatCellValue(dataRow.getCell(c), formatter, evaluator));
                    }
                }
                rows.add(rowMap);
            }
            return rows;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read sheet data from Excel file: " + filePath, e);
        }
    }

    private static Path validateFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Excel file path must not be null or blank.");
        }
        Path path = Paths.get(filePath);
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Excel file does not exist: " + path.toAbsolutePath());
        }
        return path;
    }

    private static Sheet getRequiredSheet(Workbook workbook, String sheetName, String filePath) {
        if (sheetName == null || sheetName.trim().isEmpty()) {
            throw new IllegalArgumentException("Worksheet name must not be null or blank.");
        }
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            throw new IllegalArgumentException("Worksheet '" + sheetName + "' not found in Excel file: " + filePath);
        }
        return sheet;
    }

    private static int findColumnIndex(Row headerRow, String columnName,
                                       DataFormatter formatter, FormulaEvaluator evaluator) {
        String expected = columnName.trim();
        for (int c = 0; c < headerRow.getLastCellNum(); c++) {
            String header = formatCellValue(headerRow.getCell(c), formatter, evaluator);
            if (header.equalsIgnoreCase(expected)) {
                return c;
            }
        }
        return -1;
    }

    private static boolean isRowEmpty(Row row, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (row == null || row.getFirstCellNum() < 0) {
            return true;
        }
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = formatCellValue(cell, formatter, evaluator);
                if (!value.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    private static String formatCellValue(Cell cell, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return "";
        }
        String formatted = (cell.getCellType() == CellType.FORMULA)
                ? formatter.formatCellValue(cell, evaluator)
                : formatter.formatCellValue(cell);
        return formatted != null ? formatted.trim() : "";
    }
}
