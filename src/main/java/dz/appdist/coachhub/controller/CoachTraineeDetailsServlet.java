package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.CoachTraineeDetails;
import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.CoachTraineeDetailsService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/coach/trainee")
public class CoachTraineeDetailsServlet extends HttpServlet {
    private CoachTraineeDetailsService detailsService;

    @Override
    public void init() {
        detailsService = (CoachTraineeDetailsService)
                getServletContext().getAttribute("coachTraineeDetailsService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int traineeId = parseId(request.getParameter("id"));
        if (traineeId <= 0) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        User coach = (User) request.getSession(false).getAttribute("loggedInUser");
        CoachTraineeDetails details = detailsService.getDetails(coach, traineeId);
        if (details == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        request.setAttribute("traineeDetails", details);
        request.setAttribute("chatLinkId", details.getLinkId());
        request.setAttribute(
                "chatOtherName",
                details.getTrainee().getFirstName() + " " + details.getTrainee().getLastName());
        request.getRequestDispatcher("/WEB-INF/views/coach/trainee-details.jsp")
                .forward(request, response);
    }

    private int parseId(String value) {
        try {
            int id = Integer.parseInt(value);
            return id > 0 ? id : 0;
        } catch (RuntimeException exception) {
            return 0;
        }
    }
}
