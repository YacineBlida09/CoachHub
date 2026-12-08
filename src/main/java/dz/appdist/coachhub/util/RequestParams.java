package dz.appdist.coachhub.util;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

public final class RequestParams {
    private RequestParams() {
    }

    public static Map<String, String> toMap(HttpServletRequest request) {
        Map<String, String> params = new LinkedHashMap<>();
        for (String name : request.getParameterMap().keySet()) {
            params.put(name, request.getParameter(name));
        }
        return params;
    }
}
