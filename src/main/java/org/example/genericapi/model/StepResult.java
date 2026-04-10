package org.example.genericapi.model;

import org.example.genericapi.enums.Status;

import java.time.Instant;


public class StepResult {

    private Status status;
    private String response; // store raw response for now
    private String error; // error message if failed
    private Instant startedAt;
    private Instant completedAt;

    public StepResult() {
        this.status = Status.PENDING;
    }

    // Getters and Setters
    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    @Override
    public String toString() {
        return "StepResult{" +
                "status=" + status +
                ", response='" + response + '\'' +
                ", error='" + error + '\'' +
                ", startedAt=" + startedAt +
                ", completedAt=" + completedAt +
                '}';
    }
}
