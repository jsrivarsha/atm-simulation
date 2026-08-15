FROM tomcat:9.0-jdk17

# Clear existing webapps to avoid conflicts, then recreate ROOT directory
RUN rm -rf /usr/local/tomcat/webapps/* && mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes

# Copy HTML files into the ROOT directory
COPY Login.html /usr/local/tomcat/webapps/ROOT/
COPY project.html /usr/local/tomcat/webapps/ROOT/
COPY project2.html /usr/local/tomcat/webapps/ROOT/

# Copy compiled Servlets and dependencies
COPY WEB-INF/ /usr/local/tomcat/webapps/ROOT/WEB-INF/

EXPOSE 8080
CMD ["catalina.sh", "run"]
