package pl.nbd.infrastructure.cassandra.entity.operation;

import com.datastax.oss.driver.api.mapper.annotations.Entity;
import com.datastax.oss.driver.api.mapper.annotations.CqlName;
import com.datastax.oss.driver.api.mapper.annotations.PartitionKey;
import com.datastax.oss.driver.api.mapper.annotations.NamingStrategy;
import static com.datastax.oss.driver.api.mapper.entity.naming.NamingConvention.SNAKE_CASE_INSENSITIVE;
import com.datastax.oss.driver.api.mapper.annotations.ClusteringColumn;
import java.util.UUID;
import java.time.Instant;
import java.math.BigDecimal;

@Entity
@CqlName("operations_by_account")
@NamingStrategy(convention = SNAKE_CASE_INSENSITIVE)
public class OperationByAccountEntity implements OperationData {
    @PartitionKey
    private UUID accountId;
    @ClusteringColumn(1)
    private UUID operationId;
    @ClusteringColumn(0)
    private Instant occurredAt;
    private BigDecimal amount;
    private String operationType;
    private UUID sourceAccountId;
    private UUID targetAccountId;
    private UUID operationAccountId;
    private String atmId;
    private String interestMonth;

    public OperationByAccountEntity() {
    }

    public OperationByAccountEntity(
        UUID accountId,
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
        this.accountId = accountId;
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

    public UUID getAccountId() {
        return accountId;
    }

    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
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
