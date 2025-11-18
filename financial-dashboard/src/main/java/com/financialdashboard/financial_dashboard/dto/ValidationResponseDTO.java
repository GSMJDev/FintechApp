package com.financialdashboard.financial_dashboard.dto;

// Importe o Jackson
import com.fasterxml.jackson.annotation.JsonProperty;

public class ValidationResponseDTO {

    // Força o nome do campo no JSON a ser "approved"
    @JsonProperty("approved")
    private boolean approved;

    @JsonProperty("reason")
    private String reason;

    public ValidationResponseDTO() {
    }

    public ValidationResponseDTO(boolean approved, String reason) {
        this.approved = approved;
        this.reason = reason;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}