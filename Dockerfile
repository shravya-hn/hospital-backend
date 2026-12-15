FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src ./src
RUN URL="https://" && curl -L -o postgresql.jar "${URL}repo1.maven.org/maven2/org/postgresql/postgresql/42.7.3/postgresql-42.7.3.jar" && \
    mkdir -p out && javac -cp "postgresql.jar" -d out src/com/hospital/*.java
CMD ["java", "-cp", "out:postgresql.jar", "com.hospital.Main"]