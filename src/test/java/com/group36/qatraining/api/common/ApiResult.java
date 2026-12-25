// Area: COMMON - captured HTTP status and parsed response body
package com.group36.qatraining.api.common;

public record ApiResult<T>(int status, ApiBody<T> body, String rawBody) {
}
