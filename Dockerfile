FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q package -DskipTests && mv target/NonSenseGenerator-*.jar app.jar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/app.jar .
USER 1000
# A container is a server by default. run-docker.sh switches to personal mode.
ENV APP_PERSONAL=false
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
