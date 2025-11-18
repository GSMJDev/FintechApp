// Localização: routes/auth.js

const express = require('express');
const bcrypt = require('bcryptjs');
const jwt =require('jsonwebtoken');
const db = require('../db'); // Importa sua conexão 'db.js' da raiz
const router = express.Router();

// --- Rota de Registro ---
// Rota: POST /api/auth/register
router.post('/register', async (req, res) => {
  try {
    const { email, password } = req.body;

    if (!email || !password) {
      return res.status(400).json({ msg: 'Por favor, forneça email e password.' });
    }

    // 1. Fazer o hash da password
    const salt = await bcrypt.genSalt(10);
    const passwordHash = await bcrypt.hash(password, salt);

    // 2. Salvar o usuário no PostgreSQL
    const newUser = await db.query(
      "INSERT INTO users (email, password_hash) VALUES ($1, $2) RETURNING id, email",
      [email, passwordHash]
    );

    res.status(201).json(newUser.rows[0]);

  } catch (err) {
    console.error(err.message);
    if (err.code === '23505') { // Código de violação de (UNIQUE)
        return res.status(400).json({ msg: 'Este email já está registrado.' });
    }
    res.status(500).send('Erro no servidor');
  }
});

// --- Rota de Login ---
// Rota: POST /api/auth/login
router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body;

    if (!email || !password) {
      return res.status(400).json({ msg: 'Por favor, forneça email e password.' });
    }

    // 1. Encontrar o usuário
    const { rows } = await db.query("SELECT * FROM users WHERE email = $1", [email]);
    const user = rows[0];

    if (!user) {
      return res.status(400).json({ msg: 'Credenciais inválidas.' });
    }

    // 2. Comparar a password
    const isMatch = await bcrypt.compare(password, user.password_hash);

    if (!isMatch) {
      return res.status(400).json({ msg: 'Credenciais inválidas.' });
    }

    // 3. Criar o JWT (Token)
    const payload = {
      id: user.id,
      email: user.email
    };

    // Pega o segredo do .env
    const secret = process.env.JWT_SECRET || 'chave-padrao-se-env-falhar';
    
    jwt.sign(
      payload,
      secret,
      { expiresIn: '1h' }, // Expira em 1 hora
      (err, token) => {
        if (err) throw err;
        res.json({ 
          token: `Bearer ${token}` // Formato Bearer Token
        });
      }
    );

  } catch (err) {
    console.error(err.message);
    res.status(500).send('Erro no servidor');
  }
});

module.exports = router;