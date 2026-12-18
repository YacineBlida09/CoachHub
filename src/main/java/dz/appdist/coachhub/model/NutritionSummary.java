package dz.appdist.coachhub.model;

public class NutritionSummary {
    private int mealCount;
    private int calories;
    private double proteinG;
    private double carbsG;
    private double fatG;

    public NutritionSummary() {
    }

    public int getMealCount() {
        return mealCount;
    }

    public void setMealCount(int mealCount) {
        this.mealCount = mealCount;
    }

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public double getProteinG() {
        return proteinG;
    }

    public void setProteinG(double proteinG) {
        this.proteinG = proteinG;
    }

    public double getCarbsG() {
        return carbsG;
    }

    public void setCarbsG(double carbsG) {
        this.carbsG = carbsG;
    }

    public double getFatG() {
        return fatG;
    }

    public void setFatG(double fatG) {
        this.fatG = fatG;
    }

    public int getProteinPercent() {
        return percentage(proteinG);
    }

    public int getCarbsPercent() {
        return percentage(carbsG);
    }

    public int getFatPercent() {
        return percentage(fatG);
    }

    private int percentage(double grams) {
        double total = proteinG + carbsG + fatG;
        if (total <= 0) {
            return 0;
        }
        return (int) Math.round((grams * 100.0) / total);
    }
}
