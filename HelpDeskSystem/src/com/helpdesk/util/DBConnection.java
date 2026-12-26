package com.helpdesk.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IOException(
                        "Database configuration file '" + CONFIG_FILE + "' not found on classpath. "
                        + "Copy db.properties.example to db.properties and configure your local credentials.");
            }
            props.load(in);
        }
        return props;
    }

    public static Connection getConnection() {
        try {
            Properties props = loadProperties();
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password", "");

            if (url == null || url.trim().isEmpty() || user == null || user.trim().isEmpty()) {
                System.err.println("Database configuration is missing 'db.url' or 'db.user' in " + CONFIG_FILE);
                return null;
            }

            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url.trim(), user.trim(), password);

        } catch (IOException | ClassNotFoundException | SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}