package dz.appdist.coachhub.filter;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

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

@WebFilter("/*")
public class CsrfFilter implements Filter {
    private final SecureRandom random = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
        String method = httpRequest.getMethod();
        HttpSession session;
        if ("GET".equals(method)) {
            if (path.equals("/login") || path.equals("/register")) {
                session = httpRequest.getSession(true);
            } else {
                session = httpRequest.getSession(false);
            }
        } else {
            session = httpRequest.getSession(true);
        }
        if (session == null) {
            chain.doFilter(request, response);
            return;
        }
        String token = (String) session.getAttribute("csrfToken");
        if (token == null) {
            byte[] bytes = new byte[32];
            random.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute("csrfToken", token);
        }

        if ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method) || "PATCH".equals(method)) {
            String submitted = httpRequest.getParameter("_csrf");
            if (submitted == null) {
                submitted = httpRequest.getHeader("X-CSRF-Token");
            }
            if (submitted == null || !token.equals(submitted)) {
                if (path.startsWith("/api/")) {
                    httpResponse.setContentType("application/json;charset=UTF-8");
                    httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    httpResponse.getWriter().write(JsonUtil.error("Jeton CSRF invalide."));
                    return;
                }
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Jeton CSRF invalide");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
