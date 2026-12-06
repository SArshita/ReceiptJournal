package in.receiptjournal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class DatabaseMigrationIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("receipt_journal").withUsername("receipt").withPassword("receipt");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("app.demo.enabled", () -> false);
    }

    @Autowired JdbcTemplate jdbc;

    @Test
    void flywayBuildsThePrivateFinanceSchema() {
        assertThat(jdbc.queryForObject("SELECT to_regclass('transactions')::text", String.class)).isEqualTo("transactions");
        assertThat(jdbc.queryForObject("SELECT to_regclass('receipts')::text", String.class)).isEqualTo("receipts");
        assertThat(jdbc.queryForObject("SELECT to_regclass('savings_goals')::text", String.class)).isEqualTo("savings_goals");
        assertThat(jdbc.queryForObject("SELECT data_type FROM information_schema.columns WHERE table_name = 'accounts' AND column_name = 'currency'", String.class))
                .isEqualTo("character varying");
        assertThat(jdbc.queryForObject("SELECT data_type FROM information_schema.columns WHERE table_name = 'transactions' AND column_name = 'currency'", String.class))
                .isEqualTo("character varying");
    }
}
