package com.recvue.portal.config;

import jakarta.annotation.PostConstruct;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfiguration {

  @Autowired private DataSource dataSource;

  @PostConstruct
  public void migrate() {
    Flyway.configure().baselineOnMigrate(true).dataSource(dataSource).load().migrate();
  }
}
