package pl.nbd.infrastructure.cassandra.adapter;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.CqlIdentifier;
import org.junit.jupiter.api.Test;
import pl.nbd.bank.bank.account.*;
import pl.nbd.bank.bank.account.enums.*;
import pl.nbd.bank.bank.client.*;
import pl.nbd.bank.bank.operation.AtmDeposit;
import pl.nbd.bank.bank.shared.Money;
import pl.nbd.bank.repository.VersionedAccount;
import pl.nbd.infrastructure.cassandra.util.CassandraSessionFactory;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class CassandraRepositoryIntegrationTest {
    @Test
    void storesReadsUpdatesAndDeletesClientsAndAccounts() throws Exception {
        String nodes = System.getProperty("cassandra.integration.nodes");
        assumeTrue("2".equals(nodes) || "3".equals(nodes));
        try (CqlSession session = "2".equals(nodes) && !Boolean.getBoolean("cassandra.integration.legacyPorts")
            ? CassandraSessionFactory.connectTwoNodes() : CassandraSessionFactory.connectThreeNodes()) {
            String keyspace = "test_" + UUID.randomUUID().toString().replace("-", "");
            session.execute("CREATE KEYSPACE " + keyspace + " WITH replication = {'class':'NetworkTopologyStrategy','dc1':" + nodes + "}");
            try {
            String schema;
            try (var input = CassandraRepositoryIntegrationTest.class.getResourceAsStream("/cassandra/tables.cql")) {
                schema = new String(java.util.Objects.requireNonNull(input).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            }
            for (String statement : schema.replace("bank.", keyspace + ".").split(";")) {
                if (!statement.isBlank()) session.execute(statement.trim());
            }
            CassandraRepositories repositories = new CassandraRepositories(session, CqlIdentifier.fromCql(keyspace));
            UUID clientId = UUID.randomUUID();
            String personalId = String.format("%011d", Math.floorMod(clientId.getLeastSignificantBits(), 100_000_000_000L));
            Client client = new Client(clientId, "Anna", "Kowalska", new PersonalId(personalId), new Address("PL", "Lodz", "Dluga", "1", null, "90-001"));
            Account account = new PersonalAccount(clientId, new AccountNumber(UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "")), Money.pln("100"), AccountStatus.ACTIVE, AccountTier.DEFAULT);
            AtmDeposit deposit = new AtmDeposit(Money.pln("25"), account.getId(), "ATM-1");
            repositories.clients().save(client);
            repositories.accounts().save(account);
            try {
                assertEquals(clientId, repositories.clients().findByPersonalId(client.getPersonalId()).orElseThrow().getId());
                assertEquals(1, repositories.clients().findById(clientId).orElseThrow().getAccounts().size());
                PersonalId previousPersonalId = client.getPersonalId();
                String replacementId = String.format("%011d", (Long.parseLong(personalId) + 1) % 100_000_000_000L);
                client.setPersonalId(new PersonalId(replacementId));
                repositories.clients().save(client);
                assertTrue(repositories.clients().findByPersonalId(previousPersonalId).isEmpty());
                assertEquals(clientId, repositories.clients().findByPersonalId(client.getPersonalId()).orElseThrow().getId());
                account.credit(Money.pln("25"));
                VersionedAccount current = repositories.accounts().findVersionedById(account.getId()).orElseThrow();
                current = repositories.accounts().saveVersioned(new VersionedAccount(account, current.version()));
                assertEquals(Money.pln("125"), repositories.accounts().findByAccountNumber(account.getAccountNumber()).orElseThrow().getBalance());
                VersionedAccount first = repositories.accounts().findVersionedById(account.getId()).orElseThrow();
                VersionedAccount stale = repositories.accounts().findVersionedById(account.getId()).orElseThrow();
                first.account().credit(Money.pln("1"));
                current = repositories.accounts().saveVersioned(first);
                stale.account().credit(Money.pln("2"));
                assertThrows(java.util.ConcurrentModificationException.class,
                    () -> repositories.accounts().saveVersioned(stale));
                account = current.account();
                AccountNumber previousNumber = account.getAccountNumber();
                AccountNumber replacementNumber = new AccountNumber(UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", ""));
                account = new PersonalAccount(account.getId(), clientId, account.getCreatedAt(), replacementNumber,
                    account.getBalance(), account.getStatus(), AccountTier.DEFAULT);
                repositories.accounts().saveVersioned(new VersionedAccount(account, current.version()));
                assertTrue(repositories.accounts().findByAccountNumber(previousNumber).isEmpty());
                assertEquals(account.getId(), repositories.accounts().findByAccountNumber(replacementNumber).orElseThrow().getId());
                assertEquals(1, repositories.accounts().findByOwnerId(clientId).size());
                repositories.operations().save(deposit);
                assertEquals(deposit.getId(), repositories.operations().findById(deposit.getId()).orElseThrow().getId());
                assertTrue(repositories.operations().findByAccountId(account.getId()).stream().anyMatch(op -> op.getId().equals(deposit.getId())));
            } finally {
                session.execute(session.prepare("DELETE FROM " + keyspace + ".operations_by_account WHERE account_id = ? AND occurred_at = ? AND operation_id = ?")
                    .bind(account.getId(), deposit.getOccurredAt(), deposit.getId()));
                session.execute(session.prepare("DELETE FROM " + keyspace + ".operations_by_id WHERE operation_id = ?").bind(deposit.getId()));
                repositories.accounts().deleteById(account.getId());
                repositories.clients().deleteById(clientId);
            }
            assertTrue(repositories.accounts().findById(account.getId()).isEmpty());
            assertTrue(repositories.clients().findById(clientId).isEmpty());
            } finally {
                session.execute("DROP KEYSPACE " + keyspace);
            }
        }
    }
}
