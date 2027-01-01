// Area: CAT - shared endpoint client owned by Member 1
// Coordinate with Member 1: merge these methods into their client, not a duplicate.
package com.group36.qatraining.api.category;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiOptions;
import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;

public final class CategoryApi {
    private static final String BASE = "/api/admin/categories";

    private CategoryApi() {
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
package com.group36.qatraining.api.category;

public class CategoryApi {
    
}
