package com.scholarcraft;

import java.sql.Connection;
import java.sql.DriverManager;

public class DataBase {

    private Connection connection;

    public DataBase(String databasePath, String username, String passwd) throws Exception {
        this.connection = DriverManager.getConnection(databasePath, username, passwd);
        initializeDatabase();
    }

    public Connection getConnection() {
        return connection;
    }

    public void close() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    public boolean executeQuery(String query) throws Exception {
        try (var statement = connection.createStatement()) {
            statement.execute(query);
            return true;
        }
    }

    public boolean initializeDatabase() throws Exception {
        String createTableSQL = """
        CREATE TABLE IF NOT EXISTS scholarcraft_items (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name VARCHAR(200) NOT NULL,
            description TEXT,
            namespace VARCHAR(100) NOT NULL,
            implementation TEXT,
            CONSTRAINT unique_name_namespace UNIQUE(name, namespace),
            CONSTRAINT namespace_foreign_key FOREIGN KEY(namespace) REFERENCES scholarcraft_namespaces(name) ON DELETE CASCADE
        );
        CREATE TABLE IF NOT EXISTS scholarcraft_namespaces (
            name VARCHAR(100) PRIMARY KEY
        );
        """;
        return executeQuery(createTableSQL);
    }

}
