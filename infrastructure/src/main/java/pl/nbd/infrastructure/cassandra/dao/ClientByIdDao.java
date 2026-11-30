package pl.nbd.infrastructure.cassandra.dao;

import com.datastax.oss.driver.api.mapper.annotations.*;
import com.datastax.oss.driver.api.core.cql.BoundStatement;
import pl.nbd.infrastructure.cassandra.entity.client.ClientByIdEntity;
import java.util.UUID;

@Dao
public interface ClientByIdDao {
    @Select
    ClientByIdEntity find(UUID clientId);

    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    void save(ClientByIdEntity entity);

    @Delete
    void delete(ClientByIdEntity entity);
    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    BoundStatement saveStatement(ClientByIdEntity entity);

    @Delete
    BoundStatement deleteStatement(ClientByIdEntity entity);
}
