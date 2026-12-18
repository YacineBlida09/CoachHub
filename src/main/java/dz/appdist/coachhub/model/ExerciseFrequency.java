package dz.appdist.coachhub.model;

public class ExerciseFrequency {
    private String exerciseName;
    private int setCount;

    public ExerciseFrequency() {
    }

    public ExerciseFrequency(String exerciseName, int setCount) {
        this.exerciseName = exerciseName;
        this.setCount = setCount;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public void setExerciseName(String exerciseName) {
        this.exerciseName = exerciseName;
    }

    public int getSetCount() {
        return setCount;
    }

    public void setSetCount(int setCount) {
        this.setCount = setCount;
    }
}
