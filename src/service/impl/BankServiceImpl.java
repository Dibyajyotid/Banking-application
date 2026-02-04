package service.impl;

import domain.Account;
import domain.Customer;
import domain.Transaction;
import domain.Type;
import exceptions.AccountNotFound;
import exceptions.InsufficientFunds;
import exceptions.ValidationException;
import repository.AccountRepository;
import repository.CustomerRepository;
import repository.TransactionRepository;
import service.BankService;
import util.Validation;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {

    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();

    private final Validation<String> validateName = name -> {
        if (name == null || name.isBlank()) throw new ValidationException("Name is required");
    };
    private final Validation<String> validateEmail = email -> {
        if (email == null || !email.contains("@")) throw new ValidationException("email is required");
    };
    private final Validation<String> validateType = type -> {
        if (type == null || !(type.equalsIgnoreCase("SAVINGS") || type.equalsIgnoreCase("CURRENT")))
            throw new ValidationException("Account type must be SAVINGS / CURRENT");
    };
    private final Validation<Double> validateAmountPositive = amount -> {
        if (amount == null || amount < 0)
            throw new ValidationException("Please enter a valid amount");
    };

    //opening account implementation
    @Override
    public String openAccount(String name, String email, String accountType) {
        //validations
        validateName.validate(name);
        validateEmail.validate(email);
        validateType.validate(accountType);

        String customerId = UUID.randomUUID().toString();
        Customer c = new Customer(customerId, name, email);
        customerRepository.save(c);

        String accountNumber = getAccountNumber(); //

        Account account = new Account(accountNumber, accountType, (double) 0, customerId);

        //saving the account in the map
        accountRepository.save(account);

        return accountNumber;
    }

    @Override
    public List<Account> listAccounts() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
        validateAmountPositive.validate(amount);
        Account account = accountRepository.findByNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFound("Account not found: " + accountNumber));
        account.setBalance(account.getBalance() + amount);

        Transaction transaction = new Transaction(UUID.randomUUID().toString(), 
                Type.DEPOSIT, account.getAccountNumber(), amount, LocalDateTime.now(), note);
        transactionRepository.add(transaction);
    }

    @Override
    public void withdraw(String accountNumber, Double amount, String note) {
        validateAmountPositive.validate(amount);
        Account account = accountRepository.findByNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFound("Account not found: "+ accountNumber));

        if (account.getBalance().compareTo(amount) < 0 ) {
            throw new InsufficientFunds("Insufficient Balance: "+ account.getBalance());
        } else {
            account.setBalance(account.getBalance() - amount);
        }

        Transaction transaction = new Transaction(UUID.randomUUID().toString(),
                Type.WITHDRAW, account.getAccountNumber(), amount, LocalDateTime.now(), note);
        transactionRepository.add(transaction);
    }

    @Override
    public void transfer(String fromAccount, String toAccount, Double amount, String note) {
        validateAmountPositive.validate(amount);
        if (fromAccount.equals(toAccount))
            throw new ValidationException("Cannot transfer to Own Account");

        Account fromAcc = accountRepository.findByNumber(fromAccount)
                .orElseThrow(() -> new AccountNotFound("Account not found: " + fromAccount));
        Account toAcc = accountRepository.findByNumber(toAccount)
                .orElseThrow(() -> new AccountNotFound("Account not found: " + toAccount));

        if (fromAcc.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFunds("Insufficient Balance");
        } else {
            fromAcc.setBalance(fromAcc.getBalance() - amount);
            toAcc.setBalance(toAcc.getBalance() + amount);
        }

        Transaction txOut = new Transaction(UUID.randomUUID().toString(),
                Type.TRANSFER_OUT, fromAcc.getAccountNumber(), amount, LocalDateTime.now(), note);
        transactionRepository.add(txOut);

        Transaction txIn = new Transaction(UUID.randomUUID().toString(),
                Type.TRANSFER_IN, toAcc.getAccountNumber(), amount, LocalDateTime.now(), note);
        transactionRepository.add(txIn);

    }

    @Override
    public List<Transaction> getStatement(String account) {
        return transactionRepository.findByAccount(account).stream()
                .sorted().collect(Collectors.toList());
    }

    @Override
    public List<Account> searchAccountsByCustomerName(String q) {
        String query = (q == null) ? "" : q.toLowerCase();

//        List<Account> result = new ArrayList<>();
//        for (Customer c : customerRepository.findAll()) {
//            if (c.getName().toLowerCase().contains(query))
//                result.addAll(accountRepository.findByCustomerId(c.getId()));
//        }
//        result.sort(Comparator.comparing(Account::getAccountNumber));
//        return result;

        //now the same above operations using streams
        return customerRepository.findAll().stream()
                .filter(c -> c.getName().toLowerCase().contains(query))
                .flatMap(c -> accountRepository.findByCustomerId(c.getId()).stream())
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .collect(Collectors.toList());
    }


    //helper method to generate account number
    private String getAccountNumber() {

        // String accountNumber = UUID.randomUUID().toString();
        int size = accountRepository.findAll().size() + 1;
        return String.format("AC%06d", size);
    }
}
