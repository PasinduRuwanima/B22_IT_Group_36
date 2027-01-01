// Area: USR/DSH/HLT - Member 5 endpoint client (User Management, Dashboard, Health), no assertions
package com.group36.qatraining.api.users_dashboard_health;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;

import java.util.Map;

public final class UsersDashboardHealthApi {
    private static final String USERS = "/api/admin/users";
    private static final String DASHBOARD = "/api/admin/dashboard/summary";
    private static final String HEALTH = "/api/health";

    private UsersDashboardHealthApi() {
    }

    public static ApiResult<JsonNode> listUsers(APIRequestContext api, String token, Map<String, ?> query) {
        return ApiClient.request(api, ApiOptions.of("GET", USERS).token(token).query(query), JsonNode.class);
    }

    // action is "activate" or "deactivate"
    public static ApiResult<JsonNode> changeStatus(APIRequestContext api, String token, int id, String action) {
        return ApiClient.request(
                api,
                ApiOptions.of("PATCH", USERS + "/" + id + "/" + action).token(token),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> dashboardSummary(APIRequestContext api, String token) {
        return ApiClient.request(api, ApiOptions.of("GET", DASHBOARD).token(token), JsonNode.class);
    }

    public static ApiResult<JsonNode> health(APIRequestContext api) {
        return ApiClient.request(api, ApiOptions.of("GET", HEALTH), JsonNode.class);
    }

    public static ApiResult<JsonNode> clientProfile(APIRequestContext api, String token) {
        return ApiClient.request(api, ApiOptions.of("GET", "/api/client/me").token(token), JsonNode.class);
    }
}
