package in.bankqa.qa;

import org.apache.poi.ss.usermodel.*;

import java.io.*;
import java.util.*;

public final class ExcelDataReader {
    public static List<List<String>> read(File file) throws IOException {
        try (var book = WorkbookFactory.create(file, null, true)) {
            var sheet = book.getSheetAt(0);
            var result = new ArrayList<List<String>>();
            var fmt = new DataFormatter();
            int columns = sheet.getRow(0).getLastCellNum();
            for (var row : sheet) {
                var fields = new ArrayList<String>();
                for (int i = 0; i < columns; i++) fields.add(fmt.formatCellValue(row.getCell(i)));
                result.add(fields);
            }
            return result;
        }
    }

    public static void main(String[] args) throws IOException {
        var ids = new HashSet<String>();
        for (String path : args) {
            var rows = read(new File(path));
            String kind = rows.getFirst().getFirst();
            if (!Set.of("Test Case ID", "Requirement ID", "Defect ID").contains(kind))
                throw new IOException("Missing QA header in " + path);
            int count = 0;
            for (var row : rows.subList(1, rows.size())) {
                if (row.getFirst().isBlank()) continue;
                if (!ids.add(row.getFirst()))
                    throw new IOException("Repeated identifier " + row.getFirst());
                count++;
            }
            System.out.println(kind + " records = " + count);
        }
    }

    private ExcelDataReader() {}
}
