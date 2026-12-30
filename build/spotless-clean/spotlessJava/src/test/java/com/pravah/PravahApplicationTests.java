package com.pravah;

import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@SpringBootTest
class PravahApplicationTests {

  @TestConfiguration
  static class DatabaseTestConfiguration {
    @Bean
    @Primary
    DataSource testDataSource() {
      return new DriverManagerDataSource(
          "jdbc:h2:mem:pravah-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
    }
  }

  @Test
  void contextLoads() {}
}
