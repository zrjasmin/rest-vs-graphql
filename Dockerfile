# ---------- Build Stage ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Welches Modul soll gebaut werden?
ARG MODULE=api-standard

COPY . .

# Modul + Abhängigkeiten bauen (Tests skip)
RUN mvn -pl ${MODULE} -am clean package -DskipTests

# ---------- Runtime Stage ----------
FROM eclipse-temurin:21-jdk
WORKDIR /app

ARG MODULE=api-standard

# Alle Jars aus target temporär kopieren
COPY --from=build /app/${MODULE}/target/ /tmp/target/

# Exakt das Boot-Jar auswählen (original-* ausschließen)
RUN set -eux; \
    JAR="$(ls -1 /tmp/target/*.jar | grep -v 'original-' | head -n 1)"; \
    cp "$JAR" /app/app.jar; \
    rm -rf /tmp/target

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]