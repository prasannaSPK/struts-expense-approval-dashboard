# ---------- Stage 1: build the WAR with Maven (tests run in CI; skipped here for faster image builds) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Stage 2: run on Tomcat 11 (Jakarta Servlet 6.1) with a JRE 21 ----------
FROM tomcat:11.0-jre21-temurin
# Remove default webapps (manager, examples...) - smaller attack surface
RUN rm -rf /usr/local/tomcat/webapps/* \
 && apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* \
 && useradd --system --uid 10001 --home /usr/local/tomcat appuser \
 && chown -R appuser /usr/local/tomcat
COPY --from=build --chown=appuser /build/target/expense-dashboard.war /usr/local/tomcat/webapps/ROOT.war
USER appuser
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom"
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD curl -fsS http://localhost:8080/health || exit 1
CMD ["catalina.sh", "run"]
