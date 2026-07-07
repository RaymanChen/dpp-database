package com.hkex.pts.dpp.database.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DeployModeTest {

    @Test
    void parsesModesCaseInsensitively() {
        assertThat(DeployMode.from("info")).isEqualTo(DeployMode.INFO);
        assertThat(DeployMode.from("VALIDATE")).isEqualTo(DeployMode.VALIDATE);
        assertThat(DeployMode.from("Migrate")).isEqualTo(DeployMode.MIGRATE);
    }

    @Test
    void rejectsUnsupportedMode() {
        assertThatThrownBy(() -> DeployMode.from("repair"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported deploy mode");
    }
}
