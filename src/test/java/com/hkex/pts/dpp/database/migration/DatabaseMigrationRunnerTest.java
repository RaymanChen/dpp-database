package com.hkex.pts.dpp.database.migration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hkex.pts.dpp.database.config.DppDatabaseProperties;
import com.hkex.pts.dpp.database.config.DppDatabaseProperties.Database;
import java.util.List;
import org.junit.jupiter.api.Test;

class DatabaseMigrationRunnerTest {

    @Test
    void failsWhenSelectedServiceHasNoTargetAndTargetIsRequired() {
        DppDatabaseProperties properties = new DppDatabaseProperties();
        properties.getDeploy().setServices(List.of("amo"));
        properties.getDeploy().setMode("info");
        properties.getDeploy().setRequireTarget(true);
        properties.getDatabases().put("amo", databaseWithoutTarget());

        DatabaseMigrationRunner runner = new DatabaseMigrationRunner(properties, new DeployScopeResolver());

        assertThatThrownBy(runner::run)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing target version");
    }

    @Test
    void failsWhenSelectedServiceHasNoMigrationLocations() {
        DppDatabaseProperties properties = new DppDatabaseProperties();
        properties.getDeploy().setServices(List.of("amo"));
        properties.getDeploy().setMode("info");
        properties.getDeploy().setRequireTarget(false);
        Database database = databaseWithoutTarget();
        database.setLocations(List.of());
        properties.getDatabases().put("amo", database);

        DatabaseMigrationRunner runner = new DatabaseMigrationRunner(properties, new DeployScopeResolver());

        assertThatThrownBy(runner::run)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing migration locations");
    }

    private Database databaseWithoutTarget() {
        Database database = new Database();
        database.setUrl("jdbc:gaussdb://localhost:8000/dpp_amo_dev");
        database.setUser("flyway_amo_user");
        database.setSchema("amo");
        database.setLocations(List.of("classpath:db/migration/amo"));
        database.setTable("flyway_schema_history_amo");
        return database;
    }
}
