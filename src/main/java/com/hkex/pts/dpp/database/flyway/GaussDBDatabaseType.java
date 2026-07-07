package com.hkex.pts.dpp.database.flyway;

import java.sql.Connection;
import java.util.Locale;
import org.flywaydb.database.postgresql.PostgreSQLDatabaseType;

public class GaussDBDatabaseType extends PostgreSQLDatabaseType {

    @Override
    public String getName() {
        return "GaussDB";
    }

    @Override
    public int getPriority() {
        return super.getPriority() + 100;
    }

    @Override
    public boolean handlesJDBCUrl(String url) {
        return url != null && url.startsWith("jdbc:gaussdb:");
    }

    @Override
    public String getDriverClass(String url, ClassLoader classLoader) {
        return "com.huawei.gaussdb.jdbc.Driver";
    }

    @Override
    public String getBackupDriverClass(String url, ClassLoader classLoader) {
        return "org.opengauss.Driver";
    }

    @Override
    public boolean handlesDatabaseProductNameAndVersion(
            String databaseProductName,
            String databaseProductVersion,
            Connection connection) {

        if (databaseProductName == null) {
            return false;
        }

        String normalizedProductName = databaseProductName.toLowerCase(Locale.ROOT);
        String normalizedProductVersion = databaseProductVersion == null
                ? ""
                : databaseProductVersion.toLowerCase(Locale.ROOT);

        return normalizedProductName.contains("gauss")
                || normalizedProductName.contains("opengauss")
                || normalizedProductVersion.contains("gauss")
                || normalizedProductVersion.contains("opengauss");
    }
}
