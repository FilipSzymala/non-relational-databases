package pl.nbd.infrastructure.cassandra.util;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.config.DefaultDriverOption;
import com.datastax.oss.driver.api.core.config.DriverConfigLoader;
import com.datastax.oss.driver.api.core.CqlSessionBuilder;

import java.net.InetSocketAddress;
import java.time.Duration;

public final class CassandraSessionFactory {
    private CassandraSessionFactory() {
    }

    public static CqlSession connectTwoNodes() {
        return connect(9142, 9143);
    }

    public static CqlSession connectThreeNodes() {
        return connect(9042, 9043, 9044);
    }

    private static CqlSession connect(int... ports) {
        DriverConfigLoader config = DriverConfigLoader.programmaticBuilder()
            .withString(DefaultDriverOption.ADDRESS_TRANSLATOR_CLASS, DockerAddressTranslator.class.getName())
            .withString(DefaultDriverOption.REQUEST_CONSISTENCY, "LOCAL_QUORUM")
            .withDuration(DefaultDriverOption.REQUEST_TIMEOUT, Duration.ofSeconds(10))
            .build();

        CqlSessionBuilder builder = CqlSession.builder()
            .withConfigLoader(config)
            .withLocalDatacenter("dc1");

        for (int port : ports) {
            builder.addContactPoint(new InetSocketAddress("127.0.0.1", port));
        }
        return builder.build();
    }
}
