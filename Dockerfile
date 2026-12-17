# ============ 1단계: 빌드 ============
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# (1) 빌드 설정 파일만 먼저 복사 → 의존성 다운로드
COPY gradlew ./
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null

# (2) 소스 복사 → jar 빌드 (테스트는 CI에서 하므로 제외)
COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# ============ 2단계: 실행 ============
FROM eclipse-temurin:21-jre
WORKDIR /app

# root가 아닌 사용자로 실행
RUN useradd --system --uid 1001 spring
USER spring

COPY --from=build /workspace/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]