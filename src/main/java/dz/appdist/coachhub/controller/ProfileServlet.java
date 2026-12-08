package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.ServiceResult;
import dz.appdist.coachhub.service.UserService;
import dz.appdist.coachhub.util.RequestParams;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private UserService userService;

    @Override
    public void init() {
        userService = (UserService) getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        request.setAttribute("profile", userService.findProfile(actor.getId()));
        request.getRequestDispatcher("/WEB-INF/views/shared/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        ServiceResult<User> result = userService.updateProfile(actor, RequestParams.toMap(request));
        if (!result.isSuccess()) {
            request.setAttribute("errors", result.getErrors());
            request.setAttribute("form", RequestParams.toMap(request));
            request.setAttribute("profile", actor);
            request.getRequestDispatcher("/WEB-INF/views/shared/profile.jsp").forward(request, response);
            return;
        }
        request.getSession(false).setAttribute("loggedInUser", result.getValue());
        response.sendRedirect(request.getContextPath() + "/profile");
    }
}
