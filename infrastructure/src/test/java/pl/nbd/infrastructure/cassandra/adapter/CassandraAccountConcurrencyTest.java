package pl.nbd.infrastructure.cassandra.adapter;

import com.datastax.oss.driver.api.core.CqlIdentifier;
import com.datastax.oss.driver.api.core.CqlSession;
import org.junit.jupiter.api.Test;
import pl.nbd.bank.bank.account.Account;
import pl.nbd.bank.bank.account.AccountNumber;
import pl.nbd.bank.bank.account.PersonalAccount;
import pl.nbd.bank.bank.account.enums.AccountStatus;
import pl.nbd.bank.bank.account.enums.AccountTier;
import pl.nbd.bank.bank.shared.Money;
import pl.nbd.bank.repository.VersionedAccount;
import pl.nbd.infrastructure.cassandra.util.CassandraSessionFactory;

import java.nio.charset.StandardCharsets;
import java.util.ConcurrentModificationException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class CassandraAccountConcurrencyTest {
    @Test
    void onlyOneOfTwoDevicesCanWithdrawFromTheSameVersion() throws Exception {
        try (Fixture fixture = Fixture.create()) {
            Account account = fixture.newAccount();
            fixture.first.accounts().save(account);
            VersionedAccount first = fixture.first.accounts().findVersionedById(account.getId()).orElseThrow();
            VersionedAccount second = fixture.second.accounts().findVersionedById(account.getId()).orElseThrow();
            assertEquals(first.version(), second.version());
            first.account().debit(Money.pln("80"));
            second.account().debit(Money.pln("80"));
            CountDownLatch ready = new CountDownLatch(2);
            CountDownLatch start = new CountDownLatch(1);
            try (var executor = Executors.newFixedThreadPool(2)) {
                var one = executor.submit(() -> save(fixture.first, first, ready, start));
                var two = executor.submit(() -> save(fixture.second, second, ready, start));
                assertTrue(ready.await(10, TimeUnit.SECONDS));
                start.countDown();
                assertEquals(1, (one.get(45, TimeUnit.SECONDS) ? 1 : 0) + (two.get(45, TimeUnit.SECONDS) ? 1 : 0));
            }
            assertEquals(Money.pln("20"), fixture.first.accounts().findById(account.getId()).orElseThrow().getBalance());
        }
    }

    @Test
    void staleDepositAndWithdrawalCannotRecreateDeletedAccount() throws Exception {
        try (Fixture fixture = Fixture.create()) {
            Account account = fixture.newAccount();
            fixture.first.accounts().save(account);
            VersionedAccount deposit = fixture.first.accounts().findVersionedById(account.getId()).orElseThrow();
            VersionedAccount withdrawal = fixture.second.accounts().findVersionedById(account.getId()).orElseThrow();
            deposit.account().credit(Money.pln("20"));
            withdrawal.account().debit(Money.pln("20"));
            fixture.second.accounts().deleteById(account.getId());
            assertThrows(ConcurrentModificationException.class, () -> fixture.first.accounts().saveVersioned(deposit));
            assertThrows(ConcurrentModificationException.class, () -> fixture.second.accounts().saveVersioned(withdrawal));
            assertTrue(fixture.first.accounts().findById(account.getId()).isEmpty());
            assertTrue(fixture.first.accounts().findByAccountNumber(account.getAccountNumber()).isEmpty());
            assertTrue(fixture.first.accounts().findByOwnerId(account.getOwnerId()).isEmpty());
        }
    }

    @Test
    void concurrentDeletionAndDepositLeaveNoVisibleAccount() throws Exception {
        try (Fixture fixture = Fixture.create()) {
            Account account = fixture.newAccount();
            fixture.first.accounts().save(account);
            VersionedAccount deposit = fixture.first.accounts().findVersionedById(account.getId()).orElseThrow();
            deposit.account().credit(Money.pln("20"));
            CountDownLatch ready = new CountDownLatch(2);
            CountDownLatch start = new CountDownLatch(1);
            try (var executor = Executors.newFixedThreadPool(2)) {
                var update = executor.submit(() -> save(fixture.first, deposit, ready, start));
                var delete = executor.submit(() -> {
                    ready.countDown();
                    assertTrue(start.await(10, TimeUnit.SECONDS));
                    fixture.second.accounts().deleteById(account.getId());
                    return null;
                });
                assertTrue(ready.await(10, TimeUnit.SECONDS));
                start.countDown();
                update.get(45, TimeUnit.SECONDS);
                delete.get(45, TimeUnit.SECONDS);
            }
            assertTrue(fixture.first.accounts().findById(account.getId()).isEmpty());
            assertTrue(fixture.first.accounts().findByAccountNumber(account.getAccountNumber()).isEmpty());
            assertTrue(fixture.first.accounts().findByOwnerId(account.getOwnerId()).isEmpty());
        }
    }

    private static boolean save(CassandraRepositories repositories, VersionedAccount account,
                                CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        assertTrue(start.await(10, TimeUnit.SECONDS));
        try {
            repositories.accounts().saveVersioned(account);
            return true;
        } catch (ConcurrentModificationException conflict) {
            return false;
        }
    }

    private static final class Fixture implements AutoCloseable {
        private final CqlSession firstSession;
        private final CqlSession secondSession;
        private final String keyspace;
        private final CassandraRepositories first;
        private final CassandraRepositories second;

        private Fixture(CqlSession firstSession, CqlSession secondSession, String keyspace) {
            this.firstSession = firstSession;
            this.secondSession = secondSession;
            this.keyspace = keyspace;
            CqlIdentifier id = CqlIdentifier.fromCql(keyspace);
            this.first = new CassandraRepositories(firstSession, id);
            this.second = new CassandraRepositories(secondSession, id);
        }

        static Fixture create() throws Exception {
            String nodes = System.getProperty("cassandra.integration.nodes");
            assumeTrue("2".equals(nodes) || "3".equals(nodes));
            CqlSession first = open(nodes);
            CqlSession second = null;
            String keyspace = "race_" + UUID.randomUUID().toString().replace("-", "");
            boolean keyspaceCreated = false;
            try {
                second = open(nodes);
                first.execute("CREATE KEYSPACE " + keyspace + " WITH replication = {'class':'NetworkTopologyStrategy','dc1':" + nodes + "}");
                keyspaceCreated = true;
                try (var input = CassandraAccountConcurrencyTest.class.getResourceAsStream("/cassandra/tables.cql")) {
                    String script = new String(Objects.requireNonNull(input).readAllBytes(), StandardCharsets.UTF_8);
                    for (String statement : script.replace("bank.", keyspace + ".").split(";")) {
                        if (!statement.isBlank()) first.execute(statement.trim());
                    }
                }
                return new Fixture(first, second, keyspace);
            } catch (Exception failure) {
                if (keyspaceCreated) {
                    try {
                        first.execute("DROP KEYSPACE IF EXISTS " + keyspace);
                    } catch (Exception cleanupFailure) {
                        failure.addSuppressed(cleanupFailure);
                    }
                }
                if (second != null) second.close();
                first.close();
                throw failure;
            }
        }

        private static CqlSession open(String nodes) {
            return "2".equals(nodes) && !Boolean.getBoolean("cassandra.integration.legacyPorts")
                ? CassandraSessionFactory.connectTwoNodes() : CassandraSessionFactory.connectThreeNodes();
        }

        Account newAccount() {
            return new PersonalAccount(UUID.randomUUID(), new AccountNumber(UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "")), Money.pln("100"), AccountStatus.ACTIVE, AccountTier.DEFAULT);
        }

        @Override
        public void close() {
            try {
                firstSession.execute("DROP KEYSPACE IF EXISTS " + keyspace);
            } finally {
                secondSession.close();
                firstSession.close();
            }
        }
    }
}
