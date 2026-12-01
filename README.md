# Group Expense Split Calculator (Java + JDBC)

A console-based group expense manager built using Java OOP, ArrayList, HashMap, Collections, Streams, exception handling and JDBC with MySQL.

## Features
- Add and view group members.
- Record expenses and the member who paid.
- Store data in MySQL using JDBC and PreparedStatement.
- View expense history.
- Calculate each person's equal share and outstanding balance.
- Generate suggested payments to settle the group.

## Concepts demonstrated
| Concept | Where it is used |
|---|---|
| OOP | `Member`, `Expense`, `ExpenseService`, `ExpenseRepository` classes; encapsulation and composition |
| ArrayList | Stores members, expenses, creditors and debtors |
| HashMap | Stores the total paid by each member |
| Collections | Sorts expense history and settlement balances |
| Exception handling | Input validation, custom `InvalidExpenseException`, `SQLException`, `NumberFormatException`, try-with-resources |
| JDBC | `DatabaseConnection` and `ExpenseRepository` use `Connection`, `PreparedStatement`, and `ResultSet` |
| Streams | `stream()`, `filter()`, `map()`, `reduce()`, `anyMatch()`, `collect()`, and `forEach()` |

## Requirements
- JDK 17 or later
- MySQL Server
- Maven

## Setup
1. Open MySQL Workbench or your MySQL client.
2. Run the commands in `database.sql`.
3. Open `src/main/java/com/groupsplit/DatabaseConnection.java`.
4. Replace `YOUR_MYSQL_PASSWORD` with your MySQL password. Update the username if needed.
5. Open the project folder in IntelliJ IDEA or Eclipse as a Maven project.
6. Allow Maven to download the MySQL Connector/J dependency.
7. Run `com.groupsplit.Main`.

## Important
This is a console-based academic project. The database stores members and expenses between runs. The split is equal among all currently registered members. For a real deployment, database credentials should be stored securely outside source code.
