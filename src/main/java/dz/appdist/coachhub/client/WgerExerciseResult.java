package dz.appdist.coachhub.client;

import java.util.List;

public class WgerExerciseResult {
    private int id;
    private String name;
    private List<String> muscles;
    private List<String> equipment;
    private String imageUrl;

    public WgerExerciseResult(int id, String name, List<String> muscles,
                              List<String> equipment, String imageUrl) {
        this.id = id;
        this.name = name;
        this.muscles = muscles;
        this.equipment = equipment;
        this.imageUrl = imageUrl;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getMuscles() {
        return muscles;
    }

    public List<String> getEquipment() {
        return equipment;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
