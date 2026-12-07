
package com.bank.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.repository.AccountRepository;
import com.bank.repository.CustomerRepository;

@Service
public class AdminService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    public AdminService(
            CustomerRepository customerRepository,
            AccountRepository accountRepository) {

        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    public List<Customer> getAllCustomers() {

        return customerRepository.findAll();
    }

    public List<Account> getAllAccounts() {

        return accountRepository.findAll();
    }

    public long getTotalCustomers() {

        return customerRepository.count();
    }

    public long getTotalAccounts() {

        return accountRepository.count();
    }
}
