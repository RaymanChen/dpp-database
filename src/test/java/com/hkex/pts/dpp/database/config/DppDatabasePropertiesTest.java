package com.hkex.pts.dpp.database.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.OriginTrackedMapPropertySource;
import org.springframework.core.env.StandardEnvironment;

class DppDatabasePropertiesTest {

    @Test
    void bindsCommaSeparatedServicesToList() {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new OriginTrackedMapPropertySource("test", java.util.Map.of(
                "dpp.deploy.services", "amo,gateway"
        )));

        DppDatabaseProperties properties = Binder.get(environment)
                .bind("dpp", Bindable.of(DppDatabaseProperties.class))
                .orElseThrow(() -> new IllegalStateException("dpp properties were not bound"));

        assertThat(properties.getDeploy().getServices()).containsExactly("amo", "gateway");
    }
}
