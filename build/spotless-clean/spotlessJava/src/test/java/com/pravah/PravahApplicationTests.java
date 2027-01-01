package com.pravah;

import static org.assertj.core.api.Assertions.assertThat;

import com.pravah.Connections.Postgres.PostgresConnectionController;
import com.pravah.NodeExecutors.ExecutorRouter;
import com.pravah.NodeExecutors.NodeExecutor;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    properties = {
      "pravah.security.encryption-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
      "spring.datasource.url=jdbc:h2:mem:pravah-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.jpa.hibernate.ddl-auto=create-drop",
      "spring.flyway.enabled=false"
    })
@AutoConfigureMockMvc
class PravahApplicationTests {
  @Autowired ExecutorRouter router;
  @Autowired List<NodeExecutor> executors;
  @Autowired PostgresConnectionController controller;

  @Test
  void contextLoadsAndRegisteredComponentsAreInjectable() {
    assertThat(router).isNotNull();
    assertThat(executors).isNotEmpty();
    assertThat(controller).isNotNull();
  }
}
