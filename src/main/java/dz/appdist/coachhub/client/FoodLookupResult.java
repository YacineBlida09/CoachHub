package dz.appdist.coachhub.client;

public class FoodLookupResult {
    private String code;
    private String name;
    private Integer caloriesPer100g;
    private Double proteinPer100g;
    private Double carbsPer100g;
    private Double fatPer100g;

    public FoodLookupResult(String code, String name, Integer caloriesPer100g,
                            Double proteinPer100g, Double carbsPer100g, Double fatPer100g) {
        this.code = code;
        this.name = name;
        this.caloriesPer100g = caloriesPer100g;
        this.proteinPer100g = proteinPer100g;
        this.carbsPer100g = carbsPer100g;
        this.fatPer100g = fatPer100g;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Integer getCaloriesPer100g() {
        return caloriesPer100g;
    }

    public Double getProteinPer100g() {
        return proteinPer100g;
    }

    public Double getCarbsPer100g() {
        return carbsPer100g;
    }

    public Double getFatPer100g() {
        return fatPer100g;
    }
}
