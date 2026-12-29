package in.bankqa.qa;

import static in.bankqa.qa.ConfigurationManager.*;

import java.math.BigDecimal;
import java.sql.*;

public final class DatabaseUtility {
    private DatabaseUtility() {}

    public static Connection open() throws SQLException {
        String host = compose() ? "sql" : "127.0.0.1";
        int port = Integer.parseInt(get("DB_PORT"));
        var connection =
                DriverManager.getConnection(
                        "jdbc:sqlserver://"
                                + host
                                + ":"
                                + port
                                + ";databaseName=BankQA_DB;encrypt=true;trustServerCertificate=true;loginTimeout=8",
                        get("DB_USER"),
                        get("DB_PASSWORD"));
        if (!"BankQA_DB".equals(connection.getCatalog())) {
            connection.close();
            throw new SQLException("Use BankQA_DB only");
        }
        return connection;
    }

    public static PreparedStatement bind(Connection c, String sql, Object... args)
            throws SQLException {
        var statement = c.prepareStatement(sql);
        try {
            for (int i = 0; i < args.length; i++) statement.setObject(i + 1, args[i]);
            return statement;
        } catch (SQLException error) {
            statement.close();
            throw error;
        }
    }

    public static String scalar(String sql, Object... args) {
        try (var c = open();
                var p = bind(c, sql, args);
                var rows = p.executeQuery()) {
            if (!rows.next()) throw new AssertionError("No result for " + sql);
            String value = rows.getString(1);
            Evidence.log("JDBC " + sql + " -> " + value);
            return value;
        } catch (SQLException e) {
            throw new AssertionError("SQL failure " + e.getErrorCode() + " in " + sql, e);
        }
    }

    public static BigDecimal balance(long id) {
        return new BigDecimal(scalar("SELECT balance FROM Accounts WHERE id=?", id));
    }
}
