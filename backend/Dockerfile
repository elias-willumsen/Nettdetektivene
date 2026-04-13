# Build
FROM maven:3.9-eclipse-temurin-21 as BUILD

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

#Runtime
FROM eclipse-temurin:21

WORKDIR /app

COPY --from=build /app/target/internal-control-system-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
