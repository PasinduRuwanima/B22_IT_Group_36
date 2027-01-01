// Area: DSH - categories, plants and sales created for the Dashboard cases, with scoped cleanup
// The test database may already hold other records. The expected totals are therefore the records counted
// on the list endpoints before the scenario plus the records it creates: on an empty database they are
// exactly the numbers written in the test cases.
package com.group36.qatraining.support.users_dashboard_health;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.group36.qatraining.api.category.CategoryApi;
import com.group36.qatraining.api.common.ApiClient;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.plant.PlantApi;
import com.group36.qatraining.api.sales.SalesApi;
import com.group36.qatraining.api.users_dashboard_health.StoreFixtureApi;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.PayloadLoader;
import com.group36.qatraining.support.common.TestContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class StoreFixture {
    private static final String KEY = "users_dashboard_health.store";
    private static final int LOW_STOCK_LIMIT = 5;

    public record Totals(int mainCategories, int subCategories, int plants, int lowStock,
                         int sales, BigDecimal revenue) {
    }

    private final TestContext ctx;
    private final String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
    private final Totals before;
    private final Map<String, Integer> plantIds = new LinkedHashMap<>();
    private final Map<String, Integer> quantities = new LinkedHashMap<>();
    private int mainCategories;
    private int subCategories;
    private int lastSubCategoryId;
    private int sales;
    private BigDecimal revenue = BigDecimal.ZERO;

    private StoreFixture(TestContext ctx) {
        this.ctx = ctx;
        this.before = countLists(ctx);
    }

    public static StoreFixture start(TestContext ctx) {
        Config.requireWrites();
        StoreFixture store = new StoreFixture(ctx);
        ctx.state().put(KEY, store);
        return store;
    }

    public static StoreFixture of(TestContext ctx) {
        StoreFixture store = (StoreFixture) ctx.state().get(KEY);
        if (store == null) {
            throw new IllegalStateException("Dashboard store fixture missing");
        }
        return store;
    }

    public void addCategories(int mains, int subs) {
        int firstMainId = 0;
        for (int i = 0; i < mains; i++) {
            int id = createCategory("M" + i + suffix, null);
            firstMainId = i == 0 ? id : firstMainId;
        }
        for (int i = 0; i < subs; i++) {
            lastSubCategoryId = createCategory("S" + i + suffix, firstMainId);
        }
        mainCategories += mains;
        subCategories += subs;
    }

    public void addPlant(String label, String price, int quantity) {
        ObjectNode body = PayloadLoader.loadPayload("plant/plant.json", ObjectNode.class);
        body.put("name", label + " " + suffix)
                .put("categoryId", lastSubCategoryId)
                .put("price", new BigDecimal(price))
                .put("quantity", quantity);
        int id = createdId("Plant", PlantApi.create(ctx.api(), ctx.admin(), body));
        ctx.addCleanup(() -> requireRemoved("plant", PlantApi.remove(ctx.api(), ctx.admin(), id)));
        plantIds.put(label, id);
        quantities.put(label, quantity);
    }

    // clientToken null = sale recorded by the Admin, otherwise a purchase by that Client
    public void sell(String label, int quantity, String expectedTotal, String clientToken) {
        int plantId = plantIds.get(label);
        ApiResult<JsonNode> r = clientToken == null
                ? SalesApi.create(ctx.api(), ctx.admin(), ApiClient.mapper().createObjectNode()
                        .put("plantId", plantId).put("quantity", quantity))
                : StoreFixtureApi.purchase(ctx.api(), clientToken, plantId, quantity);
        int id = createdId("Sale", r);
        ctx.addCleanup(() -> requireRemoved("sale", SalesApi.remove(ctx.api(), ctx.admin(), id)));
        quantities.merge(label, -quantity, Integer::sum);
        sales++;
        revenue = revenue.add(new BigDecimal(expectedTotal));
    }

    public Totals expected() {
        int low = (int) quantities.values().stream().filter(q -> q < LOW_STOCK_LIMIT).count();
        return new Totals(
                before.mainCategories() + mainCategories,
                before.subCategories() + subCategories,
                before.plants() + plantIds.size(),
                before.lowStock() + low,
                before.sales() + sales,
                before.revenue().add(revenue)
        );
    }

    private static Totals countLists(TestContext ctx) {
        int mains = 0;
        int subs = 0;
        for (JsonNode category : listAll(ctx, "categories")) {
            if (category.path("parentId").isIntegralNumber()) {
                subs++;
            } else {
                mains++;
            }
        }
        List<JsonNode> plants = listAll(ctx, "plants");
        int low = (int) plants.stream().filter(p -> p.path("quantity").intValue() < LOW_STOCK_LIMIT).count();
        List<JsonNode> sales = listAll(ctx, "sales");
        BigDecimal revenue = sales.stream().map(s -> s.path("totalPrice").decimalValue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Totals(mains, subs, plants.size(), low, sales.size(), revenue);
    }

    // Reads every page of an Admin list; fails if the pages do not add up to totalElements.
    static List<JsonNode> listAll(TestContext ctx, String resource) {
        Map<Integer, JsonNode> records = new LinkedHashMap<>();
        int page = 1;
        JsonNode data;
        do {
            ApiResult<JsonNode> r = StoreFixtureApi.listPage(ctx.api(), ctx.admin(), resource, page);
            data = r.body().getData();
            if (r.status() != 200 || data == null) {
                throw new IllegalStateException("List " + resource + ": " + r.status() + " " + r.rawBody());
            }
            data.path("content").forEach(record -> records.put(record.path("id").intValue(), record));
        } while (page++ < data.path("totalPages").intValue());
        if (records.size() != data.path("totalElements").intValue()) {
            throw new IllegalStateException("List " + resource + " returned " + records.size()
                    + " different records but totalElements is " + data.path("totalElements"));
        }
        return new ArrayList<>(records.values());
    }

    private int createCategory(String name, Integer parentId) {
        ObjectNode body = PayloadLoader.loadPayload("category/category.json", ObjectNode.class);
        body.put("name", name).put("parentId", parentId);
        int id = createdId("Category", CategoryApi.create(ctx.api(), ctx.admin(), body));
        ctx.addCleanup(() -> requireRemoved("category", CategoryApi.remove(ctx.api(), ctx.admin(), id)));
        return id;
    }

    private static int createdId(String type, ApiResult<JsonNode> r) {
        if (r.status() != 201) {
            throw new IllegalStateException(type + " precondition: " + r.status() + " " + r.rawBody());
        }
        return r.body().getData().path("id").intValue();
    }

    private static void requireRemoved(String type, ApiResult<JsonNode> r) {
        if (r.status() != 200 && r.status() != 404) {
            throw new IllegalStateException("Cleanup " + type + ": " + r.status() + " " + r.rawBody());
        }
    }
}
