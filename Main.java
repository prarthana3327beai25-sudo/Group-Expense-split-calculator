package com.groupsplit;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ExpenseService service = new ExpenseService(new ExpenseRepository());

        // try-with-resources automatically closes the Scanner.
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                System.out.println("\n===== GROUP EXPENSE SPLIT CALCULATOR =====");
                System.out.println("1. Add member");
                System.out.println("2. View members");
                System.out.println("3. Add expense");
                System.out.println("4. View expense history");
                System.out.println("5. Calculate settlement");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");

                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            System.out.print("Enter member name: ");
                            service.addMember(scanner.nextLine());
                            System.out.println("Member added successfully.");
                            break;

                        case "2":
                            List<Member> members = service.getMembers();
                            if (members.isEmpty()) System.out.println("No members found.");
                            else members.forEach(System.out::println); // Stream-style display
                            break;

                        case "3":
                            System.out.print("Expense description: ");
                            String description = scanner.nextLine();
                            System.out.print("Amount: ");
                            double amount = Double.parseDouble(scanner.nextLine());
                            System.out.println("Select payer by member ID:");
                            service.getMembers().forEach(System.out::println);
                            System.out.print("Payer ID: ");
                            int payerId = Integer.parseInt(scanner.nextLine());
                            service.addExpense(description, amount, payerId);
                            System.out.println("Expense saved successfully.");
                            break;

                        case "4":
                            service.printExpenseHistory();
                            break;

                        case "5":
                            service.printSettlement();
                            break;

                        case "0":
                            running = false;
                            System.out.println("Thank you for using the calculator!");
                            break;

                        default:
                            System.out.println("Invalid choice. Please try again.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                } catch (InvalidExpenseException | IllegalArgumentException e) {
                    System.out.println("Input error: " + e.getMessage());
                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                    System.out.println("Check that MySQL is running and your database settings are correct.");
                }
            }
        }
    }
}
