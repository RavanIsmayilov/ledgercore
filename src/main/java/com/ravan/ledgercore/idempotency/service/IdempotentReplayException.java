package com.ravan.ledgercore.idempotency.service;

import java.util.Map;

public class IdempotentReplayException extends RuntimeException {

    private final Map<String, Object> responseBody;
    private final int responseStatus;

    public IdempotentReplayException(Map<String, Object> responseBody, int responseStatus) {
        super("Idempotent replay");
        this.responseBody = responseBody;
        this.responseStatus = responseStatus;
    }

    public Map<String, Object> getResponseBody() {
        return responseBody;
    }

    public int getResponseStatus() {
        return responseStatus;
    }
}
