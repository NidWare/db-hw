FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn package -DskipTests

FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /app/target/cassandra-store-1.0-SNAPSHOT-jar-with-dependencies.jar app.jar
COPY config.properties .
EXPOSE 7000
ENTRYPOINT ["java", "-jar", "app.jar"]

