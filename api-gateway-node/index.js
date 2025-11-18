// index.js (Com Debug RAIO-X)

require('dotenv').config(); // 1. Deve ser a primeira linha
const express = require('express');
const http = require('http');
const cors = require('cors');
const { Server } = require("socket.io");
const passport = require('passport');

// --- Configuração dos Módulos ---
const app = express();
const server = http.createServer(app);

app.use(cors({ origin: 'http://localhost:4200' }));
app.use(express.json()); 
app.use(express.urlencoded({ extended: false }));
app.use(passport.initialize());

// ==================================================================
// 🕵️ BLOCO RAIO-X (DEBUG)
// Este bloco vai imprimir no terminal toda vez que o Frontend chamar
// ==================================================================
app.use((req, res, next) => {
    console.log(`\n--- [RAIO-X REQUEST] ---`);
    console.log(`[RAIO-X] Método: ${req.method} | URL: ${req.url}`);
    // Imprime o token (ou avisa se estiver faltando)
    if (req.headers.authorization) {
        console.log(`[RAIO-X] Header Authorization: RECEBIDO (Começa com: ${req.headers.authorization.substring(0, 15)}...)`);
    } else {
        console.log(`[RAIO-X] Header Authorization: ❌ AUSENTE OU UNDEFINED`);
    }
    next();
});
// ==================================================================

// --- Configuração do Socket.io (WebSockets) ---
const io = new Server(server, {
  cors: {
    origin: "http://localhost:4200",
    methods: ["GET", "POST"]
  }
});

io.on('connection', (socket) => {
    console.log(`[Socket.io] Usuário conectado: ${socket.id}`);

    // 4. LÓGICA DA SALA PRIVADA
    socket.on('joinRoom', (userId) => {
        if (userId) {
            console.log(`[Socket.io] Usuário ${socket.id} entrou na sala user_${userId}`);
            socket.join(`user_${userId}`); 
        }
    });

    socket.on('disconnect', () => {
        console.log(`[Socket.io] Usuário desconectado: ${socket.id}`);
    });
});

// --- Configuração do Passport ---
require('./config/passport-config'); 

// --- Rotas da API ---
// 2. Importa rotas de auth
const authRoutes = require('./routes/auth'); 
app.use('/api/auth', authRoutes); 

// 3. Importa e injeta o 'io' nas rotas de transação
const transactionRoutes = require('./routes/transactions')(io); 
app.use('/api/transactions', transactionRoutes); 

app.get('/', (req, res) => {
  res.send('API Gateway (Node.js) está rodando!');
});

// --- Inicialização do Servidor ---
const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
  console.log(`[Servidor] API Gateway rodando em http://localhost:${PORT}`);
});