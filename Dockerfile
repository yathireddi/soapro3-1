FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

ARG SERVICE

COPY . .

RUN mvn -B -pl "${SERVICE}" -am -DskipTests clean package && \
    cp "${SERVICE}"/target/*.jar /app/service.jar

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/service.jar app.jar

EXPOSE 8080 8081 8082 8083 8084 8761

ENTRYPOINT ["java", "-jar", "app.jar"]
