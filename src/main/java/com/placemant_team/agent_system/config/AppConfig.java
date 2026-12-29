package com.placemant_team.agent_system.config;

import com.placemant_team.agent_system.tool.MissingEmailTool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.nio.file.Path;

@Configuration
public class AppConfig {


    @Bean
    public MissingEmailTool missingEmailTool(
            @Value("${app.missing-email-file:missing-emails.txt}") String filePath) {
        return new MissingEmailTool(Path.of(filePath));
    }

}