package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.CoachTraineeLinkService;
import dz.appdist.coachhub.service.ServiceResult;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/coach/trainees/link")
public class CoachTraineeLinkServlet extends HttpServlet {
    private CoachTraineeLinkService coachTraineeLinkService;

    @Override
    public void init() {
        coachTraineeLinkService =
                (CoachTraineeLinkService) getServletContext()
                        .getAttribute("coachTraineeLinkService");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User coach = (User) request.getSession(false).getAttribute("loggedInUser");
        ServiceResult<User> result =
                coachTraineeLinkService.linkTrainee(coach, request.getParameter("email"));

        if (result.isSuccess()) {
            User trainee = result.getValue();
            request.getSession(false).removeAttribute("coachLinkError");
            request.getSession(false).setAttribute(
                    "coachLinkSuccess",
                    trainee.getFirstName() + " " + trainee.getLastName()
                            + " a ete ajoute(e) a votre equipe.");
        } else {
            request.getSession(false).removeAttribute("coachLinkSuccess");
            request.getSession(false).setAttribute(
                    "coachLinkError",
                    result.getErrors().values().iterator().next());
        }
        response.sendRedirect(request.getContextPath() + "/coach/dashboard");
    }
}
