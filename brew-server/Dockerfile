ARG BUILD_VERSION=0.0.1
FROM gradle:8.14-jdk21 as BUILD
WORKDIR /usr/app/
ADD src src
ADD build.gradle .
ADD gradle.properties .
RUN gradle build -x test

FROM amazoncorretto:21-alpine-jdk as BUILDER
ARG BUILD_VERSION
ENV APP_HOME=/usr/app
WORKDIR builder
COPY --from=BUILD ${APP_HOME}/build/libs/app-${BUILD_VERSION}-SNAPSHOT.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --destination extracted

FROM amazoncorretto:21-alpine-jdk
WORKDIR application
EXPOSE 8080
COPY --from=BUILDER /builder/extracted/dependencies/ ./
COPY --from=BUILDER /builder/extracted/spring-boot-loader/ ./
COPY --from=BUILDER /builder/extracted/snapshot-dependencies/ ./
COPY --from=BUILDER /builder/extracted/application/ ./

ENTRYPOINT ["java", "-jar", "app.jar"]
