# Etapa de construcción
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa de ejecución
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Render usa el puerto 10000 por defecto
EXPOSE 10000

# Variable de entorno para el puerto
ENV PORT=10000

ENTRYPOINT ["java", "-jar", "-Dserver.port=${PORT}", "app.jar"]