package com.hkex.pts.dpp.database.flyway;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GaussDBDatabaseTypeTest {

    private final GaussDBDatabaseType databaseType = new GaussDBDatabaseType();

    @Test
    void handlesGaussDbJdbcUrl() {
        assertThat(databaseType.handlesJDBCUrl("jdbc:gaussdb://10.74.151.85:8000/dpp_amo_dev")).isTrue();
        assertThat(databaseType.handlesJDBCUrl("jdbc:postgresql://localhost:5432/test")).isFalse();
    }

    @Test
    void handlesGaussDbAndOpenGaussProductNames() {
        assertThat(databaseType.handlesDatabaseProductNameAndVersion("GaussDB", "Kernel 506.0.0", null)).isTrue();
        assertThat(databaseType.handlesDatabaseProductNameAndVersion("openGauss", "5.0.0", null)).isTrue();
        assertThat(databaseType.handlesDatabaseProductNameAndVersion("PostgreSQL", "16", null)).isFalse();
    }

    @Test
    void providesGaussDbDriverWithOpenGaussBackup() {
        assertThat(databaseType.getDriverClass("jdbc:gaussdb://localhost:8000/db", getClass().getClassLoader()))
                .isEqualTo("com.huawei.gaussdb.jdbc.Driver");
        assertThat(databaseType.getBackupDriverClass("jdbc:gaussdb://localhost:8000/db", getClass().getClassLoader()))
                .isEqualTo("org.opengauss.Driver");
    }
}
