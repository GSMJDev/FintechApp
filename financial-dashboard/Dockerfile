# Estágio 1: Build (Compilação)
# Usa a tag mais simples e universal para o Java 8 Alpine
FROM openjdk:8-alpine AS build

# Define o diretório de trabalho dentro do contêiner
WORKDIR /app

# Copia o Maven Wrapper e o pom.xml
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Baixa as dependências e compila o projeto
RUN ./mvnw dependency:go-offline package -DskipTests

# Estágio 2: Runtime (Execução)
# Usa apenas o JRE (ambiente de execução) para ser mais leve
FROM openjdk:8-jre-alpine
WORKDIR /app

# Copia o JAR compilado do estágio "build" para o runtime
COPY --from=build /app/target/*.jar app.jar

# Expõe a porta 8080 (para o Node.js)
EXPOSE 8080

# Comando para iniciar o servidor Spring Boot
ENTRYPOINT ["java", "-jar", "app.jar"]