package pl.nbd.infrastructure.cassandra.entity.account;

import com.datastax.oss.driver.api.mapper.annotations.Entity;
import com.datastax.oss.driver.api.mapper.annotations.CqlName;
import com.datastax.oss.driver.api.mapper.annotations.PartitionKey;
import com.datastax.oss.driver.api.mapper.annotations.NamingStrategy;
import static com.datastax.oss.driver.api.mapper.entity.naming.NamingConvention.SNAKE_CASE_INSENSITIVE;
import java.util.UUID;
import java.time.Instant;
import java.math.BigDecimal;

@Entity
@CqlName("accounts_by_id")
@NamingStrategy(convention = SNAKE_CASE_INSENSITIVE)
public class AccountByIdEntity implements AccountData {
    @PartitionKey
    private UUID accountId;
    private UUID version;
    private UUID ownerId;
    private Instant createdAt;
    private String accountNumber;
    private BigDecimal balance;
    private String status;
    private String accountType;
    private String tier;
    private BigDecimal annualInterestRate;
    private String lastInterestMonth;

    public AccountByIdEntity() {
    }

    public AccountByIdEntity(
        UUID accountId,
        UUID ownerId,
        Instant createdAt,
        String accountNumber,
        BigDecimal balance,
        String status,
        String accountType,
        String tier,
        BigDecimal annualInterestRate,
        String lastInterestMonth
    ) {
        this.accountId = accountId;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.status = status;
        this.accountType = accountType;
        this.tier = tier;
        this.annualInterestRate = annualInterestRate;
        this.lastInterestMonth = lastInterestMonth;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public UUID getVersion() {
        return version;
    }

    public void setVersion(UUID version) {
        this.version = version;
    }

    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }


    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }


    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }


    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }


    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }


    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }


    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(BigDecimal annualInterestRate) {
        this.annualInterestRate = annualInterestRate;
    }


    public String getLastInterestMonth() {
        return lastInterestMonth;
    }

    public void setLastInterestMonth(String lastInterestMonth) {
        this.lastInterestMonth = lastInterestMonth;
    }

}
