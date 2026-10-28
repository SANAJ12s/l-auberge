# syntax=docker/dockerfile:1

# Usage: docker build --build-arg APP=inn|consulate .
ARG APP=NOT_SET

# ---- Build stage ----
FROM maven:3-eclipse-temurin-25-alpine AS build

WORKDIR /build

# Dependencies layer: only the poms are copied, so it is rebuilt only when a pom changes.
# It does not depend on APP, so both images share it.
COPY pom.xml ./
COPY inn/pom.xml inn/
COPY consulate/pom.xml consulate/
RUN mvn -B -ntp dependency:go-offline

ARG APP
RUN if [ ! -f "$APP/pom.xml" ]; then \
      echo "ERROR: You must provide --build-arg APP=inn|consulate (received: '$APP')" && exit 1; \
    fi

COPY config config
COPY inn/src inn/src
COPY consulate/src consulate/src

RUN mvn -B -ntp -pl "$APP" -am package -DskipTests \
    && mvn -B -ntp -pl "$APP" dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=/dist/lib \
    && mvn -B -ntp -q -pl "$APP" help:evaluate -Dexpression=main-class -DforceStdout > /dist/main-class \
    && cp "$APP"/target/"$APP"-*.jar /dist/app.jar

# ---- Run stage ----
FROM eclipse-temurin:25-jre-alpine AS runner

RUN adduser --disabled-password --gecos "" app
WORKDIR /home/app
USER app
RUN mkdir -p /tmp/glo4002
# Owned by the app user so a named volume mounted here (SQLite data) stays writable.
RUN mkdir -p data

COPY --from=build --chown=app:app /dist/lib lib
COPY --from=build --chown=app:app /dist/main-class /dist/app.jar ./

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -cp 'app.jar:lib/*' \"$(cat main-class)\""]
