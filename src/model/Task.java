// src/model/Task.java
package model;

import java.time.LocalDate;

public class Task {

    private int id;
    private String taskName;
    private LocalDate deadline;
    private String status; // "PENDING" atau "DONE"

    public Task() {
    }

    public Task(int id, String taskName, LocalDate deadline, String status) {
        this.id = id;
        this.taskName = taskName;
        this.deadline = deadline;
        this.status = status;
    }

    public Task(String taskName, LocalDate deadline, String status) {
        this.taskName = taskName;
        this.deadline = deadline;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getTaskName() {
        return taskName;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public String getStatus() {
        return status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
