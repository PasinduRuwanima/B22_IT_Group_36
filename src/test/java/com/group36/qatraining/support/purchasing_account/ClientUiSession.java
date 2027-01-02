// Area: PUR - Client App browser session (the Client App keeps its login under its own key)
package com.group36.qatraining.support.purchasing_account;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.LoginData;
import com.group36.qatraining.support.common.AuthHelper;
import com.group36.qatraining.support.common.TestContext;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ClientUiSession {
    // Key and fields verified against the Client App page scripts (client-auth.js).
    private static final String STORAGE_KEY = "qa.client.session";

    private ClientUiSession() {
    }

    public static void start(TestContext ctx) {
        start(ctx, AuthHelper.authenticate(ctx, "client"));
    }

    public static void start(TestContext ctx, LoginData data) {
        Map<String, Object> session = new LinkedHashMap<>();
        session.put("token", data.getToken());
        session.put("expiresAt", data.getExpiresAt());
        session.put("username", data.getUser().getUsername());
        session.put("fullName", data.getUser().getFullName());
        try {
            String sessionJson = ApiClient.mapper().writeValueAsString(session);
            String jsLiteral = ApiClient.mapper().writeValueAsString(sessionJson);
            ctx.ui().addInitScript("window.localStorage.setItem('" + STORAGE_KEY + "', " + jsLiteral + ");");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize Client UI session", e);
        }
    }
}
