
package com.bank.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.bank.dto.DashboardResponse;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.repository.AccountRepository;
import com.bank.repository.CustomerRepository;
import com.bank.repository.TransactionRepository;

@Service
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public DashboardService(
            CustomerRepository customerRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public DashboardResponse getDashboard(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        List<Account> accounts =
                accountRepository.findByCustomerCustomerId(customerId);

        BigDecimal totalBalance = BigDecimal.ZERO;
        int totalTransactions = 0;

        for (Account account : accounts) {

            if (account.getBalance() != null) {
                totalBalance = totalBalance.add(account.getBalance());
            }

            totalTransactions += transactionRepository
                    .findByAccountAccountIdOrderByTransactionDateDesc(
                            account.getAccountId()).size();
        }

        DashboardResponse response = new DashboardResponse();

        response.setCustomerName(customer.getFullName());
        response.setTotalAccounts(accounts.size());
        response.setTotalBalance(totalBalance);
        response.setTotalTransactions(totalTransactions);

        return response;
    }
}
