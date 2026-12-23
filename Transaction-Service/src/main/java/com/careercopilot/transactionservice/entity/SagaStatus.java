package com.careercopilot.transactionservice.entity;

public enum SagaStatus {
    STARTED,
    FRAUD_CHECK_PENDING,
    DEBIT_PENDING,
    CREDIT_PENDING,
    COMPENSATING,
    COMPLETED,
    COMPENSATED,
    FAILED
}
