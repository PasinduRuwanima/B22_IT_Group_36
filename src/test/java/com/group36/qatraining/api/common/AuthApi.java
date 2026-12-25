// Area: COMMON - login prerequisites (not scored cases)
package com.group36.qatraining.api.common;

import com.microsoft.playwright.APIRequestContext;

import java.util.Map;

public final class AuthApi {
    private AuthApi() {
    }

    public static ApiResult<LoginData> login(
            APIRequestContext api,
            String role,
            String username,
            String password
    ) {
        String url = "admin".equals(role)
                ? "/api/admin/auth/login"
                : "/api/client/public/auth/login";
        Map<String, String> body = Map.of("username", username, "password", password);
        return ApiClient.request(api, ApiOptions.of("POST", url).body(body), LoginData.class);
    }
}
