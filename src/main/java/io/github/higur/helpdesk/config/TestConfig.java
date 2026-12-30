package io.github.higur.helpdesk.config;

import io.github.higur.helpdesk.service.DBService;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.annotation.PostConstruct;
@Configuration
@Profile("test")
public class TestConfig {
    private final DBService dbService;

    public TestConfig(DBService dbService) {
        this.dbService = dbService;
    }

    @PostConstruct
    public void dbInstance() {
        this.dbService.dbStart();
    }
}
