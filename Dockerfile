# Multi-stage Dockerfile for NutriTrack (Apache Tomcat 9 + Java 11)

# Stage 1: Build WAR with Maven
FROM maven:3.9.6-eclipse-temurin-11 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Run on Apache Tomcat 9 (Java EE 8 / javax.*)
FROM tomcat:9.0-jdk11-temurin-jammy
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=builder /app/target/meal-catalogue.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
ENV CATALINA_OPTS="-Dfile.encoding=UTF-8 -Xms256m -Xmx512m"
CMD ["catalina.sh", "run"]
