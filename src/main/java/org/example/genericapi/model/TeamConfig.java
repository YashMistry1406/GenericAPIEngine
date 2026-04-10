package org.example.genericapi.model;

import java.util.List;
import java.util.Map;

public class TeamConfig {
    private String id;
    private List<ServiceConfig> services;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<ServiceConfig> getServices() {
        return services;
    }

    public void setServices(List<ServiceConfig> services) {
        this.services= services;
    }
}
