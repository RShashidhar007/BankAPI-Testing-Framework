FROM maven:3.9.11-eclipse-temurin-21
WORKDIR /work
COPY pom.xml .
COPY banking-backend/pom.xml banking-backend/
COPY api-automation api-automation/
COPY database-testing database-testing/
COPY database/cleanup.sql database/
CMD ["mvn","-B","-ntp","-Plive","-pl","api-automation,database-testing","verify"]
