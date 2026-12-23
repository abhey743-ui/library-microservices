FROM maven:3-eclipse-temurin-21-noble AS build

WORKDIR /workspace

COPY . .

RUN mvn -B -DskipTests clean package

FROM eclipse-temurin:21-jre-noble

WORKDIR /app

COPY --from=build /workspace/target/*.jar /app/app.jar

ENV PORT=10000

EXPOSE 10000

ENTRYPOINT ["sh", "-c", "exec java -Dserver.port=${PORT:-10000} -jar /app/app.jar"]
