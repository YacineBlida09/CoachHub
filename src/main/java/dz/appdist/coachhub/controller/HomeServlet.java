package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("")
public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loggedInUser");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
        } else if ("COACH".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/coach/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/trainee/dashboard");
        }
    }
}
