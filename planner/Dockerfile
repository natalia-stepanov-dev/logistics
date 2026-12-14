FROM node:24.24.0-trixie-slim AS frontend
WORKDIR /frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci
COPY frontend ./
RUN npm run build

FROM eclipse-temurin:21.0.13.1_2-jdk-noble AS build
WORKDIR /build
# without unzip, mvnw downloads .tar.gz and the checksum for .zip fails
RUN apt-get update && apt-get install -y --no-install-recommends unzip
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY planner planner
COPY --from=frontend /frontend/dist planner/src/main/resources/static
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -DskipTests -pl planner -am package
RUN cp planner/target/planner-*.jar application.jar \
    && java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:21.0.13.1_2-jre-noble
WORKDIR /application
COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./
USER 1000:1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "application.jar"]
