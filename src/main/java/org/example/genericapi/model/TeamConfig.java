package org.example.genericapi.model;

import java.util.List;
import java.util.Map;

public class TeamConfig {
    private String id;
    private String baseUrl;
    private List<ApiConfig> api;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public List<ApiConfig> getApi() {
        return api;
    }

    public void setApi(List<ApiConfig> api) {
        this.api = api;
    }
}
