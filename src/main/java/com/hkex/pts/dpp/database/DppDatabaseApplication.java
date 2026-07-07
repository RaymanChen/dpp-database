package com.hkex.pts.dpp.database;

import com.hkex.pts.dpp.database.config.DppDatabaseProperties;
import com.hkex.pts.dpp.database.migration.DatabaseMigrationRunner;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@Log4j2
@RequiredArgsConstructor
@SpringBootApplication
@EnableConfigurationProperties(DppDatabaseProperties.class)
public class DppDatabaseApplication implements ApplicationRunner {

    private final DatabaseMigrationRunner databaseMigrationRunner;

    public static void main(String[] args) {
        SpringApplication.run(DppDatabaseApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) {
        databaseMigrationRunner.run();
        log.info("dpp-database execution completed");
    }
}
