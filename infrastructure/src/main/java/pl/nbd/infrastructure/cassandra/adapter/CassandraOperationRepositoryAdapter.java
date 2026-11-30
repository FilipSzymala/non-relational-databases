package pl.nbd.infrastructure.cassandra.adapter;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.BatchStatement;
import com.datastax.oss.driver.api.core.cql.DefaultBatchType;
import pl.nbd.bank.bank.operation.Operation;
import pl.nbd.bank.repository.OperationRepository;
import pl.nbd.infrastructure.cassandra.dao.*;
import pl.nbd.infrastructure.cassandra.entity.operation.OperationByIdEntity;
import pl.nbd.infrastructure.cassandra.mapper.OperationMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;

public final class CassandraOperationRepositoryAdapter implements OperationRepository {
    private final CqlSession session;
    private final OperationByIdDao byId;
    private final OperationByAccountDao byAccount;
    private final OperationMapper mapper = new OperationMapper();

    public CassandraOperationRepositoryAdapter(CqlSession session, OperationByIdDao byId, OperationByAccountDao byAccount) {
        this.session = session;
        this.byId = byId;
        this.byAccount = byAccount;
    }
    public Optional<Operation> findById(UUID id) {
        return Optional.ofNullable(byId.find(id)).map(mapper::toDomain);
    }
    public List<Operation> findByAccountId(UUID id) {
        return StreamSupport.stream(byAccount.find(id).spliterator(), false).map(mapper::toDomain).toList();
    }
    public void save(Operation operation) {
        var batch = BatchStatement.builder(DefaultBatchType.LOGGED);
        OperationByIdEntity old = byId.find(operation.getId());
        if (old != null) {
            Operation previous = mapper.toDomain(old);
            for (UUID account : previous.affectedAccounts()) {
                if (!operation.affectedAccounts().contains(account)
                    || previous.getOccurredAt().toEpochMilli() != operation.getOccurredAt().toEpochMilli()) {
                    batch.addStatement(byAccount.deleteStatement(mapper.toByAccount(previous, account)));
                }
            }
        }
        batch.addStatement(byId.saveStatement(mapper.toById(operation)));
        for (UUID account : operation.affectedAccounts()) {
            batch.addStatement(byAccount.saveStatement(mapper.toByAccount(operation, account)));
        }
        session.execute(batch.build());
    }
}
