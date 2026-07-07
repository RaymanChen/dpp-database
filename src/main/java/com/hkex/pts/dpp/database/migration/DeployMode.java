package com.hkex.pts.dpp.database.migration;

import java.util.Arrays;

public enum DeployMode {
    INFO,
    VALIDATE,
    MIGRATE;

    public static DeployMode from(String value) {
        return Arrays.stream(values())
                .filter(mode -> mode.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported deploy mode: " + value));
    }
}
