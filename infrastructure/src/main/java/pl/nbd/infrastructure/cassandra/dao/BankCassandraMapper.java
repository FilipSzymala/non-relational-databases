package pl.nbd.infrastructure.cassandra.dao;

import com.datastax.oss.driver.api.core.CqlIdentifier;
import com.datastax.oss.driver.api.mapper.annotations.DaoFactory;
import com.datastax.oss.driver.api.mapper.annotations.DaoKeyspace;
import com.datastax.oss.driver.api.mapper.annotations.Mapper;

@Mapper
public interface BankCassandraMapper {
    @DaoFactory
    ClientByIdDao clientById(@DaoKeyspace CqlIdentifier keyspace);

    @DaoFactory
    ClientByPersonalIdDao clientByPersonalId(@DaoKeyspace CqlIdentifier keyspace);

    @DaoFactory
    AccountByIdDao accountById(@DaoKeyspace CqlIdentifier keyspace);

    @DaoFactory
    AccountByNumberDao accountByNumber(@DaoKeyspace CqlIdentifier keyspace);

    @DaoFactory
    AccountByOwnerDao accountByOwner(@DaoKeyspace CqlIdentifier keyspace);

    @DaoFactory
    OperationByIdDao operationById(@DaoKeyspace CqlIdentifier keyspace);

    @DaoFactory
    OperationByAccountDao operationByAccount(@DaoKeyspace CqlIdentifier keyspace);

}
