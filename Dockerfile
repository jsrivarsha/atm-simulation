FROM tomcat:9.0-jdk17

RUN rm -rf /usr/local/tomcat/webapps/ROOT

COPY Login.html /usr/local/tomcat/webapps/ROOT/
COPY project.html /usr/local/tomcat/webapps/ROOT/
COPY project2.html /usr/local/tomcat/webapps/ROOT/

COPY WEB-INF /usr/local/tomcat/webapps/ROOT/WEB-INF/

EXPOSE 8080
