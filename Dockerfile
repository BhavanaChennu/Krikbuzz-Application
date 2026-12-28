
FROM node:24-alpine AS web
WORKDIR /web
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ .
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS app
WORKDIR /app

COPY settings.xml /root/.m2/settings.xml
COPY krikbuzz/pom.xml .
COPY krikbuzz/src ./src
COPY --from=web /web/dist ./src/main/resources/static

RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
COPY --from=app /app/target/*.jar /app.jar
ENTRYPOINT ["java","-XX:MaxRAMPercentage=70","-jar","/app.jar"]
