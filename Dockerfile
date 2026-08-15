FROM tomcat:9.0-jdk17

# Clear default webapps and create required folder structure
RUN rm -rf /usr/local/tomcat/webapps/* && \
    mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes /usr/local/tomcat/webapps/ROOT/WEB-INF/lib

# Copy HTML static files
COPY Login.html /usr/local/tomcat/webapps/ROOT/
COPY project.html /usr/local/tomcat/webapps/ROOT/
COPY project2.html /usr/local/tomcat/webapps/ROOT/

# Copy WEB-INF libraries (like MySQL JDBC driver)
COPY WEB-INF/ /usr/local/tomcat/webapps/ROOT/WEB-INF/

# Copy ATMServlet.java and compile it directly into WEB-INF/classes
# Copy ATMServlet.java from WEB-INF/classes and compile it
COPY WEB-INF/classes/ATMServlet.java /app/
RUN javac -cp "/usr/local/tomcat/lib/*:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*" /app/ATMServlet.java -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes

EXPOSE 8080
CMD ["catalina.sh", "run"]
