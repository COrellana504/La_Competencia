package com.lacompetencia.trackbit.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Punto único de acceso JDBC. */
public final class Database {
    private Database() {}

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + DbLocator.locate());
        try (var statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }
}
