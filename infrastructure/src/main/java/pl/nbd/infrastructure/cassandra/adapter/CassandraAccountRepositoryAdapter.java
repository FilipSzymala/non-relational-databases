package pl.nbd.infrastructure.cassandra.adapter;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.BatchStatement;
import com.datastax.oss.driver.api.core.cql.DefaultBatchType;
import pl.nbd.bank.bank.account.Account;
import pl.nbd.bank.bank.account.AccountNumber;
import pl.nbd.bank.repository.AccountRepository;
import pl.nbd.bank.repository.VersionedAccount;
import pl.nbd.infrastructure.cassandra.dao.*;
import pl.nbd.infrastructure.cassandra.entity.account.*;
import pl.nbd.infrastructure.cassandra.mapper.AccountMapper;
import java.util.List;
import java.util.ConcurrentModificationException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;

public final class CassandraAccountRepositoryAdapter implements AccountRepository {
    private final CqlSession session;
    private final AccountByIdDao byId;
    private final AccountByNumberDao byNumber;
    private final AccountByOwnerDao byOwner;
    private final AccountMapper mapper = new AccountMapper();

    public CassandraAccountRepositoryAdapter(CqlSession session, AccountByIdDao byId, AccountByNumberDao byNumber, AccountByOwnerDao byOwner) {
        this.session = session;
        this.byId = byId;
        this.byNumber = byNumber;
        this.byOwner = byOwner;
    }
    public Optional<Account> findById(UUID id) {
        return Optional.ofNullable(byId.find(id)).map(mapper::toDomain);
    }
    public Optional<VersionedAccount> findVersionedById(UUID id) {
        return Optional.ofNullable(byId.find(id))
            .map(entity -> new VersionedAccount(mapper.toDomain(entity), entity.getVersion()));
    }
    public Optional<Account> findByAccountNumber(AccountNumber number) {
        return Optional.ofNullable(byNumber.find(number.number())).map(mapper::toDomain);
    }
    public List<Account> findByOwnerId(UUID ownerId) {
        return StreamSupport.stream(byOwner.find(ownerId).spliterator(), false).map(mapper::toDomain).toList();
    }
    public void save(Account account) {
        AccountByIdEntity entity = mapper.toById(account);
        entity.setVersion(UUID.randomUUID());
        if (!byId.insertIfAbsent(entity)) {
            throw new ConcurrentModificationException("Account already exists; use saveVersioned");
        }
        saveIndexes(account, null);
    }

    public VersionedAccount saveVersioned(VersionedAccount versioned) {
        Account account = versioned.account();
        AccountByIdEntity old = byId.find(account.getId());
        if (old == null) {
            throw new ConcurrentModificationException("Account no longer exists");
        }
        AccountByIdEntity entity = mapper.toById(account);
        UUID newVersion = UUID.randomUUID();
        entity.setVersion(newVersion);
        if (!byId.updateIfVersion(entity, versioned.version(), old.getAccountType())) {
            throw new ConcurrentModificationException("Account has changed");
        }
        saveIndexes(account, old);
        return new VersionedAccount(account, newVersion);
    }

    private void saveIndexes(Account account, AccountByIdEntity old) {
        var batch = BatchStatement.builder(DefaultBatchType.LOGGED);
        if (old != null && !old.getAccountNumber().equals(account.getAccountNumber().number())) {
            batch.addStatement(byNumber.deleteStatement(mapper.toByNumber(mapper.toDomain(old))));
        }
        if (old != null && !old.getOwnerId().equals(account.getOwnerId())) {
            batch.addStatement(byOwner.deleteStatement(mapper.toByOwner(mapper.toDomain(old))));
        }
        batch.addStatement(byNumber.saveStatement(mapper.toByNumber(account)));
        batch.addStatement(byOwner.saveStatement(mapper.toByOwner(account)));
        session.execute(batch.build());
    }
    public void deleteById(UUID id) {
        var batch = BatchStatement.builder(DefaultBatchType.LOGGED);
        AccountByIdEntity old = byId.find(id);
        if (old == null) return;
        Account account = mapper.toDomain(old);
        batch.addStatement(byNumber.deleteStatement(mapper.toByNumber(account)));
        batch.addStatement(byOwner.deleteStatement(mapper.toByOwner(account)));
        batch.addStatement(byId.deleteStatement(old));
        session.execute(batch.build());
    }
}
