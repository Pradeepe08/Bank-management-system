
package com.bank.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bank.enums.AccountStatus;
import com.bank.enums.TransactionType;
import com.bank.exception.ResourceNotFoundException;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;

    private final TransactionRepository transactionRepository;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // Deposit Money
    @Transactional
    public Transaction deposit(String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        Account account = getActiveAccount(accountNumber);

        account.setBalance(account.getBalance().add(amount));

        accountRepository.save(account);

        return saveTransaction(
                account,
                TransactionType.DEPOSIT,
                amount,
                "Money deposited successfully"
        );
    }

    // Withdraw Money
    @Transactional
    public Transaction withdraw(String accountNumber, BigDecimal amount) {

        validateAmount(amount);

        Account account = getActiveAccount(accountNumber);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));

        accountRepository.save(account);

        return saveTransaction(
                account,
                TransactionType.WITHDRAWAL,
                amount,
                "Money withdrawn successfully"
        );
    }

    // Transfer Money
    @Transactional
    public String transfer(
            String fromAccountNumber,
            String toAccountNumber,
            BigDecimal amount) {

        validateAmount(amount);

        if (fromAccountNumber == null ||
                toAccountNumber == null ||
                fromAccountNumber.equals(toAccountNumber)) {

            throw new IllegalArgumentException(
                    "Invalid transfer account details");
        }

        Account fromAccount = getActiveAccount(fromAccountNumber);

        Account toAccount = getActiveAccount(toAccountNumber);

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        // Debit sender account
        fromAccount.setBalance(
                fromAccount.getBalance().subtract(amount));

        // Credit receiver account
        toAccount.setBalance(
                toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // Sender transaction record
        saveTransaction(
                fromAccount,
                TransactionType.TRANSFER,
                amount,
                "Money transferred to " + toAccountNumber
        );

        // Receiver transaction record
        saveTransaction(
                toAccount,
                TransactionType.DEPOSIT,
                amount,
                "Money received from " + fromAccountNumber
        );

        return "Money transferred successfully";
    }

    // Transaction History
    public List<Transaction> getTransactionHistory(Long accountId) {

        return transactionRepository
                .findByAccountAccountIdOrderByTransactionDateDesc(accountId);
    }

    // Check Account Status
    private Account getActiveAccount(String accountNumber) {

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        if (!AccountStatus.ACTIVE.name().equals(account.getAccountStatus())) {

            throw new IllegalArgumentException(
                    "Account is closed or inactive. Transactions are not allowed.");
        }

        return account;
    }

    // Validate Amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }
    }

    // Save Transaction
    private Transaction saveTransaction(
            Account account,
            TransactionType type,
            BigDecimal amount,
            String description) {

        Transaction transaction = new Transaction();

        transaction.setTransactionReference(
                UUID.randomUUID().toString());

        transaction.setTransactionType(type.name());

        transaction.setAmount(amount);

        transaction.setDescription(description);

        transaction.setTransactionStatus("SUCCESS");

        transaction.setTransactionDate(LocalDateTime.now());

        transaction.setAccount(account);

        return transactionRepository.save(transaction);
    }
}
