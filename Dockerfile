FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src ./src
RUN URL="https://" && curl -L -o sqlite.jar "${URL}repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.3.0/sqlite-jdbc-3.45.3.0.jar" && \
    mkdir -p out && javac -cp "sqlite.jar" -d out src/com/hospital/*.java
CMD ["java", "-cp", "out:sqlite.jar", "com.hospital.Main"]
