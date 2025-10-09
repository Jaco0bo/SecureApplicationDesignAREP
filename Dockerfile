# ---------- build stage ----------
FROM maven:3.9.4-eclipse-temurin-21 AS builder
WORKDIR /workspace

# Copiamos pom y mvnw si existen (si no, no importa)
COPY pom.xml mvnw ./

# Copiamos el código fuente
COPY src src

# Construimos el jar
RUN mvn -B -DskipTests package

# ---------- runtime stage ----------
FROM eclipse-temurin:21-jre
LABEL maintainer="tu-email@ejemplo.com"

ARG JAR_FILE=/workspace/target/*.jar
COPY --from=builder ${JAR_FILE} /opt/arep/arep.jar

# Crear usuario no-root
RUN useradd -m -s /bin/bash springuser \
 && chown -R springuser:springuser /opt/arep

USER springuser
WORKDIR /opt/arep

ENV JAVA_OPTS=""
ENV JWT_SECRET=change-me

EXPOSE 8080

ENTRYPOINT ["java","-jar","/opt/arep/arep.jar"]
