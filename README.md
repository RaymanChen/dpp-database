# dpp-database

`dpp-database` is the DB migration release tool for the Digital Payment Platform.
It runs as a Spring Boot non-web CLI application and is intended to be packaged
as a Kubernetes/CCE Job.

## Coordinates

- Group: `com.hkex.pts.public`
- Artifact: `dpp-database`
- Version: `0.0.1-SNAPSHOT`
- Java: `21`

## Runtime Scope

Select the database deployment scope with environment variables:

```bash
DPP_DEPLOY_SERVICES=amo,gateway
DPP_DEPLOY_AMO_TARGET=2026.07.07.001
DPP_DEPLOY_GATEWAY_TARGET=2026.07.07.001
DPP_AMO_DB_PASSWORD=...
DPP_GATEWAY_DB_PASSWORD=...
```

The same scope can be expressed as native YAML:

```yaml
dpp:
  deploy:
    services:
      - amo
      - gateway
```

Supported modes:

```bash
DPP_DEPLOY_MODE=info
DPP_DEPLOY_MODE=validate
DPP_DEPLOY_MODE=migrate
```

Production deployments should always set a target for every selected service.

## Build

The GaussDB JDBC driver is a runtime dependency. If it is hosted in an internal
Maven repository, configure Gradle with:

```bash
export DPP_MAVEN_REPOSITORY_URL=https://your-company-maven/repository/maven-public
export DPP_MAVEN_USERNAME=...
export DPP_MAVEN_PASSWORD=...
```

Local tests do not require a live GaussDB connection:

```bash
./gradlew test
```

Build the deployable jar after the internal repository can resolve the GaussDB
driver:

```bash
./gradlew bootJar
```

## Script Layout

```text
src/main/resources/db/migration/amo/V2026.07.07.001__change_name.sql
src/main/resources/db/migration/gateway/V2026.07.07.001__change_name.sql
```

The tool keeps amo and gateway isolated with different JDBC connections,
schemas, locations, and Flyway history tables.
