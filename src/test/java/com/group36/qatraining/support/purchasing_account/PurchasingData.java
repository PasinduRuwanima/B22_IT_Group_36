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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class PurchasingData {
    private static final String KEY = "pur.fixture";
    private static final String SECOND_CLIENT_LOGIN = "pur.secondClientLogin";
    private static final String CLIENT_PURCHASES = "pur.clientPurchases";
    private static final String SECOND_CLIENT_PURCHASES = "pur.secondClientPurchases";

    // Test-only account with no purchases between scenarios: anything it buys is removed by the
    // fixture cleanup. Used to prove purchase lists are not shared.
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
    public static LoginData secondClientLogin(TestContext ctx) {
        LoginData cached = (LoginData) ctx.state().get(SECOND_CLIENT_LOGIN);
        if (cached != null) {
            return cached;
        }
        ApiResult<LoginData> login = AuthApi.login(ctx.api(), "client", SECOND_USER, SECOND_PASSWORD);
        if (login.status() != 200) {
            int registered = FixtureApi.registerClient(
                    ctx.api(), SECOND_USER, "Purchasing Auto B", SECOND_USER + "@example.com", SECOND_PASSWORD);
            assertEquals(201, registered, "register the second test client");
            login = AuthApi.login(ctx.api(), "client", SECOND_USER, SECOND_PASSWORD);
        }
        assertEquals(200, login.status(), "second client login; body: " + login.rawBody());
        ctx.state().put(SECOND_CLIENT_LOGIN, login.body().getData());
        return login.body().getData();
    }

    public static String secondClientToken(TestContext ctx) {
        return secondClientLogin(ctx).getToken();
    }

    public static ObjectNode purchaseBody(TestContext ctx, String label) {
        ObjectNode body = PayloadLoader.loadPayload("purchasing-account/purchase.json", ObjectNode.class);
        body.put("plantId", plantId(ctx, label));
        return body;
    }

    // Purchase IDs created in this scenario, oldest first.
    public static List<Integer> clientPurchases(TestContext ctx) {
        return ids(ctx, CLIENT_PURCHASES);
    }

    public static List<Integer> secondClientPurchases(TestContext ctx) {
        return ids(ctx, SECOND_CLIENT_PURCHASES);
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> ids(TestContext ctx, String key) {
        return (List<Integer>) ctx.state().computeIfAbsent(key, k -> new ArrayList<Integer>());
    }

    // Sales recorded for one fixture plant, as the Admin sees them.
    public static List<JsonNode> salesOf(TestContext ctx, String plantName) {
        ApiResult<JsonNode> r = FixtureApi.listSales(ctx.api(), ctx.admin(), plantName);
        if (r.status() != 200) {
            throw new IllegalStateException("Sales list failed: HTTP " + r.status() + " " + r.rawBody());
        }
        List<JsonNode> sales = new ArrayList<>();
        for (JsonNode sale : r.body().getData().path("content")) {
            if (plantName.equals(sale.path("plantName").asText())) {
                sales.add(sale);
            }
        }
        return sales;
    }

    // Removes only what this scenario created, in reverse dependency order:
    // sales of its plants, the plants, then the sub-category and the main category.
    private static void cleanup(TestContext ctx, Fixture f) {
        String token = ctx.admin();
        StringBuilder problems = new StringBuilder();

        for (JsonNode plant : f.plants.values()) {
            String name = plant.path("name").asText();
            for (JsonNode sale : salesOf(ctx, name)) {
                ApiResult<JsonNode> d = FixtureApi.deleteSale(ctx.api(), token, sale.path("id").intValue());
                if (d.status() != 200) {
                    problems.append("sale ").append(sale.path("id")).append(" -> ").append(d.status()).append("; ");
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
