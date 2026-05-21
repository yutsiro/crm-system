FROM eclipse-temurin:25-jdk-alpine

WORKDIR /app

COPY gradlew .
COPY gradle gradle/
COPY build.gradle.kts .
COPY settings.gradle.kts .
COPY src src/

RUN chmod +x gradlew
RUN ./gradlew bootJar -x test

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -jar build/libs/*.jar"]
