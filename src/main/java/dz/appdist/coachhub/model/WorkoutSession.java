package dz.appdist.coachhub.model;

public class WorkoutSession {
    private String performedOn;
    private int setCount;
    private String exercises;

    public WorkoutSession() {
    }

    public WorkoutSession(String performedOn, int setCount, String exercises) {
        this.performedOn = performedOn;
        this.setCount = setCount;
        this.exercises = exercises;
    }

    public String getPerformedOn() {
        return performedOn;
    }

    public void setPerformedOn(String performedOn) {
        this.performedOn = performedOn;
    }

    public int getSetCount() {
        return setCount;
    }

    public void setSetCount(int setCount) {
        this.setCount = setCount;
    }

    public String getExercises() {
        return exercises;
    }

    public void setExercises(String exercises) {
        this.exercises = exercises;
    }
}
