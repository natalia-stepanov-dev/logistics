package io.github.natalia_stepanov_dev.logistics.planner;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mssqlserver.MSSQLServerContainer;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    MSSQLServerContainer mssql() {
        return new MSSQLServerContainer("mcr.microsoft.com/mssql/server:2022-CU28-GDR1-ubuntu-22.04")
                .acceptLicense();
    }

}
