# Usa a imagem oficial do Node.js 18
FROM node:18-slim

WORKDIR /usr/src/app

# Copia package.json e package-lock.json
COPY package*.json ./

# Instala as dependências
RUN npm install

# Copia todo o código da aplicação
COPY . .

# Expõe a porta 3000
EXPOSE 3000

# Comando para iniciar o servidor Node
CMD [ "node", "index.js" ]