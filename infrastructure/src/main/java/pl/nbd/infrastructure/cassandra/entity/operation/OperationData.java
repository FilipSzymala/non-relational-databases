package pl.nbd.infrastructure.cassandra.entity.operation;

import java.util.UUID;
import java.time.Instant;
import java.math.BigDecimal;

public interface OperationData {
    UUID getOperationId();
    Instant getOccurredAt();
    BigDecimal getAmount();
    String getOperationType();
    UUID getSourceAccountId();
    UUID getTargetAccountId();
    UUID getOperationAccountId();
    String getAtmId();
    String getInterestMonth();
}
