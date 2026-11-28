package com.examguard.security.threat.dto;

import com.examguard.security.threat.entity.SecurityThreat;

import java.util.List;

public class SecurityDashboardResponse {

    private long totalThreats;
    private long criticalThreats;
    private long highThreats;
    private long mediumThreats;
    private long lowThreats;

    private double averageRiskScore;

    private List<SecurityThreat> recentThreats;

    public SecurityDashboardResponse() {
    }

    public SecurityDashboardResponse(
            long totalThreats,
            long criticalThreats,
            long highThreats,
            long mediumThreats,
            long lowThreats,
            double averageRiskScore,
            List<SecurityThreat> recentThreats) {

        this.totalThreats = totalThreats;
        this.criticalThreats = criticalThreats;
        this.highThreats = highThreats;
        this.mediumThreats = mediumThreats;
        this.lowThreats = lowThreats;
        this.averageRiskScore = averageRiskScore;
        this.recentThreats = recentThreats;
    }

    public long getTotalThreats() {
        return totalThreats;
    }

    public long getCriticalThreats() {
        return criticalThreats;
    }

    public long getHighThreats() {
        return highThreats;
    }

    public long getMediumThreats() {
        return mediumThreats;
    }

    public long getLowThreats() {
        return lowThreats;
    }

    public double getAverageRiskScore() {
        return averageRiskScore;
    }

    public List<SecurityThreat> getRecentThreats() {
        return recentThreats;
    }

    public void setTotalThreats(long totalThreats) {
        this.totalThreats = totalThreats;
    }

    public void setCriticalThreats(long criticalThreats) {
        this.criticalThreats = criticalThreats;
    }

    public void setHighThreats(long highThreats) {
        this.highThreats = highThreats;
    }

    public void setMediumThreats(long mediumThreats) {
        this.mediumThreats = mediumThreats;
    }

    public void setLowThreats(long lowThreats) {
        this.lowThreats = lowThreats;
    }

    public void setAverageRiskScore(double averageRiskScore) {
        this.averageRiskScore = averageRiskScore;
    }

    public void setRecentThreats(
            List<SecurityThreat> recentThreats) {

        this.recentThreats = recentThreats;
    }
}