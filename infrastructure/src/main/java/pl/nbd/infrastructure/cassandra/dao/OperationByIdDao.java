package pl.nbd.infrastructure.cassandra.dao;

import com.datastax.oss.driver.api.mapper.annotations.*;
import com.datastax.oss.driver.api.core.cql.BoundStatement;
import pl.nbd.infrastructure.cassandra.entity.operation.OperationByIdEntity;
import java.util.UUID;

@Dao
public interface OperationByIdDao {
    @Select
    OperationByIdEntity find(UUID operationId);

    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    void save(OperationByIdEntity entity);

    @Delete
    void delete(OperationByIdEntity entity);
    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    BoundStatement saveStatement(OperationByIdEntity entity);

    @Delete
    BoundStatement deleteStatement(OperationByIdEntity entity);
}
