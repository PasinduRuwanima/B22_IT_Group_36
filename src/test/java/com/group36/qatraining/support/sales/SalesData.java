// Area: SAL - isolated sales data and scoped cleanup
package com.group36.qatraining.support.sales;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.group36.qatraining.api.category.CategoryApi;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.plant.PlantApi;
import com.group36.qatraining.api.sales.SalesApi;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.PayloadLoader;
import com.group36.qatraining.support.common.TestContext;

import java.util.Set;
import java.util.UUID;

public final class SalesData {
    private static final String KEY = "sales.fixture";

    private SalesData() {
    }

    public record Fixture(String plantName, int plantId) {
    }

    public static Fixture fixture(TestContext ctx) {
        Fixture f = (Fixture) ctx.state().get(KEY);
        if (f == null) {
            throw new IllegalStateException("Sales fixture missing");
        }
        return f;
    }

    // Cleanup runs LIFO: sales, then the plant, then the subcategory, then the main category.
    public static void setupFixture(TestContext ctx) {
        Config.requireWrites();
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 7);
        int mainId = createCategory(ctx, "M" + suffix, null);
        int subId = createCategory(ctx, "S" + suffix, mainId);

        String plantName = "P" + suffix;
        ObjectNode body = PayloadLoader.loadPayload("plant/plant.json", ObjectNode.class);
        body.put("name", plantName).put("categoryId", subId).put("quantity", 100);
        int plantId = createdId(PlantApi.create(ctx.api(), ctx.admin(), body), "Plant");
        ctx.addCleanup(() -> expectGone(PlantApi.remove(ctx.api(), ctx.admin(), plantId), "Plant " + plantId));

        ctx.state().put(KEY, new Fixture(plantName, plantId));
    }

    public static ObjectNode salePayload(int plantId) {
        ObjectNode body = PayloadLoader.loadPayload("sales/sale.json", ObjectNode.class);
        body.put("plantId", plantId);
        return body;
    }

    public static void seedSale(TestContext ctx) {
        ApiResult<JsonNode> r = SalesApi.create(ctx.api(), ctx.admin(), salePayload(fixture(ctx).plantId()));
        createdId(r, "Sale");
        trackSale(ctx, r);
    }

    // Also covers an unexpected 201 from a request that should have been rejected.
    public static void trackSale(TestContext ctx, ApiResult<JsonNode> r) {
        JsonNode data = r.body().getData();
        if (r.status() == 201 && data != null && data.path("id").canConvertToInt()) {
            int saleId = data.path("id").intValue();
            ctx.addCleanup(() -> expectGone(SalesApi.remove(ctx.api(), ctx.admin(), saleId), "Sale " + saleId));
        }
    }

    private static int createCategory(TestContext ctx, String name, Integer parentId) {
        ObjectNode body = PayloadLoader.loadPayload("category/category.json", ObjectNode.class);
        body.put("name", name);
        if (parentId != null) {
            body.put("parentId", parentId.intValue());
        }
        int id = createdId(CategoryApi.create(ctx.api(), ctx.admin(), body), "Category");
        ctx.addCleanup(() -> expectGone(CategoryApi.remove(ctx.api(), ctx.admin(), id), "Category " + id));
        return id;
    }

    private static int createdId(ApiResult<JsonNode> r, String what) {
        JsonNode data = r.body().getData();
        if (r.status() != 201 || data == null || !data.path("id").canConvertToInt()) {
            throw new IllegalStateException(what + " precondition: " + r.status() + " " + r.rawBody());
        }
        return data.path("id").intValue();
    }

    private static void expectGone(ApiResult<JsonNode> r, String what) {
        if (!Set.of(200, 404).contains(r.status())) {
            throw new IllegalStateException(what + " cleanup: " + r.status() + " " + r.rawBody());
        }
    }
}
