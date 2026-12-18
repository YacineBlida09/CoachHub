package dz.appdist.coachhub.api;

import java.io.BufferedReader;
import java.io.IOException;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dz.appdist.coachhub.model.Message;
import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.service.ChatService;
import dz.appdist.coachhub.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/chat/messages")
public class ChatMessageApiServlet extends HttpServlet {
    private ChatService chatService;

    @Override
    public void init() {
        chatService = (ChatService) getServletContext().getAttribute("chatService");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int linkId = parseId(request.getParameter("link"));
        int afterId = parseNonNegativeId(request.getParameter("after"));
        if (linkId <= 0 || afterId < 0) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant de conversation invalide.");
            return;
        }

        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        try {
            writeJson(response, HttpServletResponse.SC_OK,
                    JsonUtil.success(chatService.getMessages(actor, linkId, afterId)));
        } catch (SecurityException exception) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN, "Acces refuse.");
        } catch (IllegalArgumentException exception) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        JsonObject body = readJson(request);
        if (body == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "JSON invalide.");
            return;
        }

        int linkId = readIdProperty(body, "linkId");
        String text = readStringProperty(body, "body");
        if (linkId <= 0 || text == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Conversation ou message invalide.");
            return;
        }

        User actor = (User) request.getSession(false).getAttribute("loggedInUser");
        try {
            Message message = chatService.sendMessage(actor, linkId, text);
            writeJson(response, HttpServletResponse.SC_CREATED, JsonUtil.success(message));
        } catch (SecurityException exception) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN, "Acces refuse.");
        } catch (IllegalArgumentException exception) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, exception.getMessage());
        }
    }

    private JsonObject readJson(HttpServletRequest request) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
        }
        if (content.length() == 0) {
            return null;
        }
        try {
            return JsonParser.parseString(content.toString()).getAsJsonObject();
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private int readIdProperty(JsonObject body, String name) {
        if (!body.has(name) || !body.get(name).isJsonPrimitive()
                || body.get(name).getAsJsonPrimitive().isBoolean()) {
            return 0;
        }
        return parseId(body.get(name).getAsString());
    }

    private String readStringProperty(JsonObject body, String name) {
        if (!body.has(name) || !body.get(name).isJsonPrimitive()
                || !body.get(name).getAsJsonPrimitive().isString()) {
            return null;
        }
        return body.get(name).getAsString();
    }

    private int parseId(String value) {
        try {
            int id = Integer.parseInt(value);
            return id > 0 ? id : 0;
        } catch (RuntimeException exception) {
            return 0;
        }
    }

    private int parseNonNegativeId(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            int id = Integer.parseInt(value);
            return id >= 0 ? id : -1;
        } catch (RuntimeException exception) {
            return -1;
        }
    }

    private void writeJson(HttpServletResponse response, int status, String json)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(status);
        response.getWriter().write(json);
    }

    private void writeError(HttpServletResponse response, int status, String message)
            throws IOException {
        writeJson(response, status, JsonUtil.error(message));
    }
}
