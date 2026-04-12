package com.boostphysioclinic.infrastructure.audit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class AuditLogVerifier {

    private static final String GENESIS =
            "0000000000000000000000000000000000000000000000000000000000000000";

    private AuditLogVerifier() {}

    public static boolean verify(Path logFile) {
        try {
            if (!Files.exists(logFile)) return true;

            List<String> lines = Files.readAllLines(logFile);
            String prevHash = GENESIS;

            for (String line : lines) {
                String[] parts = line.split("\\|");
                if (parts.length < 6) return false;

                String seq = parts[0];
                String ts = parts[1];
                String type = parts[2];
                String data = parts[3];
                String prev = parts[4];
                String hash = parts[5];

                String payload = seq + "|" + ts + "|" + type + "|" + data + "|" + prev;

                if (!prev.equals(prevHash)) return false;
                if (!Hashing.sha256Hex(payload).equals(hash)) return false;

                prevHash = hash;
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    static ChainState readLastState(Path logFile) throws IOException {
        if (!Files.exists(logFile)) return new ChainState(0, null);

        List<String> lines = Files.readAllLines(logFile);
        if (lines.isEmpty()) return new ChainState(0, null);

        String last = lines.get(lines.size() - 1);
        String[] parts = last.split("\\|");
        if (parts.length < 6) return new ChainState(0, null);

        long seq = Long.parseLong(parts[0]);
        String hash = parts[5];
        return new ChainState(seq, hash);
    }

    record ChainState(long sequence, String lastHash) { }
}