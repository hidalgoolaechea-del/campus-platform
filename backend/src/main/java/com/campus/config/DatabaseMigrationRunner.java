package com.campus.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseMigrationRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseMigrationRunner.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        migrateCampusActivityColumns();
    }

    private void migrateCampusActivityColumns() {
        String[] statements = {
                "ALTER TABLE activity_signup ADD COLUMN IF NOT EXISTS real_name VARCHAR(50)",
                "ALTER TABLE activity_signup ADD COLUMN IF NOT EXISTS class_name VARCHAR(50)",
                "ALTER TABLE activity_signup ADD COLUMN IF NOT EXISTS student_id VARCHAR(30)"
        };
        for (String sql : statements) {
            try {
                jdbcTemplate.execute(sql);
            } catch (Exception e) {
                log.warn("Database migration skipped: {} ({})", sql, e.getMessage());
            }
        }
    }
}
