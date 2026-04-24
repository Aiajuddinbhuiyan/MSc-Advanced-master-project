package com.boostphysioclinic.infrastructure.persistence;

import org.flywaydb.core.Flyway;

public final class FlywayMigrations {
    private FlywayMigrations() {}

    public static void migrate(String url, String user, String pass) {
        Flyway.configure()
                .dataSource(url, user, pass)
                .locations("classpath:db/migration")
                .load()
                .migrate();
    }
}