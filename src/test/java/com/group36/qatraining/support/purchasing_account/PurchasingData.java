// Area: PUR - scenario-owned fixture: unique categories and plants, removed after each scenario
package com.group36.qatraining.support.purchasing_account;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.group36.qatraining.api.category.CategoryApi;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.common.AuthApi;
import com.group36.qatraining.api.common.LoginData;
import com.group36.qatraining.api.plant.PlantApi;
import com.group36.qatraining.api.purchasing_account.FixtureApi;
import com.group36.qatraining.support.common.AuthHelper;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.PayloadLoader;
import com.group36.qatraining.support.common.TestContext;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class PurchasingData {
    private static final String KEY = "pur.fixture";
    private static final String SECOND_CLIENT_TOKEN = "pur.secondClientToken";

    // Test-only account that never buys anything: used to prove purchase lists are not shared.
    public static final String SECOND_USER = "m6auto_b";
    public static final String SECOND_PASSWORD = "Test@1234";

    private PurchasingData() {
    }

    public static final class Fixture {
        public String prefix;
        public int mainCategoryId;
        public int subCategoryId;
        // label -> plant JSON (id, name, price, quantity)
        public final Map<String, JsonNode> plants = new LinkedHashMap<>();
    }

    public static Fixture fixture(TestContext ctx) {
        Fixture f = (Fixture) ctx.state().get(KEY);
        if (f == null) {
            throw new IllegalStateException("Add the step: a purchasing fixture exists");
        }
        return f;
    }

    // Category names allow 3-10 characters and plant names 3-25, so the unique prefix stays short.
    public static void setup(TestContext ctx) {
        Config.requireWrites();
        AuthHelper.authenticate(ctx, "admin");

        Fixture f = new Fixture();
        f.prefix = "M6" + Long.toString(ThreadLocalRandom.current().nextLong(36L * 36 * 36 * 36 * 36), 36)
                .toLowerCase(Locale.ROOT);
        ctx.state().put(KEY, f);
        ctx.addCleanup(() -> cleanup(ctx, f));

        ApiResult<JsonNode> main = CategoryApi.create(ctx.api(), ctx.admin(), category(f.prefix + "M", null));
        assertEquals(201, main.status(), "fixture main category; body: " + main.rawBody());
        f.mainCategoryId = main.body().getData().path("id").intValue();

        ApiResult<JsonNode> sub = CategoryApi.create(ctx.api(), ctx.admin(), category(f.prefix + "S", f.mainCategoryId));
        assertEquals(201, sub.status(), "fixture sub-category; body: " + sub.rawBody());
        f.subCategoryId = sub.body().getData().path("id").intValue();
    }

    public static JsonNode seedPlant(TestContext ctx, String label, double price, int stock) {
        Fixture f = fixture(ctx);
        String name = f.prefix + " " + label;
        ObjectNode body = PayloadLoader.loadPayload("plant/plant.json", ObjectNode.class);
        body.put("name", name);
        body.put("categoryId", f.subCategoryId);
        body.put("price", price);
        body.put("quantity", stock);
        ApiResult<JsonNode> r = PlantApi.create(ctx.api(), ctx.admin(), body);
        assertEquals(201, r.status(), "fixture plant " + name + "; body: " + r.rawBody());
        JsonNode plant = r.body().getData();
        f.plants.put(label, plant);
        return plant;
    }

    private static ObjectNode category(String name, Integer parentId) {
        ObjectNode body = PayloadLoader.loadPayload("category/category.json", ObjectNode.class);
        body.put("name", name);
        if (parentId == null) {
            body.putNull("parentId");
        } else {
            body.put("parentId", parentId);
        }
        return body;
    }

    public static JsonNode plant(TestContext ctx, String label) {
        JsonNode plant = fixture(ctx).plants.get(label);
        if (plant == null) {
            throw new IllegalStateException("No fixture plant labelled '" + label + "'");
        }
        return plant;
    }

    public static String plantName(TestContext ctx, String label) {
        return plant(ctx, label).path("name").asText();
    }

    public static int plantId(TestContext ctx, String label) {
        return plant(ctx, label).path("id").intValue();
    }

    // Logs in the second Client, registering the account first if it does not exist yet.
    public static String secondClientToken(TestContext ctx) {
        Object cached = ctx.state().get(SECOND_CLIENT_TOKEN);
        if (cached != null) {
            return (String) cached;
        }
        ApiResult<LoginData> login = AuthApi.login(ctx.api(), "client", SECOND_USER, SECOND_PASSWORD);
        if (login.status() != 200) {
            int registered = FixtureApi.registerClient(
                    ctx.api(), SECOND_USER, "Purchasing Auto B", SECOND_USER + "@example.com", SECOND_PASSWORD);
            assertEquals(201, registered, "register the second test client");
            login = AuthApi.login(ctx.api(), "client", SECOND_USER, SECOND_PASSWORD);
        }
        assertEquals(200, login.status(), "second client login; body: " + login.rawBody());
        String token = login.body().getData().getToken();
        ctx.state().put(SECOND_CLIENT_TOKEN, token);
        return token;
    }

    // Removes only what this scenario created, in reverse dependency order:
    // sales of its plants, the plants, then the sub-category and the main category.
    private static void cleanup(TestContext ctx, Fixture f) {
        String token = ctx.admin();
        StringBuilder problems = new StringBuilder();

        for (JsonNode plant : f.plants.values()) {
            String name = plant.path("name").asText();
            ApiResult<JsonNode> sales = FixtureApi.listSales(ctx.api(), token, name);
            for (JsonNode sale : sales.body().getData().path("content")) {
                if (name.equals(sale.path("plantName").asText())) {
                    ApiResult<JsonNode> d = FixtureApi.deleteSale(ctx.api(), token, sale.path("id").intValue());
                    if (d.status() != 200) {
                        problems.append("sale ").append(sale.path("id")).append(" -> ").append(d.status()).append("; ");
                    }
                }
            }
            ApiResult<JsonNode> d = PlantApi.remove(ctx.api(), token, plant.path("id").intValue());
            if (d.status() != 200) {
                problems.append("plant ").append(name).append(" -> ").append(d.status()).append("; ");
            }
        }
        if (f.subCategoryId != 0) {
            ApiResult<JsonNode> d = CategoryApi.remove(ctx.api(), token, f.subCategoryId);
            if (d.status() != 200) {
                problems.append("sub-category -> ").append(d.status()).append("; ");
            }
        }
        if (f.mainCategoryId != 0) {
            ApiResult<JsonNode> d = CategoryApi.remove(ctx.api(), token, f.mainCategoryId);
            if (d.status() != 200) {
                problems.append("main category -> ").append(d.status()).append("; ");
            }
        }
        if (problems.length() > 0) {
            throw new IllegalStateException("Fixture cleanup incomplete: " + problems);
        }
    }
}
