// Localização: config/passport-config.js

const passport = require('passport');
const JwtStrategy = require('passport-jwt').Strategy;
const ExtractJwt = require('passport-jwt').ExtractJwt;
const db = require('../db'); // 1. Importa a conexão real do DB

const options = {
  // Pega o JWT do cabeçalho 'Authorization' como um 'Bearer token'
  jwtFromRequest: ExtractJwt.fromAuthHeaderAsBearerToken(),
  
  // 2. Lê a chave secreta do .env (que o index.js carregou)
  secretOrKey: process.env.JWT_SECRET 
};

passport.use(new JwtStrategy(options, async (jwt_payload, done) => {
  try {
    // O jwt_payload contém o 'id' do usuário que definimos no login
    
    // 3. FAZ A CONSULTA REAL NO POSTGRESQL
    const { rows } = await db.query('SELECT id, email FROM users WHERE id = $1', [jwt_payload.id]);
    const user = rows[0];

    if (user) {
      // Usuário encontrado, autenticação bem-sucedida
      // O 'user' será anexado ao req.user nas rotas protegidas
      return done(null, user); 
    } else {
      // Usuário não encontrado no banco
      return done(null, false);
    }
  } catch (err) {
    return done(err, false);
  }
}));