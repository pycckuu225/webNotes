# 1. Собираем React
FROM --platform=$BUILDPLATFORM node:22-alpine AS frontend

WORKDIR /app

COPY notes-app/package*.json ./
RUN npm ci

COPY notes-app/ ./
RUN npm run build


# 2. Собираем Spring Boot
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk AS backend

WORKDIR /app

COPY notes-backend/ ./

RUN chmod +x mvnw

COPY --from=frontend /app/build/ ./src/main/resources/static/

RUN ./mvnw clean package -DskipTests


# 3. Запускаем приложение
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=backend /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]