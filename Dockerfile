FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace

COPY pom.xml ./
COPY src ./src
RUN mvn package -Dmaven.test.skip=true -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build --chown=appuser:appgroup /workspace/target/quarkus-app/lib/ /app/lib/
COPY --from=build --chown=appuser:appgroup /workspace/target/quarkus-app/*.jar /app/
COPY --from=build --chown=appuser:appgroup /workspace/target/quarkus-app/app/ /app/app/
COPY --from=build --chown=appuser:appgroup /workspace/target/quarkus-app/quarkus/ /app/quarkus/

USER appuser
EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseSerialGC", "-Xms64m", "-Xmx256m", "-Dquarkus.http.host=0.0.0.0", "-Djava.util.logging.manager=org.jboss.logmanager.LogManager", "-jar", "/app/quarkus-run.jar"]
