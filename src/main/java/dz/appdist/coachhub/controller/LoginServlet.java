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
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserService userService;

    @Override
    public void init() {
        userService = (UserService) getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServiceResult<User> result = userService.login(RequestParams.toMap(request));
        if (!result.isSuccess()) {
            request.setAttribute("errors", result.getErrors());
            request.setAttribute("email", request.getParameter("email"));
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute("loggedInUser", result.getValue());
        session.setMaxInactiveInterval(30 * 60);
        request.changeSessionId();

        if ("COACH".equals(result.getValue().getRole())) {
            response.sendRedirect(request.getContextPath() + "/coach/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/trainee/dashboard");
        }
    }
}
