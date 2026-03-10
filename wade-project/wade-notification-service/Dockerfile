# Multi-stage build pour réduire la taille de l'image
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
# Télécharger les dépendances en avance (cache layer)
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests -B

# Image finale légère
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S wade && adduser -S wade -G wade
COPY --from=builder /app/target/*.jar app.jar
USER wade
EXPOSE 8081
ENTRYPOINT ["java", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-Dspring.profiles.active=prod", \
  "-jar", "app.jar"]
