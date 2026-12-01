
package com.examguard.exam.service;

import com.examguard.exam.entity.ExamActivity;
import com.examguard.exam.entity.ExamAttempt;
import com.examguard.exam.repository.ExamActivityRepository;
import com.examguard.exam.repository.ExamAttemptRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ExamActivityService {

    private final ExamActivityRepository activityRepository;
    private final ExamAttemptRepository attemptRepository;
    private final RestTemplate restTemplate;

    @Value("${examguard.ai.anomaly-url:http://127.0.0.1:8002/api/ai/detect-anomalies}")
    private String anomalyUrl;

    public ExamActivityService(
            ExamActivityRepository activityRepository,
            ExamAttemptRepository attemptRepository) {

        this.activityRepository = activityRepository;
        this.attemptRepository = attemptRepository;
        this.restTemplate = new RestTemplate();
    }

    public ExamActivity recordActivity(
            Long attemptId,
            ExamActivity activity) {

        ExamAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() ->
                        new RuntimeException("Exam attempt not found"));

        activity.setExamAttempt(attempt);
        activity.setStudentId(
                String.valueOf(attempt.getStudentId()));

        return activityRepository.save(activity);
    }

    public List<ExamActivity> getActivitiesByAttempt(
            Long attemptId) {

        return activityRepository
                .findByExamAttemptIdOrderByRecordedAtAsc(attemptId);
    }

    public Map<String, Object> analyzeAttempt(Long attemptId) {

        List<ExamActivity> activities =
                getActivitiesByAttempt(attemptId);

        if (activities.size() < 5) {
            throw new IllegalArgumentException(
                    "At least 5 activity records are required for analysis");
        }

        List<Map<String, Object>> records = new ArrayList<>();

        for (ExamActivity activity : activities) {

            Map<String, Object> record = new HashMap<>();

            record.put("studentId", activity.getStudentId());
            record.put("failedLoginAttempts",
                    activity.getFailedLoginAttempts());
            record.put("examAccessCount",
                    activity.getExamAccessCount());
            record.put("answerSubmissionCount",
                    activity.getAnswerSubmissionCount());
            record.put("averageSubmissionIntervalSeconds",
                    activity.getAverageSubmissionIntervalSeconds());
            record.put("ipChangeCount",
                    activity.getIpChangeCount());
            record.put("tabSwitchCount",
                    activity.getTabSwitchCount());
            record.put("sessionDurationMinutes",
                    activity.getSessionDurationMinutes());

            records.add(record);
        }

        Map<String, Object> requestBody = Map.of(
                "records", records
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(
                        anomalyUrl,
                        request,
                        Map.class
                );

        return response.getBody();
    }
}
