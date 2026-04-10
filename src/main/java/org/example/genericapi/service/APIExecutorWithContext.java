package org.example.genericapi.service;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import org.example.genericapi.context.ContextStore;
import org.example.genericapi.enums.Status;
import org.example.genericapi.model.ApiConfig;
import org.example.genericapi.model.ServiceConfig;
import org.example.genericapi.model.StepResult;
import org.example.genericapi.model.TeamConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static tools.jackson.databind.type.LogicalType.Map;

@Service
public class APIExecutorWithContext {

    private UrlResolver urlResolver; // Clean injection
    private final ContextStore contextStore;
    private final APIExecutor apiExecutor;

    public APIExecutorWithContext(ContextStore contextStore, APIExecutor apiExecutor, UrlResolver urlResolver) {
        this.contextStore = contextStore;
        this.apiExecutor = apiExecutor;
        this.urlResolver = urlResolver;
    }

    /**
     * makes the call to APIExecutor to do the final request with all the details
     */

    public void executeWorkFlow(String requestId, String workFlowId, TeamConfig teamConfig, Status status) {
        contextStore.createExecution(requestId, workFlowId);

        for (ServiceConfig service : teamConfig.getServices()) {
            for (ApiConfig api : service.getApi()) {
                String stepName = api.getName();
                List<String> dependsOn = api.getDependsOn();

                try {
                    if (!areDependenciesMet(requestId, api.getDependsOn())) {
                        throw new IllegalStateException(
                                "Dependencies not met for step: " + stepName + " dependsOn: " + api.getDependsOn()
                        );
                    }

                    contextStore.markStepRunning(requestId, stepName);

                    // 1. UrlResolver reads FROM services map → resolves {getID.id} in URL
                    String resolvedURL = urlResolver.resolve(api.getUrl(), requestId);

                    // 2. Execute the API call
                    String response = apiExecutor.execute(api, service.getBaseUrl(), resolvedURL);
                    System.out.println(resolvedURL);
                    contextStore.markStepCompleted(requestId, stepName, response);

                    // 3. processExtractions writes TO services map → stores values for next steps
                    if (api.getExtract() != null) {
                        processExtractions(requestId, stepName, response, api.getExtract());
                    }

                } catch (Exception e) {
                    contextStore.markStepFailed(requestId, stepName, e.getMessage());
                    return;
                }
            }
        }
        contextStore.markExecutionCompleted(requestId);
    }

    private void processExtractions(String requestId, String stepName,
                                    String response, Map<String, String> extractMap) {
        DocumentContext jsonContext = JsonPath.parse(response);

        Map<String, Object> extracted = new HashMap<>();
        for (Map.Entry<String, String> entry : extractMap.entrySet()) {
            String alias = entry.getKey();
            String jsonPath = entry.getValue();
            Object value = jsonContext.read(jsonPath);
            extracted.put(alias, value);
        }

        contextStore.storeServiceExtraction(requestId, stepName, extracted);
    }

    public boolean areDependenciesMet(String requestId,List<String> dependsOn)
    {
        if(dependsOn == null || dependsOn.isEmpty()) return true;
        Map<String , StepResult> steps = contextStore.getExecutionsSteps(requestId);
        steps.forEach((key,value) -> {
            System.out.println("Key --> " + key + "Value" + value);
        });
        return dependsOn.stream().allMatch(
                dep -> {
                    StepResult step = steps.get(dep);
                    return step != null && step.getStatus() == Status.COMPLETED;
                });
    }

    public void fetchAllRequest() {
        contextStore.fetchAllRequest();
    }
}
