package dz.appdist.coachhub.model;

import java.util.List;

public class CoachDashboardData {
    private int traineeCount;
    private List<CoachTraineeSummary> trainees;
    private List<CoachRecentActivity> recentActivities;

    public int getTraineeCount() {
        return traineeCount;
    }

    public void setTraineeCount(int traineeCount) {
        this.traineeCount = traineeCount;
    }

    public List<CoachTraineeSummary> getTrainees() {
        return trainees;
    }

    public void setTrainees(List<CoachTraineeSummary> trainees) {
        this.trainees = trainees;
    }

    public List<CoachRecentActivity> getRecentActivities() {
        return recentActivities;
    }

    public void setRecentActivities(List<CoachRecentActivity> recentActivities) {
        this.recentActivities = recentActivities;
    }
}
