FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src ./src
RUN URL="https://" && \
    curl -L -o sqlite.jar "${URL}repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.3.0/sqlite-jdbc-3.45.3.0.jar" && \
    curl -L -o slf4j.jar "${URL}repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.13/slf4j-api-2.0.13.jar" && \
    mkdir -p out && javac -cp "sqlite.jar:slf4j.jar" -d out src/com/hospital/*.java
CMD ["java", "-cp", "out:sqlite.jar:slf4j.jar", "com.hospital.Main"]
