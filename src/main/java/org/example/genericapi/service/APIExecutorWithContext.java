package org.example.genericapi.service;

import org.example.genericapi.context.ContextStore;
import org.example.genericapi.enums.Status;
import org.example.genericapi.model.ApiConfig;
import org.example.genericapi.model.TeamConfig;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import static tools.jackson.databind.type.LogicalType.Map;

@Service
public class APIExecutorWithContext {

    private final ContextStore contextStore;
    private final APIExecutor apiExecutor;

    public APIExecutorWithContext(ContextStore contextStore, APIExecutor apiExecutor) {
        this.contextStore = contextStore;
        this.apiExecutor = apiExecutor;
    }

    public void executeWorkFlow(String requestId, String workFlowId, TeamConfig teamConfig, Status status){
        contextStore.createExecution(requestId, workFlowId);
        for (ApiConfig api : teamConfig.getApi()) {
            String stepName = api.getName();
            try {
                contextStore.markStepRunning(requestId, stepName);



                String response = apiExecutor.execute(api, teamConfig.getBaseUrl());

                System.out.println(response);

                // Save response in context
                contextStore.markStepCompleted(requestId, stepName, response);

            } catch (Exception e) {
                contextStore.markStepFailed(requestId, stepName, e.getMessage());
                break; // stop workflow on failure
            }
        }
    }
    public void fetchAllRequest(){
        contextStore.fetchAllRequest();
    }
}
