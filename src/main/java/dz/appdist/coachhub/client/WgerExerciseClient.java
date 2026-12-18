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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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
                    Set<String> muscles = new LinkedHashSet<>();
                    muscles.addAll(extractNames(exercise, "muscles"));
                    muscles.addAll(extractNames(exercise, "muscles_secondary"));
                    exercises.add(new WgerExerciseResult(
                            id,
                            name,
                            new ArrayList<>(muscles),
                            extractNames(exercise, "equipment"),
                            extractImageUrl(exercise)
                    ));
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
        String fallbackName = null;
        for (int i = 0; i < translations.size(); i++) {
            if (!translations.get(i).isJsonObject()) {
                continue;
            }
            JsonObject translation = translations.get(i).getAsJsonObject();
            if (translation.has("name") && !translation.get("name").isJsonNull()) {
                String name = translation.get("name").getAsString();
                if (name != null && !name.isBlank()) {
                    if (fallbackName == null) {
                        fallbackName = name;
                    }
                    if (translation.has("language")
                            && translation.get("language").isJsonPrimitive()
                            && translation.get("language").getAsInt() == 2) {
                        return name;
                    }
                }
            }
        }
        return fallbackName;
    }

    private List<String> extractNames(JsonObject exercise, String property) {
        if (!exercise.has(property) || !exercise.get(property).isJsonArray()) {
            return List.of();
        }
        JsonArray values = exercise.getAsJsonArray(property);
        List<String> names = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            if (!values.get(i).isJsonObject()) {
                continue;
            }
            JsonObject value = values.get(i).getAsJsonObject();
            String name = textOrNull(value, "name_en");
            if (name == null) {
                name = textOrNull(value, "name");
            }
            if (name != null && !names.contains(name)) {
                names.add(name);
            }
        }
        return names;
    }

    private String extractImageUrl(JsonObject exercise) {
        if (!exercise.has("images") || !exercise.get("images").isJsonArray()) {
            return null;
        }
        JsonArray images = exercise.getAsJsonArray("images");
        String firstImage = null;
        for (int i = 0; i < images.size(); i++) {
            if (!images.get(i).isJsonObject()) {
                continue;
            }
            JsonObject image = images.get(i).getAsJsonObject();
            String url = null;
            if (image.has("thumbnails") && image.get("thumbnails").isJsonObject()) {
                url = textOrNull(image.getAsJsonObject("thumbnails"), "medium");
            }
            if (url == null) {
                url = textOrNull(image, "image");
            }
            url = validImageUrl(url);
            if (url == null) {
                continue;
            }
            if (firstImage == null) {
                firstImage = url;
            }
            if (image.has("is_main")
                    && image.get("is_main").isJsonPrimitive()
                    && image.get("is_main").getAsBoolean()) {
                return url;
            }
        }
        return firstImage;
    }

    private String validImageUrl(String value) {
        if (value == null) {
            return null;
        }
        try {
            URI uri = URI.create(value);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && "wger.de".equalsIgnoreCase(uri.getHost())
                    ? uri.toString()
                    : null;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private String textOrNull(JsonObject object, String property) {
        if (!object.has(property)
                || !object.get(property).isJsonPrimitive()
                || object.get(property).isJsonNull()) {
            return null;
        }
        String value = object.get(property).getAsString();
        return value.isBlank() ? null : value;
    }
}
