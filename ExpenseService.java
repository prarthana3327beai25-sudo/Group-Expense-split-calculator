package com.groupsplit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class ExpenseService {
    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public void addMember(String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Member name cannot be empty.");
        }
        String cleaned = name.trim();
        boolean exists = repository.getMembers().stream()
                .anyMatch(m -> m.getName().equalsIgnoreCase(cleaned));
        if (exists) {
            throw new IllegalArgumentException("That member already exists.");
        }
        repository.addMember(cleaned);
    }

    public void addExpense(String description, double amount, int payerId)
            throws SQLException, InvalidExpenseException {
        if (description == null || description.trim().isEmpty()) {
            throw new InvalidExpenseException("Description cannot be empty.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidExpenseException("Amount must be greater than zero.");
        }
        boolean payerExists = repository.getMembers().stream()
                .anyMatch(m -> m.getId() == payerId);
        if (!payerExists) {
            throw new InvalidExpenseException("Please select a valid member ID.");
        }
        repository.addExpense(description.trim(), amount, payerId);
    }

    public List<Member> getMembers() throws SQLException {
        return repository.getMembers();
    }

    public List<Expense> getExpenses() throws SQLException {
        return repository.getExpenses();
    }

    public void printExpenseHistory() throws SQLException {
        List<Member> members = repository.getMembers();
        Map<Integer, String> names = members.stream()
                .collect(Collectors.toMap(Member::getId, Member::getName));

        // ArrayList stores the expenses; Collections sorts them for display.
        ArrayList<Expense> expenses = new ArrayList<>(repository.getExpenses());
        Collections.sort(expenses,
                Comparator.comparing(Expense::getCreatedAt).reversed());

        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }

        expenses.forEach(e -> System.out.printf(
                "#%d | %-22s | Rs. %s | Paid by %s%n",
                e.getId(), e.getDescription(), e.getAmount().toPlainString(),
                names.getOrDefault(e.getPaidByMemberId(), "Unknown")));
    }

    public void printSettlement() throws SQLException {
        List<Member> members = repository.getMembers();
        List<Expense> expenses = repository.getExpenses();

        if (members.isEmpty()) {
            System.out.println("Add members first.");
            return;
        }
        if (expenses.isEmpty()) {
            System.out.println("Add expenses first.");
            return;
        }

        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal share = total.divide(
                BigDecimal.valueOf(members.size()), 2, RoundingMode.HALF_UP);

        // HashMap keeps the amount each member has paid.
        HashMap<Integer, BigDecimal> paidMap = new HashMap<>();
        for (Member member : members) {
            paidMap.put(member.getId(), BigDecimal.ZERO);
        }
        for (Expense expense : expenses) {
            paidMap.merge(expense.getPaidByMemberId(),
                    expense.getAmount(), BigDecimal::add);
        }

        System.out.println("\nTotal group spending: Rs. " + total);
        System.out.println("Equal share per person: Rs. " + share);
        System.out.println("\nMember balances:");

        ArrayList<Balance> creditors = new ArrayList<>();
        ArrayList<Balance> debtors = new ArrayList<>();

        for (Member member : members) {
            BigDecimal balance = paidMap.get(member.getId()).subtract(share);
            System.out.printf("%-18s Paid: Rs. %-10s Balance: %s Rs. %s%n",
                    member.getName(), paidMap.get(member.getId()),
                    balance.signum() >= 0 ? "Gets back" : "Owes",
                    balance.abs());

            if (balance.compareTo(new BigDecimal("0.01")) > 0) {
                creditors.add(new Balance(member.getName(), balance));
            } else if (balance.compareTo(new BigDecimal("-0.01")) < 0) {
                debtors.add(new Balance(member.getName(), balance.abs()));
            }
        }

        // Collections sorts both lists from largest balance to smallest.
        creditors.sort((a, b) -> b.amount.compareTo(a.amount));
        debtors.sort((a, b) -> b.amount.compareTo(a.amount));

        System.out.println("\nSuggested settlements:");
        int i = 0, j = 0;
        while (i < debtors.size() && j < creditors.size()) {
            BigDecimal payment = debtors.get(i).amount.min(creditors.get(j).amount);
            System.out.printf("%s pays %s Rs. %s%n",
                    debtors.get(i).name, creditors.get(j).name, payment);

            debtors.get(i).amount = debtors.get(i).amount.subtract(payment);
            creditors.get(j).amount = creditors.get(j).amount.subtract(payment);

            if (debtors.get(i).amount.compareTo(new BigDecimal("0.01")) < 0) i++;
            if (creditors.get(j).amount.compareTo(new BigDecimal("0.01")) < 0) j++;
        }
    }

    private static class Balance {
        String name;
        BigDecimal amount;
        Balance(String name, BigDecimal amount) {
            this.name = name;
            this.amount = amount;
        }
    }
}
