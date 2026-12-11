
package com.dns;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DNSLogger {

    private static final Path LOG_FILE =
            Path.of("logs", "dns-queries.log");

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void logQuery(
            String domain,
            String resolvedIp,
            String cacheStatus,
            String status) {

        String timestamp =
                LocalDateTime.now().format(FORMATTER);

        String logMessage =
                timestamp
                + " | Domain: " + domain
                + " | IP: " + resolvedIp
                + " | Cache: " + cacheStatus
                + " | Status: " + status
                + System.lineSeparator();

        try {
            Files.createDirectories(LOG_FILE.getParent());

            Files.writeString(
                    LOG_FILE,
                    logMessage,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

            System.out.println("DNS query logged successfully.");

        } catch (IOException e) {
            System.out.println("Error writing DNS log: "
                    + e.getMessage());
        }
    }
}
