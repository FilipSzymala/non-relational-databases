package pl.nbd.infrastructure.cassandra.dao;

import com.datastax.oss.driver.api.mapper.annotations.*;
import com.datastax.oss.driver.api.core.cql.BoundStatement;
import com.datastax.oss.driver.api.core.PagingIterable;
import pl.nbd.infrastructure.cassandra.entity.operation.OperationByAccountEntity;
import java.util.UUID;

@Dao
public interface OperationByAccountDao {
    @Select
    PagingIterable<OperationByAccountEntity> find(UUID accountId);

    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    void save(OperationByAccountEntity entity);

    @Delete
    void delete(OperationByAccountEntity entity);
    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    BoundStatement saveStatement(OperationByAccountEntity entity);

    @Delete
    BoundStatement deleteStatement(OperationByAccountEntity entity);
}
