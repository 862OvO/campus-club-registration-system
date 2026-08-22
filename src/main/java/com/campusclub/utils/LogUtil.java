package com.campusclub.utils;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogUtil {
    private static final Path LOG_DIR = Path.of("logs");
    private static final Path LOG_FILE = LOG_DIR.resolve("error.log");
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LogUtil() {
    }

    public static void log(Exception exception) {
        try {
            Files.createDirectories(LOG_DIR);
        } catch (IOException directoryException) {
            System.err.println("无法创建日志目录：" + directoryException.getMessage());
            return;
        }

        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(
                LOG_FILE,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        ))) {
            writer.println("========== " + LocalDateTime.now().format(FORMATTER) + " ==========");
            exception.printStackTrace(writer);
            writer.println();
        } catch (IOException e) {
            System.err.println("无法写入错误日志：" + e.getMessage());
        }
    }
}
