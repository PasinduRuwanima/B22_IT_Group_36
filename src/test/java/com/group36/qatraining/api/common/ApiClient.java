// Area: COMMON - transport; no test assertions
package com.group36.qatraining.api.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

public final class ApiClient {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ApiClient() {
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }

    public static ApiResult<Object> request(APIRequestContext api, ApiOptions options) {
        return request(api, options, Object.class);
    }

    public static <T> ApiResult<T> request(APIRequestContext api, ApiOptions options, Class<T> dataType) {
        JavaType bodyType = MAPPER.getTypeFactory().constructParametricType(ApiBody.class, dataType);
        return execute(api, options, bodyType);
    }

    private static <T> ApiResult<T> execute(APIRequestContext api, ApiOptions options, JavaType bodyType) {
        RequestOptions req = RequestOptions.create()
                .setMethod(options.method())
                .setHeader("Accept", "application/json")
                .setFailOnStatusCode(false);

        if (options.token() != null && !options.token().isEmpty()) {
            req.setHeader("Authorization", "Bearer " + options.token());
        }

        if (options.body() != null) {
            req.setHeader("Content-Type", "application/json");
            if (options.body() instanceof String rawJson) {
                req.setData(rawJson);
            } else {
                try {
                    req.setData(MAPPER.writeValueAsString(options.body()));
                } catch (JsonProcessingException e) {
                    throw new RuntimeException("Failed to serialize request body", e);
                }
            }
        }

        if (options.query() != null) {
            for (Map.Entry<String, ?> entry : options.query().entrySet()) {
                if (entry.getValue() != null) {
                    req.setQueryParam(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }

        APIResponse res = api.fetch(options.url(), req);
        try {
            String text = res.text();
            ApiBody<T> parsed;
            if (text == null || text.isBlank()) {
                parsed = new ApiBody<>();
            } else {
                try {
                    parsed = MAPPER.readValue(text, bodyType);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException("Failed to parse API response: " + text, e);
                }
            }
            return new ApiResult<>(res.status(), parsed, text);
        } finally {
            res.dispose();
        }
    }
}
