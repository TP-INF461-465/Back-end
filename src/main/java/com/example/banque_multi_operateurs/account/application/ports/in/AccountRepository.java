package com.example.banque_multi_operateurs.account.application.ports.in;

import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.core.application.ports.in.GenericRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends GenericRepository<Account> {

    Optional<Account> findByNumber(String number);

    List<Account> findByUserId(String userId);
}
