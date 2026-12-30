package io.github.higur.helpdesk.config;

import io.github.higur.helpdesk.service.DBService;
import javax.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")
public class DevConfig {
    private final DBService dbService;

    public DevConfig(DBService dbService) {
        this.dbService = dbService;
    }

    @PostConstruct
    public void instanceDB() {
        dbService.dbStart();
    }
}
