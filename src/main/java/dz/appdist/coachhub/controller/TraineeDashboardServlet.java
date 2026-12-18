package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.TraineeDashboardService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/trainee/dashboard")
public class TraineeDashboardServlet extends HttpServlet {
    private TraineeDashboardService dashboardService;

    @Override
    public void init() {
        dashboardService = (TraineeDashboardService)
                getServletContext().getAttribute("traineeDashboardService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        LocalDate today = LocalDate.now();
        request.setAttribute("dashboard", dashboardService.build(actor.getId(), today));
        request.setAttribute(
                "currentDate",
                today.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH))
        );
        request.setAttribute("motivation", motivation(today));
        request.getRequestDispatcher("/WEB-INF/views/trainee/dashboard.jsp").forward(request, response);
    }

    private String motivation(LocalDate today) {
        if (today.getDayOfWeek().getValue() >= 6) {
            return "Le week-end est ideal pour recuperer ou bouger a votre rythme.";
        }
        return "Chaque seance compte. Continuez avec regularite.";
    }
}
