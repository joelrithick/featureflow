package com.featureflow.flagservice.exception;

public class DuplicateFlagKeyException extends RuntimeException {
    public DuplicateFlagKeyException(String flagKey) {
        super("Feature flag key already exists: " + flagKey);
    }
}
