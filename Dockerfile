FROM maven:3-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /build/target/ollingo/Ollingo.jar /app/app.jar
ENV SPRING_PROFILES_ACTIVE=render
USER 10001
ENTRYPOINT ["java","-jar","/app/app.jar"]

