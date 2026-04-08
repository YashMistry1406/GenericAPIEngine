package org.example.genericapi.config;

import org.example.genericapi.context.ContextStore;
import org.example.genericapi.service.InMemoryContext;
import org.springframework.context.annotation.*;

@Configuration
public class ContextConfig {

    @Bean
    public ContextStore contextStore(){
        return new InMemoryContext();
    }
}