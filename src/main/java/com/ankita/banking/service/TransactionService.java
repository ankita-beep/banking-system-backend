package com.ankita.banking.service;

import com.ankita.banking.dto.request.DepositRequest;
import com.ankita.banking.dto.request.TransferRequest;
import com.ankita.banking.dto.request.WithdrawRequest;
import com.ankita.banking.dto.response.TransactionResponse;
import com.ankita.banking.entity.Account;
import com.ankita.banking.entity.Transaction;
import com.ankita.banking.entity.TransactionType;
import com.ankita.banking.entity.User;
import com.ankita.banking.exception.AccountNotFoundException;
import com.ankita.banking.exception.InsufficientBalanceException;
import com.ankita.banking.exception.UserNotFoundException;
import com.ankita.banking.repository.AccountRepository;
import com.ankita.banking.repository.TransactionRepository;
import com.ankita.banking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public TransactionResponse deposit(DepositRequest request) {
        Account account = getCurrentUserAccount();

        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(TransactionType.DEPOSIT)
                .toAccountNumber(account.getAccountNumber())
                .account(account)
                .build();

        transactionRepository.save(transaction);

        return mapToResponse(transaction);
    }

    @Transactional
    public TransactionResponse withdraw(WithdrawRequest request) {
        Account account = getCurrentUserAccount();

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient funds");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(TransactionType.WITHDRAW)
                .fromAccountNumber(account.getAccountNumber())
                .account(account)
                .build();

        transactionRepository.save(transaction);

        return mapToResponse(transaction);
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request) {
        Account fromAccount = getCurrentUserAccount();
        Account toAccount = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException("Recipient account not found"));

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient funds");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(TransactionType.TRANSFER)
                .fromAccountNumber(fromAccount.getAccountNumber())
                .toAccountNumber(toAccount.getAccountNumber())
                .account(fromAccount)
                .build();

        // Optionally save a transaction record for the receiver too?
        // Requirement says "Store transaction". Usually we store it for the initiator
        // or both.
        // For simplicity and "Transaction History" requirement for logged-in user,
        // storing it linked to the sender (who initiated) is primary.
        // If receiver wants to see it, we might need another record or query by
        // toAccount.
        // Given the requirement "Return list of transactions for logged-in user",
        // if I look at Transaction entity, it has `account_id` (owner).
        // So the sender sees the debit. The receiver won't see it in their history
        // unless we save another record
        // or query differently.
        // Let's stick to the sender's perspective for now as it's the active action.

        transactionRepository.save(transaction);

        return mapToResponse(transaction);
    }

    public List<TransactionResponse> getHistory() {
        Account account = getCurrentUserAccount();
        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByTimestampDesc(account.getId());
        return transactions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Account getCurrentUserAccount() {
        User user = getCurrentUser();
        return accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
    }

    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof UserDetails) {
            email = ((UserDetails) principal).getUsername();
        } else {
            email = principal.toString();
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .amount(transaction.getAmount())
                .type(transaction.getType())
                .fromAccountNumber(transaction.getFromAccountNumber())
                .toAccountNumber(transaction.getToAccountNumber())
                .timestamp(transaction.getTimestamp())
                .build();
    }
}
