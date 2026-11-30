package pl.nbd.infrastructure.cassandra.util;

import com.datastax.oss.driver.api.core.addresstranslation.AddressTranslator;
import com.datastax.oss.driver.api.core.context.DriverContext;

import java.net.InetSocketAddress;
import java.util.Map;

public final class DockerAddressTranslator implements AddressTranslator {
    private static final Map<String, Integer> HOST_PORTS = Map.of(
        "172.25.0.101", 9142,
        "172.25.0.102", 9143,
        "172.24.0.101", 9042,
        "172.24.0.102", 9043,
        "172.24.0.103", 9044
    );

    public DockerAddressTranslator(DriverContext context) {
    }

    @Override
    public InetSocketAddress translate(InetSocketAddress address) {
        String host = address.getAddress().getHostAddress();
        Integer port = HOST_PORTS.get(host);
        return port == null ? address : new InetSocketAddress("127.0.0.1", port);
    }

    @Override
    public void close() {
    }
}
