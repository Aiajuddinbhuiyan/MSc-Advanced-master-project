package com.boostphysioclinic.infrastructure.audit;

import com.boostphysioclinic.application.audit.AuditEvent;
import com.boostphysioclinic.application.audit.AuditLogger;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;

public final class FileAuditLogger implements AuditLogger, AutoCloseable {

    private static final String GENESIS =
            "0000000000000000000000000000000000000000000000000000000000000000";

    private final Path logFile;
    private final BufferedWriter writer;

    private long sequence;
    private String lastHash;
    private final boolean flushEachEvent;

    public FileAuditLogger(Path logFile) {
        this(logFile, false); // default = buffered
    }

    public FileAuditLogger(Path logFile, boolean flushEachEvent) {
        try {
            this.flushEachEvent = flushEachEvent;
            this.logFile = logFile;

            Path parent = logFile.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);

            this.writer = Files.newBufferedWriter(
                    logFile,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

            AuditLogVerifier.ChainState state = AuditLogVerifier.readLastState(logFile);
            this.sequence = state.sequence();
            this.lastHash = state.lastHash();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot open audit log file: " + logFile, e);
        }
    }

    @Override
    public synchronized void record(AuditEvent event) {
        try {
            long nextSeq = ++sequence;
            String ts = DateTimeFormatter.ISO_INSTANT.format(event.timestamp());

            Map<String, String> sorted = new TreeMap<>(event.fields());
            String data = encodeFields(sorted);

            String prev = (lastHash == null) ? GENESIS : lastHash;

            String payload = nextSeq + "|" + ts + "|" + event.type() + "|" + data + "|" + prev;
            String hash = Hashing.sha256Hex(payload);

            writer.write(payload + "|" + hash);
            writer.newLine();
            if (flushEachEvent) {
                writer.flush();
            }

            lastHash = hash;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write audit event", e);
        }
    }

    private String encodeFields(Map<String, String> fields) {
        StringBuilder sb = new StringBuilder();
        for (var entry : fields.entrySet()) {
            if (!sb.isEmpty()) sb.append(';');
            sb.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return sb.toString();
    }

    @Override
    public void close() throws IOException {
        writer.flush();
        writer.close();
    }
}