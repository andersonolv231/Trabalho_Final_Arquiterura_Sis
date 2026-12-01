# Imagem do servidor para Render (ou qualquer serviço que rode Docker).
# Build em duas etapas: compila o JAR a partir do código e roda só com o JRE.

# 1. Compilação
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null
COPY src src
RUN ./gradlew --no-daemon bootJar

# 2. Execução
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/missao-marte-servidor-1.0.0.jar app.jar
# Aceita conexões externas; o banco H2 fica em /app/dados (efêmero no plano grátis do Render).
ENV SERVER_ADDRESS=0.0.0.0 \
    MISSAOMARTE_DADOS=/app/dados \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
# O Render informa a porta pela variável PORT; sem ela, o servidor usa 8080.
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
