package com.careercopilot.transactionservice.repository;

import com.careercopilot.transactionservice.entity.TransactionSagaState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SagaStateRepository extends JpaRepository<TransactionSagaState, UUID> {
    Optional<TransactionSagaState> findByTransactionUUID(UUID transactionUUID);
}
