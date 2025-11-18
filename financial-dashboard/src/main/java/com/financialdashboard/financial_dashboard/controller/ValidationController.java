package com.financialdashboard.financial_dashboard.controller;

// --- IMPORTS CORRIGIDOS ---
import com.financialdashboard.financial_dashboard.dto.TransactionRequestDTO;
import com.financialdashboard.financial_dashboard.dto.ValidationResponseDTO;
import com.financialdashboard.financial_dashboard.service.RuleValidationService;
// --------------------------

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/core")
public class ValidationController {

    @Autowired
    private RuleValidationService validationService;

    @PostMapping("/validateTransaction")
    public ResponseEntity<ValidationResponseDTO> validate(
            @RequestBody TransactionRequestDTO transactionDto) {

        // LOG 1: Ver o que chegou
        System.out.println("--- JAVA RECEBEU ---");
        System.out.println(transactionDto.toString());
        
        ValidationResponseDTO response = validationService.validateTransaction(transactionDto);
        
        // LOG 2: Ver o que vamos responder
        System.out.println("--- JAVA RESPONDEU ---");
        System.out.println("Aprovado? " + response.isApproved());
        System.out.println("Motivo: " + response.getReason());
        
        return ResponseEntity.ok(response);
    }
}