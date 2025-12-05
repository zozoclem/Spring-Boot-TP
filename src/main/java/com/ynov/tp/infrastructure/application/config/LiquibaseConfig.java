package com.ynov.tp.infrastructure.application.config;

import liquibase.integration.spring.SpringLiquibase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class LiquibaseConfig {

    @Bean
    public SpringLiquibase liquibase(DataSource dataSource) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);

        // Chemin vers ton changelog
        liquibase.setChangeLog("classpath:db/changelog/db.changelog-master.yaml");

        // Optionnel pour voir que ça tourne
        liquibase.setShouldRun(true);

        System.out.println(">>> LiquibaseConfig: SpringLiquibase bean initialisé <<<");

        return liquibase;
    }
}
