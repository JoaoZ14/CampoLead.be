# Estágio 1: build (Maven + JDK 17)
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests -B

# Estágio 2: execução
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Um único JAR fat no target (nome segue <artifactId>-<version>.jar do pom.xml)
COPY --from=build /app/target/campolead-api-*.jar app.jar

EXPOSE 8080

ENV PORT=8080
ENTRYPOINT ["java", "-jar", "app.jar"]
