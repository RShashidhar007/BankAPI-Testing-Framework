FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY target/banking-backend-1.0.0.jar /app/bank.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=60","-jar","/app/bank.jar"]
