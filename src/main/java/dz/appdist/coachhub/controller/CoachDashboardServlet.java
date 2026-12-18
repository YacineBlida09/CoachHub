package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.CoachDashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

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
        HttpSession session = request.getSession(false);
        Object success = session.getAttribute("coachLinkSuccess");
        Object error = session.getAttribute("coachLinkError");
        if (success != null) {
            request.setAttribute("coachLinkSuccess", success);
            session.removeAttribute("coachLinkSuccess");
        }
        if (error != null) {
            request.setAttribute("coachLinkError", error);
            session.removeAttribute("coachLinkError");
        }
        request.getRequestDispatcher("/WEB-INF/views/coach/dashboard.jsp").forward(request, response);
    }
}
