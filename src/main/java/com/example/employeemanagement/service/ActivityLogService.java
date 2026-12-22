package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.ActivityLogResponse;
import com.example.employeemanagement.entity.ActivityLog;
import com.example.employeemanagement.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Transactional
    public void logActivity(String activityType, String description) {
        ActivityLog activityLog = new ActivityLog(
                activityType,
                description,
                LocalDateTime.now()
        );

        activityLogRepository.save(activityLog);
    }

    @Transactional(readOnly = true)
    public List<ActivityLogResponse> getRecentActivities() {
        return activityLogRepository
                .findTop10ByOrderByActivityTimeDesc()
                .stream()
                .map(activity -> new ActivityLogResponse(
                        activity.getId(),
                        activity.getActivityType(),
                        activity.getDescription(),
                        activity.getActivityTime()
                ))
                .toList();
    }
}