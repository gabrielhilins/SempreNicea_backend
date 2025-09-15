# Etapa de construção
FROM ubuntu:latest AS build

# Atualiza a lista de pacotes
RUN apt-get update && apt-get install -y \
    openjdk-17-jdk \
    maven \
    git \
    curl

# Copia o código fonte para dentro do container
COPY . /app

# Define o diretório de trabalho
WORKDIR /app

# Executa o Maven para compilar o projeto sem rodar os testes
RUN mvn clean install -DskipTests

# Etapa de execução
FROM openjdk:17-jdk-slim

# Expõe a porta 8080
EXPOSE 8080

# Copia o JAR gerado da etapa de build
COPY --from=build /app/target/demo-0.0.1-SNAPSHOT.jar app.jar

# Define o comando para rodar a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
