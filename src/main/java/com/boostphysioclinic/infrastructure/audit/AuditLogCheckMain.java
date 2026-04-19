package com.boostphysioclinic.infrastructure.audit;

import java.nio.file.Path;
import java.nio.file.Paths;

public class AuditLogCheckMain {
    public static void main(String[] args) {
        Path log = (args.length > 0) ? Paths.get(args[0]) : Paths.get("audit.log");

        System.out.println("Checking: " + log.toAbsolutePath());
        System.out.println("Audit log valid: " + AuditLogVerifier.verify(log));
    }
}