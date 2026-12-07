
package com.bank.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.enums.AccountStatus;
import com.bank.enums.AccountType;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.repository.AccountRepository;
import com.bank.repository.CustomerRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    private final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    // Create New Account
    public Account createAccount(
            Long customerId, AccountType accountType) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        Account account = new Account();

        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(accountType.name());
        account.setBalance(BigDecimal.ZERO);
        account.setAccountStatus(AccountStatus.ACTIVE.name());
        account.setCustomer(customer);

        return accountRepository.save(account);
    }

    // Get Customer Accounts
    public List<Account> getCustomerAccounts(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        return accountRepository.findByCustomerCustomerId(customerId);
    }

    // Get Account By Number
    public Account getAccountByNumber(String accountNumber) {

        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));
    }

    // Get Account Balance
    public BigDecimal getBalance(String accountNumber) {

        Account account = getAccountByNumber(accountNumber);

        return account.getBalance();
    }

    // Close Account
    @Transactional
    public Account closeAccount(Long customerId, String accountNumber) {

        Account account = getAccountByNumber(accountNumber);

        // Check Account Ownership
        if (!account.getCustomer().getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException(
                    "You are not authorized to close this account");
        }

        // Check Account Status
        if (AccountStatus.INACTIVE.name().equals(account.getAccountStatus())) {
            throw new IllegalArgumentException(
                    "Account is already closed");
        }

        if (!AccountStatus.ACTIVE.name().equals(account.getAccountStatus())) {
            throw new IllegalArgumentException(
                    "Only active accounts can be closed");
        }

        // Check Account Balance
        if (account.getBalance() == null ||
                account.getBalance().compareTo(BigDecimal.ZERO) != 0) {

            throw new IllegalArgumentException(
                    "Account balance must be zero before closing");
        }

        // Change Account Status
        account.setAccountStatus(AccountStatus.INACTIVE.name());

        return accountRepository.save(account);
    }

    // Generate Account Number
    private synchronized String generateAccountNumber() {

        List<Account> accounts = accountRepository.findAll();

        int lastNumber = 100;

        for (Account account : accounts) {

            String number = account.getAccountNumber();

            if (number != null && number.startsWith("PD05")) {

                try {
                    int currentNumber =
                            Integer.parseInt(number.substring(4));

                    if (currentNumber > lastNumber) {
                        lastNumber = currentNumber;
                    }

                } catch (NumberFormatException ignored) {
                    // Ignore invalid account number formats
                }
            }
        }

        int nextNumber = lastNumber + 1;

        return "PD05" + String.format("%03d", nextNumber);
    }
}
