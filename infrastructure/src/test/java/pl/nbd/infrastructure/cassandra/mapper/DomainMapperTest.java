package pl.nbd.infrastructure.cassandra.mapper;

import org.junit.jupiter.api.Test;
import pl.nbd.bank.bank.account.*;
import pl.nbd.bank.bank.account.enums.*;
import pl.nbd.bank.bank.client.*;
import pl.nbd.bank.bank.operation.*;
import pl.nbd.bank.bank.shared.Money;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class DomainMapperTest {
    @Test
    void clientRoundTripPreservesAddressAndAccounts() {
        UUID id = UUID.randomUUID();
        Client client = new Client(id, "Anna", "Kowalska", new PersonalId("12345678901"), new Address("PL", "Lodz", "Dluga", "2", null, "90-001"));
        ClientMapper mapper = new ClientMapper();
        Client restored = mapper.toDomain(mapper.toByPersonalId(client), List.of());
        assertEquals(id, restored.getId());
        assertEquals(client.getAddress(), restored.getAddress());
        assertEquals(client.getPersonalId(), restored.getPersonalId());
        assertTrue(restored.getAccounts().isEmpty());
    }
    @Test
    void accountSubtypesRoundTrip() {
        UUID owner = UUID.randomUUID();
        AccountMapper mapper = new AccountMapper();
        PersonalAccount personal = new PersonalAccount(owner, new AccountNumber("1".repeat(64)), Money.pln("-100"), AccountStatus.ACTIVE, AccountTier.SILVER);
        SavingsAccount savings = new SavingsAccount(owner, new AccountNumber("2".repeat(64)), Money.pln("100"), AccountStatus.ACTIVE, new BigDecimal("0.05"), YearMonth.of(2026, 1));
        assertEquals(AccountTier.SILVER, ((PersonalAccount) mapper.toDomain(mapper.toByOwner(personal))).getTier());
        assertEquals(YearMonth.of(2026, 1), ((SavingsAccount) mapper.toDomain(mapper.toById(savings))).getLastInterestCalculationDate());
    }
    @Test
    void transferIsMappedForBothAccounts() {
        UUID source = UUID.randomUUID(); UUID target = UUID.randomUUID();
        Transfer transfer = new Transfer(Money.pln("20"), source, target);
        OperationMapper mapper = new OperationMapper();
        Transfer restored = (Transfer) mapper.toDomain(mapper.toByAccount(transfer, target));
        assertEquals(source, restored.getSourceAccountId());
        assertEquals(target, restored.getTargetAccountId());
        assertThrows(IllegalArgumentException.class, () -> mapper.toByAccount(transfer, UUID.randomUUID()));
    }

    @Test
    void allSingleAccountOperationsRoundTrip() {
        UUID account = UUID.randomUUID();
        OperationMapper mapper = new OperationMapper();
        AtmDeposit deposit = new AtmDeposit(Money.pln("10"), account, "ATM-1");
        AtmWithdraw withdraw = new AtmWithdraw(Money.pln("5"), account, "ATM-2");
        InterestCapitalization interest = new InterestCapitalization(Money.pln("1"), account, YearMonth.of(2026, 1));

        assertEquals("ATM-1", ((AtmDeposit) mapper.toDomain(mapper.toById(deposit))).getAtmId());
        assertEquals("ATM-2", ((AtmWithdraw) mapper.toDomain(mapper.toByAccount(withdraw, account))).getAtmId());
        assertEquals(interest.getMonth(), ((InterestCapitalization) mapper.toDomain(mapper.toById(interest))).getMonth());
    }
}
