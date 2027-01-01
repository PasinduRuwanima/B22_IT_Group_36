// Area: CATALOG_REGISTRATION - Member 224166P endpoint client
package com.group36.qatraining.api.catalog_registration;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;

import java.util.Map;

public final class CatalogRegistrationApi {
    private CatalogRegistrationApi() {
    }

    public static ApiResult<JsonNode> register(APIRequestContext api, Object body) {
        return ApiClient.request(api,
                ApiOptions.of("POST", "/api/client/public/auth/register").body(body),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> login(APIRequestContext api, Object body) {
        return ApiClient.request(api,
                ApiOptions.of("POST", "/api/client/public/auth/login").body(body),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> adminMainCategories(APIRequestContext api, String token) {
        return ApiClient.request(api,
                ApiOptions.of("GET", "/api/admin/categories/main").token(token),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> adminSubCategories(APIRequestContext api, String token) {
        return ApiClient.request(api,
                ApiOptions.of("GET", "/api/admin/categories/sub").token(token),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> publicCategories(APIRequestContext api) {
        return ApiClient.request(api,
                ApiOptions.of("GET", "/api/client/public/categories"),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> publicPlants(APIRequestContext api, Map<String, ?> query) {
        return ApiClient.request(api,
                ApiOptions.of("GET", "/api/client/public/plants").query(query),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> publicPlant(APIRequestContext api, long id) {
        return ApiClient.request(api,
                ApiOptions.of("GET", "/api/client/public/plants/" + id),
                JsonNode.class);
    }
}
