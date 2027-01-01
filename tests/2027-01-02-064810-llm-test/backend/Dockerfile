FROM gradle:8.14.3-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle --no-daemon test installDist
FROM eclipse-temurin:21-jre
COPY --from=build /app/build/install/design-register /app
ENTRYPOINT ["/app/bin/design-register"]
