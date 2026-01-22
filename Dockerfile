#
# Build stage
#
FROM gradle:8.14.3-jdk21 AS build
WORKDIR /app

# Copy only gradle config first (cache layer)
COPY build.gradle settings.gradle gradlew ./
COPY gradle gradle

RUN gradle dependencies --no-daemon

# Copy source code
COPY . .

# Build jar
RUN gradle clean bootJar --no-daemon

#
# Runtime stage
#
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
