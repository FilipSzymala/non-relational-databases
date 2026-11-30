package pl.nbd.bank.repository;

import pl.nbd.bank.bank.account.Account;
import java.util.UUID;

public record VersionedAccount(Account account, UUID version) {
}
