package pl.nbd.infrastructure.cassandra.mapper;

import pl.nbd.bank.bank.account.*;
import pl.nbd.bank.bank.account.enums.AccountStatus;
import pl.nbd.bank.bank.account.enums.AccountTier;
import pl.nbd.bank.bank.shared.Money;
import pl.nbd.infrastructure.cassandra.entity.account.AccountByIdEntity;
import pl.nbd.infrastructure.cassandra.entity.account.AccountByNumberEntity;
import pl.nbd.infrastructure.cassandra.entity.account.AccountByOwnerEntity;
import pl.nbd.infrastructure.cassandra.entity.account.AccountData;

import java.math.BigDecimal;
import java.time.YearMonth;

public final class AccountMapper {
    public AccountByIdEntity toById(Account account) {
        AccountData d = data(account);
        return new AccountByIdEntity(d.getAccountId(), d.getOwnerId(), d.getCreatedAt(), d.getAccountNumber(), d.getBalance(), d.getStatus(), d.getAccountType(), d.getTier(), d.getAnnualInterestRate(), d.getLastInterestMonth());
    }

    public AccountByNumberEntity toByNumber(Account account) {
        AccountData d = data(account);
        return new AccountByNumberEntity(d.getAccountId(), d.getOwnerId(), d.getCreatedAt(), d.getAccountNumber(), d.getBalance(), d.getStatus(), d.getAccountType(), d.getTier(), d.getAnnualInterestRate(), d.getLastInterestMonth());
    }

    public AccountByOwnerEntity toByOwner(Account account) {
        AccountData d = data(account);
        return new AccountByOwnerEntity(d.getAccountId(), d.getOwnerId(), d.getCreatedAt(), d.getAccountNumber(), d.getBalance(), d.getStatus(), d.getAccountType(), d.getTier(), d.getAnnualInterestRate(), d.getLastInterestMonth());
    }

    private AccountData data(Account account) {
        String type;
        String tier = null;
        BigDecimal rate = null;
        String month = null;
        if (account instanceof PersonalAccount personal) {
            type = "PERSONAL";
            tier = personal.getTier().name();
        } else if (account instanceof SavingsAccount savings) {
            type = "SAVINGS";
            rate = savings.getAnnualInterestRate();
            month = savings.getLastInterestCalculationDate() == null ? null : savings.getLastInterestCalculationDate().toString();
        } else {
            throw new IllegalArgumentException("Unknown account type: " + account.getClass().getName());
        }
        return new AccountByIdEntity(account.getId(), account.getOwnerId(), account.getCreatedAt(), account.getAccountNumber().number(), account.getBalance().amount(), account.getStatus().name(), type, tier, rate, month);
    }

    public Account toDomain(AccountData d) {
        AccountNumber number = new AccountNumber(d.getAccountNumber());
        Money balance = new Money(d.getBalance());
        AccountStatus status = AccountStatus.valueOf(d.getStatus());
        return switch (d.getAccountType()) {
            case "PERSONAL" -> new PersonalAccount(d.getAccountId(), d.getOwnerId(), d.getCreatedAt(), number, balance, status, AccountTier.valueOf(d.getTier()));
            case "SAVINGS" -> new SavingsAccount(d.getAccountId(), d.getOwnerId(), d.getCreatedAt(), number, balance, status, d.getAnnualInterestRate(), d.getLastInterestMonth() == null ? null : YearMonth.parse(d.getLastInterestMonth()));
            default -> throw new IllegalArgumentException("Unknown account type: " + d.getAccountType());
        };
    }
}
