package dz.appdist.coachhub.service;

import java.util.List;

import dz.appdist.coachhub.client.WgerExerciseClient;
import dz.appdist.coachhub.client.WgerExerciseResult;

public class ExerciseLookupService {
    private final WgerExerciseClient client;

    public ExerciseLookupService() {
        this(new WgerExerciseClient());
    }

    public ExerciseLookupService(WgerExerciseClient client) {
        this.client = client;
    }

    public List<WgerExerciseResult> search(String query) {
        return client.search(query);
    }
}
