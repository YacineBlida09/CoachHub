package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.MealEntryService;
import dz.appdist.coachhub.service.WorkoutSetService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/trainee/dashboard")
public class TraineeDashboardServlet extends HttpServlet {
    private WorkoutSetService workoutSetService;
    private MealEntryService mealEntryService;

    @Override
    public void init() {
        workoutSetService = (WorkoutSetService) getServletContext().getAttribute("workoutSetService");
        mealEntryService = (MealEntryService) getServletContext().getAttribute("mealEntryService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        request.setAttribute("workoutCount", workoutSetService.findByTraineeId(actor.getId()).size());
        request.setAttribute("mealCount", mealEntryService.findByTraineeId(actor.getId()).size());
        request.getRequestDispatcher("/WEB-INF/views/trainee/dashboard.jsp").forward(request, response);
    }
}
