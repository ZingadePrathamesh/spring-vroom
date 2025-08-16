# Stage 1: Build VROOM C++ binary
FROM debian:stable-slim AS vroom-builder
RUN apt-get update && apt-get install -y \
    build-essential \
    libssl-dev \
    libasio-dev \
    libglpk-dev \
    pkg-config \
    git \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /build
RUN git clone --branch v1.14.0 https://github.com/VROOM-Project/vroom.git
WORKDIR /build/vroom
RUN git submodule update --init --recursive
WORKDIR /build/vroom/src
RUN make && ls -l /build/vroom/bin  # Changed to verify binary in /bin

# Stage 2: Build Spring Boot app
FROM maven:3.9.4-eclipse-temurin-17 AS spring-builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 3: Final runtime image
FROM debian:stable-slim
RUN apt-get update && apt-get install -y \
    openjdk-21-jre-headless \
    libssl3 \
    libglpk40 \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=spring-builder /app/target/*.jar app.jar
COPY --from=vroom-builder /build/vroom/bin/vroom /usr/local/bin/vroom
RUN chmod +x /usr/local/bin/vroom
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]