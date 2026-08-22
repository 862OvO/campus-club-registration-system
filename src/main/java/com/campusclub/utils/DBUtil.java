package com.campusclub.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBUtil {
    private static final Path DEFAULT_CONFIG_PATH = Path.of("db.properties");
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties properties = new Properties();
        String customPath = System.getProperty("campusclub.config");
        Path configPath = isBlank(customPath) ? DEFAULT_CONFIG_PATH : Path.of(customPath.trim());
        try {
            if (Files.isRegularFile(configPath)) {
                try (InputStream inputStream = Files.newInputStream(configPath)) {
                    properties.load(inputStream);
                }
            }

            if (!Files.isRegularFile(configPath) && isBlank(System.getenv("DB_URL"))) {
                throw new IllegalStateException(
                        "未找到数据库配置：请复制 db.properties.example 为 db.properties，"
                                + "或设置 DB_URL、DB_USER、DB_PASSWORD 环境变量"
                );
            }

            URL = readSetting(properties, "db.url", "DB_URL");
            USER = readSetting(properties, "db.user", "DB_USER");
            PASSWORD = readSetting(properties, "db.password", "DB_PASSWORD");

            if (isBlank(URL) || isBlank(USER) || PASSWORD == null) {
                throw new IllegalStateException(
                        "数据库配置不完整：请复制 db.properties.example 为 db.properties，"
                                + "或设置 DB_URL、DB_USER、DB_PASSWORD 环境变量"
                );
            }
        } catch (IOException exception) {
            throw new ExceptionInInitializerError("读取数据库配置文件失败：" + exception.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String readSetting(Properties properties, String propertyKey, String environmentKey) {
        String systemValue = System.getProperty(propertyKey);
        if (!isBlank(systemValue)) {
            return systemValue.trim();
        }

        String environmentValue = System.getenv(environmentKey);
        if (!isBlank(environmentValue)) {
            return environmentValue.trim();
        }

        String propertyValue = properties.getProperty(propertyKey);
        return propertyValue == null ? null : propertyValue.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
