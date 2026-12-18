package dz.appdist.coachhub.controller;

import java.io.IOException;

import dz.appdist.coachhub.model.TraineeChatPageData;
import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.ChatService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/trainee/chat")
public class TraineeChatServlet extends HttpServlet {
    private ChatService chatService;

    @Override
    public void init() {
        chatService = (ChatService) getServletContext().getAttribute("chatService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int requestedLinkId = parseId(request.getParameter("link"));
        if (request.getParameter("link") != null && requestedLinkId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        User trainee = (User) request.getSession(false).getAttribute("loggedInUser");
        try {
            TraineeChatPageData page = chatService.getTraineePage(trainee, requestedLinkId);
            request.setAttribute("chatPage", page);
            if (page.getSelectedLinkId() > 0) {
                request.setAttribute("chatLinkId", page.getSelectedLinkId());
                request.setAttribute("chatOtherName", page.getSelectedParticipantName());
            }
            request.getRequestDispatcher("/WEB-INF/views/trainee/chat.jsp")
                    .forward(request, response);
        } catch (SecurityException exception) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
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
