// Area: PUR - Member 6 fixture calls not covered by the shared clients (sales cleanup, registration)
// Categories and plants use the shared CategoryApi and PlantApi. Sales are Member 4's endpoints:
// merge these two methods into their client once it exists.
package com.group36.qatraining.api.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FixtureApi {
    private FixtureApi() {
    }

    public static ApiResult<JsonNode> listSales(APIRequestContext api, String token, String search) {
        return ApiClient.request(
                api,
                ApiOptions.of("GET", "/api/admin/sales").token(token).query(Map.of("search", search, "size", 100)),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> deleteSale(APIRequestContext api, String token, int id) {
        return ApiClient.request(api, ApiOptions.of("DELETE", "/api/admin/sales/" + id).token(token), JsonNode.class);
    }

    // Registers a Client account and returns the HTTP status. The request carries the
    // X-Requested-With header that the Client App itself sends: an account registered without it
    // cannot log in on this build, so fixtures must register the way the web page does.
    public static int registerClient(
            APIRequestContext api, String username, String fullName, String email, String password) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("username", username);
        body.put("password", password);
        body.put("confirmPassword", password);
        try {
            APIResponse res = api.post(
                    "/api/client/public/auth/register",
                    RequestOptions.create()
                            .setHeader("Content-Type", "application/json")
                            .setHeader("X-Requested-With", "XMLHttpRequest")
                            .setFailOnStatusCode(false)
                            .setData(ApiClient.mapper().writeValueAsString(body))
            );
            try {
                return res.status();
            } finally {
                res.dispose();
            }
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize registration body", e);
        }
    }
}
