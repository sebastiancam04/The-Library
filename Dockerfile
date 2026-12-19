# Build the distribution on Ubuntu so that the native protobuf tools can use glibc.
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace
COPY gradlew settings.gradle build.gradle ./
COPY gradle/ gradle/
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
# Resolve actual jars and protobuf executables before source changes invalidate the next layer.
RUN printf '%s\n' 'gradle.projectsEvaluated { rootProject.tasks.register("warmCache") { doLast { rootProject.configurations.findAll { it.canBeResolved && (it.name in ["compileClasspath","runtimeClasspath","annotationProcessor"] || it.name.startsWith("protobufToolsLocator_")) }.each { it.resolve() } } } }' > /tmp/cache.gradle && ./gradlew --no-daemon -I /tmp/cache.gradle warmCache
COPY src/ src/
RUN ./gradlew --no-daemon installDist -x test

# Run only the installed application and the Java runtime.
FROM eclipse-temurin:21-jre-jammy AS runtime
WORKDIR /app
RUN groupadd --system library && useradd --system --gid library --home-dir /data library && install -d -o library -g library /data
COPY --from=build /workspace/build/install/library/ /app/
ENV DB_PATH=/data/database.db
ENV GRPC_BIND_HOST=0.0.0.0
EXPOSE 7070 50051
USER library
CMD ["/app/bin/library"]
