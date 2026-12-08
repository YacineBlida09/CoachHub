package dz.appdist.coachhub.controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import dz.appdist.coachhub.model.MealEntry;
import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.MealEntryService;
import dz.appdist.coachhub.service.ServiceResult;
import dz.appdist.coachhub.util.RequestParams;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/trainee/meals")
public class MealEntryServlet extends HttpServlet {
    private MealEntryService mealEntryService;

    @Override
    public void init() {
        mealEntryService = (MealEntryService) getServletContext().getAttribute("mealEntryService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = loggedInUser(request);
        String editId = request.getParameter("edit");
        if (editId == null || editId.isBlank()) {
            request.setAttribute("form", new LinkedHashMap<String, String>());
        } else {
            MealEntry entry = mealEntryService.findForTrainee(parseId(editId), actor.getId());
            if (entry == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("editId", entry.getId());
            request.setAttribute("form", toForm(entry));
        }
        showPage(request, response, actor.getId());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = loggedInUser(request);
        Map<String, String> params = RequestParams.toMap(request);
        String action = request.getParameter("action");
        String path = request.getContextPath() + "/trainee/meals";

        if ("delete".equals(action)) {
            int id = parseId(request.getParameter("id"));
            if (!mealEntryService.deleteForTrainee(id, actor.getId())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.sendRedirect(path);
            return;
        }

        ServiceResult<MealEntry> result;
        String idValue = request.getParameter("id");
        if ("save".equals(action) && (idValue == null || idValue.isBlank())) {
            result = mealEntryService.create(actor.getId(), params);
        } else if ("save".equals(action)) {
            result = mealEntryService.update(parseId(idValue), actor.getId(), params);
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
        request.setAttribute("meals", mealEntryService.findByTraineeId(traineeId));
        request.getRequestDispatcher("/WEB-INF/views/trainee/meals.jsp").forward(request, response);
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

    private Map<String, String> toForm(MealEntry entry) {
        Map<String, String> form = new LinkedHashMap<>();
        String eatenAt = entry.getEatenAt();
        if (eatenAt != null) {
            form.put("eatenAt", LocalDateTime.parse(eatenAt, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        }
        form.put("mealType", entry.getMealType());
        form.put("description", entry.getDescription() == null ? "" : entry.getDescription());
        form.put("calories", Integer.toString(entry.getCalories()));
        form.put("proteinG", Double.toString(entry.getProteinG()));
        form.put("carbsG", Double.toString(entry.getCarbsG()));
        form.put("fatG", Double.toString(entry.getFatG()));
        form.put("notes", entry.getNotes() == null ? "" : entry.getNotes());
        return form;
    }
}
