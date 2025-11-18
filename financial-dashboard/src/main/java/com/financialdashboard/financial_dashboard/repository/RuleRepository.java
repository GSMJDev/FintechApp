package com.financialdashboard.financial_dashboard.repository;

import com.financialdashboard.financial_dashboard.model.Rule;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RuleRepository extends MongoRepository<Rule, String> {
    
    // O Spring Data implementa automaticamente métodos como:
    // - findAll()
    // - save()
    // - findById()
    
    // Se você quiser buscar apenas as regras ativas no futuro:
    List<Rule> findByActiveTrue();
}