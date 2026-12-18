package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.CoachDashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/coach/dashboard")
public class CoachDashboardServlet extends HttpServlet {
    private CoachDashboardService coachDashboardService;

    @Override
    public void init() {
        coachDashboardService =
                (CoachDashboardService) getServletContext().getAttribute("coachDashboardService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User coach = (User) request.getSession(false).getAttribute("loggedInUser");
        request.setAttribute("coachDashboard", coachDashboardService.getDashboard(coach));
        request.getRequestDispatcher("/WEB-INF/views/coach/dashboard.jsp").forward(request, response);
    }
}
