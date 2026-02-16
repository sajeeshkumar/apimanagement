FROM eclipse-temurin:21-jdk-alpine
VOLUME /tmp
COPY target/control-plane-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
