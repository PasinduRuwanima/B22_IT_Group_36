// Area: CATALOG_REGISTRATION - Member 224166P endpoint client
package com.group36.qatraining.api.catalog_registration;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;

import java.util.LinkedHashMap;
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

    public static ApiResult<JsonNode> createAdminCategory(
            APIRequestContext api, String token, String name, Long parentId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return ApiClient.request(api,
                ApiOptions.of("POST", "/api/admin/categories").token(token).body(body),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> deleteAdminCategory(
            APIRequestContext api, String token, long id) {
        return ApiClient.request(api,
                ApiOptions.of("DELETE", "/api/admin/categories/" + id).token(token),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> createAdminPlant(
            APIRequestContext api, String token, String name, long categoryId,
            double price, int quantity) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryId);
        body.put("price", price);
        body.put("quantity", quantity);
        return ApiClient.request(api,
                ApiOptions.of("POST", "/api/admin/plants").token(token).body(body),
                JsonNode.class);
    }

    public static ApiResult<JsonNode> deleteAdminPlant(
            APIRequestContext api, String token, long id) {
        return ApiClient.request(api,
                ApiOptions.of("DELETE", "/api/admin/plants/" + id).token(token),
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
