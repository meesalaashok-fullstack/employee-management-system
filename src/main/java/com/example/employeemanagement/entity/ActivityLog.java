package com.example.employeemanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String activityType;

    private String description;

    private LocalDateTime activityTime;

    public ActivityLog() {
    }

    public ActivityLog(String activityType, String description,
                       LocalDateTime activityTime) {
        this.activityType = activityType;
        this.description = description;
        this.activityTime = activityTime;
    }

    public Long getId() {
        return id;
    }

    public String getActivityType() {
        return activityType;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getActivityTime() {
        return activityTime;
    }
}