package org.example.genericapi.model;

import org.example.genericapi.enums.Status;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ExecutionContext {

    private final String requestId;
    private final String workflowId;
    private Status status;
    private String currentStep;
    private final Map<String, StepResult> steps;
    private final Map<String, Object> variables;
    private final Instant createdAt;
    private Instant updatedAt;
    private final Map<String, Map<String, Object>> services;



    public ExecutionContext(String requestId, String workflowId) {
        this.requestId = requestId;
        this.workflowId = workflowId;
        this.status = Status.RUNNING;
        this.steps = new ConcurrentHashMap<>();
        this.variables = new ConcurrentHashMap<>();
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
        this.services= new HashMap<>();
    }

    public Map<String, Map<String, Object>> getServices() {
        return services;
    }

    public void addStep(String stepName) {
        steps.put(stepName, new StepResult());
        this.updatedAt = Instant.now();
    }

    public StepResult getStep(String stepName) {
        return steps.get(stepName);
    }

    public void markStepRunning(String stepName) {
        StepResult step = steps.get(stepName);
        if (step != null) {
            step.setStatus(Status.RUNNING);
            step.setStartedAt(Instant.now());
            this.currentStep = stepName;
            this.updatedAt = Instant.now();
        }
    }

    @Override
    public String toString() {
        return "ExecutionContext{" +
                "requestId='" + requestId + '\'' +
                ", workflowId='" + workflowId + '\'' +
                ", status=" + status +
                ", currentStep='" + currentStep + '\'' +
                ", steps=" + steps +
                ", variables=" + variables +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", services=" + services +
                '}';
    }

    public void markStepCompleted(String stepName, String response) {
        StepResult step = steps.get(stepName);
        if (step != null) {
            step.setStatus(Status.COMPLETED);
            step.setResponse(response);
            step.setCompletedAt(Instant.now());
            this.updatedAt = Instant.now();
        }
    }

    public void markStepFailed(String stepName, String error) {
        StepResult step = steps.get(stepName);
        if (step != null) {
            step.setStatus(Status.FAILED);
            step.setError(error);
            step.setCompletedAt(Instant.now());
            this.status = Status.FAILED;
            this.updatedAt = Instant.now();
        }
    }

    // Variables for chaining between steps
    public void putVariable(String key, Object value) {
        variables.put(key, value);
    }

    public Object getVariable(String key) {
        return variables.get(key);
    }

    public void addVariable(String key, Object value) {
        variables.put(key, value);
    }

    public String getRequestId() {
        return requestId;
    }

    public String getWorkflowId() {
        return workflowId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getCurrentStep() {
        return currentStep;
    }

    public void setCurrentStep(String currentStep) {
        this.currentStep = currentStep;
    }

    public Map<String, StepResult> getSteps() {
        return steps;
    }

    public Map<String, Object> getVariables() {
        return variables;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }


}
