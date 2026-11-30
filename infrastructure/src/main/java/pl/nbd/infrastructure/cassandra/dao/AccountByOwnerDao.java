package pl.nbd.infrastructure.cassandra.dao;

import com.datastax.oss.driver.api.mapper.annotations.*;
import com.datastax.oss.driver.api.core.cql.BoundStatement;
import com.datastax.oss.driver.api.core.PagingIterable;
import pl.nbd.infrastructure.cassandra.entity.account.AccountByOwnerEntity;
import java.util.UUID;

@Dao
public interface AccountByOwnerDao {
    @Select
    PagingIterable<AccountByOwnerEntity> find(UUID ownerId);

    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    void save(AccountByOwnerEntity entity);

    @Delete
    void delete(AccountByOwnerEntity entity);
    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    BoundStatement saveStatement(AccountByOwnerEntity entity);

    @Delete
    BoundStatement deleteStatement(AccountByOwnerEntity entity);
}
