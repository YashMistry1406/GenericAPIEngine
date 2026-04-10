package org.example.genericapi.model;

import java.util.List;
import java.util.Map;

public class ApiConfig{

    private String name;
    private String method;
    private String url;
    private List<String> dependsOn;
    private Map<String, String> headers;
    private Map<String, Object> bodyTemplate;
    private Map<String , String> extract;

    public Map<String, String> getExtract() {
        return extract;
    }

    public void setExtract(Map<String, String> extract) {
        this.extract = extract;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public Map<String, String> getHeaders() { return headers; }
    public void setHeaders(Map<String, String> headers) { this.headers = headers; }

    public Map<String, Object> getBodyTemplate() { return bodyTemplate; }
    public void setBodyTemplate(Map<String, Object> bodyTemplate) { this.bodyTemplate = bodyTemplate; }

    public List<String> getDependsOn() {
        return dependsOn;
    }

    public void setDependsOn(List<String> dependsOn) {
        this.dependsOn = dependsOn;
    }

}
