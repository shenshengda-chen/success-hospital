FROM my-local-openjdk:8
COPY target/HospitalApi-1.0-SNAPSHOT.jar /app.jar
EXPOSE 8091
ENTRYPOINT ["java", "-jar", "/app.jar"]
