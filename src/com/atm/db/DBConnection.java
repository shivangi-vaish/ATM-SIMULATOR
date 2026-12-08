package com.atm.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates JDBC connections using the settings in db.properties.
 * Keeping credentials in a properties file means no passwords are hard-coded in Java code.
 *
 * db.properties is searched for in this order:
 *   1. on the classpath (e.g. copied into the compiled "out" / "bin" folder)
 *   2. src/db.properties  (when run from the project folder, e.g. in VS Code)
 *   3. db.properties      (next to where the program is started)
 */
public final class DBConnection {

    private static final Properties PROPS = new Properties();

    static {
        try {
            loadProperties();
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBConnection() {
        // utility class - no objects
    }

    private static void loadProperties() throws IOException {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                PROPS.load(in);
                return;
            }
        }
        for (String candidate : new String[]{"src/db.properties", "db.properties"}) {
            Path path = Paths.get(candidate);
            if (Files.exists(path)) {
                try (InputStream in = new FileInputStream(path.toFile())) {
                    PROPS.load(in);
                    return;
                }
            }
        }
        throw new IllegalStateException("db.properties not found (checked classpath, src/ and current folder)");
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }
}
