package com.scholarcraft;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;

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
        createDynamicItemDefinitionTable();
        return true;
    }


    public boolean createDynamicItemDefinitionTable() throws Exception {
        return executeQuery("""
        CREATE TABLE IF NOT EXISTS scholarcraft_items (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            dynamic_id VARCHAR(100) NOT NULL UNIQUE,
            name VARCHAR(200) NOT NULL,
            description TEXT,
            namespace VARCHAR(100) NOT NULL,
            implementation TEXT,
            texture TEXT NOT NULL DEFAULT '',
            CONSTRAINT unique_name_namespace UNIQUE(name, namespace),
            CONSTRAINT namespace_foreign_key FOREIGN KEY(namespace) REFERENCES scholarcraft_namespaces(name) ON DELETE CASCADE
        );
        """);  
    }

public boolean updateDynamicItemDefinition(
        String dynamicId,
        String name,
        String description,
        String namespace,
        String implementation,
        String texture) throws Exception {

    String query = """
        INSERT INTO scholarcraft_items
            (dynamic_id, name, description, namespace, implementation, texture)
        VALUES (?, ?, ?, ?, ?, ?)
        ON CONFLICT(dynamic_id) DO UPDATE SET
            name = excluded.name,
            description = excluded.description,
            namespace = excluded.namespace,
            implementation = excluded.implementation,
            texture = excluded.texture
        """;

    try (var preparedStatement = connection.prepareStatement(query)) {
        preparedStatement.setString(1, dynamicId);
        preparedStatement.setString(2, name);
        preparedStatement.setString(3, description);
        preparedStatement.setString(4, namespace);
        preparedStatement.setString(5, implementation);
        preparedStatement.setString(6, texture);

        preparedStatement.executeUpdate();
        return true;
    }
}

public DynamicRegister.DynamicDefinition
getDynamicItemDefinition(String dynamicId) throws Exception {

    String query = """
        SELECT dynamic_id, name, description,
               namespace, implementation, texture
        FROM scholarcraft_items
        WHERE dynamic_id = ?
        """;

    try (var preparedStatement =
                 connection.prepareStatement(query)) {

        preparedStatement.setString(1, dynamicId);

        try (var resultSet =
                     preparedStatement.executeQuery()) {

            if (!resultSet.next()) {
                return null;
            }

            return new DynamicRegister.DynamicDefinition(
                    resultSet.getString("dynamic_id"),
                    resultSet.getString("name"),
                    resultSet.getString("description"),
                    resultSet.getString("namespace"),
                    resultSet.getString("implementation"),
                    resultSet.getString("texture")
            );
        }
    }
}

public List<DynamicRegister.DynamicDefinition>
getAllDefinitions() throws Exception {

    String query = """
        SELECT dynamic_id, name, description,
               namespace, implementation, texture
        FROM scholarcraft_items
        ORDER BY dynamic_id
        """;

    try (var preparedStatement =
                 connection.prepareStatement(query);
         var resultSet =
                 preparedStatement.executeQuery()) {

        List<DynamicRegister.DynamicDefinition> definitions =
                new ArrayList<>();

        while (resultSet.next()) {
            definitions.add(
                    new DynamicRegister.DynamicDefinition(
                            resultSet.getString("dynamic_id"),
                            resultSet.getString("name"),
                            resultSet.getString("description"),
                            resultSet.getString("namespace"),
                            resultSet.getString("implementation"),
                            resultSet.getString("texture")
                    )
            );
        }

        return definitions;
    }
}

}
