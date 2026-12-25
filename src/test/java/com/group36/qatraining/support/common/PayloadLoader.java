// Area: COMMON - fresh JSON payloads
package com.group36.qatraining.support.common;

import com.group36.qatraining.api.common.ApiClient;

import java.io.IOException;
import java.io.InputStream;

public final class PayloadLoader {
    private PayloadLoader() {
    }

    public static <T> T loadPayload(String relativePath, Class<T> targetType) {
        String resourcePath = "payloads/" + relativePath;
        try (InputStream is = PayloadLoader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Payload resource not found: " + resourcePath);
            }
            return ApiClient.mapper().readValue(is, targetType);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load payload: " + resourcePath, e);
        }
    }
}
