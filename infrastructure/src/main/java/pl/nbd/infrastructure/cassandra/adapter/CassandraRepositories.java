package pl.nbd.infrastructure.cassandra.adapter;

import com.datastax.oss.driver.api.core.CqlIdentifier;
import com.datastax.oss.driver.api.core.CqlSession;
import pl.nbd.infrastructure.cassandra.dao.BankCassandraMapper;
import pl.nbd.infrastructure.cassandra.dao.BankCassandraMapperBuilder;

public final class CassandraRepositories {
    private final CassandraAccountRepositoryAdapter accounts;
    private final CassandraClientRepositoryAdapter clients;
    private final CassandraOperationRepositoryAdapter operations;

    public CassandraRepositories(CqlSession session) {
        this(session, CqlIdentifier.fromCql("bank"));
    }

    public CassandraRepositories(CqlSession session, CqlIdentifier keyspace) {
        BankCassandraMapper mapper = new BankCassandraMapperBuilder(session).build();
        accounts = new CassandraAccountRepositoryAdapter(
            session, mapper.accountById(keyspace), mapper.accountByNumber(keyspace), mapper.accountByOwner(keyspace));
        clients = new CassandraClientRepositoryAdapter(
            session, mapper.clientById(keyspace), mapper.clientByPersonalId(keyspace), accounts);
        operations = new CassandraOperationRepositoryAdapter(
            session, mapper.operationById(keyspace), mapper.operationByAccount(keyspace));
    }

    public CassandraAccountRepositoryAdapter accounts() {
        return accounts;
    }

    public CassandraClientRepositoryAdapter clients() {
        return clients;
    }

    public CassandraOperationRepositoryAdapter operations() {
        return operations;
    }
}
