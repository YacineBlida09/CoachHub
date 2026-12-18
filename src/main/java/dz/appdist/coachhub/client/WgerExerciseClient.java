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

public class WgerExerciseClient {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public List<WgerExerciseResult> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        URI uri = URI.create(
                "https://wger.de/api/v2/exerciseinfo/"
                        + "?language=2&limit=10&search=" + encoded);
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
            throw new IllegalStateException("wger exercise lookup was interrupted.", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("wger exercise lookup is unavailable.", exception);
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException(
                    "wger exercise lookup returned HTTP " + response.statusCode() + ".");
        }

        try {
            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray results = root.has("results") && root.get("results").isJsonArray()
                    ? root.getAsJsonArray("results")
                    : new JsonArray();
            List<WgerExerciseResult> exercises = new ArrayList<>();
            for (int i = 0; i < results.size(); i++) {
                if (!results.get(i).isJsonObject()) {
                    continue;
                }
                JsonObject exercise = results.get(i).getAsJsonObject();
                int id = exercise.has("id") ? exercise.get("id").getAsInt() : 0;
                String name = firstTranslationName(exercise);
                if (name != null) {
                    exercises.add(new WgerExerciseResult(id, name));
                }
            }
            return exercises;
        } catch (com.google.gson.JsonParseException
                 | IllegalStateException
                 | NumberFormatException exception) {
            throw new IllegalStateException("wger returned an invalid exercise response.", exception);
        }
    }

    private String firstTranslationName(JsonObject exercise) {
        if (!exercise.has("translations") || !exercise.get("translations").isJsonArray()) {
            return null;
        }
        JsonArray translations = exercise.getAsJsonArray("translations");
        for (int i = 0; i < translations.size(); i++) {
            if (!translations.get(i).isJsonObject()) {
                continue;
            }
            JsonObject translation = translations.get(i).getAsJsonObject();
            if (translation.has("name") && !translation.get("name").isJsonNull()) {
                String name = translation.get("name").getAsString();
                if (name != null && !name.isBlank()) {
                    return name;
                }
            }
        }
        return null;
    }
}
