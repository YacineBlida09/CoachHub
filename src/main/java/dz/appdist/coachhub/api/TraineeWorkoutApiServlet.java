package dz.appdist.coachhub.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.model.WorkoutSet;
import dz.appdist.coachhub.service.ServiceResult;
import dz.appdist.coachhub.service.WorkoutSetService;
import dz.appdist.coachhub.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/trainee/sets")
public class TraineeWorkoutApiServlet extends HttpServlet {
    private WorkoutSetService workoutSetService;

    @Override
    public void init() {
        workoutSetService =
                (WorkoutSetService) getServletContext().getAttribute("workoutSetService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(JsonUtil.success(workoutSetService.findByTraineeIdFiltered(
                actor.getId(),
                request.getParameter("q"),
                request.getParameter("from"),
                request.getParameter("to")
        )));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        JsonObject body = readJson(request);
        if (body == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "JSON invalide.");
            return;
        }
        ServiceResult<WorkoutSet> result;
        try {
            result = workoutSetService.create(actor.getId(), toParams(body));
        } catch (IllegalArgumentException exception) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
            return;
        }
        if (!result.isSuccess()) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    result.getErrors().values().iterator().next());
            return;
        }
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_CREATED);
        response.getWriter().write(JsonUtil.success(result.getValue()));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        JsonObject body = readJson(request);
        if (body == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "JSON invalide.");
            return;
        }
        String idValue = request.getParameter("id");
        if (body.has("id")) {
            if (!body.get("id").isJsonPrimitive()
                    || body.get("id").getAsJsonPrimitive().isBoolean()) {
                writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
                return;
            }
            idValue = body.get("id").getAsString();
        }
        int id = parseId(idValue);
        if (id <= 0) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
            return;
        }

        ServiceResult<WorkoutSet> result;
        try {
            result = workoutSetService.update(id, actor.getId(), toParams(body));
        } catch (IllegalArgumentException exception) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
            return;
        }
        if (!result.isSuccess()) {
            int status = result.getErrors().containsKey("record")
                    ? HttpServletResponse.SC_NOT_FOUND
                    : HttpServletResponse.SC_BAD_REQUEST;
            writeError(response, status, result.getErrors().values().iterator().next());
            return;
        }
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(JsonUtil.success(result.getValue()));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        int id = parseId(request.getParameter("id"));
        if (!workoutSetService.deleteForTrainee(id, actor.getId())) {
            writeError(response, HttpServletResponse.SC_NOT_FOUND,
                    "Cette seance est introuvable.");
            return;
        }
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private JsonObject readJson(HttpServletRequest request) throws IOException {
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
        }
        if (body.length() == 0) {
            return null;
        }
        try {
            return JsonParser.parseString(body.toString()).getAsJsonObject();
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private Map<String, String> toParams(JsonObject body) {
        Map<String, String> params = new LinkedHashMap<>();
        copy(body, params, "performedOn");
        copy(body, params, "exerciseName");
        copy(body, params, "weightKg");
        copy(body, params, "reps");
        copy(body, params, "rir");
        copy(body, params, "notes");
        if (body.has("unilateral") && !body.get("unilateral").isJsonNull()) {
            if (!body.get("unilateral").isJsonPrimitive()
                    || !body.get("unilateral").getAsJsonPrimitive().isBoolean()) {
                throw new IllegalArgumentException("unilateral doit etre un booleen.");
            }
            params.put("unilateral", body.get("unilateral").getAsString());
        }
        return params;
    }

    private void copy(JsonObject body, Map<String, String> params, String name) {
        if (body.has(name) && !body.get(name).isJsonNull()) {
            if (!body.get(name).isJsonPrimitive()
                    || body.get(name).getAsJsonPrimitive().isBoolean()) {
                throw new IllegalArgumentException(name + " doit etre une valeur simple.");
            }
            params.put(name, body.get(name).getAsString());
        }
    }

    private int parseId(String value) {
        try {
            int id = Integer.parseInt(value);
            return id > 0 ? id : 0;
        } catch (RuntimeException exception) {
            return 0;
        }
    }

    private void writeError(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(status);
        response.getWriter().write(JsonUtil.error(message));
    }
}
