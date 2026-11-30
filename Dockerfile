FROM eclipse-temurin:25-jre

WORKDIR /app

# The JAR must be built before with ./mvnw clean package
COPY target/dai-pw2-polling-1.0-SNAPSHOT.jar /app/app.jar

# TCP port and UDP port of the server
EXPOSE 12345 12346/udp

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

CMD ["--help"]
