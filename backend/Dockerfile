FROM eclipse-temurin:25-jdk AS construccion
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src
# Las pruebas corren en CI: necesitan PostgreSQL.
RUN --mount=type=cache,target=/root/.m2 sh ./mvnw --batch-mode --no-transfer-progress -DskipTests package \
    && mv target/*.jar app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --no-create-home citas
COPY --from=construccion /app/app.jar app.jar
USER citas
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
