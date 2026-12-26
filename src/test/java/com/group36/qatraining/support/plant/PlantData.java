// Area: PLT - isolated data, raw JSON and scoped cleanup
package com.group36.qatraining.support.plant;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.group36.qatraining.api.category.CategoryApi;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.plant.PlantApi;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.PayloadLoader;
import com.group36.qatraining.support.common.TestContext;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PlantData {
    private PlantData() {
    }

    public static class Fixture {
        public final String prefix;
        public final int categoryId;
        public final String categoryName;
        public JsonNode plant;
        public final List<String> names = new ArrayList<>();
        public final Set<Integer> tracked = new LinkedHashSet<>();

        public Fixture(String prefix, int categoryId, String categoryName) {
            this.prefix = prefix;
            this.categoryId = categoryId;
            this.categoryName = categoryName;
        }
    }

    public static Fixture fixture(TestContext ctx) {
        Fixture f = (Fixture) ctx.state().get("plant.fixture");
        if (f == null) {
            throw new IllegalStateException("Plant fixture missing");
        }
        return f;
    }

    public static JsonNode dataOf(ApiResult<JsonNode> r) {
        JsonNode data = r.body().getData();
        return data != null ? data : MissingNode.getInstance();
    }

    public static JsonNode parseJson(String text) {
        try {
            return ApiClient.mapper().readTree(text);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON: " + text, e);
        }
    }

    public static String stringify(Object value) {
        try {
            return ApiClient.mapper().writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot serialize JSON", e);
        }
    }

    private static void removePlant(TestContext ctx, int id) {
        ApiResult<JsonNode> r = PlantApi.remove(ctx.api(), ctx.admin(), id);
        if (!Set.of(200, 404).contains(r.status())) {
            throw new IllegalStateException("Plant cleanup " + id + ": " + r.status());
        }
    }

    private static int category(TestContext ctx, String name, Integer parentId) {
        ObjectNode body = PayloadLoader.loadPayload("category/category.json", ObjectNode.class);
        body.put("name", name);
        if (parentId == null) {
            body.putNull("parentId");
        } else {
            body.put("parentId", parentId.intValue());
        }
        ApiResult<JsonNode> r = CategoryApi.create(ctx.api(), ctx.admin(), body);
        JsonNode idNode = dataOf(r).path("id");
        if (r.status() != 201 || !idNode.isIntegralNumber() || !idNode.canConvertToInt()) {
            throw new IllegalStateException("Category precondition: " + r.status() + " " + r.rawBody());
        }
        int id = idNode.intValue();
        ctx.addCleanup(() -> {
            ApiResult<JsonNode> d = CategoryApi.remove(ctx.api(), ctx.admin(), id);
            if (!Set.of(200, 404).contains(d.status())) {
                throw new IllegalStateException("Category cleanup: " + d.status());
            }
        });
        return id;
    }

    public static void setupFixture(TestContext ctx) {
        Config.requireWrites();
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 7);
        int parent = category(ctx, "M" + suffix, null);
        String categoryName = "S" + suffix;
        int categoryId = category(ctx, categoryName, parent);
        Fixture f = new Fixture("P" + suffix, categoryId, categoryName);
        ctx.state().put("plant.fixture", f);
        // LIFO: delete only this fixture's plants before its two categories.
        ctx.addCleanup(() -> {
            Set<Integer> ids = new LinkedHashSet<>(f.tracked);
            ApiResult<JsonNode> r = PlantApi.list(ctx.api(), ctx.admin(), Map.of("search", f.prefix, "size", 100));
            JsonNode content = dataOf(r).path("content");
            if (r.status() != 200 || !content.isArray()) {
                throw new IllegalStateException("Cannot find fixture for cleanup");
            }
            for (JsonNode p : content) {
                if (p.path("name").asText().startsWith(f.prefix)
                        && p.path("categoryId").asInt(-1) == f.categoryId) {
                    ids.add(p.path("id").intValue());
                }
            }
            for (int id : ids) {
                removePlant(ctx, id);
            }
        });
    }

    public static ObjectNode payload(TestContext ctx, String name) {
        return payload(ctx, name, 12.50, 5);
    }

    public static ObjectNode payload(TestContext ctx, String name, double price, int quantity) {
        ObjectNode body = PayloadLoader.loadPayload("plant/plant.json", ObjectNode.class);
        body.put("name", name)
                .put("categoryId", fixture(ctx).categoryId)
                .put("price", price)
                .put("quantity", quantity);
        return body;
    }

    // Keep 0.00, -0 and JSON strings exactly as written in the case.
    public static String rawField(ObjectNode body, String field, String raw) {
        if (!Set.of("price", "quantity", "name").contains(field)) {
            throw new IllegalArgumentException("Unknown field: " + field);
        }
        parseJson(raw); // syntax guard; do not coerce the parsed value
        ObjectNode copy = body.deepCopy();
        copy.put(field, "__RAW_FIELD__");
        return stringify(copy).replace("\"__RAW_FIELD__\"", raw);
    }

    public static void track(TestContext ctx, ApiResult<JsonNode> r) {
        JsonNode id = dataOf(r).path("id");
        if (r.status() == 201 && id.isIntegralNumber() && id.canConvertToInt()) {
            fixture(ctx).tracked.add(id.intValue());
        }
    }

    public static JsonNode seedPlant(TestContext ctx, String name) {
        return seedPlant(ctx, name, 5);
    }

    public static JsonNode seedPlant(TestContext ctx, String name, int quantity) {
        ApiResult<JsonNode> r = PlantApi.create(ctx.api(), ctx.admin(), payload(ctx, name, 12.50, quantity));
        track(ctx, r);
        JsonNode data = dataOf(r);
        if (r.status() != 201 || !data.isObject()) {
            throw new IllegalStateException("Plant precondition: " + r.status() + " " + r.rawBody());
        }
        return data;
    }

    public static List<JsonNode> matching(TestContext ctx, String search) {
        ApiResult<JsonNode> r = PlantApi.list(ctx.api(), ctx.admin(), Map.of(
                "search", search,
                "size", 100,
                "sortBy", "name",
                "sortDir", "asc"
        ));
        JsonNode content = dataOf(r).path("content");
        if (r.status() != 200 || !content.isArray()) {
            throw new IllegalStateException("Follow-up list: " + r.status() + " " + r.rawBody());
        }
        List<JsonNode> plants = new ArrayList<>();
        content.forEach(plants::add);
        return plants;
    }
}
