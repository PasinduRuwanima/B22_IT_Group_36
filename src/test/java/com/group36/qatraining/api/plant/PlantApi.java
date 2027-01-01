// Area: PLT - Member 3 endpoint client
package com.group36.qatraining.api.plant;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;

import java.util.Map;

public final class PlantApi {
    private static final String BASE = "/api/admin/plants";

    private PlantApi() {
    }

    // JSON responses retain id, name, categoryId, price, quantity, lowStock;
    // list responses retain content and totalElements. No coercion in the client.
    public static ApiResult<JsonNode> create(APIRequestContext api, String token, Object body) {
        return ApiClient.request(
                api,
                ApiOptions.of("POST", BASE).token(token).body(body),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> getById(APIRequestContext api, String token, int id) {
        return ApiClient.request(
                api,
                ApiOptions.of("GET", BASE + "/" + id).token(token),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> update(APIRequestContext api, String token, int id, Object body) {
        return ApiClient.request(
                api,
                ApiOptions.of("PUT", BASE + "/" + id).token(token).body(body),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> remove(APIRequestContext api, String token, int id) {
        return ApiClient.request(
                api,
                ApiOptions.of("DELETE", BASE + "/" + id).token(token),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> list(APIRequestContext api, String token, Map<String, ?> query) {
        return ApiClient.request(
                api,
                ApiOptions.of("GET", BASE).token(token).query(query),
                JsonNode.class
        );
    }
}
