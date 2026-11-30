package pl.nbd.infrastructure.cassandra.entity.operation;

import com.datastax.oss.driver.api.mapper.annotations.Entity;
import com.datastax.oss.driver.api.mapper.annotations.CqlName;
import com.datastax.oss.driver.api.mapper.annotations.PartitionKey;
import com.datastax.oss.driver.api.mapper.annotations.NamingStrategy;
import static com.datastax.oss.driver.api.mapper.entity.naming.NamingConvention.SNAKE_CASE_INSENSITIVE;
import java.util.UUID;
import java.time.Instant;
import java.math.BigDecimal;

@Entity
@CqlName("operations_by_id")
@NamingStrategy(convention = SNAKE_CASE_INSENSITIVE)
public class OperationByIdEntity implements OperationData {
    @PartitionKey
    private UUID operationId;
    private Instant occurredAt;
    private BigDecimal amount;
    private String operationType;
    private UUID sourceAccountId;
    private UUID targetAccountId;
    private UUID operationAccountId;
    private String atmId;
    private String interestMonth;

    public OperationByIdEntity() {
    }

    public OperationByIdEntity(
        UUID operationId,
        Instant occurredAt,
        BigDecimal amount,
        String operationType,
        UUID sourceAccountId,
        UUID targetAccountId,
        UUID operationAccountId,
        String atmId,
        String interestMonth
    ) {
        this.operationId = operationId;
        this.occurredAt = occurredAt;
        this.amount = amount;
        this.operationType = operationType;
        this.sourceAccountId = sourceAccountId;
        this.targetAccountId = targetAccountId;
        this.operationAccountId = operationAccountId;
        this.atmId = atmId;
        this.interestMonth = interestMonth;
    }

    public UUID getOperationId() {
        return operationId;
    }

    public void setOperationId(UUID operationId) {
        this.operationId = operationId;
    }


    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }


    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }


    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }


    public UUID getSourceAccountId() {
        return sourceAccountId;
    }

    public void setSourceAccountId(UUID sourceAccountId) {
        this.sourceAccountId = sourceAccountId;
    }


    public UUID getTargetAccountId() {
        return targetAccountId;
    }

    public void setTargetAccountId(UUID targetAccountId) {
        this.targetAccountId = targetAccountId;
    }


    public UUID getOperationAccountId() {
        return operationAccountId;
    }

    public void setOperationAccountId(UUID operationAccountId) {
        this.operationAccountId = operationAccountId;
    }


    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }


    public String getInterestMonth() {
        return interestMonth;
    }

    public void setInterestMonth(String interestMonth) {
        this.interestMonth = interestMonth;
    }

}
