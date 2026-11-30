package pl.nbd.infrastructure.cassandra.mapper;

import pl.nbd.bank.bank.operation.*;
import pl.nbd.bank.bank.shared.Money;
import pl.nbd.infrastructure.cassandra.entity.operation.OperationByAccountEntity;
import pl.nbd.infrastructure.cassandra.entity.operation.OperationByIdEntity;
import pl.nbd.infrastructure.cassandra.entity.operation.OperationData;

import java.time.YearMonth;
import java.util.UUID;

public final class OperationMapper {
    public OperationByIdEntity toById(Operation operation) {
        String type;
        UUID source = null;
        UUID target = null;
        UUID account = null;
        String atm = null;
        String month = null;
        if (operation instanceof Transfer transfer) {
            type = "TRANSFER";
            source = transfer.getSourceAccountId();
            target = transfer.getTargetAccountId();
        } else if (operation instanceof AtmDeposit deposit) {
            type = "ATM_DEPOSIT";
            account = deposit.getAccountId();
            atm = deposit.getAtmId();
        } else if (operation instanceof AtmWithdraw withdraw) {
            type = "ATM_WITHDRAW";
            account = withdraw.getAccountId();
            atm = withdraw.getAtmId();
        } else if (operation instanceof InterestCapitalization interest) {
            type = "INTEREST_CAPITALIZATION";
            account = interest.getAccountId();
            month = interest.getMonth().toString();
        } else {
            throw new IllegalArgumentException("Unknown operation type: " + operation.getClass().getName());
        }
        return new OperationByIdEntity(operation.getId(), operation.getOccurredAt(), operation.getAmount().amount(), type, source, target, account, atm, month);
    }

    public OperationByAccountEntity toByAccount(Operation operation, UUID accountId) {
        if (!operation.affectedAccounts().contains(accountId)) {
            throw new IllegalArgumentException("Operation does not affect the account");
        }
        OperationData d = toById(operation);
        return new OperationByAccountEntity(accountId, d.getOperationId(), d.getOccurredAt(), d.getAmount(), d.getOperationType(), d.getSourceAccountId(), d.getTargetAccountId(), d.getOperationAccountId(), d.getAtmId(), d.getInterestMonth());
    }

    public Operation toDomain(OperationData d) {
        Money amount = new Money(d.getAmount());
        return switch (d.getOperationType()) {
            case "TRANSFER" -> new Transfer(d.getOperationId(), d.getOccurredAt(), amount, d.getSourceAccountId(), d.getTargetAccountId());
            case "ATM_DEPOSIT" -> new AtmDeposit(d.getOperationId(), d.getOccurredAt(), amount, d.getOperationAccountId(), d.getAtmId());
            case "ATM_WITHDRAW" -> new AtmWithdraw(d.getOperationId(), d.getOccurredAt(), amount, d.getOperationAccountId(), d.getAtmId());
            case "INTEREST_CAPITALIZATION" -> new InterestCapitalization(d.getOperationId(), d.getOccurredAt(), amount, d.getOperationAccountId(), YearMonth.parse(d.getInterestMonth()));
            default -> throw new IllegalArgumentException("Unknown operation type: " + d.getOperationType());
        };
    }
}
