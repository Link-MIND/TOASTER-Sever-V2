FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
# 의존성 캐시: 빌드 파일만 먼저 복사
COPY toaster-common/build.gradle toaster-common/
COPY toaster-domain/build.gradle toaster-domain/
COPY toaster-api/build.gradle toaster-api/
COPY toaster-batch/build.gradle toaster-batch/
COPY toaster-bootstrap/build.gradle toaster-bootstrap/
RUN ./gradlew --no-daemon -q :toaster-bootstrap:dependencies > /dev/null
COPY toaster-common toaster-common
COPY toaster-domain toaster-domain
COPY toaster-api toaster-api
COPY toaster-batch toaster-batch
COPY toaster-bootstrap toaster-bootstrap
RUN ./gradlew --no-daemon -q :toaster-bootstrap:bootJar

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 1001 toaster
RUN mkdir -p /app/logs && chown toaster /app/logs
COPY --from=build /src/toaster-bootstrap/build/libs/*.jar app.jar
USER toaster
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
