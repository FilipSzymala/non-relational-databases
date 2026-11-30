package pl.nbd.infrastructure.cassandra.entity.account;

import java.util.UUID;
import java.time.Instant;
import java.math.BigDecimal;

public interface AccountData {
    UUID getAccountId();
    UUID getOwnerId();
    Instant getCreatedAt();
    String getAccountNumber();
    BigDecimal getBalance();
    String getStatus();
    String getAccountType();
    String getTier();
    BigDecimal getAnnualInterestRate();
    String getLastInterestMonth();
}
