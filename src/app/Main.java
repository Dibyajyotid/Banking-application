package app;

import service.BankService;
import service.impl.BankServiceImpl;

import java.util.Scanner;

public class Main {
    static void main(String[] args) {

        //to use scanner class we need to make a scanner object
        Scanner scanner = new Scanner(System.in);

        BankService bankService = new BankServiceImpl();

        System.out.println("Welcome to our Bank");

        boolean running = true;
        while (running) {
            System.out.println("""
                1) Open Account
                2) Deposit
                3) Withdraw
                4) Transfer
                5) Account Statement
                6) List Accounts
                7) Search Accounts by Customer Name
                0) Exit
                """);

            System.out.println("Choose from the above options: ");
            String choice =  scanner.nextLine().trim();

            System.out.println("Chosen: "+ choice);

            switch (choice) {
                case "0" -> running = false;
                case "1" -> openAccount(scanner, bankService);
                case "2" -> deposit(scanner, bankService);
                case "3" -> withdraw(scanner, bankService);
                case "4" -> transfer(scanner, bankService);
                case "5" -> accountStatement(scanner, bankService);
                case "6" -> listAccounts(scanner, bankService);
                case "7" -> searchAccountsByName(scanner, bankService);
            }
        }
    }

    private static void openAccount(Scanner scanner, BankService bankService) {
        System.out.println("Customer name: ");
        String name = scanner.nextLine().trim();

        System.out.println("Customer email: ");
        String email = scanner.nextLine().trim();

        System.out.println("Account Type (SAVINGS/CURRENT): ");
        String type = scanner.nextLine().trim();

        System.out.println("Initial Deposit (blank for 0): ");
        String inputAmount = scanner.nextLine().trim();
        if (inputAmount.isBlank()) inputAmount = "0";
        double amountStr = Double.parseDouble(inputAmount);

        String accountNumber = bankService.openAccount(name, email, type);
        if (amountStr > 0) {
            bankService.deposit(accountNumber, amountStr, "Initial Amount");
        }

        System.out.println("Account opened " + accountNumber);
    }

    private static void deposit(Scanner scanner, BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber = scanner.nextLine().trim();

        System.out.println("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());

        bankService.deposit(accountNumber, amount, "Deposit");

        System.out.println("Amount Deposited: "+ amount);
    }

    private static void withdraw(Scanner scanner, BankService bankService) {
        System.out.println("Account Number: ");
        String accountNumber = scanner.nextLine().trim();

        System.out.println("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());

        bankService.withdraw(accountNumber, amount, "Withdrawal");

        System.out.println("Amount withdrawn: "+ amount);
    }

    private static void transfer(Scanner scanner, BankService bankService) {
        System.out.println("From Account: ");
        String fromAccount = scanner.nextLine().trim();

        System.out.println("To Account: ");
        String toAccount = scanner.nextLine().trim();

        System.out.println("Enter Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());

        bankService.transfer(fromAccount, toAccount, amount, "Transfer");
    }

    private static void accountStatement(Scanner scanner, BankService bankService) {
        System.out.println("Account Number: ");
        String account = scanner.nextLine().trim();

        bankService.getStatement(account).forEach(t -> {
            System.out.println(t.getTimeStamp() + " | " + t.getType() + " | " + t.getAmount() + " | " + t.getNote());
        });
    }

    private static void listAccounts(Scanner scanner, BankService bankService) {
        bankService.listAccounts().forEach(a -> {
            System.out.println(a.getAccountNumber() + " | " + a.getAccountType() + " | " + a.getBalance());
        });
    }

    private static void searchAccountsByName(Scanner scanner, BankService bankService) {
        System.out.println("Customer name Contains: ");
        String q = scanner.nextLine().trim();

        bankService.searchAccountsByCustomerName(q).forEach(account ->
                System.out.println(account.getAccountNumber() + " | " + account.getAccountType() + " | " + account.getBalance())
        );
    }
}
