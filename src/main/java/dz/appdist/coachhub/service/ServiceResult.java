package dz.appdist.coachhub.service;

import java.util.LinkedHashMap;
import java.util.Map;

public class ServiceResult<T> {
    private T value;
    private final Map<String, String> errors = new LinkedHashMap<>();

    public static <T> ServiceResult<T> success(T value) {
        ServiceResult<T> result = new ServiceResult<>();
        result.value = value;
        return result;
    }

    public static <T> ServiceResult<T> failure(String field, String message) {
        ServiceResult<T> result = new ServiceResult<>();
        result.errors.put(field, message);
        return result;
    }

    public T getValue() {
        return value;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public boolean isSuccess() {
        return errors.isEmpty();
    }
}
