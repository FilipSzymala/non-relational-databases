package pl.nbd.infrastructure.cassandra.adapter;

import com.datastax.oss.driver.api.core.CqlSession;
import org.junit.jupiter.api.Test;
import pl.nbd.bank.bank.client.Address;
import pl.nbd.bank.bank.client.Client;
import pl.nbd.bank.bank.client.PersonalId;
import pl.nbd.infrastructure.cassandra.util.CassandraSessionFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class CassandraFailoverTest {
    @Test
    void twoNodeQuorumIsUnavailableWhenOneNodeStops() throws Exception {
//        assumeTrue(Boolean.getBoolean("cassandra.failover.two"));
        boolean legacy = Boolean.getBoolean("cassandra.integration.legacyPorts");
        Path compose = Path.of("src", "Docker", "docker-compose-2.yml").toAbsolutePath();
        try (CqlSession session = legacy ? CassandraSessionFactory.connectThreeNodes() : CassandraSessionFactory.connectTwoNodes()) {
            String keyspace = "failover_" + UUID.randomUUID().toString().replace("-", "");
            session.execute("CREATE KEYSPACE " + keyspace + " WITH replication = {'class':'NetworkTopologyStrategy','dc1':2}");
            try {
                session.execute("CREATE TABLE " + keyspace + ".probe (id uuid PRIMARY KEY, value text)");
                UUID id = UUID.randomUUID();
                session.execute(session.prepare("INSERT INTO " + keyspace + ".probe (id, value) VALUES (?, ?)").bind(id, "before"));
                try {
                    docker(compose, "stop", "cassandra2");
                    awaitNodeStatus(compose, legacy ? "172.24.0.102" : "172.25.0.102", "DN");
                    assertThrows(com.datastax.oss.driver.api.core.DriverException.class,
                        () -> session.execute(session.prepare("SELECT * FROM " + keyspace + ".probe WHERE id = ?").bind(id)));
                    var statement = session.prepare("SELECT value FROM " + keyspace + ".probe WHERE id = ?")
                        .bind(id).setConsistencyLevel(com.datastax.oss.driver.api.core.DefaultConsistencyLevel.LOCAL_ONE);
                    assertEquals("before", java.util.Objects.requireNonNull(session.execute(statement).one()).getString("value"));
                } finally {
                    docker(compose, "start", "cassandra2");
                    awaitNodeStatus(compose, legacy ? "172.24.0.102" : "172.25.0.102", "UN");
                }
            } finally {
                session.execute("DROP KEYSPACE " + keyspace);
            }
        }
    }

    @Test
    void threeNodeClusterSupportsReadsAndWritesWithOneNodeStopped() throws Exception {
        assumeTrue(Boolean.getBoolean("cassandra.failover"));
        Path compose = Path.of("src", "Docker", "docker-compose-3.yml").toAbsolutePath();
        try (CqlSession session = CassandraSessionFactory.connectThreeNodes()) {
            CassandraRepositories repositories = new CassandraRepositories(session);
            UUID id = UUID.randomUUID();
            String personalId = String.format("%011d", Math.floorMod(id.getLeastSignificantBits(), 100_000_000_000L));
            Client client = new Client(id, "Anna", "Nowak", new PersonalId(personalId),
                new Address("PL", "Lodz", "Dluga", "1", null, "90-001"));
            repositories.clients().save(client);
            try {
                docker(compose, "stop", "cassandra3");
                awaitNodeStatus(compose, "172.24.0.103", "DN");
                assertEquals(id, repositories.clients().findById(id).orElseThrow().getId());
                client.setLastName("Kowalska");
                repositories.clients().save(client);
                assertEquals("Kowalska", repositories.clients().findByPersonalId(client.getPersonalId()).orElseThrow().getLastName());
            } finally {
                docker(compose, "start", "cassandra3");
                repositories.clients().deleteById(id);
            }
        }
    }

    private static void awaitNodeStatus(Path compose, String address, String expectedStatus) throws Exception {
        Instant deadline = Instant.now().plus(Duration.ofMinutes(2));
        while (Instant.now().isBefore(deadline)) {
            String status = docker(compose, "exec", "-T", "cassandra1", "nodetool", "status");
            if (status.lines().anyMatch(line -> line.trim().startsWith(expectedStatus) && line.contains(address))) {
                return;
            }
            Thread.sleep(1000);
        }
        throw new AssertionError("Node did not reach expected status");
    }

    private static String docker(Path compose, String... arguments) throws IOException, InterruptedException {
        java.util.List<String> command = new java.util.ArrayList<>();
        String composePath = compose.toString();
        if (Boolean.getBoolean("cassandra.docker.wsl")) {
            command.addAll(java.util.List.of("wsl", "-d", "Ubuntu", "--"));
            composePath = "/mnt/" + Character.toLowerCase(composePath.charAt(0))
                + composePath.substring(2).replace('\\', '/');
        }
        command.addAll(java.util.List.of("docker", "compose", "-f", composePath));
        command.addAll(java.util.List.of(arguments));
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        assertTrue(process.waitFor(2, TimeUnit.MINUTES), "Docker command timed out");
        String output = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        assertEquals(0, process.exitValue(), output);
        return output;
    }
}
