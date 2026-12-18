package dz.appdist.coachhub.api;

import java.io.IOException;
import java.util.List;

import dz.appdist.coachhub.client.FoodLookupResult;
import dz.appdist.coachhub.service.FoodLookupService;
import dz.appdist.coachhub.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/lookup/foods")
public class FoodLookupServlet extends HttpServlet {
    private FoodLookupService foodLookupService;

    @Override
    public void init() {
        foodLookupService =
                (FoodLookupService) getServletContext().getAttribute("foodLookupService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String query = request.getParameter("q");
        try {
            List<FoodLookupResult> results = foodLookupService.search(query);
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JsonUtil.success(results));
        } catch (IllegalStateException exception) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
            response.getWriter().write(JsonUtil.error(exception.getMessage()));
        }
    }
}
