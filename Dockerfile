FROM tomcat:10.1-jdk21-temurin-noble
COPY ROOT.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080