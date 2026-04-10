package org.example.genericapi.context;

import org.example.genericapi.model.ExecutionContext;
import org.example.genericapi.model.StepResult;

import java.util.Map;
import java.util.Optional;

public interface ContextStore {
    ExecutionContext createExecution(String requestId, String workflowId);

    Optional<ExecutionContext> getExecution(String requestId);

    void markStepRunning(String requestId, String stepName);

    void markStepCompleted(String requestId, String stepName, String response);

    void markStepFailed(String requestId, String stepName, String error);

    public void fetchAllRequest();

    void updateVariables(String requestId, Map<String, Object> updates);

    void addVariable(String requestId, String key, Object value);

    String getStepResponse(String requestID, String stepName);

    void storeServiceExtraction(String requestId, String stepName, Map<String, Object> extracted);

    Object getExtractedValue(String requestId, String stepName, String field);

    void markExecutionCompleted(String requestId);

    void markExecutionFailed(String requestId, String error);

    Map<String,StepResult> getExecutionsSteps(String requestId);

}
