package pl.nbd.infrastructure.cassandra.dao;

import com.datastax.oss.driver.api.mapper.annotations.*;
import com.datastax.oss.driver.api.core.cql.BoundStatement;
import pl.nbd.infrastructure.cassandra.entity.client.ClientByPersonalIdEntity;
import java.util.UUID;

@Dao
public interface ClientByPersonalIdDao {
    @Select
    ClientByPersonalIdEntity find(String personalId);

    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    void save(ClientByPersonalIdEntity entity);

    @Delete
    void delete(ClientByPersonalIdEntity entity);
    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    BoundStatement saveStatement(ClientByPersonalIdEntity entity);

    @Delete
    BoundStatement deleteStatement(ClientByPersonalIdEntity entity);
}
