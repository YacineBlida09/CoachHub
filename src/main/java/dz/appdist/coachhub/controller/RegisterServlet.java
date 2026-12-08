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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private UserService userService;

    @Override
    public void init() {
        userService = (UserService) getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServiceResult<User> result = userService.register(RequestParams.toMap(request));
        if (!result.isSuccess()) {
            request.setAttribute("errors", result.getErrors());
            request.setAttribute("form", RequestParams.toMap(request));
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
