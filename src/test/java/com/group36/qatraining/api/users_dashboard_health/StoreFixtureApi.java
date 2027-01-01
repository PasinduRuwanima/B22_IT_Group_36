// Area: USR/DSH/HLT - Member 5 fixture calls that the shared clients do not cover yet
// Creating categories, plants and Admin sales uses the shared CategoryApi, PlantApi and SalesApi.
package com.group36.qatraining.api.users_dashboard_health;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

public final class StoreFixtureApi {
    private StoreFixtureApi() {
    }

    // resource is "categories", "plants", "sales" or "users"
    public static ApiResult<JsonNode> listPage(APIRequestContext api, String token, String resource, int page) {
        return ApiClient.request(
                api,
                ApiOptions.of("GET", "/api/admin/" + resource).token(token).query(Map.of("page", page, "size", 100)),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> purchase(APIRequestContext api, String clientToken, int plantId, int quantity) {
        return ApiClient.request(
                api,
                ApiOptions.of("POST", "/api/client/purchases").token(clientToken)
                        .body(Map.of("plantId", plantId, "quantity", quantity)),
                JsonNode.class
        );
    }

    // Sent with the X-Requested-With header that the Client App page sends, because accounts
    // registered without it cannot log in on the Task 3 build (found by Member 6).
    public static int registerClient(APIRequestContext api, Map<String, String> body) {
        String json;
        try {
            json = ApiClient.mapper().writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize registration body", e);
        }
        APIResponse res = api.post(
                "/api/client/public/auth/register",
                RequestOptions.create()
                        .setHeader("Content-Type", "application/json")
                        .setHeader("X-Requested-With", "XMLHttpRequest")
                        .setFailOnStatusCode(false)
                        .setData(json)
        );
        try {
            return res.status();
        } finally {
            res.dispose();
        }
    }
}
