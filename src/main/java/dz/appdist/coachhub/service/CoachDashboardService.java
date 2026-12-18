package dz.appdist.coachhub.service;

import dz.appdist.coachhub.dao.CoachingLinkDAO;
import dz.appdist.coachhub.model.CoachDashboardData;
import dz.appdist.coachhub.model.User;

public class CoachDashboardService {
    private final CoachingLinkDAO coachingLinkDAO;

    public CoachDashboardService(CoachingLinkDAO coachingLinkDAO) {
        this.coachingLinkDAO = coachingLinkDAO;
    }

    public CoachDashboardData getDashboard(User coach) {
        if (coach == null || coach.getId() <= 0 || !"COACH".equals(coach.getRole())) {
            throw new IllegalArgumentException("A coach account is required.");
        }

        CoachDashboardData dashboard = new CoachDashboardData();
        dashboard.setTraineeCount(
                coachingLinkDAO.countActiveTraineesByCoachId(coach.getId()));
        dashboard.setTrainees(
                coachingLinkDAO.findActiveTraineesForDashboard(coach.getId()));
        dashboard.setRecentActivities(
                coachingLinkDAO.findRecentWorkoutActivityByCoachId(coach.getId(), 8));
        return dashboard;
    }
}
