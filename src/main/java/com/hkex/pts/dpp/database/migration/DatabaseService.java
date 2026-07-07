package com.hkex.pts.dpp.database.migration;

import java.util.Arrays;

public enum DatabaseService {
    AMO("amo"),
    GATEWAY("gateway");

    private final String configKey;

    DatabaseService(String configKey) {
        this.configKey = configKey;
    }

    public String configKey() {
        return configKey;
    }

    public static DatabaseService fromConfigKey(String value) {
        return Arrays.stream(values())
                .filter(service -> service.configKey.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported database service: " + value));
    }
}
