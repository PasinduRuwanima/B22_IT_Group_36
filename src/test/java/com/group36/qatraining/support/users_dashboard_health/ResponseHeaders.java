// Area: USR/DSH/HLT - records the Content-Type header, which the shared ApiResult does not keep
package com.group36.qatraining.support.users_dashboard_health;

import com.group36.qatraining.support.common.TestContext;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

public final class ResponseHeaders {
    private static final String KEY = "users_dashboard_health.contentType";

    private ResponseHeaders() {
    }

    // Same API context as ctx.api(); every response passing through it also leaves its Content-Type in ctx.
    public static APIRequestContext recordingApi(TestContext ctx) {
        APIRequestContext real = ctx.api();
        return (APIRequestContext) Proxy.newProxyInstance(
                APIRequestContext.class.getClassLoader(),
                new Class<?>[]{APIRequestContext.class},
                (proxy, method, args) -> {
                    try {
                        Object result = method.invoke(real, args);
                        if (result instanceof APIResponse response) {
                            ctx.state().put(KEY, response.headers().getOrDefault("content-type", ""));
                        }
                        return result;
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }

    public static String contentType(TestContext ctx) {
        return (String) ctx.state().get(KEY);
    }
}
