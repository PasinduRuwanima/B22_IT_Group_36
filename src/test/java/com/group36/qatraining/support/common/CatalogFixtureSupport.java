// Area: CATALOG_REGISTRATION - isolated catalog data for scenario tests
package com.group36.qatraining.support.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.catalog_registration.CatalogRegistrationApi;
import com.group36.qatraining.api.common.ApiResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class CatalogFixtureSupport {
    private CatalogFixtureSupport() {
    }

    public static CategoryTree createCategoryTree(TestContext ctx, String mainPrefix, String subPrefix) {
        Config.requireWrites();
        AuthHelper.authenticate(ctx, "admin");
        String suffix = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String mainName = categoryName(mainPrefix, suffix);
        String subName = categoryName(subPrefix, suffix);

        long mainId = createCategory(ctx, mainName, null);
        ctx.addCleanup(() -> requireStatus(
                CatalogRegistrationApi.deleteAdminCategory(ctx.api(), ctx.admin(), mainId),
                200, "delete fixture main category"));

        long subId = createCategory(ctx, subName, mainId);
        ctx.addCleanup(() -> requireStatus(
                CatalogRegistrationApi.deleteAdminCategory(ctx.api(), ctx.admin(), subId),
                200, "delete fixture sub-category"));
        return new CategoryTree(mainId, mainName, subId, subName);
    }

    public static long createPlant(
            TestContext ctx, String name, long categoryId, double price, int quantity) {
        Config.requireWrites();
        ApiResult<JsonNode> response = CatalogRegistrationApi.createAdminPlant(
                ctx.api(), ctx.admin(), name, categoryId, price, quantity);
        requireStatus(response, 201, "create fixture plant " + name);
        long id = response.body().getData().path("id").asLong();
        assertTrue(id > 0, "Fixture plant response must include its created ID");
        ctx.addCleanup(() -> requireStatus(
                CatalogRegistrationApi.deleteAdminPlant(ctx.api(), ctx.admin(), id),
                200, "delete fixture plant " + name));
        return id;
    }

    private static long createCategory(TestContext ctx, String name, Long parentId) {
        ApiResult<JsonNode> response = CatalogRegistrationApi.createAdminCategory(
                ctx.api(), ctx.admin(), name, parentId);
        requireStatus(response, 201, "create fixture category " + name);
        long id = response.body().getData().path("id").asLong();
        assertTrue(id > 0, "Fixture category response must include its created ID");
        return id;
    }

    private static String categoryName(String prefix, String suffix) {
        if (prefix == null || prefix.length() != 2) {
            throw new IllegalArgumentException("Fixture category prefixes must contain two characters");
        }
        return prefix + suffix;
    }

    private static void requireStatus(ApiResult<JsonNode> response, int expected, String operation) {
        assertEquals(expected, response.status(),
                operation + " failed: " + response.rawBody());
    }

    public record CategoryTree(long mainId, String mainName, long subId, String subName) {
    }
}
