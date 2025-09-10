package com.github.FabioLutz.persistence.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConnectionConfig {

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/board?allowPublicKeyRetrieval=true&useSSL=false";
        String user = "board";
        String password = "board";
        Connection connection = DriverManager.getConnection(url, user, password);

        connection.setAutoCommit(false);

        return connection;
    }
}
