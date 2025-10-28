package com.example.dsms.config;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Configuration Flyway pour gérer les migrations sur les trois bases de données régionales.
 * Chaque base de données a son propre répertoire de migration.
 */
@Configuration
public class FlywayConfig {


    @Bean(initMethod = "migrate")
    public Flyway flywayDakar(@Qualifier("dakarDataSource") DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/dakar")
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .table("flyway_schema_history_dakar")
                .load();
    }


    @Bean(initMethod = "migrate")
    public Flyway flywayThies(@Qualifier("thiesDataSource") DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/thies")
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .table("flyway_schema_history_thies")
                .load();
    }


    @Bean(initMethod = "migrate")
    public Flyway flywayStl(@Qualifier("stlDataSource") DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration/stlouis")
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .table("flyway_schema_history_stl")
                .load();
    }


    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            // Ne rien faire - les migrations sont gérées par les beans Flyway individuels
        };
    }
}
