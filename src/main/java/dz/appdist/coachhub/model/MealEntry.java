package dz.appdist.coachhub.model;

/**
 * Domain bean representing a meal entry logged by a trainee.
 */
public class MealEntry {
    private int id;
    private int traineeId;
    private String eatenAt;   // DateTime as string yyyy-MM-dd HH:mm:ss
    private String mealType;  // "BREAKFAST", "LUNCH", "DINNER", "SNACK"
    private String description;
    private int calories;
    private double proteinG;
    private double carbsG;
    private double fatG;
    private String notes;

    // Default constructor
    public MealEntry() {}

    // All-args constructor
    public MealEntry(int id, int traineeId, String eatenAt, String mealType,
                     String description, int calories, double proteinG, double carbsG, double fatG, String notes) {
        this.id = id;
        this.traineeId = traineeId;
        this.eatenAt = eatenAt;
        this.mealType = mealType;
        this.description = description;
        this.calories = calories;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatG = fatG;
        this.notes = notes;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTraineeId() { return traineeId; }
    public void setTraineeId(int traineeId) { this.traineeId = traineeId; }

    public String getEatenAt() { return eatenAt; }
    public void setEatenAt(String eatenAt) { this.eatenAt = eatenAt; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public double getProteinG() { return proteinG; }
    public void setProteinG(double proteinG) { this.proteinG = proteinG; }

    public double getCarbsG() { return carbsG; }
    public void setCarbsG(double carbsG) { this.carbsG = carbsG; }

    public double getFatG() { return fatG; }
    public void setFatG(double fatG) { this.fatG = fatG; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return "MealEntry{id=" + id + ", type=" + mealType + ", calories=" + calories +
                ", protein=" + proteinG + "g}";
    }
}