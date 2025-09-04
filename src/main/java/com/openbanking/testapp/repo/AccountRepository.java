package com.openbanking.testapp.repo;

import com.openbanking.testapp.entity.Account;
import com.openbanking.testapp.types.Iban;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByIban(Iban iban);
}
