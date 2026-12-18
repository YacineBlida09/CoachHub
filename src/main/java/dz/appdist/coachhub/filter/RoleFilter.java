package dz.appdist.coachhub.filter;

import java.io.IOException;

import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.util.JsonUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter({
    "/trainee/*",
    "/coach/*",
    "/api/trainee/*",
    "/api/coach/*",
    "/api/chat/*"
})
public class RoleFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loggedInUser");
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());

        boolean allowed = user != null
                && ((path.startsWith("/trainee/") && "TRAINEE".equals(user.getRole()))
                || (path.startsWith("/coach/") && "COACH".equals(user.getRole()))
                || (path.startsWith("/api/trainee/") && "TRAINEE".equals(user.getRole()))
                || (path.startsWith("/api/coach/") && "COACH".equals(user.getRole()))
                || (path.startsWith("/api/chat/")));
        if (!allowed) {
            if (path.startsWith("/api/")) {
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.getWriter().write(JsonUtil.error("Acces refuse."));
                return;
            }
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }
}
