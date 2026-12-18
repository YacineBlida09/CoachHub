package dz.appdist.coachhub.api;

import java.io.IOException;

import dz.appdist.coachhub.service.ExerciseLookupService;
import dz.appdist.coachhub.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/lookup/exercises")
public class ExerciseLookupServlet extends HttpServlet {
    private ExerciseLookupService exerciseLookupService;

    @Override
    public void init() {
        exerciseLookupService =
                (ExerciseLookupService) getServletContext().getAttribute("exerciseLookupService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(JsonUtil.success(
                    exerciseLookupService.search(request.getParameter("q"))));
        } catch (IllegalStateException exception) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
            response.getWriter().write(JsonUtil.error(exception.getMessage()));
        }
    }
}
