package com.financialdashboard.financial_dashboard.service;

import com.financialdashboard.financial_dashboard.dto.TransactionRequestDTO;
import com.financialdashboard.financial_dashboard.dto.ValidationResponseDTO;
import com.financialdashboard.financial_dashboard.model.Rule;
import com.financialdashboard.financial_dashboard.repository.RuleRepository;
import org.mvel2.MVEL; // Certifique-se que a dependência MVEL está no pom.xml
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RuleValidationService {

    @Autowired
    private RuleRepository ruleRepository;

    public ValidationResponseDTO validateTransaction(TransactionRequestDTO transactionDto) {
        // 1. Padrão: Aprovado
        ValidationResponseDTO response = new ValidationResponseDTO();
        response.setApproved(true);
        response.setReason("Transaction approved by default.");

        // 2. Busca regras no MongoDB (se houver)
        // Se o banco estiver vazio, a lista será vazia e o loop não roda -> Aprovado
        List<Rule> rules = ruleRepository.findAll();

        // 3. Prepara os dados para avaliação
        Map<String, Object> context = new HashMap<>();
        context.put("amount", transactionDto.getAmount());
        context.put("type", transactionDto.getType());
        // Adicione outros campos se necessário

        // 4. Aplica cada regra
        for (Rule rule : rules) {
            if (rule.isActive()) {
                try {
                    // Avalia a expressão (Ex: "amount > 5000")
                    // Se a expressão for VERDADEIRA, é uma violação -> Rejeita
                    Boolean violation = (Boolean) MVEL.eval(rule.getExpression(), context);
                    
                    if (violation != null && violation) {
                        response.setApproved(false);
                        response.setReason("Rule violated: " + rule.getName());
                        System.out.println("🚫 Regra violada: " + rule.getName());
                        break; // Para na primeira violação
                    }
                } catch (Exception e) {
                    System.err.println("Erro ao avaliar regra: " + rule.getName() + " - " + e.getMessage());
                }
            }
        }

        return response;
    }
}