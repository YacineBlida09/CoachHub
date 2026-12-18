package dz.appdist.coachhub.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public final class JsonUtil {
    private static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .serializeNulls()
            .create();

    private JsonUtil() {
    }

    public static Gson gson() {
        return GSON;
    }

    public static String success(Object data) {
        JsonObject response = new JsonObject();
        response.add("data", GSON.toJsonTree(data));
        return GSON.toJson(response);
    }

    public static String error(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("error", message);
        return GSON.toJson(response);
    }
}
