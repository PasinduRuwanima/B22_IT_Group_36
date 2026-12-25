// Area: COMMON - one TestContext (World) per scenario via PicoContainer
package com.group36.qatraining.support.common;

import com.group36.qatraining.api.common.ApiResult;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestContext {
    private APIRequestContext api;
    private BrowserContext browserContext;
    private Page page;
    private String adminToken;
    private String clientToken;
    private ApiResult<?> lastResponse;
    private final Map<String, Object> state = new HashMap<>();
    private final List<Runnable> cleanup = new ArrayList<>();

    public APIRequestContext api() {
        if (api == null) {
            throw new IllegalStateException("APIRequestContext is not initialized");
        }
        return api;
    }

    public boolean hasApi() {
        return api != null;
    }

    public void setApi(APIRequestContext api) {
        this.api = api;
    }

    public BrowserContext browserContext() {
        return browserContext;
    }

    public void setBrowserContext(BrowserContext browserContext) {
        this.browserContext = browserContext;
    }

    public Page page() {
        return page;
    }

    public Page ui() {
        if (page == null) {
            throw new IllegalStateException("Tag the scenario @ui");
        }
        return page;
    }

    public void setPage(Page page) {
        this.page = page;
    }

    public String admin() {
        if (adminToken == null || adminToken.isEmpty()) {
            throw new IllegalStateException("Authenticate admin first");
        }
        return adminToken;
    }

    public void setAdminToken(String adminToken) {
        this.adminToken = adminToken;
    }

    public String client() {
        if (clientToken == null || clientToken.isEmpty()) {
            throw new IllegalStateException("Authenticate client first");
        }
        return clientToken;
    }

    public void setClientToken(String clientToken) {
        this.clientToken = clientToken;
    }

    public void setLastResponse(ApiResult<?> lastResponse) {
        this.lastResponse = lastResponse;
    }

    @SuppressWarnings("unchecked")
    public <T> ApiResult<T> response() {
        if (lastResponse == null) {
            throw new IllegalStateException("No captured response");
        }
        return (ApiResult<T>) lastResponse;
    }

    public Map<String, Object> state() {
        return state;
    }

    public List<Runnable> cleanup() {
        return cleanup;
    }

    public void addCleanup(Runnable task) {
        cleanup.add(task);
    }
}
