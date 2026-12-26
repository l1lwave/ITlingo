FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Run as an unprivileged user: a compromised app must not be root inside the container.
RUN addgroup -S itlingo && adduser -S -G itlingo -H -s /sbin/nologin itlingo
COPY --chown=root:root target/auth-service-1.0.0-SNAPSHOT.jar app.jar
USER itlingo
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
