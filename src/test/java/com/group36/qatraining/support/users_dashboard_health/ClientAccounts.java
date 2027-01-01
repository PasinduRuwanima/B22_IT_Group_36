// Area: USR - Client accounts used by the test cases
// The app has no "delete user" feature, so accounts are registered once with the fixed names from the
// test cases and reused on later runs. Only their status changes, and it is put back after each scenario.
package com.group36.qatraining.support.users_dashboard_health;

import com.fasterxml.jackson.databind.JsonNode;
import com.group36.qatraining.api.common.ApiResult;
import com.group36.qatraining.api.common.AuthApi;
import com.group36.qatraining.api.common.LoginData;
import com.group36.qatraining.api.users_dashboard_health.StoreFixtureApi;
import com.group36.qatraining.api.users_dashboard_health.UsersDashboardHealthApi;
import com.group36.qatraining.support.common.Config;
import com.group36.qatraining.support.common.TestContext;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ClientAccounts {
    private ClientAccounts() {
    }

    public record Account(String username, String fullName, String email, String password, String status) {
    }

    // Registration order matters: the default sort cases expect "user" oldest and "ruwan_88" newest.
    // "user" is created by the application on its first start.
    public static final List<Account> STANDARD = List.of(
            new Account("user", "Test Client", "user@qatraining.local", null, "ACTIVE"),
            new Account("kasun_dev", "Kasun Perera", "kasun.dev@mail.com", "Kasun@123", "ACTIVE"),
            new Account("nimali_qa", "Nimali Silva", "nimali.qa@mail.com", "Nimali@123", "ACTIVE"),
            new Account("ruwan_88", "Ruwan Jayasinghe", "ruwan88@mail.com", "Ruwan@123", "INACTIVE")
    );

    public static final List<Account> UNDERSCORE_SEARCH = List.of(
            new Account("sam_01", "Sam One", "sam01@mail.com", "Sam@12345", "ACTIVE"),
            new Account("samx01", "Sam Two", "samx01@mail.com", "Sam@12345", "ACTIVE")
    );

    public static List<Account> paging() {
        List<Account> accounts = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            String username = String.format(Locale.ROOT, "pg_user%02d", i);
            accounts.add(new Account(username, "Paging Client", username + "@mail.com", "Paging@123", "ACTIVE"));
        }
        return accounts;
    }

    // Registers the missing accounts in the given order, sets their statuses, and restores them afterwards.
    public static void ensure(TestContext ctx, List<Account> accounts) {
        Config.requireWrites();
        ctx.addCleanup(() -> setStatuses(ctx, accounts));
        Map<String, JsonNode> existing = byUsername(ctx);
        for (Account account : accounts) {
            if (existing.containsKey(account.username())) {
                continue;
            }
            if (account.password() == null) {
                throw new IllegalStateException("Default account missing: " + account.username());
            }
            Map<String, String> body = new LinkedHashMap<>();
            body.put("fullName", account.fullName());
            body.put("email", account.email());
            body.put("username", account.username());
            body.put("password", account.password());
            body.put("confirmPassword", account.password());
            int status = StoreFixtureApi.registerClient(ctx.api(), body);
            if (status != 201) {
                throw new IllegalStateException("Register " + account.username() + ": HTTP " + status);
            }
        }
        setStatuses(ctx, accounts);
        requireRegistrationOrder(ctx, accounts);
    }

    private static void setStatuses(TestContext ctx, List<Account> accounts) {
        Map<String, JsonNode> users = byUsername(ctx);
        for (Account account : accounts) {
            JsonNode user = users.get(account.username());
            if (user == null || account.status().equals(user.path("status").asText())) {
                continue;
            }
            String action = "ACTIVE".equals(account.status()) ? "activate" : "deactivate";
            ApiResult<JsonNode> r = UsersDashboardHealthApi.changeStatus(
                    ctx.api(), ctx.admin(), user.path("id").intValue(), action);
            if (r.status() != 200) {
                throw new IllegalStateException(action + " " + account.username() + ": " + r.rawBody());
            }
        }
    }

    private static void requireRegistrationOrder(TestContext ctx, List<Account> accounts) {
        Map<String, JsonNode> users = byUsername(ctx);
        Instant previous = Instant.MIN;
        for (Account account : accounts) {
            Instant registered = registeredAt(users.get(account.username()));
            if (registered.isBefore(previous)) {
                throw new IllegalStateException(account.username() + " was registered out of order; "
                        + "reset the disposable test database so the tests can register the accounts themselves");
            }
            previous = registered;
        }
    }

    // Every Client account, in the default order of SRS 6.6.1: newest first, ties by ID.
    public static List<JsonNode> allClients(TestContext ctx) {
        List<JsonNode> clients = new ArrayList<>();
        for (JsonNode user : StoreFixture.listAll(ctx, "users")) {
            if ("CLIENT".equals(user.path("role").asText())) {
                clients.add(user);
            }
        }
        clients.sort(Comparator.comparing(ClientAccounts::registeredAt).reversed()
                .thenComparing(user -> user.path("id").intValue()));
        return clients;
    }

    public static List<JsonNode> withStatus(List<JsonNode> users, String status) {
        return users.stream().filter(u -> status.equals(u.path("status").asText())).toList();
    }

    public static List<JsonNode> matching(List<JsonNode> users, String search) {
        String term = search.toLowerCase(Locale.ROOT);
        return users.stream()
                .filter(u -> u.path("username").asText().toLowerCase(Locale.ROOT).contains(term)
                        || u.path("email").asText().toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }

    public static List<String> usernames(List<JsonNode> users) {
        return users.stream().map(u -> u.path("username").asText()).toList();
    }

    public static JsonNode find(TestContext ctx, String username) {
        JsonNode user = byUsername(ctx).get(username);
        if (user == null) {
            throw new IllegalStateException("Client account not found: " + username);
        }
        return user;
    }

    public static Account account(String username) {
        return STANDARD.stream().filter(a -> a.username().equals(username)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Not a standard test account: " + username));
    }

    public static String login(TestContext ctx, String username) {
        ApiResult<LoginData> r = AuthApi.login(ctx.api(), "client", username, account(username).password());
        if (r.status() != 200) {
            throw new IllegalStateException("Client login " + username + ": " + r.rawBody());
        }
        return r.body().getData().getToken();
    }

    public static Instant registeredAt(JsonNode user) {
        return Instant.parse(user.path("registeredAt").asText());
    }

    private static Map<String, JsonNode> byUsername(TestContext ctx) {
        Map<String, JsonNode> users = new LinkedHashMap<>();
        for (JsonNode user : allClients(ctx)) {
            users.put(user.path("username").asText(), user);
        }
        return users;
    }
}
