// Area: COMMON - authenticated scenario state
package com.group36.qatraining.support.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.common.AuthApi;
import com.group36.qatraining.api.common.LoginData;

import java.util.LinkedHashMap;
import java.util.Map;

public final class AuthHelper {
    private AuthHelper() {
    }

    public static LoginData authenticate(TestContext ctx, String role) {
        String username = "admin".equals(role) ? Config.adminUsername() : Config.clientUsername();
        String password = "admin".equals(role) ? Config.adminPassword() : Config.clientPassword();

        if (password == null || password.isEmpty()) {
            throw new IllegalStateException("Missing " + role + " password");
        }

        ApiResult<LoginData> result = AuthApi.login(ctx.api(), role, username, password);
        LoginData data = result.body().getData();
        if (result.status() != 200 || data == null || data.getToken() == null || data.getToken().isEmpty()) {
            throw new IllegalStateException(
                    role + " login prerequisite failed: HTTP " + result.status()
            );
        }

        if ("admin".equals(role)) {
            ctx.setAdminToken(data.getToken());
        } else {
            ctx.setClientToken(data.getToken());
        }
        return data;
    }

    public static void startAdminUiSession(TestContext ctx) {
        LoginData data = authenticate(ctx, "admin");
        Map<String, Object> session = new LinkedHashMap<>();
        session.put("token", data.getToken());
        session.put("expiresAt", data.getExpiresAt());
        session.put("username", data.getUser().getUsername());
        session.put("fullName", data.getUser().getFullName());

        try {
            String sessionJson = ApiClient.mapper().writeValueAsString(session);
            String jsLiteral = ApiClient.mapper().writeValueAsString(sessionJson);
            ctx.ui().addInitScript("window.localStorage.setItem('qa.admin.session', " + jsLiteral + ");");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize admin UI session", e);
        }
    }
}
