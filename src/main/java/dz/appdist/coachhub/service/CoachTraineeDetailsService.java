package dz.appdist.coachhub.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import dz.appdist.coachhub.dao.CoachingLinkDAO;
import dz.appdist.coachhub.dao.MealEntryDAO;
import dz.appdist.coachhub.dao.UserDAO;
import dz.appdist.coachhub.dao.WorkoutSetDAO;
import dz.appdist.coachhub.model.CoachTraineeActivity;
import dz.appdist.coachhub.model.CoachTraineeDetails;
import dz.appdist.coachhub.model.CoachTraineeProfile;
import dz.appdist.coachhub.model.CoachingLink;
import dz.appdist.coachhub.model.ExerciseFrequency;
import dz.appdist.coachhub.model.MealEntry;
import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.model.WorkoutSet;

public class CoachTraineeDetailsService {
    private final CoachingLinkDAO coachingLinkDAO;
    private final UserDAO userDAO;
    private final WorkoutSetDAO workoutSetDAO;
    private final MealEntryDAO mealEntryDAO;

    public CoachTraineeDetailsService(
            CoachingLinkDAO coachingLinkDAO,
            UserDAO userDAO,
            WorkoutSetDAO workoutSetDAO,
            MealEntryDAO mealEntryDAO) {
        this.coachingLinkDAO = coachingLinkDAO;
        this.userDAO = userDAO;
        this.workoutSetDAO = workoutSetDAO;
        this.mealEntryDAO = mealEntryDAO;
    }

    public CoachTraineeDetails getDetails(User coach, int traineeId) {
        if (coach == null || coach.getId() <= 0 || !"COACH".equals(coach.getRole())) {
            throw new IllegalArgumentException("A coach account is required.");
        }
        if (traineeId <= 0) {
            return null;
        }

        CoachingLink link = coachingLinkDAO.findByCoachAndTrainee(coach.getId(), traineeId);
        if (link == null || !"ACTIVE".equals(link.getStatus())) {
            return null;
        }

        User trainee = userDAO.findById(traineeId);
        if (trainee == null || !trainee.isActive() || !"TRAINEE".equals(trainee.getRole())) {
            return null;
        }

        List<WorkoutSet> workouts = workoutSetDAO.findByTraineeId(traineeId);
        List<MealEntry> meals = mealEntryDAO.findByTraineeId(traineeId);
        List<ExerciseFrequency> exerciseFrequencies =
                workoutSetDAO.findExerciseFrequenciesByTraineeId(traineeId, 8);

        CoachTraineeProfile profile = new CoachTraineeProfile();
        profile.setId(trainee.getId());
        profile.setFirstName(trainee.getFirstName());
        profile.setLastName(trainee.getLastName());
        profile.setEmail(trainee.getEmail());
        profile.setPhone(trainee.getPhone());
        profile.setBirthDate(trainee.getBirthDate());
        profile.setHeightCm(trainee.getHeightCm());

        CoachTraineeDetails details = new CoachTraineeDetails();
        details.setLinkId(link.getId());
        details.setTrainee(profile);
        details.setWorkouts(workouts);
        details.setMeals(meals);
        details.setExerciseFrequencies(exerciseFrequencies);
        details.setRecentActivities(buildRecentActivities(workouts, meals));
        return details;
    }

    private List<CoachTraineeActivity> buildRecentActivities(
            List<WorkoutSet> workouts, List<MealEntry> meals) {
        List<CoachTraineeActivity> activities = new ArrayList<>();
        for (WorkoutSet workout : workouts) {
            activities.add(new CoachTraineeActivity(
                    "WORKOUT",
                    workout.getExerciseName(),
                    workout.getWeightKg() + " kg x " + workout.getReps() + " repetitions",
                    workout.getPerformedOn() + "T00:00:00"
            ));
        }
        for (MealEntry meal : meals) {
            activities.add(new CoachTraineeActivity(
                    "MEAL",
                    meal.getDescription(),
                    meal.getCalories() + " kcal - " + meal.getProteinG() + " g proteines",
                    meal.getEatenAt().replace(' ', 'T')
            ));
        }
        activities.sort(Comparator.comparing(
                CoachTraineeActivity::getOccurredAt,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return activities.size() > 10
                ? new ArrayList<>(activities.subList(0, 10))
                : activities;
    }
}
