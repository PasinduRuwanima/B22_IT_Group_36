// Area: PUR - Member 6 endpoint client (Client purchasing and account), no assertions
package com.group36.qatraining.api.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;

import java.util.Map;

public final class PurchasingApi {
    private static final String PLANTS = "/api/client/plants";
    private static final String PURCHASES = "/api/client/purchases";
    private static final String ME = "/api/client/me";

    private PurchasingApi() {
    }

    // The path segment is passed through untouched so that scenarios can send
    // values such as "%20" or "abc" in place of a plant ID.
    public static ApiResult<JsonNode> buyInfo(APIRequestContext api, String token, String idSegment) {
        return ApiClient.request(
                api,
                ApiOptions.of("GET", PLANTS + "/" + idSegment + "/buy-info").token(token),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> purchase(APIRequestContext api, String token, Object body) {
        return ApiClient.request(
                api,
                ApiOptions.of("POST", PURCHASES).token(token).body(body),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> purchases(APIRequestContext api, String token, Map<String, ?> query) {
        return ApiClient.request(
                api,
                ApiOptions.of("GET", PURCHASES).token(token).query(query),
                JsonNode.class
        );
    }

    public static ApiResult<JsonNode> me(APIRequestContext api, String token) {
        return ApiClient.request(
                api,
                ApiOptions.of("GET", ME).token(token),
                JsonNode.class
        );
    }
}
