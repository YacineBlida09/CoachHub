package dz.appdist.coachhub.model;

import java.util.List;

public class CoachTraineeDetails {
    private int linkId;
    private CoachTraineeProfile trainee;
    private List<WorkoutSet> workouts;
    private List<MealEntry> meals;
    private List<ExerciseFrequency> exerciseFrequencies;
    private List<CoachTraineeActivity> recentActivities;

    public int getLinkId() { return linkId; }
    public void setLinkId(int linkId) { this.linkId = linkId; }

    public CoachTraineeProfile getTrainee() { return trainee; }
    public void setTrainee(CoachTraineeProfile trainee) { this.trainee = trainee; }

    public List<WorkoutSet> getWorkouts() { return workouts; }
    public void setWorkouts(List<WorkoutSet> workouts) { this.workouts = workouts; }

    public List<MealEntry> getMeals() { return meals; }
    public void setMeals(List<MealEntry> meals) { this.meals = meals; }

    public List<ExerciseFrequency> getExerciseFrequencies() { return exerciseFrequencies; }
    public void setExerciseFrequencies(List<ExerciseFrequency> exerciseFrequencies) {
        this.exerciseFrequencies = exerciseFrequencies;
    }

    public List<CoachTraineeActivity> getRecentActivities() { return recentActivities; }
    public void setRecentActivities(List<CoachTraineeActivity> recentActivities) {
        this.recentActivities = recentActivities;
    }
}
