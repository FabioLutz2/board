package com.github.FabioLutz.persistence.migration;

import com.github.FabioLutz.persistence.config.ConnectionConfig;
import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import lombok.AllArgsConstructor;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.sql.Connection;
import java.sql.SQLException;

@AllArgsConstructor
public class MigrationStrategy {
    private final Connection connection;

    public void executeMigration() {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        try (FileOutputStream fileOutputStream = new FileOutputStream("liquibase.log")) {
            System.setOut(new PrintStream(fileOutputStream));
            System.setErr(new PrintStream(fileOutputStream));
            try (
                    Connection connection = ConnectionConfig.getConnection();
                    JdbcConnection jdbcConnection = new JdbcConnection(connection)
            ) {
                Liquibase liquibase = new Liquibase(
                        "/db/changelog/db.changelog-master.yaml",
                        new ClassLoaderResourceAccessor(),
                        jdbcConnection
                );
                liquibase.update();
            } catch (SQLException | LiquibaseException exception) {
                exception.printStackTrace();
                System.setErr(originalErr);
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }
}
