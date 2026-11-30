package pl.nbd.infrastructure.cassandra.mapper;

import pl.nbd.bank.bank.account.Account;
import pl.nbd.bank.bank.client.Address;
import pl.nbd.bank.bank.client.Client;
import pl.nbd.bank.bank.client.PersonalId;
import pl.nbd.infrastructure.cassandra.entity.client.ClientByIdEntity;
import pl.nbd.infrastructure.cassandra.entity.client.ClientByPersonalIdEntity;
import pl.nbd.infrastructure.cassandra.entity.client.ClientData;

import java.util.List;

public final class ClientMapper {
    public ClientByIdEntity toById(Client client) {
        Address a = client.getAddress();
        return new ClientByIdEntity(client.getId(), client.getPersonalId().value(), client.getFirstName(), client.getLastName(), a.country(), a.city(), a.street(), a.streetNumber(), a.apartmentNumber(), a.zipCode());
    }

    public ClientByPersonalIdEntity toByPersonalId(Client client) {
        Address a = client.getAddress();
        return new ClientByPersonalIdEntity(client.getId(), client.getPersonalId().value(), client.getFirstName(), client.getLastName(), a.country(), a.city(), a.street(), a.streetNumber(), a.apartmentNumber(), a.zipCode());
    }

    public Client toDomain(ClientData data, List<Account> accounts) {
        Address address = new Address(data.getCountry(), data.getCity(), data.getStreet(), data.getStreetNumber(), data.getApartmentNumber(), data.getZipCode());
        return new Client(data.getClientId(), data.getFirstName(), data.getLastName(), new PersonalId(data.getPersonalId()), address, accounts);
    }
}
