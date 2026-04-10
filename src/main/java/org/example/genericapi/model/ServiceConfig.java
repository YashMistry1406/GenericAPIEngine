package org.example.genericapi.model;

import java.util.List;

public class ServiceConfig {
    private String name;
    private String baseUrl;
    private List<ApiConfig> api;

    public ServiceConfig(String name, String baseUrl, List<ApiConfig> api) {
        this.name = name;
        this.baseUrl = baseUrl;
        this.api = api;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public void setApi(List<ApiConfig> apiConfigs) {
        this.api = apiConfigs;
    }

}
