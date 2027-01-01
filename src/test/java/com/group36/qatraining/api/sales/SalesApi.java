// Area: SAL - shared endpoint client owned by Member 4
// Coordinate with Member 4: merge these methods into their client, not a duplicate.
package com.group36.qatraining.api.sales;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;

public final class SalesApi {
    private static final String BASE = "/api/admin/sales";

    private SalesApi() {
    }

    public static ApiResult<JsonNode> create(APIRequestContext api, String token, Object body) {
        return ApiClient.request(
                api,
                ApiOptions.of("POST", BASE).token(token).body(body),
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
}
