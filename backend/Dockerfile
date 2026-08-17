##############################################
# Stage 1 : Build
##############################################

FROM maven:3.9.11-eclipse-temurin-21 AS builder

WORKDIR /workspace

COPY pom.xml .

RUN mvn dependency:go-offline

COPY src ./src

RUN mvn clean package \
    -DskipTests

##############################################
# Stage 2 : Runtime
##############################################

FROM eclipse-temurin:21-jre

LABEL maintainer="AI Cloud Team"

ENV JAVA_OPTS="-Xms512m -Xmx1024m"

ENV TZ=UTC

WORKDIR /app

COPY --from=builder \
    /workspace/target/api-gateway-1.0.0.jar \
    app.jar

EXPOSE 8080

HEALTHCHECK \
    --interval=30s \
    --timeout=5s \
    --start-period=30s \
    --retries=3 \
CMD curl --fail http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]