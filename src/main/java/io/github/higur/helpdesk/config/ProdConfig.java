package io.github.higur.helpdesk.config;

import io.github.higur.helpdesk.service.DBService;
import javax.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("prod")
public class ProdConfig {
    private final DBService dbService;

    public ProdConfig(DBService dbService) {
        this.dbService = dbService;
    }

    @PostConstruct
    public void instanceDB() {
        dbService.dbStart();
    }
}
