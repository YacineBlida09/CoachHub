package dz.appdist.coachhub.model;

import java.util.List;

public class TraineeDashboardData {
    private int totalWorkoutSessions;
    private int totalWorkoutSets;
    private int totalMeals;
    private int currentWeekWorkoutSessions;
    private List<WorkoutSession> recentSessions;
    private List<ExerciseFrequency> exerciseFrequencies;
    private List<WeeklyWorkoutCount> weeklyActivity;
    private NutritionSummary todayNutrition;
    private List<RecentActivity> recentActivities;

    public int getTotalWorkoutSessions() {
        return totalWorkoutSessions;
    }

    public void setTotalWorkoutSessions(int totalWorkoutSessions) {
        this.totalWorkoutSessions = totalWorkoutSessions;
    }

    public int getTotalWorkoutSets() {
        return totalWorkoutSets;
    }

    public void setTotalWorkoutSets(int totalWorkoutSets) {
        this.totalWorkoutSets = totalWorkoutSets;
    }

    public int getTotalMeals() {
        return totalMeals;
    }

    public void setTotalMeals(int totalMeals) {
        this.totalMeals = totalMeals;
    }

    public int getCurrentWeekWorkoutSessions() {
        return currentWeekWorkoutSessions;
    }

    public void setCurrentWeekWorkoutSessions(int currentWeekWorkoutSessions) {
        this.currentWeekWorkoutSessions = currentWeekWorkoutSessions;
    }

    public List<WorkoutSession> getRecentSessions() {
        return recentSessions;
    }

    public void setRecentSessions(List<WorkoutSession> recentSessions) {
        this.recentSessions = recentSessions;
    }

    public List<ExerciseFrequency> getExerciseFrequencies() {
        return exerciseFrequencies;
    }

    public void setExerciseFrequencies(List<ExerciseFrequency> exerciseFrequencies) {
        this.exerciseFrequencies = exerciseFrequencies;
    }

    public List<WeeklyWorkoutCount> getWeeklyActivity() {
        return weeklyActivity;
    }

    public void setWeeklyActivity(List<WeeklyWorkoutCount> weeklyActivity) {
        this.weeklyActivity = weeklyActivity;
    }

    public NutritionSummary getTodayNutrition() {
        return todayNutrition;
    }

    public void setTodayNutrition(NutritionSummary todayNutrition) {
        this.todayNutrition = todayNutrition;
    }

    public List<RecentActivity> getRecentActivities() {
        return recentActivities;
    }

    public void setRecentActivities(List<RecentActivity> recentActivities) {
        this.recentActivities = recentActivities;
    }
}
