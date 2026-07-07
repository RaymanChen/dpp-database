package com.hkex.pts.dpp.database.migration;

import com.hkex.pts.dpp.database.config.DppDatabaseProperties;
import com.hkex.pts.dpp.database.config.DppDatabaseProperties.Database;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationVersion;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.flywaydb.core.api.output.MigrateResult;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Log4j2
@Component
@RequiredArgsConstructor
public class DatabaseMigrationRunner {

    private final DppDatabaseProperties properties;
    private final DeployScopeResolver deployScopeResolver;

    public void run() {
        DeployMode mode = DeployMode.from(properties.getDeploy().getMode());
        List<DatabaseService> services = deployScopeResolver.resolve(properties);

        log.info("Starting dpp-database with mode={} services={}", mode, services);
        for (DatabaseService service : services) {
            runForService(mode, service);
        }
    }

    private void runForService(DeployMode mode, DatabaseService service) {
        Database database = properties.getDatabases().get(service.configKey());
        validateDatabaseConfig(service, database);

        Flyway flyway = buildFlyway(service, database);
        log.info("Running {} for service={} schema={} table={} target={}",
                mode, service.configKey(), database.getSchema(), database.getTable(), displayTarget(database));

        switch (mode) {
            case INFO -> logInfo(service, flyway);
            case VALIDATE -> flyway.validate();
            case MIGRATE -> {
                flyway.validate();
                MigrateResult result = flyway.migrate();
                log.info("Migration finished for service={} migrationsExecuted={} targetSchemaVersion={}",
                        service.configKey(), result.migrationsExecuted, result.targetSchemaVersion);
                logInfo(service, flyway);
            }
        }
    }

    private Flyway buildFlyway(DatabaseService service, Database database) {
        FluentConfiguration configuration = Flyway.configure()
                .dataSource(database.getUrl(), database.getUser(), database.getPassword())
                .schemas(database.getSchema())
                .defaultSchema(database.getSchema())
                .locations(database.getLocations().toArray(String[]::new))
                .table(database.getTable())
                .cleanDisabled(true)
                .baselineOnMigrate(false)
                .outOfOrder(false)
                .validateOnMigrate(true)
                .mixed(false)
                .failOnMissingLocations(true);

        if (StringUtils.hasText(database.getTarget())) {
            configuration.target(MigrationVersion.fromVersion(database.getTarget()));
        }

        log.debug("Built Flyway configuration for service={} location={}", service.configKey(), database.getLocations());
        return configuration.load();
    }

    private void validateDatabaseConfig(DatabaseService service, Database database) {
        if (database == null) {
            throw new IllegalArgumentException("Missing database configuration for selected service: " + service.configKey());
        }

        if (database.getLocations() == null || database.getLocations().isEmpty()) {
            throw new IllegalArgumentException("Missing migration locations for selected service: " + service.configKey());
        }

        if (properties.getDeploy().isRequireTarget() && !StringUtils.hasText(database.getTarget())) {
            throw new IllegalArgumentException(
                    "Missing target version for selected service: " + service.configKey()
                            + ". Set DPP_DEPLOY_" + service.name() + "_TARGET.");
        }
    }

    private void logInfo(DatabaseService service, Flyway flyway) {
        MigrationInfo current = flyway.info().current();
        String currentVersion = current == null ? "<empty>" : current.getVersion().getVersion();
        log.info("Flyway current version for service={} is {}", service.configKey(), currentVersion);

        for (MigrationInfo pending : flyway.info().pending()) {
            log.info("Pending migration for service={} version={} description={}",
                    service.configKey(), pending.getVersion(), pending.getDescription());
        }
    }

    private String displayTarget(Database database) {
        return StringUtils.hasText(database.getTarget()) ? database.getTarget() : "<latest>";
    }
}
