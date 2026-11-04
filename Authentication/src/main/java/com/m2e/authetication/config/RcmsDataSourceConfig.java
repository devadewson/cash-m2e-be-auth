package com.m2e.authetication.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Primary;

@Configuration
public class RcmsDataSourceConfig {

    @Primary
    @Bean(name = "primaryDataSourceProperties")
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties primaryDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "dataSource")
    @ConfigurationProperties("spring.datasource.hikari")
    public DataSource primaryDataSource(@Qualifier("primaryDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "rcmsDataSourceProperties")
    @ConfigurationProperties("rcms.datasource")
    public DataSourceProperties rcmsDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean(name = "rcmsDataSource")
    public DataSource rcmsDataSource(@Qualifier("rcmsDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "rcmsJdbcTemplate")
    public JdbcTemplate rcmsJdbcTemplate(@Qualifier("rcmsDataSource") DataSource rcmsDataSource) {
        return new JdbcTemplate(rcmsDataSource);
    }
}
