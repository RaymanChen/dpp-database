package com.hkex.pts.dpp.database.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hkex.pts.dpp.database.config.DppDatabaseProperties;
import org.junit.jupiter.api.Test;

class DeployScopeResolverTest {

    private final DeployScopeResolver resolver = new DeployScopeResolver();

    @Test
    void resolvesAmoAndGatewayInDeterministicOrder() {
        DppDatabaseProperties properties = new DppDatabaseProperties();
        properties.getDeploy().setServices("gateway, amo, amo");

        assertThat(resolver.resolve(properties)).containsExactly(DatabaseService.AMO, DatabaseService.GATEWAY);
    }

    @Test
    void rejectsEmptyScope() {
        DppDatabaseProperties properties = new DppDatabaseProperties();

        assertThatThrownBy(() -> resolver.resolve(properties))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No database service selected");
    }

    @Test
    void rejectsUnknownService() {
        DppDatabaseProperties properties = new DppDatabaseProperties();
        properties.getDeploy().setServices("amo,billing");

        assertThatThrownBy(() -> resolver.resolve(properties))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported database service");
    }
}
