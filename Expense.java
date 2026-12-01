package com.groupsplit;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Expense {
    private final int id;
    private final String description;
    private final BigDecimal amount;
    private final int paidByMemberId;
    private final LocalDateTime createdAt;

    public Expense(int id, String description, BigDecimal amount,
                   int paidByMemberId, LocalDateTime createdAt) {
        this.id = id;
        this.description = description;
        this.amount = amount;
        this.paidByMemberId = paidByMemberId;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public int getPaidByMemberId() { return paidByMemberId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
