package com.hkex.pts.dpp.database.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@ConfigurationProperties(prefix = "dpp")
public class DppDatabaseProperties {

    @Valid
    private Deploy deploy = new Deploy();

    @Valid
    private Map<String, Database> databases = new LinkedHashMap<>();

    @Data
    public static class Deploy {
        private String mode = "migrate";
        private String services = "";
        private boolean requireTarget = true;
    }

    @Data
    public static class Database {
        @NotBlank
        private String url;

        @NotBlank
        private String user;

        private String password = "";

        @NotBlank
        private String schema;

        @NotBlank
        private String locations;

        @NotBlank
        private String table;

        private String target;
    }
}
