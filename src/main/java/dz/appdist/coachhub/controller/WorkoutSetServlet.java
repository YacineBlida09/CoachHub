package dz.appdist.coachhub.controller;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.model.WorkoutSet;
import dz.appdist.coachhub.service.ServiceResult;
import dz.appdist.coachhub.service.WorkoutSetService;
import dz.appdist.coachhub.util.RequestParams;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/trainee/workouts")
public class WorkoutSetServlet extends HttpServlet {
    private WorkoutSetService workoutSetService;

    @Override
    public void init() {
        workoutSetService = (WorkoutSetService) getServletContext().getAttribute("workoutSetService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = loggedInUser(request);
        String editId = request.getParameter("edit");
        if (editId == null || editId.isBlank()) {
            request.setAttribute("form", new LinkedHashMap<String, String>());
        } else {
            WorkoutSet set = workoutSetService.findForTrainee(parseId(editId), actor.getId());
            if (set == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("editId", set.getId());
            request.setAttribute("form", toForm(set));
        }
        showPage(request, response, actor.getId());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = loggedInUser(request);
        Map<String, String> params = RequestParams.toMap(request);
        String action = request.getParameter("action");
        String path = request.getContextPath() + "/trainee/workouts";

        if ("delete".equals(action)) {
            int id = parseId(request.getParameter("id"));
            if (!workoutSetService.deleteForTrainee(id, actor.getId())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.sendRedirect(path);
            return;
        }

        ServiceResult<WorkoutSet> result;
        String idValue = request.getParameter("id");
        if ("save".equals(action) && (idValue == null || idValue.isBlank())) {
            result = workoutSetService.create(actor.getId(), params);
        } else if ("save".equals(action)) {
            result = workoutSetService.update(parseId(idValue), actor.getId(), params);
        } else {
            result = ServiceResult.failure("action", "Action invalide.");
        }

        if (!result.isSuccess()) {
            request.setAttribute("errors", result.getErrors());
            request.setAttribute("form", params);
            if (idValue != null && !idValue.isBlank()) {
                request.setAttribute("editId", idValue);
            }
            showPage(request, response, actor.getId());
            return;
        }
        response.sendRedirect(path);
    }

    private void showPage(HttpServletRequest request, HttpServletResponse response, int traineeId)
            throws ServletException, IOException {
        request.setAttribute("workouts", workoutSetService.findByTraineeId(traineeId));
        request.getRequestDispatcher("/WEB-INF/views/trainee/workouts.jsp").forward(request, response);
    }

    private User loggedInUser(HttpServletRequest request) {
        return (User) request.getSession(false).getAttribute("loggedInUser");
    }

    private int parseId(String value) {
        try {
            int id = Integer.parseInt(value);
            return id > 0 ? id : 0;
        } catch (NumberFormatException | NullPointerException exception) {
            return 0;
        }
    }

    private Map<String, String> toForm(WorkoutSet set) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("performedOn", set.getPerformedOn());
        form.put("exerciseName", set.getExerciseName());
        form.put("weightKg", Double.toString(set.getWeightKg()));
        form.put("reps", Integer.toString(set.getReps()));
        form.put("rir", set.getRir() == null ? "" : set.getRir().toString());
        form.put("unilateral", Boolean.toString(set.isUnilateral()));
        form.put("notes", set.getNotes() == null ? "" : set.getNotes());
        return form;
    }
}
