package com.careercopilot.transactionservice.entity;

public enum TransactionStatus {
    PENDING,
    COMPLETED,
    FAILED,
    COMPENSATED,
    FRAUD_REJECTED
}