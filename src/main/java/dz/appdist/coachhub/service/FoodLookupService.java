package dz.appdist.coachhub.service;

import java.util.List;

import dz.appdist.coachhub.client.FoodLookupResult;
import dz.appdist.coachhub.client.OpenFoodFactsClient;

public class FoodLookupService {
    private final OpenFoodFactsClient client;

    public FoodLookupService() {
        this(new OpenFoodFactsClient());
    }

    public FoodLookupService(OpenFoodFactsClient client) {
        this.client = client;
    }

    public List<FoodLookupResult> search(String query) {
        return client.search(query);
    }
}
