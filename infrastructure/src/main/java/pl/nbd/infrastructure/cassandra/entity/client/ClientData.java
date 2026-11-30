package pl.nbd.infrastructure.cassandra.entity.client;

import java.util.UUID;

public interface ClientData {
    UUID getClientId();
    String getPersonalId();
    String getFirstName();
    String getLastName();
    String getCountry();
    String getCity();
    String getStreet();
    String getStreetNumber();
    String getApartmentNumber();
    String getZipCode();
}
