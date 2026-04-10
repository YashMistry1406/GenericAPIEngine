package org.example.genericapi.service;

import com.jayway.jsonpath.JsonPath;
import org.example.genericapi.context.ContextStore;
import org.example.genericapi.model.ExecutionContext;
import org.example.genericapi.model.StepResult;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemoryContext implements ContextStore {

    Map<String,ExecutionContext> store = new ConcurrentHashMap<>();
    public void createContext(String requestId, String workflowId)
    {
        ExecutionContext executionContext = new ExecutionContext(requestId, workflowId);
        store.put(requestId,executionContext);
    }

    @Override
    public ExecutionContext createExecution(String requestId, String workflowId) {
        ExecutionContext executionContext = new ExecutionContext(requestId,workflowId);
        store.put(requestId,executionContext);
        return executionContext;
    }

    @Override
    public Optional<ExecutionContext> getExecution(String requestId) {
        return Optional.ofNullable(store.get(requestId));
    }

    @Override
    public void markStepRunning(String requestId, String stepName) {
        ExecutionContext executionContext = store.get(requestId);
        if(executionContext != null)
        {
            executionContext.markStepRunning(stepName);
        }
    }

    @Override
    public void markStepCompleted(String requestId, String stepName, String response) {
        ExecutionContext executionContext = store.get(requestId);
        if(executionContext!=null)
        {
            executionContext.markStepCompleted(stepName, response);
        }

    }

    @Override
    public void markStepFailed(String requestId, String stepName, String error) {

        ExecutionContext executionContext = store.get(requestId);
        if(executionContext!=null)
        {
            executionContext.markStepFailed(stepName, error);
        }
    }

    public void fetchAllRequest(){
        for (Map.Entry<String, ExecutionContext> entry : store.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue());
        }
    }

    @Override
    public void updateVariables(String requestId, Map<String, Object> updates) {
        ExecutionContext executionContext = store.get(requestId);
        executionContext.getVariables().putAll(updates);
    }

    @Override
    public void addVariable(String requestId, String key, Object value) {
        ExecutionContext executionContext = store.get(requestId);
        executionContext.addVariable(key,value);
    }

        @Override
        public String getValueFromStepResponse(String requestId, String stepName, String fieldName) {
            return getExecution(requestId)
                    .map(ctx -> ctx.getStep(stepName))
                    .map(StepResult::getResponse)
                    .map(json -> JsonPath.read(json, "$." + fieldName).toString())
                    .orElseThrow(() -> new RuntimeException("Data not found for " + stepName));
        }

    // Add to ContextStore
    public String getStepResponse(String requestId, String stepName) {
        // Return the raw JSON response string saved by markStepCompleted()
        ExecutionContext executionContext = store.get(requestId);
        return executionContext
                .getSteps()
                .get(stepName)
                .getResponse();
    }
}
