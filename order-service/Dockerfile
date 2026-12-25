FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /build
COPY . .

RUN chmod +x mvnw && ./mvnw --batch-mode -DskipTests clean package

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /build/target/*SNAPSHOT.jar app.jar

EXPOSE 9020

ENTRYPOINT ["java", "-jar", "app.jar"]
