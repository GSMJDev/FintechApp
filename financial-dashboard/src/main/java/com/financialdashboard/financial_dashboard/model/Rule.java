package com.financialdashboard.financial_dashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "fraudRules")
public class Rule {

    @Id
    private String id;
    private String name;
    private String expression; // Ex: "amount > 5000"
    private boolean active;
    private String action;     // Ex: "REJECT"

    // Construtor Vazio (Obrigatório para o Spring)
    public Rule() {
    }

    // Construtor Cheio (Opcional, mas útil)
    public Rule(String name, String expression, boolean active, String action) {
        this.name = name;
        this.expression = expression;
        this.active = active;
        this.action = action;
    }

    // --- GETTERS E SETTERS (O que faltava) ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public boolean isActive() { // Para booleanos, usa-se 'is'
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}