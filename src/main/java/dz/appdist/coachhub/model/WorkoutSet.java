package dz.appdist.coachhub.model;

/**
 * Domain bean representing a workout set logged by a trainee.
 */
public class WorkoutSet {
    private int id;
    private int traineeId;
    private String performedOn; // Date as string yyyy-MM-dd
    private String exerciseName;
    private double weightKg;
    private int reps;
    private Integer rir;      // 0-5, nullable
    private boolean unilateral;
    private String notes;

    // Default constructor
    public WorkoutSet() {}

    // All-args constructor
    public WorkoutSet(int id, int traineeId, String performedOn, String exerciseName,
                      double weightKg, int reps, Integer rir, boolean unilateral, String notes) {
        this.id = id;
        this.traineeId = traineeId;
        this.performedOn = performedOn;
        this.exerciseName = exerciseName;
        this.weightKg = weightKg;
        this.reps = reps;
        this.rir = rir;
        this.unilateral = unilateral;
        this.notes = notes;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTraineeId() { return traineeId; }
    public void setTraineeId(int traineeId) { this.traineeId = traineeId; }

    public String getPerformedOn() { return performedOn; }
    public void setPerformedOn(String performedOn) { this.performedOn = performedOn; }

    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }

    public Integer getRir() { return rir; }
    public void setRir(Integer rir) { this.rir = rir; }

    public boolean isUnilateral() { return unilateral; }
    public void setUnilateral(boolean unilateral) { this.unilateral = unilateral; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return "WorkoutSet{id=" + id + ", exercise='" + exerciseName + "', weight=" + weightKg +
                ", reps=" + reps + ", rir=" + rir + "}";
    }
}