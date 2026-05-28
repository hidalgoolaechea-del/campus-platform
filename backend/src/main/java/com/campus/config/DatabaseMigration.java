package com.campus.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseMigration {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @EventListener(ApplicationReadyEvent.class)
    public void migrate() {
        try {
            jdbcTemplate.execute("ALTER TABLE schedule_course ADD COLUMN IF NOT EXISTS week_pattern VARCHAR(10) DEFAULT 'all'");
        } catch (Exception e) {
            // column already exists or table not yet created — safe to ignore
        }
    }
}
