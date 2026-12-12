# logistics

![CI](https://github.com/natalia-stepanov-dev/logistics/actions/workflows/ci.yml/badge.svg)

Demo project: delivery planning for groupage freight.
Java 21, Spring Boot 4.1, Maven, SQL Server 2022, Flyway, Testcontainers.

## Build and test

Needs JDK 21 and Docker.

```bash
./mvnw verify
```

The tests start SQL Server in Docker and check that the service starts, the Flyway migrations run and `/v3/api-docs` answers.
Without Docker the tests fail.

## Local database

```bash
echo "MSSQL_SA_PASSWORD=$(openssl rand -base64 24)" > .env
docker compose up -d
```

SQL Server runs on `localhost:1433` with the database `logistics`.
`.env` keeps your password out of Git.

## Structure

| Path | Content |
|---|---|
| `planner/` | Spring Boot service |
| `planner/src/main/resources/db/migration/` | Flyway migrations. V1 creates the schemas shipment, appointment, tracking and integration |
| `compose.yaml`, `db/init.sql` | Local SQL Server and the `logistics` database |
| `.github/workflows/ci.yml` | `./mvnw verify` on every push to `main` |
