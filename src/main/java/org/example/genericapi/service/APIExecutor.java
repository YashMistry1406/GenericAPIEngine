package org.example.genericapi.service;

import org.example.genericapi.model.ApiConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class APIExecutor {

    private final RestClient restClient;

    public APIExecutor(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public String execute(ApiConfig apiConfig, String baseURL) {
        var request = restClient.method(HttpMethod.valueOf(apiConfig.getMethod()))
                .uri(baseURL + apiConfig.getUrl())
                .headers(h -> {
                    if (apiConfig.getHeaders() != null) {
                        apiConfig.getHeaders().forEach(h::add);
                    }
                });

        // ONLY add the body if it actually exists in your JSON config
        if (apiConfig.getBodyTemplate() != null) {
            request.body(apiConfig.getBodyTemplate());
        }



        return request.retrieve()
                .body(String.class);
    }
}
