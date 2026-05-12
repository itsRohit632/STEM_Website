package com.projectmanagement.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties loaded from environment variables
 */
@Slf4j
@Component
@ConfigurationProperties(prefix = "spring.datasource")
public class DataSourceProperties {

    public void afterPropertiesSet() {
        log.info("DataSource configuration loaded");
        log.info("Database URL configured: {}", System.getenv("DB_URL") != null);
    }
}
