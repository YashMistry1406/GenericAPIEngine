package org.example.genericapi.service;

import org.example.genericapi.context.ContextStore;
import org.example.genericapi.enums.Status;
import org.example.genericapi.model.ExecutionContext;
import org.example.genericapi.model.StepResult;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemoryContext implements ContextStore {

    private final Map<String, ExecutionContext> store = new ConcurrentHashMap<>();

    @Override
    public ExecutionContext createExecution(String requestId, String workflowId) {
        ExecutionContext executionContext = new ExecutionContext(requestId, workflowId);
        store.put(requestId, executionContext);
        return executionContext;
    }

    @Override
    public Optional<ExecutionContext> getExecution(String requestId) {
        return Optional.ofNullable(store.get(requestId));
    }

    @Override
    public void markStepRunning(String requestId, String stepName) {
        getExecutionOrThrow(requestId).markStepRunning(stepName);
    }

    @Override
    public void markStepCompleted(String requestId, String stepName, String response) {
        getExecutionOrThrow(requestId).markStepCompleted(stepName, response);
    }

    @Override
    public void markStepFailed(String requestId, String stepName, String error) {
        getExecutionOrThrow(requestId).markStepFailed(stepName, error);
    }

    @Override
    public void updateVariables(String requestId, Map<String, Object> updates) {
        getExecutionOrThrow(requestId).getVariables().putAll(updates);
    }

    @Override
    public void addVariable(String requestId, String key, Object value) {
        getExecutionOrThrow(requestId).addVariable(key, value);
    }

    // InMemoryContext
    @Override
    public void markExecutionCompleted(String requestId) {
        getExecutionOrThrow(requestId).setStatus(Status.COMPLETED);
    }

    @Override
    public void markExecutionFailed(String requestId, String error) {
        getExecutionOrThrow(requestId).setStatus(Status.FAILED);
    }

    @Override
    public String getStepResponse(String requestId, String stepName) {
        return getExecutionOrThrow(requestId)
                .getSteps()
                .get(stepName)
                .getResponse();
    }
    @Override
    public Map<String,StepResult> getExecutionsSteps(String requestId) {
        return getExecutionOrThrow(requestId)
                .getSteps();
    }

    @Override
    public void storeServiceExtraction(String requestId, String stepName, Map<String, Object> extracted) {
        getExecutionOrThrow(requestId)
                .getServices()
                .put(stepName, extracted);
    }

    @Override
    public Object getExtractedValue(String requestId, String stepName, String field) {
        return getExecutionOrThrow(requestId)
                .getServices()
                .getOrDefault(stepName, Collections.emptyMap())
                .get(field);
    }

    @Override
    public void fetchAllRequest() {
        store.forEach((key, value) -> System.out.println(key + " = " + value));
    }

    // --- private helper ---

    private ExecutionContext getExecutionOrThrow(String requestId) {
        ExecutionContext ctx = store.get(requestId);
        if (ctx == null) {
            throw new IllegalStateException("No execution context found for requestId: " + requestId);
        }
        return ctx;
    }
}