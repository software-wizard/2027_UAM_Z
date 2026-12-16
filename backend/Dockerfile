FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY chess/pom.xml chess/pom.xml
COPY game-preparation/pom.xml game-preparation/pom.xml
COPY converter/pom.xml converter/pom.xml
COPY lobby/pom.xml lobby/pom.xml
COPY chess/src chess/src
COPY game-preparation/src game-preparation/src
COPY converter/src converter/src
COPY lobby/src lobby/src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /src/lobby/target/lobby.jar /app/lobby.jar
EXPOSE 8080 5005
ENTRYPOINT ["java", "-jar", "/app/lobby.jar"]
