package org.example.genericapi.service;

import org.example.genericapi.context.ContextStore;
import org.example.genericapi.model.ExecutionContext;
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
}
