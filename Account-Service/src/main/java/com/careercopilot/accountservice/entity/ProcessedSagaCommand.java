package com.careercopilot.accountservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Ensures idempotent processing of Saga commands delivered via Kafka.
 * Prevents duplicate debits, credits, or refunds when messages are redelivered.
 */
@Entity
@Table(
        name = "processed_saga_commands",
        uniqueConstraints = @UniqueConstraint(columnNames = {"saga_id", "command_type"})
)
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ProcessedSagaCommand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "saga_id", nullable = false)
    private UUID sagaId;

    @Column(name = "command_type", nullable = false)
    private String commandType;

    @Column(nullable = false)
    private String status;

    private String failureReason;

    private LocalDateTime processedAt;

    @PrePersist
    protected void onCreate() {
        if (processedAt == null) {
            processedAt = LocalDateTime.now();
        }
    }
}
