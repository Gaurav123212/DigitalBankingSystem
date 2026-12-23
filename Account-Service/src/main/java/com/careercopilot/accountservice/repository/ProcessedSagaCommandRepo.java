package com.careercopilot.accountservice.repository;

import com.careercopilot.accountservice.entity.ProcessedSagaCommand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProcessedSagaCommandRepo extends JpaRepository<ProcessedSagaCommand, Long> {
    Optional<ProcessedSagaCommand> findBySagaIdAndCommandType(UUID sagaId, String commandType);
}
