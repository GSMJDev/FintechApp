package com.financialdashboard.financial_dashboard.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TransactionRequestDTO {
    
    @JsonProperty("transactionId")
    private String transactionId;
    
    @JsonProperty("amount")
    private double amount;
    
    @JsonProperty("type")
    private String type; 
    
    @JsonProperty("senderAccountId")
    private String senderAccountId;
    
    public TransactionRequestDTO() {}

    // Getters e Setters normais...
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSenderAccountId() { return senderAccountId; }
    public void setSenderAccountId(String senderAccountId) { this.senderAccountId = senderAccountId; }

    @Override
    public String toString() {
        return "DTO{amount=" + amount + ", type='" + type + "'}";
    }
}