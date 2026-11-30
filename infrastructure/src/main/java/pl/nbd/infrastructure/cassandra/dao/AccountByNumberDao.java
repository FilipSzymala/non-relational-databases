package pl.nbd.infrastructure.cassandra.dao;

import com.datastax.oss.driver.api.mapper.annotations.*;
import com.datastax.oss.driver.api.core.cql.BoundStatement;
import pl.nbd.infrastructure.cassandra.entity.account.AccountByNumberEntity;
import java.util.UUID;

@Dao
public interface AccountByNumberDao {
    @Select
    AccountByNumberEntity find(String accountNumber);

    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    void save(AccountByNumberEntity entity);

    @Delete
    void delete(AccountByNumberEntity entity);
    @Insert(nullSavingStrategy = com.datastax.oss.driver.api.mapper.entity.saving.NullSavingStrategy.SET_TO_NULL)
    BoundStatement saveStatement(AccountByNumberEntity entity);

    @Delete
    BoundStatement deleteStatement(AccountByNumberEntity entity);
}
