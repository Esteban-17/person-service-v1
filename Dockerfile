# =============================================================
# Etapa 1: build con Maven
# =============================================================
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Aprovechar cache de dependencias
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# =============================================================
# Etapa 2: runtime con JRE delgada
# =============================================================
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Usuario no-root (buena practica de seguridad en K8s)
RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=build /app/target/person-service.jar app.jar

RUN chown -R spring:spring /app
USER spring:spring

EXPOSE 8081

# Tuning de JVM razonable para 256-512Mi de RAM
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
