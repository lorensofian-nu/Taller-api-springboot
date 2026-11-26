package com.taskflow.api.dto;

import java.time.LocalDateTime;

public class TaskStatsResponse {
    private final int totalTasks;
    private final int completedTasks;
    private final int pendingTasks;
    private final String environment;
    private final LocalDateTime generatedAt;

    public TaskStatsResponse(int totalTasks, int completedTasks, int pendingTasks, String environment) {
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
        this.environment = environment;
        this.generatedAt = LocalDateTime.now();
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public int getPendingTasks() {
        return pendingTasks;
    }

    public String getEnvironment() {
        return environment;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
}
