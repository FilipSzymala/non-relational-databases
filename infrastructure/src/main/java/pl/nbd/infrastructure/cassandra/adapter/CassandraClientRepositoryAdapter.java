package pl.nbd.infrastructure.cassandra.adapter;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.BatchStatement;
import com.datastax.oss.driver.api.core.cql.DefaultBatchType;
import pl.nbd.bank.bank.client.Client;
import pl.nbd.bank.bank.client.PersonalId;
import pl.nbd.bank.repository.AccountRepository;
import pl.nbd.bank.repository.ClientRepository;
import pl.nbd.infrastructure.cassandra.dao.*;
import pl.nbd.infrastructure.cassandra.entity.client.ClientByIdEntity;
import pl.nbd.infrastructure.cassandra.mapper.ClientMapper;
import java.util.Optional;
import java.util.UUID;

public final class CassandraClientRepositoryAdapter implements ClientRepository {
    private final CqlSession session;
    private final ClientByIdDao byId;
    private final ClientByPersonalIdDao byPersonalId;
    private final AccountRepository accounts;
    private final ClientMapper mapper = new ClientMapper();

    public CassandraClientRepositoryAdapter(CqlSession session, ClientByIdDao byId, ClientByPersonalIdDao byPersonalId, AccountRepository accounts) {
        this.session = session;
        this.byId = byId;
        this.byPersonalId = byPersonalId;
        this.accounts = accounts;
    }
    public Optional<Client> findById(UUID id) {
        return Optional.ofNullable(byId.find(id)).map(entity -> mapper.toDomain(entity, accounts.findByOwnerId(entity.getClientId())));
    }
    public Optional<Client> findByPersonalId(PersonalId id) {
        return Optional.ofNullable(byPersonalId.find(id.value())).map(entity -> mapper.toDomain(entity, accounts.findByOwnerId(entity.getClientId())));
    }
    public void save(Client client) {
        var batch = BatchStatement.builder(DefaultBatchType.LOGGED);
        ClientByIdEntity old = byId.find(client.getId());
        if (old != null && !old.getPersonalId().equals(client.getPersonalId().value())) {
            batch.addStatement(byPersonalId.deleteStatement(mapper.toByPersonalId(mapper.toDomain(old, java.util.List.of()))));
        }
        batch.addStatement(byId.saveStatement(mapper.toById(client)));
        batch.addStatement(byPersonalId.saveStatement(mapper.toByPersonalId(client)));
        session.execute(batch.build());
    }
    public void deleteById(UUID id) {
        var batch = BatchStatement.builder(DefaultBatchType.LOGGED);
        ClientByIdEntity old = byId.find(id);
        if (old == null) return;
        batch.addStatement(byPersonalId.deleteStatement(mapper.toByPersonalId(mapper.toDomain(old, java.util.List.of()))));
        batch.addStatement(byId.deleteStatement(old));
        session.execute(batch.build());
    }
}
