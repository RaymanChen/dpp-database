package com.hkex.pts.dpp.database.migration;

import com.hkex.pts.dpp.database.config.DppDatabaseProperties;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class DeployScopeResolver {

    public List<DatabaseService> resolve(DppDatabaseProperties properties) {
        String services = properties.getDeploy().getServices();
        if (!StringUtils.hasText(services)) {
            throw new IllegalArgumentException("No database service selected. Set DPP_DEPLOY_SERVICES to amo, gateway, or amo,gateway.");
        }

        return Arrays.stream(services.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(DatabaseService::fromConfigKey)
                .distinct()
                .sorted()
                .toList();
    }
}
