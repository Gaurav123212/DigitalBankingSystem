package com.careercopilot.transactionservice.dto;

public enum SagaEventType {
    // Commands sent to Account-Service (account.commands)
    DEBIT_ACCOUNT,
    CREDIT_ACCOUNT,
    REFUND_ACCOUNT,

    // Reply events received from Account-Service (transaction.events)
    ACCOUNT_DEBITED,
    ACCOUNT_DEBIT_FAILED,
    ACCOUNT_CREDITED,
    ACCOUNT_CREDIT_FAILED,
    ACCOUNT_REFUNDED,
    ACCOUNT_REFUND_FAILED,

    // Future AI Fraud Detection Service contract (fraud.commands / fraud.events)
    FRAUD_CHECK_REQUEST,
    FRAUD_APPROVED,
    FRAUD_REJECTED
}
