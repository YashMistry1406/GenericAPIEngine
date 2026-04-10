package org.example.genericapi.service;

import org.example.genericapi.context.ContextStore;
import org.example.genericapi.enums.Status;
import org.example.genericapi.model.ApiConfig;
import org.example.genericapi.model.ServiceConfig;
import org.example.genericapi.model.TeamConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

import static tools.jackson.databind.type.LogicalType.Map;

@Service
public class APIExecutorWithContext {

    private UrlResolver urlResolver; // Clean injection
    private final ContextStore contextStore;
    private final APIExecutor apiExecutor;

    public APIExecutorWithContext(ContextStore contextStore, APIExecutor apiExecutor,UrlResolver urlResolver) {
        this.contextStore = contextStore;
        this.apiExecutor = apiExecutor;
        this.urlResolver = urlResolver;
    }

    /**
     * makes the call to APIExecutor to do the final request with all the details
     */
    public void executeWorkFlow(String requestId, String workFlowId, TeamConfig teamConfig, Status status){
        contextStore.createExecution(requestId, workFlowId);
        for (ServiceConfig serivce: teamConfig.getServices()) {
            for (ApiConfig api : serivce.getApi()) {
                String stepName = api.getName();
                try {
                    contextStore.markStepRunning(requestId, stepName);
                    String resolvedURL = urlResolver.resolve(api.getUrl(), requestId);
                    String response = apiExecutor.execute(api, serivce.getBaseUrl(),resolvedURL);
                    System.out.println(response);
                    // Save response in context
                    contextStore.markStepCompleted(requestId, stepName, response);
                } catch (Exception e) {
                    contextStore.markStepFailed(requestId, stepName, e.getMessage());
                    break; // stop workflow on failure
                }
            }
        }
    }
    public void fetchAllRequest(){
        contextStore.fetchAllRequest();
    }
}
