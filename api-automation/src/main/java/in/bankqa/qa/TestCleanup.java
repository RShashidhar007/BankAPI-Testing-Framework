package in.bankqa.qa;

import java.nio.file.*;
import java.util.UUID;

public final class TestCleanup {
    public static final String run = UUID.randomUUID().toString().substring(0, 13).replace("-", "");

    private TestCleanup() {}

    public static void finish() throws Exception {
        System.out.println("BankQA test run " + run);
        if (!Boolean.getBoolean("cleanup")) return;
        String sql =
                Files.readString(Path.of("../database/cleanup.sql")).replace("'ENTER_RUN_ID'", "?");
        try (var connection = DatabaseUtility.open();
                var statement = DatabaseUtility.bind(connection, sql, run)) {
            statement.execute();
        }
    }
}
