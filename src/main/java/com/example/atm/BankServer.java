package com.example.atm;

import java.util.*;

public class BankServer {

    private Map<String, Account> accounts;        
    private Map<String, String> cardToAccount;      
    private Map<String, List<Transaction>> transactions;

    public BankServer() {
        accounts = new HashMap<>();
        cardToAccount = new HashMap<>();
        transactions = new HashMap<>();
        seedSampleData();
    }

    private void seedSampleData() {
        Account a1 = new Account("ACC1001", "Apan Sirohi", 15000.0, "1234");
        Account a2 = new Account("ACC1002", "Chetna Sirohi", 80000.0, "5678");

        accounts.put(a1.getAccountNumber(), a1);
        accounts.put(a2.getAccountNumber(), a2);

        cardToAccount.put("CARD1111", a1.getAccountNumber());
        cardToAccount.put("CARD2222", a2.getAccountNumber());

        transactions.put(a1.getAccountNumber(), new ArrayList<>());
        transactions.put(a2.getAccountNumber(), new ArrayList<>());
    }

    public boolean isValidCard(String cardNo) {
        return cardToAccount.containsKey(cardNo);
    }

    public boolean verifyPIN(String cardNo, String pin) {
        String accNo = cardToAccount.get(cardNo);
        if (accNo == null) return false;
        Account acc = accounts.get(accNo);
        return acc != null && acc.getPin().equals(pin);
    }

    public String getAccountNumberForCard(String cardNo) {
        return cardToAccount.get(cardNo);
    }

    public String getAccountHolderName(String cardNo) {
        String accNo = cardToAccount.get(cardNo);
        if (accNo == null) return "";
        Account acc = accounts.get(accNo);
        return acc != null ? acc.getHolderName() : "";
    }

    public double getBalance(String cardNo) {
        String accNo = cardToAccount.get(cardNo);
        Account acc = accounts.get(accNo);
        if (acc == null) return 0.0;
        return acc.getBalance();
    }

    public boolean withdraw(String cardNo, double amount) {
        String accNo = cardToAccount.get(cardNo);
        Account acc = accounts.get(accNo);
        if (acc == null) return false;

        if (acc.getBalance() >= amount) {
            acc.debit(amount);
            Transaction t = new Transaction(TransactionType.WITHDRAWAL, amount, "Cash withdrawal");
            transactions.get(accNo).add(t);
            return true;
        } else {
            return false;
        }
    }

    public boolean changePIN(String cardNo, String newPin) {
        String accNo = cardToAccount.get(cardNo);
        Account acc = accounts.get(accNo);
        if (acc == null) return false;

        acc.setPin(newPin);
        Transaction t = new Transaction(TransactionType.PIN_CHANGE, 0.0, "PIN changed");
        transactions.get(accNo).add(t);
        return true;
    }

    public List<Transaction> getMiniStatement(String accNo) {
        List<Transaction> list = transactions.get(accNo);
        if (list == null) return new ArrayList<>();
        int size = list.size();
        int fromIndex = Math.max(0, size - 5);
        return list.subList(fromIndex, size);
    }
}
