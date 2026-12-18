package dz.appdist.coachhub.model;

public class WeeklyWorkoutCount {
    private String weekLabel;
    private String weekStart;
    private int sessionCount;

    public WeeklyWorkoutCount() {
    }

    public WeeklyWorkoutCount(String weekLabel, String weekStart, int sessionCount) {
        this.weekLabel = weekLabel;
        this.weekStart = weekStart;
        this.sessionCount = sessionCount;
    }

    public String getWeekLabel() {
        return weekLabel;
    }

    public void setWeekLabel(String weekLabel) {
        this.weekLabel = weekLabel;
    }

    public String getWeekStart() {
        return weekStart;
    }

    public void setWeekStart(String weekStart) {
        this.weekStart = weekStart;
    }

    public int getSessionCount() {
        return sessionCount;
    }

    public void setSessionCount(int sessionCount) {
        this.sessionCount = sessionCount;
    }
}
