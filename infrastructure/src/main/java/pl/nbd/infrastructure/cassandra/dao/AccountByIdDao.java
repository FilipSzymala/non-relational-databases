package pl.nbd.infrastructure.cassandra.dao;

import com.datastax.oss.driver.api.mapper.annotations.*;
import com.datastax.oss.driver.api.core.cql.BoundStatement;
import pl.nbd.infrastructure.cassandra.entity.account.AccountByIdEntity;
import java.util.UUID;

@Dao
public interface AccountByIdDao {
    @Select
    AccountByIdEntity find(UUID accountId);

    @Insert(ifNotExists = true, nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    boolean insertIfAbsent(AccountByIdEntity entity);

    @Update(customIfClause = "version = :expectedVersion AND account_type = :expectedType", nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    boolean updateIfVersion(AccountByIdEntity entity, UUID expectedVersion, String expectedType);

    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    void save(AccountByIdEntity entity);

    @Delete
    void delete(AccountByIdEntity entity);
    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    BoundStatement saveStatement(AccountByIdEntity entity);

    @Delete
    BoundStatement deleteStatement(AccountByIdEntity entity);
}
