package utilities;

import Base.BaseClass;
import io.cucumber.core.runtime.BackendServiceLoader;
import org.apache.poi.ss.usermodel.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class ExcelWriter {
    // CRITICAL: Change this name to your exact local Excel filename!
    private static final String EXCEL_FILE_PATH = BaseClass.prop.getProperty("excelPath");
    private static final String SHEET_NAME = BaseClass.prop.getProperty("sheetName");

    //making this method synchronized so that multiple threads cannot access same testcase at a time
    public static synchronized void logStatusByTestCaseId(String testCaseId, String status) {
        try {
            File file = new File(EXCEL_FILE_PATH);
            if (!file.exists()) {
                System.err.println("EXCEL SKIPPED: File does not exist at " + EXCEL_FILE_PATH);
                return; // Gracefully exits instead of crashing your test run
            }

            try (FileInputStream fis = new FileInputStream(file);
                 Workbook workbook = WorkbookFactory.create(fis)) {

                Sheet sheet = workbook.getSheet(SHEET_NAME);
                if (sheet == null) {
                    System.err.println("EXCEL SKIPPED: Tab named '" + SHEET_NAME + "' not found.");
                    return;
                }

                boolean rowFound = false;
                int totalRows = sheet.getLastRowNum();//Total number of rows

                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();

                //text will be bold and white
                font.setBold(true);
                font.setColor(IndexedColors.WHITE.getIndex());
                style.setFont(font);

                //for center alignment
                style.setAlignment(HorizontalAlignment.CENTER);
                style.setVerticalAlignment(VerticalAlignment.CENTER);


                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                //Setting background color depending on conditions
                if (status.equalsIgnoreCase("PASS")) {
                    style.setFillForegroundColor(IndexedColors.GREEN.getIndex());
                } else if (status.equalsIgnoreCase("FAIL")) {
                    style.setFillForegroundColor(IndexedColors.RED.getIndex());
                }

                for (int i = 1; i <= totalRows; i++) {
                    Row row = sheet.getRow(i);
                    if (row != null) {
                        Cell idCell = row.getCell(0); // Column A
                        if (idCell != null && idCell.getStringCellValue().trim().equalsIgnoreCase(testCaseId.trim())) {

                            Cell resultCell = row.getCell(8); // result cell
                            if (resultCell == null)//to check is the result cell created or not if not then create
                            {
                                resultCell = row.createCell(8); //creating cell
                            }

                            resultCell.setCellValue(status.toUpperCase());
                            resultCell.setCellStyle(style);
                            rowFound = true;
                            break;
                        }
                    }
                }

                if (rowFound) {
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        workbook.write(fos);  //Save updated file
                    }
                    System.out.println("Excel updated: " + testCaseId + " -> " + status);//Confirmation in console
                } else {
                    System.out.println("EXCEL WARNING: TC_ID " + testCaseId + " not found in row.");//If your Excel doesn’t contain that TC ID
                }
            }
        } catch (Exception e) {
            // Catches any random error cleanly so it won't kill your browser execution
            System.err.println("EXCEL ERROR: Logging failed for " + testCaseId + " due to: " + e.getMessage());//Handles errors safely
        }
    }
}