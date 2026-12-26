FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml render-maven.xml ./
COPY src/main src/main
RUN mvn -s render-maven.xml -B -ntp -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar /app/api.jar
ENV SPRING_PROFILES_ACTIVE=prod
USER 10001
ENTRYPOINT ["java", "-Xmx240m", "-XX:+UseSerialGC", "-Xss512k", "-jar", "/app/api.jar"]
