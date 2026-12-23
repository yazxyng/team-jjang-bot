FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -q -B dependency:go-offline
COPY src src
# 테스트는 배포 전에 ./mvnw verify로 따로 실행한다.
RUN ./mvnw -q -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /app/target/*.jar app.jar
USER app
ENV SERVER_ADDRESS=0.0.0.0
# 무료 서버(메모리 512MB, CPU 0.1개)에서 빨리 켜지도록 가벼운 설정을 쓴다.
CMD ["java", "-XX:MaxRAMPercentage=50", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-Duser.timezone=Asia/Seoul", "-jar", "app.jar"]
