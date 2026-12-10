FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

COPY gradlew build.gradle.kts settings.gradle.kts ./
COPY gradle gradle
COPY src src

RUN chmod +x gradlew && ./gradlew clean build --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/build/classes/java/main /app/classes

ENV DATA_DIR=/app/data
VOLUME ["/app/data"]

EXPOSE 8080

CMD ["java", "-cp", "classes", "ChatarreriaApp"]
