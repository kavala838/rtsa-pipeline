FROM eclipse-temurin:17-jdk as build
WORKDIR /app
COPY . /app
RUN ./gradlew clean bootJar || (apt-get update && apt-get install -y dos2unix && dos2unix gradlew && ./gradlew clean bootJar)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/*SNAPSHOT*.jar /app/app.jar || true
COPY --from=build /app/build/libs/*-0.1.0.jar /app/app.jar || true
ENTRYPOINT ["java","-jar","/app/app.jar"]
