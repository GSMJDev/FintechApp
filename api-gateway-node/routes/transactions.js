// Localização: api-gateway-node/routes/transactions.js

const express = require('express');
const passport = require('passport');
const axios = require('axios');
const db = require('../db');

const router = express.Router();

// URL do Java (Tente usar 127.0.0.1 para evitar problemas de DNS com 'localhost')
const CORE_SERVICE_URL = 'http://127.0.0.1:8080/api/v1/core/validateTransaction';
const CORE_SERVICE_API_KEY = 'c2VjcmV0QGtleTEyMzQ1'; 

module.exports = function(io) {
    
    // --- Rota POST ---
    router.post('/', passport.authenticate('jwt', { session: false }), async (req, res) => {
        console.log("🚀 [NODE] Iniciando processamento da transação...");
        
        const { amount, type } = req.body;
        const userId = req.user.id; 

        if (!amount || !type) {
            return res.status(400).json({ msg: 'Faltam dados.' });
        }

        let transaction;
        try {
            // 1. Salva no PostgreSQL
            const newTx = await db.query(
                "INSERT INTO transactions (user_id, amount, type, status) VALUES ($1, $2, $3, 'PENDING') RETURNING *",
                [userId, amount, type]
            );
            transaction = newTx.rows[0];
            console.log("✅ [NODE] Transação PENDENTE salva no Postgres. ID:", transaction.id);

            // 2. Chama o Java
            const validationRequest = {
                transactionId: transaction.id,
                amount: parseFloat(transaction.amount), 
                type: transaction.type,
                senderAccountId: transaction.user_id.toString()
            };

            console.log("📞 [NODE] Chamando Java em:", CORE_SERVICE_URL);
            
            const javaResponse = await axios.post(
                CORE_SERVICE_URL,
                validationRequest,
                { headers: { 'X-API-KEY': CORE_SERVICE_API_KEY } } 
            );

            // 3. Processa a Resposta (Lógica Robusta)
            console.log("📦 [NODE] Resposta BRUTA do Java:", javaResponse.data);

            // Lê qualquer formato que o Java mandar (approved ou isApproved)
            const isApproved = javaResponse.data.approved === true || 
                               javaResponse.data.isApproved === true;
                               
            const finalStatus = isApproved ? 'APPROVED' : 'REJECTED';
            const reason = javaResponse.data.reason || (isApproved ? "Aprovado automaticamente" : "Rejeitado pelo Java");

            console.log(`⚖️ [NODE] Veredito Final: ${finalStatus}`);

            // 4. Atualiza Postgres
            const updatedTx = await db.query(
                "UPDATE transactions SET status = $1, core_reason = $2 WHERE id = $3 RETURNING *",
                [finalStatus, reason, transaction.id]
            );
            transaction = updatedTx.rows[0];

            // 5. Avisa Angular
            io.to(`user_${userId}`).emit('transactionUpdate', transaction);

            res.status(201).json(transaction);

        } catch (error) {
            console.error("🚨 [NODE] ERRO GRAVE:", error.message);
            
            if (error.code === 'ECONNREFUSED') {
                console.error("❌ [NODE] Não foi possível conectar ao Java! Verifique se ele está rodando na porta 8080.");
            }

            if (transaction) {
                await db.query(
                    "UPDATE transactions SET status = 'FAILED', core_reason = $1 WHERE id = $2",
                    ["Erro técnico: " + error.message, transaction.id]
                );
            }
            res.status(500).json({ msg: 'Erro no processamento.' });
        }
    });

    // --- Rota GET ---
    router.get('/', passport.authenticate('jwt', { session: false }), async (req, res) => {
        const userId = req.user.id;
        try {
            const { rows } = await db.query(
                "SELECT * FROM transactions WHERE user_id = $1 ORDER BY created_at DESC",
                [userId]
            );
            res.json(rows);
        } catch (err) {
            console.error("Erro GET:", err.message);
            res.status(500).json({ msg: "Erro server" });
        }
    });

    return router;
};