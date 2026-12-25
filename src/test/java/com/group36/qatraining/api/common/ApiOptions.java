// Area: COMMON - HTTP request options builder
package com.group36.qatraining.api.common;

import java.util.Map;

public final class ApiOptions {
    private final String method;
    private final String url;
    private String token;
    private Object body;
    private Map<String, ?> query;

    private ApiOptions(String method, String url) {
        this.method = method;
        this.url = url;
    }

    public static ApiOptions of(String method, String url) {
        return new ApiOptions(method, url);
    }

    public ApiOptions token(String token) {
        this.token = token;
        return this;
    }

    public ApiOptions body(Object body) {
        this.body = body;
        return this;
    }

    public ApiOptions query(Map<String, ?> query) {
        this.query = query;
        return this;
    }

    public String method() {
        return method;
    }

    public String url() {
        return url;
    }

    public String token() {
        return token;
    }

    public Object body() {
        return body;
    }

    public Map<String, ?> query() {
        return query;
    }
}
