package dz.appdist.coachhub.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dz.appdist.coachhub.dao.MealEntryDAO;
import dz.appdist.coachhub.dao.WorkoutSetDAO;
import dz.appdist.coachhub.model.MealEntry;
import dz.appdist.coachhub.model.RecentActivity;
import dz.appdist.coachhub.model.TraineeDashboardData;
import dz.appdist.coachhub.model.WeeklyWorkoutCount;
import dz.appdist.coachhub.model.WorkoutSession;

public class TraineeDashboardService {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter WEEK_LABEL_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM");

    private final WorkoutSetDAO workoutSetDAO;
    private final MealEntryDAO mealEntryDAO;

    public TraineeDashboardService(WorkoutSetDAO workoutSetDAO, MealEntryDAO mealEntryDAO) {
        this.workoutSetDAO = workoutSetDAO;
        this.mealEntryDAO = mealEntryDAO;
    }

    public TraineeDashboardData build(int traineeId, LocalDate today) {
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);
        LocalDate chartStart = weekStart.minusWeeks(7);
        LocalDate todayNext = today.plusDays(1);

        TraineeDashboardData data = new TraineeDashboardData();
        data.setTotalWorkoutSessions(workoutSetDAO.countSessionsByTraineeId(traineeId));
        data.setTotalWorkoutSets(workoutSetDAO.countSetsByTraineeId(traineeId));
        data.setTotalMeals(mealEntryDAO.countByTraineeId(traineeId));
        data.setCurrentWeekWorkoutSessions(
                workoutSetDAO.countSessionsByTraineeIdAndDateRange(
                        traineeId,
                        DATE_FORMAT.format(weekStart),
                        DATE_FORMAT.format(weekEnd)
                )
        );
        data.setRecentSessions(
                workoutSetDAO.findRecentSessionsByTraineeId(traineeId, 5));
        data.setExerciseFrequencies(
                workoutSetDAO.findExerciseFrequenciesByTraineeId(traineeId, 5));
        data.setWeeklyActivity(buildEightWeekChart(
                traineeId,
                chartStart,
                weekStart,
                workoutSetDAO.findWeeklyActivityByTraineeId(
                        traineeId,
                        DATE_FORMAT.format(chartStart)
                )
        ));
        data.setTodayNutrition(mealEntryDAO.findNutritionByTraineeIdAndDateRange(
                traineeId,
                DATE_FORMAT.format(today) + " 00:00:00",
                DATE_FORMAT.format(todayNext) + " 00:00:00"
        ));
        data.setRecentActivities(buildRecentActivities(
                data.getRecentSessions(),
                mealEntryDAO.findRecentByTraineeId(traineeId, 5)
        ));
        return data;
    }

    private List<WeeklyWorkoutCount> buildEightWeekChart(
            int traineeId,
            LocalDate chartStart,
            LocalDate weekStart,
            List<WeeklyWorkoutCount> databaseActivity) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (WeeklyWorkoutCount activity : databaseActivity) {
            if (activity.getWeekStart() == null) {
                continue;
            }
            LocalDate databaseStart = LocalDate.parse(
                    activity.getWeekStart(),
                    DateTimeFormatter.ISO_LOCAL_DATE
            ).with(DayOfWeek.MONDAY);
            totals.put(DATE_FORMAT.format(databaseStart), activity.getSessionCount());
        }

        List<WeeklyWorkoutCount> chart = new ArrayList<>();
        for (int index = 0; index < 8; index++) {
            LocalDate start = chartStart.plusWeeks(index);
            String key = DATE_FORMAT.format(start);
            chart.add(new WeeklyWorkoutCount(
                    WEEK_LABEL_FORMAT.format(start),
                    key,
                    totals.getOrDefault(key, 0)
            ));
        }
        return chart;
    }

    private List<RecentActivity> buildRecentActivities(
            List<WorkoutSession> sessions,
            List<MealEntry> meals) {
        List<RecentActivity> activities = new ArrayList<>();
        for (WorkoutSession session : sessions) {
            String detail = session.getSetCount() + " serie"
                    + (session.getSetCount() > 1 ? "s" : "");
            if (session.getExercises() != null && !session.getExercises().isBlank()) {
                detail += " - " + session.getExercises();
            }
            activities.add(new RecentActivity(
                    "WORKOUT",
                    "Seance d'entrainement",
                    detail,
                    session.getPerformedOn() + "T00:00:00"
            ));
        }
        for (MealEntry meal : meals) {
            activities.add(new RecentActivity(
                    "MEAL",
                    meal.getDescription(),
                    meal.getCalories() + " kcal - "
                            + formatDecimal(meal.getProteinG()) + " g proteines",
                    meal.getEatenAt().replace(' ', 'T')
            ));
        }
        activities.sort(Comparator.comparing(
                RecentActivity::getOccurredAt,
                Comparator.reverseOrder()
        ));
        if (activities.size() > 6) {
            return new ArrayList<>(activities.subList(0, 6));
        }
        return activities;
    }

    private String formatDecimal(double value) {
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
