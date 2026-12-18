package dz.appdist.coachhub.client;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class OpenFoodFactsClient {
    private static final String SEARCH_URL =
            "https://world.openfoodfacts.net/cgi/search.pl";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public List<FoodLookupResult> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }

        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        URI uri = URI.create(SEARCH_URL
                + "?search_terms=" + encoded
                + "&search_simple=1&action=process&json=1"
                + "&fields=code,product_name,nutriments&page_size=10");

        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(3))
                .header("User-Agent", "CoachHub/1.0 (university project)")
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Open Food Facts lookup was interrupted.", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Open Food Facts lookup is unavailable.", exception);
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException(
                    "Open Food Facts lookup returned HTTP " + response.statusCode() + ".");
        }

        try {
            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray products = root.has("products") && root.get("products").isJsonArray()
                    ? root.getAsJsonArray("products")
                    : new JsonArray();

            List<FoodLookupResult> results = new ArrayList<>();
            for (int i = 0; i < products.size(); i++) {
                if (!products.get(i).isJsonObject()) {
                    continue;
                }
                JsonObject product = products.get(i).getAsJsonObject();
                String name = textOrNull(product, "product_name");
                if (name == null) {
                    continue;
                }
                JsonObject nutriments = product.has("nutriments")
                        && product.get("nutriments").isJsonObject()
                        ? product.getAsJsonObject("nutriments")
                        : new JsonObject();
                results.add(new FoodLookupResult(
                        textOrNull(product, "code"),
                        name,
                        integerValue(nutriments, "energy-kcal_100g"),
                        decimalValue(nutriments, "proteins_100g"),
                        decimalValue(nutriments, "carbohydrates_100g"),
                        decimalValue(nutriments, "fat_100g")
                ));
            }
            return results;
        } catch (com.google.gson.JsonParseException
                 | IllegalStateException
                 | NumberFormatException exception) {
            throw new IllegalStateException(
                    "Open Food Facts returned an invalid product response.", exception);
        }
    }

    private String textOrNull(JsonObject object, String name) {
        if (!object.has(name) || object.get(name).isJsonNull()) {
            return null;
        }
        String value = object.get(name).getAsString();
        return value == null || value.isBlank() ? null : value;
    }

    private Integer integerValue(JsonObject object, String name) {
        Double value = decimalValue(object, name);
        return value == null ? null : value.intValue();
    }

    private Double decimalValue(JsonObject object, String name) {
        if (!object.has(name) || object.get(name).isJsonNull()) {
            return null;
        }
        try {
            double value = object.get(name).getAsDouble();
            return Double.isFinite(value) && value >= 0 ? value : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
