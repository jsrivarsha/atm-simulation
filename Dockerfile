FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY WEB-INF/classes ./WEB-INF/classes

RUN mvn clean package


FROM tomcat:9.0-jdk17

RUN rm -rf /usr/local/tomcat/webapps/ROOT

COPY Login.html /usr/local/tomcat/webapps/ROOT/
COPY project.html /usr/local/tomcat/webapps/ROOT/
COPY project2.html /usr/local/tomcat/webapps/ROOT/

COPY --from=build /app/WEB-INF/classes /usr/local/tomcat/webapps/ROOT/WEB-INF/classes

COPY --from=build /app/target/lib /usr/local/tomcat/webapps/ROOT/WEB-INF/lib

EXPOSE 8080
