package pl.nbd.infrastructure.cassandra.util;

import com.datastax.oss.driver.api.core.CqlSession;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class CassandraSchemaInitializer {
    private CassandraSchemaInitializer() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1 || (!args[0].equals("2") && !args[0].equals("3"))) {
            throw new IllegalArgumentException("Podaj liczbę węzłów klastra: 2 lub 3");
        }

        try (CqlSession session = args[0].equals("2")
            ? CassandraSessionFactory.connectTwoNodes()
            : CassandraSessionFactory.connectThreeNodes()) {
            executeScript(session, "/cassandra/keyspace-" + args[0] + ".cql");
            executeScript(session, "/cassandra/tables.cql");
        }
        System.out.println("Schemat Cassandry został utworzony.");
    }

    private static void executeScript(CqlSession session, String resource) throws IOException {
        try (InputStream input = CassandraSchemaInitializer.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IOException("Nie znaleziono pliku " + resource);
            }
            String script = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            for (String statement : script.split(";")) {
                if (!statement.isBlank()) {
                    session.execute(statement.trim());
                }
            }
        }
    }
}
