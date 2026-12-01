
FROM maven:3.9.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar
COPY library.db ./library.db

EXPOSE 8081

CMD ["sh", "-c", "java -jar app.jar --server.port=${PORT:-8081}"]
